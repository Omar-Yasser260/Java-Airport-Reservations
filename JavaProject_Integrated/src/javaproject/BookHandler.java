package javaproject;

import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * BookHandler - runs when the Book button is clicked (Person 5).
 *
 * Steps:
 *   1. read the four fields and check that none is empty
 *   2. find the flight and the seat
 *   3. find the passenger (same passport = same passenger) or create one
 *   4. run Person 2's BookingTask on its own thread
 *
 * Why a thread? BookingTask implements Runnable, so the booking runs in the
 * background and the window never freezes.
 *
 * IMPORTANT: only the JavaFX thread may change the window. The background
 * thread therefore hands its result to Platform.runLater(...), which runs
 * the update on the JavaFX thread.
 */
public class BookHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private BookingPane bookingPane;

    public BookHandler(ReservationSystem system, BookingPane bookingPane) {
        this.system = system;
        this.bookingPane = bookingPane;
    }

    @Override
    public void handle(ActionEvent e) {
        String name = bookingPane.getPassengerName().trim();
        String passport = bookingPane.getPassport().trim();
        String flightNo = bookingPane.getFlightNumber().trim();
        String seatNo = bookingPane.getSeatNumber().trim();

        if (name.isEmpty() || passport.isEmpty() || flightNo.isEmpty() || seatNo.isEmpty()) {
            bookingPane.showError("Fill in the name, passport, flight number and seat.");
            return;
        }

        try {
            // throws FlightNotFoundException (an AirlineException) if there is no such flight
            Flight flight = system.findFlightByNumber(flightNo);

            Seat seat = flight.findSeat(seatNo);          // null if the seat does not exist
            if (seat == null) {
                bookingPane.showError("Seat " + seatNo + " does not exist on flight "
                                      + flightNo + ".");
                return;
            }

            Passenger passenger = findOrCreatePassenger(name, passport);

            // The task calls this listener from the background thread with a result text.
            // Platform.runLater puts the update on the JavaFX thread.
            Consumer<String> listener = msg -> Platform.runLater(() -> showResult(msg));

            BookingTask task = new BookingTask(system, passenger, flight, seat, listener);
            new Thread(task).start();

        } catch (AirlineException ex) {
            bookingPane.showError(ex.getMessage());
        }
    }

    /** Runs on the JavaFX thread: green if the booking worked, red if it failed. */
    private void showResult(String msg) {
        if (msg.contains("FAILED")) {
            bookingPane.showError(msg);
        } else {
            bookingPane.showMessage(msg);
        }
    }

    /** Same passport number = same passenger. Otherwise a new passenger is added. */
    private Passenger findOrCreatePassenger(String name, String passport) {
        Passenger[] all = system.getPassengers();
        for (int i = 0; i < all.length; i++) {
            if (all[i] != null && passport.equals(all[i].getPassportNumber())) {
                return all[i];
            }
        }
        Passenger p = new Passenger(name, "", "", passport, "");
        system.addPassenger(p);
        return p;
    }
}
