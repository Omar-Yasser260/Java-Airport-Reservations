package javaproject;

/**
 * Abstract superclass for all seat classes (Economy, Business, First Class).
 */
public abstract class Seat {

    private String seatNumber;
    private boolean booked;

    public Seat() {
        this("UNASSIGNED");
    }

    public Seat(String seatNumber) {
        this.seatNumber = seatNumber;
        this.booked = false;
    }

    public abstract double getPriceMultiplier();
    public abstract String getSeatClass();

    public void book() throws SeatUnavailableException {
        if (booked) {
            throw new SeatUnavailableException("Seat " + seatNumber + " is already booked.");
        }
        booked = true;
    }

    public void release() {
        booked = false;
    }

    public boolean isBooked()       { return booked; }
    public String getSeatNumber()   { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
}
