package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * FindFlightHandler - runs when "Find #" is clicked on the Flights page.
 * Calls ReservationSystem.findFlightByNumber() and catches FlightNotFoundException.
 */
public class FindFlightHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private FlightListPane flightPane;

    public FindFlightHandler(ReservationSystem system, FlightListPane flightPane) {
        this.system = system;
        this.flightPane = flightPane;
    }

    @Override
    public void handle(ActionEvent e) {
        String no = flightPane.getFindFlightNo().trim();
        if (no.isEmpty()) {
            flightPane.showErrorStatus("Enter a flight number to search, e.g. MS101.");
            return;
        }
        try {
            Flight found = system.findFlightByNumber(no);
            flightPane.showFlights(new Flight[] { found });
            flightPane.selectFlight(found);
            flightPane.showOkStatus("Found flight " + found.getFlightNumber()
                    + " (" + found.getOrigin() + " -> " + found.getDestination()
                    + "). Click any free seat on the right to book.");
        } catch (AirlineException ex) {
            flightPane.showErrorStatus(ex.getMessage());
        }
    }
}
