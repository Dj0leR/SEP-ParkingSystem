package sep.parking.psp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MerchantNotification(
        @JsonProperty("merchant_order_id") String merchantOrderId,
        String status,
        @JsonProperty("global_transaction_id") String globalTransactionId
) {}
