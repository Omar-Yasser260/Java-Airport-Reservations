/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaproject;

/**
 *
 * @author Belal
 */
public class Airline {
      private String name;
    private String code;
    private Flight[] flights = new Flight[0];
    private Aircraft[] fleet = new Aircraft[0];

    public Airline(String name, String code) {
        this.name = name;
        this.code = code;
    }
      public void addFlight(Flight f) {
        Flight[] bigger = new Flight[flights.length + 1];
        System.arraycopy(flights, 0, bigger, 0, flights.length);
        bigger[flights.length] = f;
        flights = bigger;
    }
        public void addAircraft(Aircraft a) {
        Aircraft[] bigger = new Aircraft[fleet.length + 1];
        System.arraycopy(fleet, 0, bigger, 0, fleet.length);
        bigger[fleet.length] = a;
        fleet = bigger;
    }

    public Flight[] getFlights()   { return flights; }
    public Aircraft[] getFleet()   { return fleet; }
    public String getName()        { return name; }
    public String getCode()        { return code; }
    public void setName(String name) { this.name = name; }
    public void setCode(String code) { this.code = code; }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
