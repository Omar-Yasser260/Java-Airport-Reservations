/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaproject;
import java.time.LocalDateTime ;
/**
 *
 * @author Belal
 */
public class DomesticFlight extends Flight  {
        private double domesticTax;

    public DomesticFlight(String flightNumber, String origin, String destination,
                          LocalDateTime departure, LocalDateTime arrival,
                          double basePrice, Seat[] seats, double domesticTax) {
        super(flightNumber, origin, destination, departure, arrival, basePrice, seats);
        this.domesticTax = domesticTax;
    }
      @Override
    public double calculatePrice(Seat seat) {
        return getBasePrice() * seat.getPriceMultiplier() + domesticTax;
    }

    public double getDomesticTax() { return domesticTax; }
    public void setDomesticTax(double domesticTax) { this.domesticTax = domesticTax; }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("  Type  : Domestic "+ domesticTax);
    }
    
    
}
