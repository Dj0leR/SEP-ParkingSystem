package sep.lab.bank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record CardTransactionInfo(
        @JsonProperty("payment_id") String paymentId,
        BigDecimal amount,
        String currency,
        String status,
        boolean expired,
        boolean used
) {}
