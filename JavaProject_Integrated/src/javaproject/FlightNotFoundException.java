package javaproject;

public class FlightNotFoundException extends AirlineException {

    public FlightNotFoundException() {
        super("Flight not found.");
    }

    public FlightNotFoundException(String message) {
        super(message);
    }
}
