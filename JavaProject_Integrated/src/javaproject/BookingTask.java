package javaproject;

import java.util.function.Consumer;

/**
 * BookingTask - a task that books one seat on its own thread (Person 2).
 * Implements Runnable (Lecture 9), so it is run like this:
 *
 *     new Thread(new BookingTask(system, p, f, s)).start();
 * or
 *     executor.execute(new BookingTask(system, p, f, s));
 *
 * Result reporting:
 *   - without a listener the result is printed to the console;
 *   - with a listener (e.g. from the JavaFX UI) the message is passed to it.
 *     A non-GUI thread must NOT touch the UI directly, so the UI listener
 *     must wrap its update in Platform.runLater(...):
 *
 *     new BookingTask(system, p, f, s,
 *         msg -> Platform.runLater(() -> lblMessage.setText(msg)));
 */
public class BookingTask implements Runnable {

    private ReservationSystem system;
    private Passenger passenger;
    private Flight flight;
    private Seat seat;
    private Consumer<String> listener;     // may be null

    public BookingTask(ReservationSystem system, Passenger passenger,
                       Flight flight, Seat seat) {
        this(system, passenger, flight, seat, null);
    }

    public BookingTask(ReservationSystem system, Passenger passenger,
                       Flight flight, Seat seat, Consumer<String> listener) {
        this.system    = system;
        this.passenger = passenger;
        this.flight    = flight;
        this.seat      = seat;
        this.listener  = listener;
    }

    @Override
    public void run() {
        String who = passenger.getName();
        String message;
        try {
            Booking booking = system.bookFlight(passenger, flight, seat);
            message = who + ": SUCCESS - " + booking;
        } catch (AirlineException ex) {
            // checked exception: handled here, the thread ends normally
            message = who + ": FAILED  - " + ex.getMessage();
        }

        if (listener != null) {
            listener.accept(message);
        } else {
            System.out.println(message);
        }
    }
}

