package javaproject;

public class Airline {

    private String name;
    private String code;
    private Flight[] flights = new Flight[0];
    private Aircraft[] fleet = new Aircraft[0];

    public Airline() {
        this("Unknown", "");
    }

    public Airline(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public void addFlight(Flight f) {
        Flight[] bigger = new Flight[flights.length + 1];
        for (int i = 0; i < flights.length; i++) {
            bigger[i] = flights[i];
        }
        bigger[flights.length] = f;
        flights = bigger;
    }

    public void addAircraft(Aircraft a) {
        Aircraft[] bigger = new Aircraft[fleet.length + 1];
        for (int i = 0; i < fleet.length; i++) {
            bigger[i] = fleet[i];
        }
        bigger[fleet.length] = a;
        fleet = bigger;
    }

    public String getName()        { return name; }
    public String getCode()        { return code; }
    public Flight[] getFlights()   { return flights; }
    public Aircraft[] getFleet()   { return fleet; }
    public void setName(String name) { this.name = name; }
    public void setCode(String code) { this.code = code; }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
