package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * ShowAllHandler - runs when "Show all" is clicked (Person 5).
 * Clears the search boxes and shows every flight again.
 * (EXTRA class, not in the first UML: a new button = one new handler class.)
 */
public class ShowAllHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private FlightListPane flightPane;

    public ShowAllHandler(ReservationSystem system, FlightListPane flightPane) {
        this.system = system;
        this.flightPane = flightPane;
    }

    @Override
    public void handle(ActionEvent e) {
        flightPane.clearSearch();
        flightPane.showFlights(system.getFlights());
    }
}
