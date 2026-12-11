package javaproject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Console test for Person 4 (ReservationSystem, 105 flights, and all 5 exceptions).
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        ReservationSystem system = new ReservationSystem();

        // 1. Load airlines, aircraft, 105 flights (Domestic, International, Charter), passengers, agents
        SampleData.load(system);
        System.out.println("Loaded " + system.getAirlines().length + " airlines, "
                + system.getFlights().length + " flights, "
                + system.getPassengers().length + " passengers, and "
                + system.getAgents().length + " agents.");

        // 2. Sort all 105 flights by departure time and print the first 5
        System.out.println("\n--- Sorted Flights (showing first 5 of " + system.getFlights().length + ") ---");
        Flight[] all = system.getFlights();
        SortUtil.sort(all);
        for (int i = 0; i < 5 && i < all.length; i++) {
            all[i].displayInfo();
        }

        // 3. Search & FlightNotFoundException
        System.out.println("\n--- Search & FlightNotFoundException ---");
        System.out.println("Cairo -> Luxor found: " + system.searchFlights("Cairo", "Luxor").length);
        System.out.println("Cairo -> Dubai found: " + system.searchFlights("Cairo", "Dubai").length);
        Flight f1 = null;
        Flight f2 = null;
        try {
            f1 = system.findFlightByNumber("MS205");
            f2 = system.findFlightByNumber("MS101");
            System.out.println("Found: " + f1.getFlightNumber() + " and " + f2.getFlightNumber());
            system.findFlightByNumber("XX999");
        } catch (FlightNotFoundException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        Passenger p1 = system.getPassengers()[0];
        Passenger p2 = system.getPassengers()[1];

        // 4. Book & SeatUnavailableException
        System.out.println("\n--- Book & SeatUnavailableException ---");
        Booking b1 = null;
        try {
            b1 = system.bookFlight(p1, f2, f2.findSeat("1A"));
            b1.displayInfo();
            system.bookFlight(p2, f2, f2.findSeat("1A")); // already taken
        } catch (AirlineException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // 5. Pay (CreditCard & Cash) & PaymentFailedException
        System.out.println("\n--- Pay & PaymentFailedException ---");
        try {
            system.payBooking(b1.getBookingId(), new CreditCardPayment("123", "Ahmed")); // invalid
        } catch (PaymentFailedException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (AirlineException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
            system.payBooking(b1.getBookingId(), new CreditCardPayment("1234567812345678", "Ahmed"));
            System.out.println("Paid booking #" + b1.getBookingId() + " with card.");
        } catch (AirlineException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // 6. Cancel & InvalidBookingException
        System.out.println("\n--- Cancel & InvalidBookingException ---");
        try {
            system.cancelBooking(b1.getBookingId());
            System.out.println("Cancelled & refunded booking #" + b1.getBookingId());
            system.cancelBooking(b1.getBookingId()); // already cancelled
        } catch (InvalidBookingException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (AirlineException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // 7. Thread safety: 5 threads try to book seat 2A at the same time
        System.out.println("\n--- Thread Safety Test ---");
        int before = system.getBookingCount();
        ExecutorService pool = Executors.newFixedThreadPool(5);
        for (int i = 1; i <= 5; i++) {
            Passenger racer = new Passenger("User" + i, "", "", "R" + i, "EG");
            pool.execute(new BookingTask(system, racer, f1, f1.findSeat("2A")));
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("Seat 2A winners: " + (system.getBookingCount() - before) + " (expected 1)");
    }
}
