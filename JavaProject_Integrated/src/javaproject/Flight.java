/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaproject;
import java.time.Duration ;
import java.time.LocalDateTime ;
import java.time.format.DateTimeFormatter; 
        

/**
 *
 * @author Belal
 */
public abstract class Flight implements Comparable<Flight> {
    private String flightNumber ;
    private Seat[] seats;
private Aircraft aircraft; 
private String origin;
    private String destination;
    private LocalDateTime departure;
    private LocalDateTime arrival;
      private double basePrice;
    
    /* no-arg constructor (class design guideline: consistency) */
    public Flight() {
        this.seats = new Seat[0];
    }

   /*const */
     public Flight(String flightNumber, String origin, String destination,
                  LocalDateTime departure, LocalDateTime arrival,
                  double basePrice, Seat[] seats) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departure = departure;
        this.arrival = arrival;
        this.basePrice = basePrice;
        if (seats == null) {
    this.seats = new Seat[0];
} else {
    this.seats = seats;
}
    }
     public abstract double calculatePrice(Seat seat);
     
        public Seat[] getAvailableSeats() {
        int count = 0;
        for (Seat seat : seats) {
            if (!seat.isBooked()) {
                count++;
            }
        }
        Seat[] free = new Seat[count];
        int k = 0;
        for (Seat seat : seats) {
            if (!seat.isBooked()) {
                free[k++] = seat;
            }
        }
        return free;
    }
         public Seat findSeat(String seatNumber) {
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                return seat;
            }
        }
        return null;
    }
         public Duration getDuration() {
        return Duration.between(departure, arrival);
    }
        @Override
    public int compareTo(Flight other) {
        return this.departure.compareTo(other.departure);
    }
     public void displayInfo() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        Duration d = getDuration();
        System.out.println("Flight " + flightNumber + ": " + origin + " -> " + destination);
        System.out.println("  Departure : " + departure.format(fmt));
        System.out.println("  Arrival   : " + arrival.format(fmt));
        System.out.println("  Duration  : " + d.toHours() + "h " + d.toMinutesPart() + "m");
        System.out.println("  Base price: " + basePrice);
        System.out.println("  Free seats: " + getAvailableSeats().length + "/" + seats.length);
        
    }
       public String getFlightNumber()       { return flightNumber; }
    public String getOrigin()             { return origin; }
    public String getDestination()        { return destination; }
    public LocalDateTime getDeparture()   { return departure; }
    public LocalDateTime getArrival()     { return arrival; }
    public double getBasePrice()          { return basePrice; }
    public Seat[] getSeats()              { return seats; }
    public Aircraft getAircraft()         { return aircraft; }

    public void setFlightNumber(String flightNumber)   { this.flightNumber = flightNumber; }
    public void setOrigin(String origin)               { this.origin = origin; }
    public void setDestination(String destination)     { this.destination = destination; }
    public void setDeparture(LocalDateTime departure)  { this.departure = departure; }
    public void setArrival(LocalDateTime arrival)      { this.arrival = arrival; }
    public void setBasePrice(double basePrice)         { this.basePrice = basePrice; }
    public void setSeats(Seat[] seats)                 { this.seats = (seats == null) ? new Seat[0] : seats; }
    public void setAircraft(Aircraft aircraft)         { this.aircraft = aircraft; }
    
    
      @Override
    public String toString() {
        return flightNumber + " " + origin + "->" + destination
             + " @ " + departure.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
    }
}
     
     
    
       

      
