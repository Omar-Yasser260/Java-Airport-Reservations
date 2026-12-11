package javaproject;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Demo for Person 2: 10 passengers on 5 threads all try to book the SAME
 * seat (1A), and each also tries a seat of their own.
 * Expected result: exactly ONE passenger gets seat 1A, all others get
 * "already booked" - never two winners.
 */
public class BookingDemo {

    public static void main(String[] args) throws InterruptedException {
        Seat[] seats = new Seat[12];
        seats[0] = new FirstClassSeat("1A", true);
        seats[1] = new BusinessSeat("2A");
        for (int i = 2; i < seats.length; i++) {
            seats[i] = new EconomySeat("E" + (i - 1));
        }

        Flight flight = new DomesticFlight("MS101", "Cairo", "Luxor",
                LocalDateTime.of(2026, 12, 12, 7, 30),
                LocalDateTime.of(2026, 12, 12, 8, 30), 100.0, seats, 15.0);
        ReservationSystem system = new ReservationSystem();

        ExecutorService executor = Executors.newFixedThreadPool(5);

        for (int i = 1; i <= 10; i++) {
            Passenger p = new Passenger("Passenger" + i, "", "", "P" + i, "");
            executor.execute(new BookingTask(system, p, flight, seats[0]));  // contested seat
            executor.execute(new BookingTask(system, p, flight, seats[i + 1])); // own seat
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println();
        System.out.println("Seat 1A: " + seats[0]);
        System.out.println("Total bookings made: " + system.getBookingCount()
                           + " (expected 11: 1 for seat 1A + 10 own seats)");
    }
}

