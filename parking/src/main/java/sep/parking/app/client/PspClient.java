package sep.parking.app.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class PspClient {

    private final RestTemplate restTemplate;
    private final String pspUrl;
    private final String merchantId;
    private final String merchantPassword;
    private final String baseUrl;

    public PspClient(SslBundles sslBundles,
                     @Value("${parking.psp-url}") String pspUrl,
                     @Value("${parking.merchant-id}") String merchantId,
                     @Value("${parking.merchant-password}") String merchantPassword,
                     @Value("${parking.base-url}") String baseUrl) {
        SSLContext sslContext = sslBundles.getBundle("psp-trust").createSslContext();
        HttpClient http = HttpClient.newBuilder()
                .sslContext(sslContext)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.restTemplate = new RestTemplate(factory);
        this.pspUrl = pspUrl;
        this.merchantId = merchantId;
        this.merchantPassword = merchantPassword;
        this.baseUrl = baseUrl;
    }

    @SuppressWarnings("unchecked")
    public String initializePayment(BigDecimal amount, String currency, String merchantOrderId) {
        Map<String, Object> request = Map.of(
                "merchant_id", merchantId,
                "merchant_password", merchantPassword,
                "amount", amount,
                "currency", currency,
                "merchant_order_id", merchantOrderId,
                "merchant_timestamp", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                "success_url", baseUrl + "/payment/success?orderId=" + merchantOrderId,
                "failed_url", baseUrl + "/payment/failed?orderId=" + merchantOrderId,
                "error_url", baseUrl + "/payment/error?orderId=" + merchantOrderId
        );

        Map<String, Object> response = restTemplate.postForObject(
                pspUrl + "/api/payment/initialize", request, Map.class);

        if (response == null || !response.containsKey("payment_url")) {
            throw new RuntimeException("Failed to initialize payment with PSP");
        }

        return (String) response.get("payment_url");
    }
}
