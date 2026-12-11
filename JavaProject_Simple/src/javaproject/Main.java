package javaproject;

/**
 * Simple console demo testing 105 flights, generic sorting, polymorphism, and all 4 exceptions.
 */
public class Main {

    public static void main(String[] args) {
        ReservationSystem system = new ReservationSystem();
        SampleData.load(system);

        System.out.println("Total flights loaded: " + system.getFlights().length);

        // 1. Generic Sort (bold object: Flight)
        system.sortFlights();
        System.out.println("\n--- First 5 Flights (Sorted by Departure) ---");
        Flight[] all = system.getFlights();
        for (int i = 0; i < 5; i++) {
            all[i].displayInfo();
        }

        // 2. Search & FlightNotFoundException
        System.out.println("\n--- Search & FlightNotFoundException ---");
        Flight[] toDubai = system.searchFlights("Cairo", "Dubai");
        System.out.println("Cairo -> Dubai flights found: " + toDubai.length);
        try {
            system.findFlightByNumber("XX999");
        } catch (FlightNotFoundException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // 3. Book & SeatUnavailableException
        System.out.println("\n--- Book & SeatUnavailableException ---");
        Passenger p1 = system.getPassengers()[0];
        Passenger p2 = system.getPassengers()[1];
        Booking b1 = null;
        try {
            Flight f = system.findFlightByNumber("MS101");
            b1 = system.bookFlight(p1, f, f.findSeat("1A"));
            b1.displayInfo();
            system.bookFlight(p2, f, f.findSeat("1A")); // seat already taken
        } catch (AirlineException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // 4. Pay & PaymentFailedException (Polymorphism: CreditCardPayment vs CashPayment)
        System.out.println("\n--- Pay & PaymentFailedException ---");
        try {
            system.payBooking(b1.getBookingId(), new CreditCardPayment("123", "Ahmed"));
        } catch (PaymentFailedException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (AirlineException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            CashPayment cash = new CashPayment(500.0);
            system.payBooking(b1.getBookingId(), cash);
            System.out.println("Paid with cash! Change: $" + cash.getChange());
        } catch (AirlineException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // 5. Cancel & InvalidBookingException
        System.out.println("\n--- Cancel & InvalidBookingException ---");
        try {
            system.cancelBooking(b1.getBookingId());
            System.out.println("Cancelled Booking #" + b1.getBookingId());
            system.cancelBooking(b1.getBookingId()); // already cancelled
        } catch (InvalidBookingException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (AirlineException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
