package sep.lab.bank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import sep.lab.bank.model.Payment;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PaymentDto(
        Long id,
        String reference,
        @JsonProperty("to_account") String toAccount,
        BigDecimal amount,
        @JsonProperty("created_at") OffsetDateTime createdAt
) {
    public static PaymentDto from(Payment p) {
        return new PaymentDto(p.getId(), p.getReference(), p.getToAccount(), p.getAmount(), p.getCreatedAt());
    }
}
