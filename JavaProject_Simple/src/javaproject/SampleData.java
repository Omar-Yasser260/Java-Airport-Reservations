package javaproject;

import java.time.LocalDateTime;

/**
 * Loads sample airlines, aircraft, 105 flights (Domestic, International, Charter),
 * passengers, and a booking agent so both Main and the JavaFX GUI start with data.
 */
public class SampleData {

    public static void load(ReservationSystem system) {
        Airline egyptAir = new Airline("EgyptAir", "MS");
        Aircraft b737 = new Aircraft("Boeing 737", 160);
        Aircraft a320 = new Aircraft("Airbus A320", 180);
        egyptAir.addAircraft(b737);
        egyptAir.addAircraft(a320);

        Airline nileAir = new Airline("NileAir", "NP");
        Aircraft g650 = new Aircraft("Gulfstream G650", 12);
        nileAir.addAircraft(g650);

        system.addAirline(egyptAir);
        system.addAirline(nileAir);

        // 5 featured flights (added out of date order so Sort visibly sorts them)
        add(system, egyptAir, a320, new InternationalFlight(
                "MS205", "Cairo", "Dubai", date(13, 6, 40), 300.0, makeSeats(), true, 40.0));
        add(system, egyptAir, b737, new DomesticFlight(
                "MS101", "Cairo", "Luxor", date(12, 7, 30), 100.0, makeSeats(), 15.0));
        add(system, egyptAir, a320, new InternationalFlight(
                "MS310", "Cairo", "London", date(14, 13, 20), 400.0, makeSeats(), true, 40.0));
        add(system, egyptAir, b737, new DomesticFlight(
                "MS102", "Cairo", "Aswan", date(12, 10, 15), 120.0, makeSeats(), 15.0));
        add(system, nileAir, g650, new CharterFlight(
                "NP900", "Cairo", "Sharm", date(13, 15, 0), 200.0, makeSeats(), "VIP Group", 2400.0));

        // 100 more flights in a simple loop (40 Domestic, 40 International, 20 Charter)
        String[] domTo = { "Luxor", "Aswan", "Alexandria", "Hurghada", "Sharm" };
        String[] intTo = { "Dubai", "London", "Paris", "Rome", "Istanbul", "Riyadh", "Doha", "Athens" };

        for (int i = 1; i <= 40; i++) {
            int day = 12 + (i * 5) % 18;
            int hour = 6 + (i * 3) % 15;
            Flight f = new DomesticFlight("MS" + (400 + i), "Cairo", domTo[i % domTo.length],
                    date(day, hour, 0), 90 + (i % 5) * 15, makeSeats(), 15.0);
            add(system, egyptAir, b737, f);
        }

        for (int i = 1; i <= 40; i++) {
            int day = 12 + (i * 7) % 18;
            int hour = 5 + (i * 4) % 17;
            Flight f = new InternationalFlight("MS" + (500 + i), "Cairo", intTo[i % intTo.length],
                    date(day, hour, 30), 250 + (i % 6) * 40, makeSeats(), true, 40.0);
            add(system, egyptAir, a320, f);
        }

        for (int i = 1; i <= 20; i++) {
            int day = 12 + (i * 3) % 17;
            int hour = 8 + (i * 2) % 12;
            Flight f = new CharterFlight("NP" + (900 + i), "Cairo", domTo[i % domTo.length],
                    date(day, hour, 15), 200.0, makeSeats(), "Client #" + i, 2400.0);
            add(system, nileAir, g650, f);
        }

        // Sample people
        system.addPassenger(new Passenger("Ahmed Hany", "ahmed@mail.com", "0101000001", "A1234567", "Egyptian"));
        system.addPassenger(new Passenger("Sara Hassan", "sara@mail.com", "0101000002", "B7654321", "Egyptian"));
        system.addAgent(new Agent("Omar Yasser", "omar@airline.com", "0102000001", "AGT-01"));
    }

    private static void add(ReservationSystem sys, Airline al, Aircraft ac, Flight f) {
        f.setAircraft(ac);
        al.addFlight(f);
        sys.addFlight(f);
    }

    private static LocalDateTime date(int day, int hour, int min) {
        return LocalDateTime.of(2026, 12, day, hour, min);
    }

    public static Seat[] makeSeats() {
        Seat[] seats = new Seat[10];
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
