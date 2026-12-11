package javaproject;

/**
 * Central manager class of the Airline Reservation System.
 * Uses plain arrays (no ArrayList) to store airlines, flights, passengers, agents, and bookings.
 */
public class ReservationSystem {

    private Airline[] airlines = new Airline[0];
    private Flight[] flights = new Flight[0];
    private Passenger[] passengers = new Passenger[0];
    private Agent[] agents = new Agent[0];
    private Booking[] bookings = new Booking[0];

    public ReservationSystem() {
    }

    // ---- Add methods (grow array by 1 and copy old items) ----

    public void addAirline(Airline a) {
        if (a == null) return;
        Airline[] bigger = new Airline[airlines.length + 1];
        for (int i = 0; i < airlines.length; i++) {
            bigger[i] = airlines[i];
        }
        bigger[airlines.length] = a;
        airlines = bigger;
    }

    public void addFlight(Flight f) {
        if (f == null) return;
        Flight[] bigger = new Flight[flights.length + 1];
        for (int i = 0; i < flights.length; i++) {
            bigger[i] = flights[i];
        }
        bigger[flights.length] = f;
        flights = bigger;
    }

    public void addPassenger(Passenger p) {
        if (p == null) return;
        Passenger[] bigger = new Passenger[passengers.length + 1];
        for (int i = 0; i < passengers.length; i++) {
            bigger[i] = passengers[i];
        }
        bigger[passengers.length] = p;
        passengers = bigger;
    }

    public void addAgent(Agent a) {
        if (a == null) return;
        Agent[] bigger = new Agent[agents.length + 1];
        for (int i = 0; i < agents.length; i++) {
            bigger[i] = agents[i];
        }
        bigger[agents.length] = a;
        agents = bigger;
    }

    private void addBooking(Booking b) {
        Booking[] bigger = new Booking[bookings.length + 1];
        for (int i = 0; i < bookings.length; i++) {
            bigger[i] = bookings[i];
        }
        bigger[bookings.length] = b;
        bookings = bigger;
    }

    // ---- Search and Sort ----

    public Flight findFlightByNumber(String no) throws FlightNotFoundException {
        for (int i = 0; i < flights.length; i++) {
            if (flights[i].getFlightNumber().equalsIgnoreCase(no)) {
                return flights[i];
            }
        }
        throw new FlightNotFoundException("Flight " + no + " not found.");
    }

    public Flight[] searchFlights(String from, String to) {
        int count = 0;
        for (int i = 0; i < flights.length; i++) {
            if (flights[i].getOrigin().equalsIgnoreCase(from)
                    && flights[i].getDestination().equalsIgnoreCase(to)) {
                count++;
            }
        }

        Flight[] result = new Flight[count];
        int k = 0;
        for (int i = 0; i < flights.length; i++) {
            if (flights[i].getOrigin().equalsIgnoreCase(from)
                    && flights[i].getDestination().equalsIgnoreCase(to)) {
                result[k] = flights[i];
                k++;
            }
        }
        return result;
    }

    public void sortFlights() {
        SortUtil.sort(flights);
    }

    // ---- Book, Pay, and Cancel ----

    public Booking bookFlight(Passenger p, Flight f, Seat s) throws AirlineException {
        if (p == null || f == null || s == null) {
            throw new InvalidBookingException("Passenger, flight, and seat are required.");
        }
        s.book(); // throws SeatUnavailableException if seat is already taken
        Booking b = new Booking(p, f, s);
        p.addBooking(b);
        addBooking(b);
        return b;
    }

    public void payBooking(int bookingId, Payment pay) throws AirlineException {
        Booking b = findBookingById(bookingId);
        if (b.getStatus().equals("CANCELLED")) {
            throw new InvalidBookingException("Booking #" + bookingId + " is cancelled.");
        }
        if (b.getPayment() != null && !b.getPayment().isRefunded()) {
            throw new InvalidBookingException("Booking #" + bookingId + " is already paid.");
        }
        double total = b.calculateTotal();
        if (pay == null || !pay.processPayment(total)) {
            throw new PaymentFailedException("Payment failed for Booking #" + bookingId + ".");
        }
        b.setPayment(pay);
    }

    public void cancelBooking(int bookingId) throws AirlineException {
        Booking b = findBookingById(bookingId);
        b.cancel();
        if (b.getPayment() != null) {
            b.getPayment().refund();
        }
    }

    public Booking findBookingById(int bookingId) throws InvalidBookingException {
        for (int i = 0; i < bookings.length; i++) {
            if (bookings[i].getBookingId() == bookingId) {
                return bookings[i];
            }
        }
        throw new InvalidBookingException("Booking #" + bookingId + " not found.");
    }

    public Passenger findOrCreatePassenger(String name, String passport) {
        for (int i = 0; i < passengers.length; i++) {
            if (passengers[i].getPassportNumber().equalsIgnoreCase(passport)) {
                return passengers[i];
            }
        }
        Passenger p = new Passenger(name, "", "", passport, "Egyptian");
        addPassenger(p);
        return p;
    }

    // ---- Getters ----

    public Airline[] getAirlines()     { return airlines; }
    public Flight[] getFlights()       { return flights; }
    public Passenger[] getPassengers() { return passengers; }
    public Agent[] getAgents()         { return agents; }
    public Booking[] getBookings()     { return bookings; }
}
