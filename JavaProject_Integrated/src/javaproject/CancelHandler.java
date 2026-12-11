package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * CancelHandler - runs when "Cancel booking" is clicked (Person 5).
 * Reads the booking number and asks the ReservationSystem to cancel it.
 * Any AirlineException is caught here and its message is shown in red.
 */
public class CancelHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private BookingPane bookingPane;

    public CancelHandler(ReservationSystem system, BookingPane bookingPane) {
        this.system = system;
        this.bookingPane = bookingPane;
    }

    @Override
    public void handle(ActionEvent e) {
        String text = bookingPane.getBookingIdText().trim();
        if (text.isEmpty()) {
            bookingPane.showError("Enter the booking number you want to cancel.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            bookingPane.showError("The booking number must be a whole number, like 1.");
            return;
        }

        try {
            system.cancelBooking(id);
            bookingPane.showMessage("Booking " + id + " cancelled. The seat is free again.");
        } catch (AirlineException ex) {
            bookingPane.showError(ex.getMessage());
        }
    }
}
