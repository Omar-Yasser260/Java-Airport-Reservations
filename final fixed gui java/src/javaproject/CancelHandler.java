package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * CancelHandler - runs when "Cancel & Refund Booking" is clicked.
 * Cancels the booking, frees its seat, refunds any payment, and refreshes all views.
 */
public class CancelHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private BookingPane bookingPane;
    private Runnable onDataChanged;

    public CancelHandler(ReservationSystem system, BookingPane bookingPane) {
        this(system, bookingPane, null);
    }

    public CancelHandler(ReservationSystem system, BookingPane bookingPane, Runnable onDataChanged) {
        this.system = system;
        this.bookingPane = bookingPane;
        this.onDataChanged = onDataChanged;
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
            Booking b = system.findBookingById(id);
            boolean hadPayment = b.getPayment() != null && !b.getPayment().isRefunded();
            system.cancelBooking(id);
            bookingPane.showMessage("Booking #" + id + " cancelled. Seat "
                    + b.getSeat().getSeatNumber() + " is free again"
                    + (hadPayment ? " and your payment was refunded." : "."));
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (AirlineException ex) {
            bookingPane.showError(ex.getMessage());
        }
    }
}
