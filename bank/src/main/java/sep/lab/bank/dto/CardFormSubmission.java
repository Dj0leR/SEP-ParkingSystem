package sep.lab.bank.dto;

public record CardFormSubmission(
        String pan,
        String securityCode,
        String cardHolderName,
        String expiryMonth,
        String expiryYear
) {
    public String expiryDate() {
        return expiryMonth + "/" + expiryYear;
    }
}
