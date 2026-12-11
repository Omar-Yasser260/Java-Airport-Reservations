package javaproject;

import java.time.LocalDateTime;

/**
 * Abstract superclass for all flights.
 * Implements Comparable<Flight> so flights can be sorted by departure time.
 */
public abstract class Flight implements Comparable<Flight> {

    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime departure;
    private double basePrice;
    private Seat[] seats;
    private Aircraft aircraft;

    public Flight() {
        this.seats = new Seat[0];
    }

    public Flight(String flightNumber, String origin, String destination,
                  LocalDateTime departure, double basePrice, Seat[] seats) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departure = departure;
        this.basePrice = basePrice;
        this.seats = (seats == null) ? new Seat[0] : seats;
    }

    /** Polymorphic method: each flight type calculates its ticket price differently. */
    public abstract double calculatePrice(Seat seat);

    public Seat findSeat(String seatNumber) {
        for (int i = 0; i < seats.length; i++) {
            if (seats[i].getSeatNumber().equalsIgnoreCase(seatNumber)) {
                return seats[i];
            }
        }
        return null;
    }

    public int getAvailableSeatCount() {
        int count = 0;
        for (int i = 0; i < seats.length; i++) {
            if (!seats[i].isBooked()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int compareTo(Flight other) {
        return this.departure.compareTo(other.departure);
    }

    public void displayInfo() {
        System.out.println(flightNumber + ": " + origin + " -> " + destination
                + " | Departs: " + departure + " | Base: $" + basePrice
                + " | Free seats: " + getAvailableSeatCount() + "/" + seats.length);
    }

    public String getFlightNumber()      { return flightNumber; }
    public String getOrigin()            { return origin; }
    public String getDestination()       { return destination; }
    public LocalDateTime getDeparture()  { return departure; }
    public double getBasePrice()         { return basePrice; }
    public Seat[] getSeats()             { return seats; }
    public Aircraft getAircraft()        { return aircraft; }

    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public void setOrigin(String origin)             { this.origin = origin; }
    public void setDestination(String destination)   { this.destination = destination; }
    public void setDeparture(LocalDateTime departure){ this.departure = departure; }
    public void setBasePrice(double basePrice)       { this.basePrice = basePrice; }
    public void setSeats(Seat[] seats)               { this.seats = seats; }
    public void setAircraft(Aircraft aircraft)       { this.aircraft = aircraft; }
}
