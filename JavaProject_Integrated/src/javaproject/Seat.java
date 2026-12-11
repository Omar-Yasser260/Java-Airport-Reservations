package javaproject;

/**
 * Seat - abstract superclass of all seat types (Person 2).
 *
 * Why abstract: a plain "seat" does not exist on a plane. It is always
 * Economy, Business or First Class, and each one has its own price
 * multiplier. The abstract methods force every subclass to supply it.
 *
 * Thread safety: several threads may try to book the same seat at once.
 * book() is synchronized, so the check ("is it free?") and the update
 * ("mark it booked") happen as ONE step. Without it, two threads could
 * both see booked == false and both "book" the seat (a race condition).
 */
public abstract class Seat {

    private String seatNumber;
    private boolean booked;

    /** No-arg constructor (class design guideline: consistency). */
    public Seat() {
        this("UNASSIGNED");
    }

    public Seat(String seatNumber) {
        this.seatNumber = seatNumber;
        this.booked = false;
    }

    /** Each seat class has its own price multiplier (polymorphism). */
    public abstract double getPriceMultiplier();

    /** Name of the seat class, e.g. "Economy". */
    public abstract String getSeatClass();

    /**
     * Books this seat.
     * @throws SeatUnavailableException if the seat is already booked
     */
    public synchronized void book() throws SeatUnavailableException {
        if (booked) {
            throw new SeatUnavailableException(
                "Seat " + seatNumber + " is already booked.");
        }
        booked = true;
    }

    /** Makes the seat available again (used when a booking is cancelled). */
    public synchronized void release() {
        booked = false;
    }

    public synchronized boolean isBooked() {
        return booked;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    @Override
    public String toString() {
        return getSeatClass() + " seat " + seatNumber
             + (isBooked() ? " (booked)" : " (available)");
    }
}

