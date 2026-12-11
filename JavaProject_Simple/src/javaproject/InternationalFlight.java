package javaproject;

import java.time.LocalDateTime;

public class InternationalFlight extends Flight {

    private boolean visaRequired;
    private double customsFee;

    public InternationalFlight() {
        super();
    }

    public InternationalFlight(String flightNumber, String origin, String destination,
                               LocalDateTime departure, double basePrice,
                               Seat[] seats, boolean visaRequired, double customsFee) {
        super(flightNumber, origin, destination, departure, basePrice, seats);
        this.visaRequired = visaRequired;
        this.customsFee = customsFee;
    }

    @Override
    public double calculatePrice(Seat seat) {
        return getBasePrice() * seat.getPriceMultiplier() + customsFee;
    }

    public boolean isVisaRequired() { return visaRequired; }
    public double getCustomsFee()   { return customsFee; }
    public void setVisaRequired(boolean visaRequired) { this.visaRequired = visaRequired; }
    public void setCustomsFee(double customsFee)      { this.customsFee = customsFee; }
}
