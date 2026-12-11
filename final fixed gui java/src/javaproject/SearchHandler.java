package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * SearchHandler - runs when the Search button is clicked (Person 5).
 * Reads From / To, asks the ReservationSystem and shows the result.
 */
public class SearchHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private FlightListPane flightPane;

    public SearchHandler(ReservationSystem system, FlightListPane flightPane) {
        this.system = system;
        this.flightPane = flightPane;
    }

    @Override
    public void handle(ActionEvent e) {
        String from = flightPane.getFrom().trim();
        String to = flightPane.getTo().trim();

        if (from.isEmpty() && to.isEmpty()) {
            flightPane.showFlights(system.getFlights());      // nothing typed: show all
        } else if (from.isEmpty() || to.isEmpty()) {
            flightPane.showMessage("Enter both From and To, or leave both empty to see all flights.");
        } else {
            flightPane.showFlights(system.searchFlights(from, to));
        }
    }
}
