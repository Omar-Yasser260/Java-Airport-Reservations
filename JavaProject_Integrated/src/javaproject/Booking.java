package javaproject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Booking - links one Passenger, one Flight and one Seat (Person 2).
 *
 * Relationships (from the UML):
 *   - association with Passenger, Flight and Seat
 *   - composition with Payment (a booking owns its payment, 0..1)
 *
 * Design guidelines applied:
 *   - the total price is NOT stored, it is derived by calculateTotal()
 *     (clarity: no derived data fields);
 *   - nextId is static because it belongs to the class, not to one booking.
 */
public class Booking {

    public static final String PENDING   = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";

    private static int nextId = 1;

    private int bookingId;
    private LocalDateTime bookedAt;
    private String status;

    private Passenger passenger;
    private Flight flight;
    private Seat seat;
    private Payment payment;          // 0..1, may be null

    public Booking(Passenger passenger, Flight flight, Seat seat) {
        this.bookingId = generateId();
        this.bookedAt  = LocalDateTime.now();
        this.status    = PENDING;
        this.passenger = passenger;
        this.flight    = flight;
        this.seat      = seat;
    }

    /** static synchronized: two threads can never receive the same id. */
    private static synchronized int generateId() {
        return nextId++;
    }

    /** Confirms a pending booking. */
    public void confirm() throws InvalidBookingException {
        if (CANCELLED.equals(status)) {
            throw new InvalidBookingException(
                "Booking " + bookingId + " is cancelled and cannot be confirmed.");
        }
        status = CONFIRMED;
    }

    /** Cancels the booking and frees the seat. */
    public void cancel() throws InvalidBookingException {
        if (CANCELLED.equals(status)) {
            throw new InvalidBookingException(
                "Booking " + bookingId + " is already cancelled.");
        }
        status = CANCELLED;
        seat.release();
    }

    /** Price for this booking: the flight decides how (polymorphism). */
    public double calculateTotal() {
        return flight.calculatePrice(seat);
    }

    public void displayInfo() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println("Booking #" + bookingId + " [" + status + "]");
        System.out.println("  Passenger : " + passenger.getName());
        System.out.println("  Flight    : " + flight.getFlightNumber());
        System.out.println("  Seat      : " + seat.getSeatNumber()
                           + " (" + seat.getSeatClass() + ")");
        System.out.printf ("  Total     : %.2f%n", calculateTotal());
        System.out.println("  Booked at : " + bookedAt.format(fmt));
    }

    // ---- getters / setters -------------------------------------------

    public int getBookingId()            { return bookingId; }
    public LocalDateTime getBookedAt()   { return bookedAt; }
    public String getStatus()            { return status; }
    public Passenger getPassenger()      { return passenger; }
    public Flight getFlight()            { return flight; }
    public Seat getSeat()                { return seat; }
    public Payment getPayment()          { return payment; }
    public void setPayment(Payment p)    { this.payment = p; }

    @Override
    public String toString() {
        return "Booking#" + bookingId + " " + flight.getFlightNumber()
             + " seat " + seat.getSeatNumber() + " [" + status + "]";
    }
}

