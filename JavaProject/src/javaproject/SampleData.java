package javaproject;

import java.time.LocalDateTime;

/**
 * SampleData - fills the ReservationSystem with a few flights so the window
 * has something to show (Person 5, EXTRA helper class).
 *
 * The flights are added in a mixed order on purpose, so the Sort button
 * visibly changes the list.
 *
 * When Person 4's Main (or a real data loader) exists, this class can be
 * deleted or edited. NOTE: the DomesticFlight / InternationalFlight
 * constructors below are not in the brief - check them with Person 1.
 */
public class SampleData {

    public static void load(ReservationSystem system) {
        system.addFlight(new InternationalFlight("MS205", "Cairo", "Dubai",
                time(13, 6, 40), time(13, 10, 10), 300.0, makeSeats(), 40.0, true));

        system.addFlight(new DomesticFlight("MS101", "Cairo", "Luxor",
                time(12, 7, 30), time(12, 8, 30), 100.0, makeSeats(), 15.0));

        system.addFlight(new InternationalFlight("MS310", "Cairo", "London",
                time(14, 13, 20), time(14, 18, 20), 400.0, makeSeats(), 40.0, true));

        system.addFlight(new DomesticFlight("MS102", "Cairo", "Aswan",
                time(12, 10, 15), time(12, 11, 45), 120.0, makeSeats(), 15.0));
    }

    /** December 2026, given day / hour / minute. */
    private static LocalDateTime time(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }

    /** Every flight gets its OWN seats: 2 first class, 2 business, 8 economy. */
    private static Seat[] makeSeats() {
        Seat[] seats = new Seat[12];
        seats[0] = new FirstClassSeat("1A");
        seats[1] = new FirstClassSeat("1B");
        seats[2] = new BusinessSeat("2A");
        seats[3] = new BusinessSeat("2B");
        for (int i = 4; i < seats.length; i++) {
            seats[i] = new EconomySeat("E" + (i - 3));
        }
        return seats;
    }
}
