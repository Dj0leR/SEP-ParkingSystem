package sep.parking.psp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BankCardPaymentResponse(
        @JsonProperty("payment_url") String paymentUrl,
        @JsonProperty("payment_id") String paymentId
) {}
