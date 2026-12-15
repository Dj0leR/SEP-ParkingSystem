package sep.lab.bank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CardPaymentRequest(
        @JsonProperty("merchant_id") @NotBlank String merchantId,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String currency,
        @NotBlank String stan,
        @JsonProperty("psp_timestamp") @NotNull OffsetDateTime pspTimestamp
) {}
