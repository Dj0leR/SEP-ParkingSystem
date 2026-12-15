package sep.parking.psp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record BankCardPaymentRequest(
        @JsonProperty("merchant_id") String merchantId,
        BigDecimal amount,
        String currency,
        String stan,
        @JsonProperty("psp_timestamp") OffsetDateTime pspTimestamp
) {}
