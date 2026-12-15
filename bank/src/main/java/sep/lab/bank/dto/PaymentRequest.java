package sep.lab.bank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(
        @JsonProperty("to_account") @NotBlank String toAccount,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String reference
) {
}
