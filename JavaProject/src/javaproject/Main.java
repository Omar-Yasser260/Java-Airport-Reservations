package javaproject;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Console test for Person 4 (ReservationSystem and all 5 exceptions).
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        ReservationSystem system = new ReservationSystem();

        // 1. Add airline, flights, and passengers
        Airline egyptAir = new Airline("EgyptAir", "MS");
        egyptAir.addAircraft(new Aircraft("Boeing 737", 120));
        system.addAirline(egyptAir);

        Flight f1 = new InternationalFlight("MS205", "Cairo", "Dubai",
                LocalDateTime.of(2026, 12, 13, 6, 40),
                LocalDateTime.of(2026, 12, 13, 10, 10), 300.0, makeSeats(), 40.0, true);
        Flight f2 = new DomesticFlight("MS101", "Cairo", "Luxor",
                LocalDateTime.of(2026, 12, 12, 7, 30),
                LocalDateTime.of(2026, 12, 12, 8, 30), 100.0, makeSeats(), 15.0);

        system.addFlight(f1);
        system.addFlight(f2);

        Passenger p1 = new Passenger("Ahmed", "a@mail.com", "0101", "P100", "Egyptian");
        Passenger p2 = new Passenger("Sara", "s@mail.com", "0102", "P200", "Egyptian");
        system.addPassenger(p1);
        system.addPassenger(p2);

        // 2. Display flights sorted by departure time
        System.out.println("--- Sorted Flights ---");
        system.displaySortedFlights();

        // 3. Search & FlightNotFoundException
        System.out.println("\n--- Search & FlightNotFoundException ---");
        System.out.println("Cairo -> Luxor found: " + system.searchFlights("Cairo", "Luxor").length);
        try {
            system.findFlightByNumber("XX999");
        } catch (FlightNotFoundException e) {
            System.out.println("Caught: " + e.getMessage());
        }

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

        // 5. Pay & PaymentFailedException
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
            System.out.println("Paid booking #" + b1.getBookingId() + " successfully.");
        } catch (AirlineException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // 6. Cancel & InvalidBookingException
        System.out.println("\n--- Cancel & InvalidBookingException ---");
        try {
            system.cancelBooking(b1.getBookingId());
            System.out.println("Cancelled booking #" + b1.getBookingId());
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

    private static Seat[] makeSeats() {
        return new Seat[] {
            new FirstClassSeat("1A"),
            new BusinessSeat("2A"),
            new EconomySeat("E1")
        };
    }
}
