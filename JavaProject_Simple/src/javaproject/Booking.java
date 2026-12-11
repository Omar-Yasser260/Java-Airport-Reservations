package javaproject;

public class Booking {

    private static int nextId = 1;

    private int bookingId;
    private String status;
    private Passenger passenger;
    private Flight flight;
    private Seat seat;
    private Payment payment;

    public Booking(Passenger passenger, Flight flight, Seat seat) {
        this.bookingId = nextId;
        nextId++;
        this.status = "CONFIRMED";
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
    }

    public void cancel() throws InvalidBookingException {
        if (status.equals("CANCELLED")) {
            throw new InvalidBookingException("Booking #" + bookingId + " is already cancelled.");
        }
        status = "CANCELLED";
        seat.release();
    }

    /** Derived value: never stored, always calculated using polymorphism. */
    public double calculateTotal() {
        return flight.calculatePrice(seat);
    }

    public void displayInfo() {
        System.out.println("Booking #" + bookingId + " [" + status + "] - "
                + passenger.getName() + " | Flight " + flight.getFlightNumber()
                + " | Seat " + seat.getSeatNumber() + " (" + seat.getSeatClass() + ")"
                + " | Total: $" + calculateTotal());
    }

    public int getBookingId()       { return bookingId; }
    public String getStatus()       { return status; }
    public Passenger getPassenger() { return passenger; }
    public Flight getFlight()       { return flight; }
    public Seat getSeat()           { return seat; }
    public Payment getPayment()     { return payment; }
    public void setPayment(Payment p) { this.payment = p; }
}
