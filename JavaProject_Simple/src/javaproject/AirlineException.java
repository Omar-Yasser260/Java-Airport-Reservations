package javaproject;

public class AirlineException extends Exception {

    public AirlineException() {
        super("An airline error occurred.");
    }

    public AirlineException(String message) {
        super(message);
    }
}
