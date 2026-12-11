package javaproject;

/**
 * CreditCardPayment - pay by card (Person 3).
 * The payment is valid only if the card number has exactly 16 digits.
 */
public class CreditCardPayment extends Payment {

    private String cardNumber;
    private String holderName;

    public CreditCardPayment() {
        this("", "");
    }

    public CreditCardPayment(String cardNumber, String holderName) {
        super();
        this.cardNumber = cardNumber;
        this.holderName = holderName;
    }

    @Override
    public boolean processPayment(double amount) {
        if (cardNumber == null || cardNumber.length() != 16) {
            return false;
        }
        for (int i = 0; i < cardNumber.length(); i++) {
            if (!Character.isDigit(cardNumber.charAt(i))) {
                return false;
            }
        }
        markPaid(amount);
        return true;
    }

    public String getCardNumber() { return cardNumber; }
    public String getHolderName() { return holderName; }
}
