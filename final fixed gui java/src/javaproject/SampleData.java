package javaproject;

import java.time.LocalDateTime;

/**
 * SampleData - fills the ReservationSystem with airlines, aircraft,
 * 105 flights (Domestic, International, and Charter), passengers,
 * and booking agents so every GUI page and console test has rich data.
 *
 * Flights are added in mixed departure order so "Sort by departure"
 * visibly reorders the list.
 */
public class SampleData {

    public static void load(ReservationSystem system) {
        // ---- Airlines and fleet ----
        Airline egyptAir = new Airline("EgyptAir", "MS");
        Aircraft b737 = new Aircraft("Boeing 737-800", 160);
        Aircraft a320 = new Aircraft("Airbus A320neo", 180);
        Aircraft b787 = new Aircraft("Boeing 787 Dreamliner", 260);
        egyptAir.addAircraft(b737);
        egyptAir.addAircraft(a320);
        egyptAir.addAircraft(b787);

        Airline nileAir = new Airline("NileAir", "NP");
        Aircraft a321 = new Aircraft("Airbus A321", 200);
        Aircraft g650 = new Aircraft("Gulfstream G650", 12);
        nileAir.addAircraft(a321);
        nileAir.addAircraft(g650);

        Airline emirates = new Airline("Emirates", "EK");
        Aircraft a380 = new Aircraft("Airbus A380", 480);
        emirates.addAircraft(a380);

        Airline lufthansa = new Airline("Lufthansa", "LH");
        Aircraft a350 = new Aircraft("Airbus A350-900", 300);
        lufthansa.addAircraft(a350);

        system.addAirline(egyptAir);
        system.addAirline(nileAir);
        system.addAirline(emirates);
        system.addAirline(lufthansa);

        // ---- 5 featured flights (added in mixed order) ----
        addFlightWithAirline(system, egyptAir, a320,
                new InternationalFlight("MS205", "Cairo", "Dubai",
                        time(13, 6, 40), time(13, 10, 10), 300.0, makeSeats(), true, 40.0));

        addFlightWithAirline(system, egyptAir, b737,
                new DomesticFlight("MS101", "Cairo", "Luxor",
                        time(12, 7, 30), time(12, 8, 30), 100.0, makeSeats(), 15.0));

        addFlightWithAirline(system, egyptAir, b787,
                new InternationalFlight("MS310", "Cairo", "London",
                        time(14, 13, 20), time(14, 18, 20), 400.0, makeSeats(), true, 40.0));

        addFlightWithAirline(system, egyptAir, b737,
                new DomesticFlight("MS102", "Cairo", "Aswan",
                        time(12, 10, 15), time(12, 11, 45), 120.0, makeSeats(), 15.0));

        addFlightWithAirline(system, nileAir, g650,
                new CharterFlight("NP900", "Cairo", "Sharm",
                        time(13, 15, 0), time(13, 16, 15), 200.0, makeSeats(), "Tech Summit VIP", 2400.0));

        // ---- 100 additional flights across Domestic, International, and Charter ----
        addBulkFlights(system, egyptAir, nileAir, emirates, lufthansa,
                b737, a320, b787, a321, g650, a380, a350);

        // ---- Sample passengers and booking agents ----
        system.addPassenger(new Passenger("Ahmed Hany", "ahmed@mail.com", "0101000001", "A1234567", "Egyptian"));
        system.addPassenger(new Passenger("Sara Hassan", "sara@mail.com", "0101000002", "B7654321", "Egyptian"));
        system.addPassenger(new Passenger("Youssef Adel", "youssef@mail.com", "0101000003", "C9988776", "Egyptian"));
        system.addAgent(new Agent("Omar Yasser", "omar@airline.com", "0102000001", "AGT-01"));
        system.addAgent(new Agent("Mona Tarek", "mona@airline.com", "0102000002", "AGT-02"));
    }

