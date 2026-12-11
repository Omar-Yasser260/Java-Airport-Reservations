/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaproject;
import java.time.LocalDateTime;
/**
 *
 * @author Belal
 */
public class InternationalFlight extends Flight {
     private boolean visaRequired;
    private double customsFee;

    public InternationalFlight(String flightNumber, String origin, String destination,
                               LocalDateTime departure, LocalDateTime arrival,
                               double basePrice, Seat[] seats,
                               boolean visaRequired, double customsFee) {
        super(flightNumber, origin, destination, departure, arrival, basePrice, seats);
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

    @Override
    public void displayInfo() {
/*runn the parent method first */ 
super.displayInfo();  
        String visaText = visaRequired ? "required" : "not required";
        System.out.println("  Type      : International (visa " + visaText + ", customs " + customsFee + ")");
    }
}

    
