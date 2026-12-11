package javaproject;

public class SeatUnavailableException extends AirlineException {

    public SeatUnavailableException() {
        super("Seat is already booked.");
    }

    public SeatUnavailableException(String message) {
        super(message);
    }
}
