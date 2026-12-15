package sep.parking.psp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import sep.parking.psp.dto.MerchantNotification;
import sep.parking.psp.model.Transaction;
import sep.parking.psp.repository.TransactionRepository;

import javax.net.ssl.SSLContext;
import java.net.http.HttpClient;
import java.time.Duration;

@Service
public class MerchantNotificationService {

    private static final Logger log = LoggerFactory.getLogger(MerchantNotificationService.class);

    private final TransactionRepository transactionRepo;
    private final RestTemplate restTemplate;

    public MerchantNotificationService(TransactionRepository transactionRepo, SslBundles sslBundles) {
        this.transactionRepo = transactionRepo;
        // Trust lab CA for HTTPS calls to parking backend
        SSLContext sslContext = sslBundles.getBundle("bank-client").createSslContext();
        HttpClient http = HttpClient.newBuilder()
                .sslContext(sslContext)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restTemplate = new RestTemplate(factory);
    }

    @Async
    public void notifyMerchant(Transaction tx) {
        String callbackUrl = tx.getMerchant().getCallbackUrl();
        if (callbackUrl == null || callbackUrl.isBlank()) {
            log.warn("No callback URL for merchant: {}", tx.getMerchant().getMerchantId());
            return;
        }

        MerchantNotification notification = new MerchantNotification(
                tx.getMerchantOrderId(),
                tx.getStatus().name(),
                tx.getGlobalTransactionId()
        );

        try {
            restTemplate.postForEntity(callbackUrl, notification, Void.class);
            tx.setMerchantNotified(true);
            transactionRepo.save(tx);
            log.info("Merchant notified: merchantOrderId={}, status={}",
                    tx.getMerchantOrderId(), tx.getStatus());
        } catch (Exception e) {
            log.error("Failed to notify merchant: merchantOrderId={}, error={}",
                    tx.getMerchantOrderId(), e.getMessage());
        }
    }
}
