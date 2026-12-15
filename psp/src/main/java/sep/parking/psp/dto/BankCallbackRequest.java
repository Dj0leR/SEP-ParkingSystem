package sep.parking.psp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;

public record BankCallbackRequest(
        String stan,
        String status,
        @JsonProperty("global_transaction_id") String globalTransactionId,
        @JsonProperty("acquirer_timestamp") OffsetDateTime acquirerTimestamp
) {}
