package javaproject;

public class InvalidBookingException extends AirlineException {

    public InvalidBookingException() {
        super("Invalid booking.");
    }

    public InvalidBookingException(String message) {
        super(message);
    }
}
