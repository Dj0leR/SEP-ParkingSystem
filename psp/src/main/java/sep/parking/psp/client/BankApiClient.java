package sep.parking.psp.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import sep.parking.psp.dto.BankCardPaymentRequest;
import sep.parking.psp.dto.BankCardPaymentResponse;

import javax.net.ssl.SSLContext;
import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class BankApiClient {

    private static final Logger log = LoggerFactory.getLogger(BankApiClient.class);

    private final RestTemplate mtls;
    private final String bankUrl;

    public BankApiClient(SslBundles sslBundles, @Value("${psp.bank-url}") String bankUrl) {
        SSLContext sslContext = sslBundles.getBundle("bank-client").createSslContext();
        HttpClient http = HttpClient.newBuilder()
                .sslContext(sslContext)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.mtls = new RestTemplate(factory);
        this.bankUrl = bankUrl;
    }

    public BankCardPaymentResponse createCardPayment(BankCardPaymentRequest request) {
        log.info("Sending card payment request to bank: stan={}, amount={} {}",
                request.stan(), request.amount(), request.currency());
        return mtls.postForObject(bankUrl + "/api/card-payment", request, BankCardPaymentResponse.class);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> getCardTransaction(String paymentId) {
        return mtls.getForObject(bankUrl + "/api/card-payment/" + paymentId, java.util.Map.class);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> submitCardPayment(String paymentId, java.util.Map<String, String> cardData) {
        return mtls.postForObject(bankUrl + "/api/card-payment/" + paymentId + "/submit", cardData, java.util.Map.class);
    }
}
