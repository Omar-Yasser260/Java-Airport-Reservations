package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * SortHandler - runs when "Sort by departure" is clicked (Person 5).
 *
 * The flights are sorted with the generic SortUtil.sort() method.
 * Flight implements Comparable<Flight>, so SortUtil knows how to compare
 * two flights (by departure time).
 *
 * We sort a COPY of the array, so the order inside the ReservationSystem
 * is not changed by a click in the UI.
 */
public class SortHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private FlightListPane flightPane;

    public SortHandler(ReservationSystem system, FlightListPane flightPane) {
        this.system = system;
        this.flightPane = flightPane;
    }

    @Override
    public void handle(ActionEvent e) {
        Flight[] all = system.getFlights();

        // count the real flights (in case the array has empty slots)
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i] != null) {
                count++;
            }
        }

        // copy them into a new array of the right size
        Flight[] copy = new Flight[count];
        int n = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i] != null) {
                copy[n] = all[i];
                n++;
            }
        }

        SortUtil.sort(copy);
        flightPane.showFlights(copy);
    }
}
