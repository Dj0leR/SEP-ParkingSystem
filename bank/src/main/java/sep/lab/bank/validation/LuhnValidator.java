package sep.lab.bank.validation;

public final class LuhnValidator {

    private LuhnValidator() {}

    /**
     * Validates a card number (PAN) using the Luhn algorithm.
     * 1. From rightmost digit, double every second digit.
     * 2. If doubling results in > 9, subtract 9.
     * 3. Sum all digits.
     * 4. If sum % 10 == 0, number is valid.
     */
    public static boolean isValid(String pan) {
        if (pan == null) return false;

        String digits = pan.replaceAll("\\s+", "");
        if (digits.length() < 13 || digits.length() > 19) return false;
        if (!digits.matches("\\d+")) return false;

        int sum = 0;
        boolean doubleDigit = false;

        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = digits.charAt(i) - '0';

            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            doubleDigit = !doubleDigit;
        }

        return sum % 10 == 0;
    }
}
