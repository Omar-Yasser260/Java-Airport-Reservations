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
public class CharterFlight extends Flight {
      private String clientName;
    private double charterFee;

    public CharterFlight(String flightNumber, String origin, String destination,
                         LocalDateTime departure, LocalDateTime arrival,
                         double basePrice, Seat[] seats,
                         String clientName, double charterFee) {
        super(flightNumber, origin, destination, departure, arrival, basePrice, seats);
        this.clientName = clientName;
        this.charterFee = charterFee;
    }
    @Override
    public double calculatePrice(Seat seat) {
        if (getSeats().length == 0) {
            return 0.0; // avoid division by zero
        }
        return charterFee / getSeats().length;
    }

    public String getClientName() { return clientName; }
    public double getCharterFee() { return charterFee; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setCharterFee(double charterFee) { this.charterFee = charterFee; }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("  Type      : Charter for " + clientName + " (fee " + charterFee + ")");
    }
}
    
    

