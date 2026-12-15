package sep.lab.bank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CardSubmitResponse(
        boolean success,
        String error,
        String status,
        @JsonProperty("global_transaction_id") String globalTransactionId
) {}
