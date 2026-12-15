package sep.lab.bank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CardPaymentResponse(
        @JsonProperty("payment_url") String paymentUrl,
        @JsonProperty("payment_id") String paymentId
) {}
