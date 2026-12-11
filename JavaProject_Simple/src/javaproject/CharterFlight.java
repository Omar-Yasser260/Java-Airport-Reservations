package javaproject;

import java.time.LocalDateTime;

public class CharterFlight extends Flight {

    private String clientName;
    private double charterFee;

    public CharterFlight() {
        super();
    }

    public CharterFlight(String flightNumber, String origin, String destination,
                         LocalDateTime departure, double basePrice,
                         Seat[] seats, String clientName, double charterFee) {
        super(flightNumber, origin, destination, departure, basePrice, seats);
        this.clientName = clientName;
        this.charterFee = charterFee;
    }

    @Override
    public double calculatePrice(Seat seat) {
        if (getSeats().length == 0) {
            return 0;
        }
        return charterFee / getSeats().length;
    }

    public String getClientName() { return clientName; }
    public double getCharterFee() { return charterFee; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setCharterFee(double charterFee) { this.charterFee = charterFee; }
}
