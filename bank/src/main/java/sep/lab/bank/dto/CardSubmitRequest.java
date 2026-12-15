package sep.lab.bank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CardSubmitRequest(
        String pan,
        @JsonProperty("security_code") String securityCode,
        @JsonProperty("card_holder_name") String cardHolderName,
        @JsonProperty("expiry_month") String expiryMonth,
        @JsonProperty("expiry_year") String expiryYear
) {
    public String expiryDate() {
        return expiryMonth + "/" + expiryYear;
    }
}
