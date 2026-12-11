package javaproject;

import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * BookHandler - runs when "Book & Go to Payment ->" is clicked.
 * Uses Person 2's BookingTask on a background thread and updates the UI
 * with Platform.runLater(...). When booking succeeds, redirects straight
 * to the Payment page with the new Booking ID pre-loaded.
 */
public class BookHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private BookingPane bookingPane;
    private AirlineApp app;

    public BookHandler(ReservationSystem system, BookingPane bookingPane) {
        this(system, bookingPane, null);
    }

    public BookHandler(ReservationSystem system, BookingPane bookingPane, AirlineApp app) {
        this.system = system;
        this.bookingPane = bookingPane;
        this.app = app;
    }

    @Override
    public void handle(ActionEvent e) {
        String name = bookingPane.getPassengerName().trim();
        String email = bookingPane.getEmail().trim();
        String phone = bookingPane.getPhone().trim();
        String passport = bookingPane.getPassport().trim();
        String nationality = bookingPane.getNationality().trim();
        String flightNo = bookingPane.getFlightNumber().trim();
        String seatNo = bookingPane.getSeatNumber().trim();

        if (name.isEmpty() || passport.isEmpty() || flightNo.isEmpty() || seatNo.isEmpty()) {
            bookingPane.showError("Fill in the passenger name, passport, flight number, and seat.");
            return;
        }

        try {
            Flight flight = system.findFlightByNumber(flightNo);
            Seat seat = flight.findSeat(seatNo);
            if (seat == null) {
                bookingPane.showError("Seat " + seatNo + " does not exist on flight " + flightNo + ".");
                return;
            }

            Passenger passenger = findOrCreatePassenger(name, email, phone, passport, nationality);

            Consumer<String> listener = msg -> Platform.runLater(() -> showResult(msg));
            BookingTask task = new BookingTask(system, passenger, flight, seat, listener);
            new Thread(task).start();

        } catch (AirlineException ex) {
            bookingPane.showError(ex.getMessage());
        }
    }

    private void showResult(String msg) {
        if (msg.contains("FAILED")) {
            bookingPane.showError(msg);
            return;
        }
        bookingPane.showMessage(msg);
        if (app != null) {
            int newId = extractBookingId(msg);
            app.refreshAllPages();
            if (newId > 0) {
                app.goToPayment(newId, msg + " — Complete your payment below.");
            }
        }
    }

    /** Extracts the booking number from "Name: SUCCESS - Booking#12 ...". */
    private int extractBookingId(String msg) {
        int hash = msg.indexOf("Booking#");
        if (hash < 0) return -1;
        int start = hash + "Booking#".length();
        int end = start;
        while (end < msg.length() && Character.isDigit(msg.charAt(end))) {
            end++;
        }
        if (end == start) return -1;
        return Integer.parseInt(msg.substring(start, end));
    }

    private Passenger findOrCreatePassenger(String name, String email, String phone,
                                            String passport, String nationality) {
        Passenger[] all = system.getPassengers();
        for (int i = 0; i < all.length; i++) {
            if (all[i] != null && passport.equalsIgnoreCase(all[i].getPassportNumber())) {
                return all[i];
            }
        }
        Passenger p = new Passenger(name, email, phone, passport, nationality);
        system.addPassenger(p);
        return p;
    }
}
