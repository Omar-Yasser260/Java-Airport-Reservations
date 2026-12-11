package javaproject;

public class PaymentFailedException extends AirlineException {

    public PaymentFailedException() {
        super("Payment failed.");
    }

    public PaymentFailedException(String message) {
        super(message);
    }
}