    /** Generates 100 realistic flights (40 Domestic, 45 International, 15 Charter) in mixed dates. */
    private static void addBulkFlights(
            ReservationSystem system,
            Airline egyptAir, Airline nileAir, Airline emirates, Airline lufthansa,
            Aircraft b737, Aircraft a320, Aircraft b787, Aircraft a321,
            Aircraft g650, Aircraft a380, Aircraft a350) {

        String[][] domesticRoutes = {
            {"Cairo", "Alexandria"}, {"Cairo", "Luxor"}, {"Cairo", "Aswan"},
            {"Cairo", "Hurghada"}, {"Cairo", "Sharm"}, {"Alexandria", "Sharm"},
            {"Alexandria", "Hurghada"}, {"Luxor", "Aswan"}, {"Hurghada", "Cairo"},
            {"Sharm", "Cairo"}
        };

        String[][] intlRoutes = {
            {"Cairo", "Dubai"}, {"Cairo", "London"}, {"Cairo", "Paris"},
            {"Cairo", "Rome"}, {"Cairo", "Istanbul"}, {"Cairo", "Riyadh"},
            {"Cairo", "Jeddah"}, {"Cairo", "Doha"}, {"Cairo", "Frankfurt"},
            {"Cairo", "Madrid"}, {"Cairo", "Athens"}, {"Cairo", "Vienna"},
            {"Cairo", "New York"}, {"Dubai", "London"}, {"Dubai", "Cairo"}
        };

        String[][] charterRoutes = {
            {"Cairo", "Sharm"}, {"Cairo", "El Gouna"}, {"Cairo", "Marsa Alam"},
            {"Alexandria", "Athens"}, {"Cairo", "Mykonos"}
        };
        String[] charterClients = {
            "Nile Corp", "Red Sea Resorts", "Cairo Football Club",
            "Global Energy Forum", "Med Summit Group"
        };

        // 40 Domestic flights (MS401 .. MS440)
        for (int i = 0; i < 40; i++) {
            String[] route = domesticRoutes[i % domesticRoutes.length];
            int day = 12 + ((i * 7) % 18); // mixed order across Dec 12..29
            int hour = 6 + ((i * 3) % 16);
            int min = (i % 4) * 15;
            LocalDateTime dep = time(day, hour, min);
            LocalDateTime arr = dep.plusMinutes(60 + (i % 3) * 20);
            double base = 85.0 + (i % 6) * 15.0;
            double tax = 12.0 + (i % 4) * 3.0;

            Airline al = (i % 2 == 0) ? egyptAir : nileAir;
            Aircraft ac = (i % 2 == 0) ? b737 : a321;
            String code = al.getCode() + (401 + i);

            addFlightWithAirline(system, al, ac,
                    new DomesticFlight(code, route[0], route[1], dep, arr, base, makeSeats(), tax));
        }

        // 45 International flights (MS/EK/LH 501 .. 545)
        Airline[] intlAirlines = {egyptAir, emirates, lufthansa};
        Aircraft[] intlPlanes = {b787, a380, a350};
        for (int i = 0; i < 45; i++) {
            String[] route = intlRoutes[i % intlRoutes.length];
            int day = 12 + ((i * 5 + 3) % 19);
            int hour = 5 + ((i * 5) % 18);
            int min = (i % 4) * 15;
            LocalDateTime dep = time(day, hour, min);
            LocalDateTime arr = dep.plusMinutes(150 + (i % 5) * 45);
            double base = 240.0 + (i % 8) * 45.0;
            double customs = 30.0 + (i % 5) * 10.0;
            boolean visa = (i % 3 != 0);

            Airline al = intlAirlines[i % intlAirlines.length];
            Aircraft ac = intlPlanes[i % intlPlanes.length];
            String code = al.getCode() + (501 + i);

            addFlightWithAirline(system, al, ac,
                    new InternationalFlight(code, route[0], route[1], dep, arr, base, makeSeats(), visa, customs));
        }

        // 15 Charter flights (NP901 .. NP915)
        for (int i = 0; i < 15; i++) {
            String[] route = charterRoutes[i % charterRoutes.length];
            String client = charterClients[i % charterClients.length];
            int day = 12 + ((i * 4 + 2) % 17);
            int hour = 8 + ((i * 2) % 12);
            LocalDateTime dep = time(day, hour, 0);
            LocalDateTime arr = dep.plusMinutes(75 + (i % 3) * 25);
            double charterFee = 1800.0 + (i % 5) * 360.0;

            addFlightWithAirline(system, nileAir, g650,
                    new CharterFlight("NP" + (901 + i), route[0], route[1],
                            dep, arr, 200.0, makeSeats(), client, charterFee));
        }
    }

    private static void addFlightWithAirline(ReservationSystem system, Airline airline,
                                             Aircraft aircraft, Flight flight) {
        flight.setAircraft(aircraft);
        airline.addFlight(flight);
        system.addFlight(flight);
    }

    /** December 2026, given day / hour / minute. */
    private static LocalDateTime time(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }

    /** Every flight gets its OWN seats: 2 first class, 2 business, 8 economy. */
    public static Seat[] makeSeats() {
        return makeSeats(2, 2, 8);
    }

    /** Builds a custom seat array (used when creating new flights from the GUI). */
    public static Seat[] makeSeats(int firstCount, int businessCount, int economyCount) {
        Seat[] seats = new Seat[firstCount + businessCount + economyCount];
        int idx = 0;
        for (int i = 1; i <= firstCount; i++) {
            seats[idx++] = new FirstClassSeat("1" + (char) ('A' + i - 1), true);
        }
        for (int i = 1; i <= businessCount; i++) {
            seats[idx++] = new BusinessSeat("2" + (char) ('A' + i - 1), true);
        }
        for (int i = 1; i <= economyCount; i++) {
            seats[idx++] = new EconomySeat("E" + i);
        }
        return seats;
    }
}
