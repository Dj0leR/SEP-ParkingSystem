package sep.lab.bank.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import sep.lab.bank.dto.BankCallbackRequest;
import sep.lab.bank.dto.CardFormSubmission;
import sep.lab.bank.dto.CardPaymentRequest;
import sep.lab.bank.dto.CardPaymentResponse;
import sep.lab.bank.model.*;
import sep.lab.bank.repository.*;
import sep.lab.bank.validation.LuhnValidator;

import javax.net.ssl.SSLContext;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class CardPaymentService {

    private static final Logger log = LoggerFactory.getLogger(CardPaymentService.class);
    private static final DateTimeFormatter EXPIRY_FORMAT = DateTimeFormatter.ofPattern("MM/yy");

    private final CardTransactionRepository transactionRepo;
    private final RegisteredMerchantRepository merchantRepo;
    private final CardRepository cardRepo;
    private final AccountRepository accountRepo;
    private final RestTemplate sslRestTemplate;
    private final String baseUrl;
    private final int expiryMinutes;
    private final String pspCallbackUrl;

    public CardPaymentService(CardTransactionRepository transactionRepo,
                              RegisteredMerchantRepository merchantRepo,
                              CardRepository cardRepo,
                              AccountRepository accountRepo,
                              SslBundles sslBundles,
                              @Value("${bank.base-url}") String baseUrl,
                              @Value("${bank.payment-url-expiry-minutes}") int expiryMinutes,
                              @Value("${bank.psp-callback-url}") String pspCallbackUrl) {
        this.transactionRepo = transactionRepo;
        this.merchantRepo = merchantRepo;
        this.cardRepo = cardRepo;
        this.accountRepo = accountRepo;
        // RestTemplate that trusts lab CA for HTTPS callbacks to PSP
        SSLContext sslContext = sslBundles.getBundle("bank").createSslContext();
        HttpClient http = HttpClient.newBuilder()
                .sslContext(sslContext)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.sslRestTemplate = new RestTemplate(factory);
        this.baseUrl = baseUrl;
        this.expiryMinutes = expiryMinutes;
        this.pspCallbackUrl = pspCallbackUrl;
    }

    /**
     * Step 3: Validate PSP request and generate PAYMENT_URL + PAYMENT_ID.
     */
    public CardPaymentResponse createCardPayment(CardPaymentRequest request) {
        // Validate MERCHANT_ID
        merchantRepo.findByMerchantIdAndActiveTrue(request.merchantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Unknown or inactive merchant: " + request.merchantId()));

        String paymentId = UUID.randomUUID().toString();
        String paymentUrl = baseUrl + "/card-form/" + paymentId;
        OffsetDateTime expiresAt = OffsetDateTime.now().plusMinutes(expiryMinutes);

        CardTransaction tx = new CardTransaction(
                paymentId, request.merchantId(), request.stan(),
                request.amount(), request.currency(), paymentUrl,
                request.pspTimestamp(), pspCallbackUrl, expiresAt
        );
        transactionRepo.save(tx);

        log.info("Created card transaction: paymentId={}, stan={}, amount={} {}",
                paymentId, request.stan(), request.amount(), request.currency());

        return new CardPaymentResponse(paymentUrl, paymentId);
    }

    /**
     * Get transaction for displaying card form. Validates not expired and not used.
     */
    public CardTransaction getTransactionForForm(String paymentId) {
        CardTransaction tx = transactionRepo.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));

        if (tx.isExpired()) {
            tx.setStatus(CardTransactionStatus.EXPIRED);
            transactionRepo.save(tx);
            throw new ResponseStatusException(HttpStatus.GONE, "Payment link has expired");
        }

        if (tx.isUsed()) {
            throw new ResponseStatusException(HttpStatus.GONE, "Payment link has already been used");
        }

        return tx;
    }

    /**
     * Steps 4-5: Validate card form submission and process payment.
     * Returns the PSP return URL to redirect the user to.
     */
    @Transactional
    public ProcessResult processCardForm(String paymentId, CardFormSubmission form) {
        CardTransaction tx = transactionRepo.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));

        if (tx.isExpired()) {
            tx.setStatus(CardTransactionStatus.EXPIRED);
            return new ProcessResult(false, "Payment link has expired", null);
        }

        if (tx.isUsed()) {
            return new ProcessResult(false, "Payment link has already been used", null);
        }

        // Step 4b: Luhn validation
        String cleanPan = form.pan().replaceAll("\\s+", "");
        if (!LuhnValidator.isValid(cleanPan)) {
            return new ProcessResult(false, "Invalid card number (Luhn check failed)", null);
        }

        // Step 4c: Expiry validation
        if (form.expiryMonth() == null || form.expiryYear() == null
                || form.expiryMonth().isBlank() || form.expiryYear().isBlank()) {
            return new ProcessResult(false, "Expiry date is required (MM/YY)", null);
        }

        // Step 4: Validate other fields
        if (form.securityCode() == null || !form.securityCode().matches("\\d{3,4}")) {
            return new ProcessResult(false, "Security code must be 3-4 digits", null);
        }
        if (form.cardHolderName() == null || form.cardHolderName().isBlank()) {
            return new ProcessResult(false, "Card holder name is required", null);
        }

        // Mark as used (single attempt)
        tx.markUsed();

        // Step 5: Look up card
        Card card = cardRepo.findByPan(cleanPan).orElse(null);
        if (card == null || !card.isActive()) {
            failTransaction(tx);
            return new ProcessResult(false, "Card not found or inactive", tx);
        }

        // Verify expiry matches
        if (!card.getExpiryDate().equals(form.expiryDate())) {
            failTransaction(tx);
            return new ProcessResult(false, "Invalid card details", tx);
        }

        // Check if card is expired
        if (card.isExpired()) {
            failTransaction(tx);
            return new ProcessResult(false, "Card has expired", tx);
        }

        // Verify security code
        if (!card.getSecurityCode().equals(form.securityCode())) {
            failTransaction(tx);
            return new ProcessResult(false, "Invalid security code", tx);
        }

        // Check available funds
        Account account = card.getAccount();
        if (account.getAvailableBalance().compareTo(tx.getAmount()) < 0) {
            failTransaction(tx);
            return new ProcessResult(false, "Insufficient funds", tx);
        }

        // Reserve funds
        account.reserveFunds(tx.getAmount());
        accountRepo.save(account);

        // Success
        tx.setCard(card);
        tx.setStatus(CardTransactionStatus.SUCCESS);
        tx.setGlobalTransactionId(UUID.randomUUID().toString());
        tx.setAcquirerTimestamp(OffsetDateTime.now());
        transactionRepo.save(tx);

        log.info("Card payment SUCCESS: paymentId={}, stan={}, globalTxId={}",
                paymentId, tx.getStan(), tx.getGlobalTransactionId());

        return new ProcessResult(true, null, tx);
    }

    /**
     * Send async callback to PSP with the payment result.
     */
    public void sendCallbackToPsp(CardTransaction tx) {
        try {
            BankCallbackRequest callback = new BankCallbackRequest(
                    tx.getStan(),
                    tx.getStatus().name(),
                    tx.getGlobalTransactionId(),
                    tx.getAcquirerTimestamp()
            );
            sslRestTemplate.postForEntity(tx.getPspCallbackUrl(), callback, Void.class);
            log.info("Sent callback to PSP: stan={}, status={}", tx.getStan(), tx.getStatus());
        } catch (Exception e) {
            log.error("Failed to send callback to PSP: stan={}, error={}", tx.getStan(), e.getMessage());
        }
    }

    private void failTransaction(CardTransaction tx) {
        tx.setStatus(CardTransactionStatus.FAILED);
        tx.setAcquirerTimestamp(OffsetDateTime.now());
        transactionRepo.save(tx);
        log.info("Card payment FAILED: paymentId={}, stan={}", tx.getPaymentId(), tx.getStan());
    }

    public record ProcessResult(boolean success, String error, CardTransaction transaction) {}
}
