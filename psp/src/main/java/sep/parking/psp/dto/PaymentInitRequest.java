package sep.parking.psp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PaymentInitRequest(
        @JsonProperty("merchant_id") @NotBlank String merchantId,
        @JsonProperty("merchant_password") @NotBlank String merchantPassword,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String currency,
        @JsonProperty("merchant_order_id") @NotBlank String merchantOrderId,
        @JsonProperty("merchant_timestamp") @NotNull OffsetDateTime merchantTimestamp,
        @JsonProperty("success_url") String successUrl,
        @JsonProperty("failed_url") String failedUrl,
        @JsonProperty("error_url") String errorUrl
) {}
