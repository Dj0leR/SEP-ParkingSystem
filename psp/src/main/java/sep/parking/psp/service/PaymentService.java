package sep.parking.psp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sep.parking.psp.client.BankApiClient;
import sep.parking.psp.dto.*;
import sep.parking.psp.model.Merchant;
import sep.parking.psp.model.Transaction;
import sep.parking.psp.model.TransactionStatus;
import sep.parking.psp.repository.MerchantRepository;
import sep.parking.psp.repository.TransactionRepository;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final AtomicLong stanCounter = new AtomicLong(System.currentTimeMillis() % 100000);

    private final TransactionRepository transactionRepo;
    private final MerchantRepository merchantRepo;
    private final BankApiClient bankClient;
    private final MerchantNotificationService notificationService;
    private final String pspBaseUrl;

    public PaymentService(TransactionRepository transactionRepo,
                          MerchantRepository merchantRepo,
                          BankApiClient bankClient,
                          MerchantNotificationService notificationService,
                          @Value("${psp.base-url}") String pspBaseUrl) {
        this.transactionRepo = transactionRepo;
        this.merchantRepo = merchantRepo;
        this.bankClient = bankClient;
        this.notificationService = notificationService;
        this.pspBaseUrl = pspBaseUrl;
    }

    /**
     * Step 1: Receive payment initialization from merchant.
     * Validates credentials, creates transaction, returns PSP payment page URL.
     */
    @Transactional
    public PaymentInitResponse initializePayment(PaymentInitRequest request) {
        Merchant merchant = merchantRepo.findByMerchantIdAndMerchantPasswordAndActiveTrue(
                request.merchantId(), request.merchantPassword()
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "Invalid merchant credentials"));

        String stan = generateStan();
        OffsetDateTime pspTimestamp = OffsetDateTime.now();

        // Use per-request URLs or fall back to merchant defaults
        String successUrl = request.successUrl() != null ? request.successUrl() : merchant.getSuccessUrl();
        String failedUrl = request.failedUrl() != null ? request.failedUrl() : merchant.getFailedUrl();
        String errorUrl = request.errorUrl() != null ? request.errorUrl() : merchant.getErrorUrl();

        Transaction tx = new Transaction(merchant, request.merchantOrderId(),
                request.amount(), request.currency(), stan, pspTimestamp,
                successUrl, failedUrl, errorUrl);
        transactionRepo.save(tx);

        String paymentUrl = pspBaseUrl + "/pay/" + tx.getId();
        log.info("Payment initialized: txId={}, stan={}, merchantOrderId={}, amount={} {}",
                tx.getId(), stan, request.merchantOrderId(), request.amount(), request.currency());

        return new PaymentInitResponse(paymentUrl, tx.getId().toString());
    }

    /**
     * Step 2: User selected Card payment. Call bank to get PAYMENT_URL.
     */
    @Transactional
    public Transaction processCardPayment(Long transactionId) {
        Transaction tx = transactionRepo.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        if (tx.getStatus() != TransactionStatus.CREATED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transaction already processed");
        }

        tx.setPaymentMethod("CARD");

        Merchant merchant = tx.getMerchant();
        BankCardPaymentRequest bankRequest = new BankCardPaymentRequest(
                merchant.getBankMerchantId(),
                tx.getAmount(),
                tx.getCurrency(),
                tx.getStan(),
                tx.getPspTimestamp()
        );

        try {
            BankCardPaymentResponse bankResponse = bankClient.createCardPayment(bankRequest);
            tx.setBankPaymentId(bankResponse.paymentId());
            tx.setBankPaymentUrl(bankResponse.paymentUrl());
            tx.setStatus(TransactionStatus.SUBMITTED);
            transactionRepo.save(tx);

            log.info("Card payment submitted to bank: txId={}, bankPaymentId={}",
                    tx.getId(), bankResponse.paymentId());
            return tx;
        } catch (Exception e) {
            tx.setStatus(TransactionStatus.ERROR);
            transactionRepo.save(tx);
            log.error("Failed to submit card payment to bank: txId={}, error={}",
                    tx.getId(), e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Bank is unavailable: " + e.getMessage());
        }
    }

    /**
     * Step 6: Handle bank callback with payment result.
     */
    @Transactional
    public void handleBankCallback(BankCallbackRequest callback) {
        Transaction tx = transactionRepo.findByStan(callback.stan())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Transaction not found for STAN: " + callback.stan()));

        TransactionStatus newStatus = switch (callback.status()) {
            case "SUCCESS" -> TransactionStatus.SUCCESS;
            case "FAILED" -> TransactionStatus.FAILED;
            default -> TransactionStatus.ERROR;
        };

        tx.setStatus(newStatus);
        tx.setGlobalTransactionId(callback.globalTransactionId());
        tx.setAcquirerTimestamp(callback.acquirerTimestamp());
        transactionRepo.save(tx);

        log.info("Bank callback received: stan={}, status={}, globalTxId={}",
                callback.stan(), newStatus, callback.globalTransactionId());

        // Send async notification to merchant
        notificationService.notifyMerchant(tx);
    }

    /**
     * Get transaction for PSP return redirect.
     */
    public Transaction getTransaction(Long id) {
        return transactionRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
    }

    public Transaction getTransactionByBankPaymentId(String bankPaymentId) {
        return transactionRepo.findByBankPaymentId(bankPaymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
    }

    private String generateStan() {
        return "STN-" + stanCounter.incrementAndGet();
    }
}
