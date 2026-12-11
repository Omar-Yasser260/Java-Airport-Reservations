package javaproject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * RaceTestHandler - demonstrates multithreading & race-condition protection
 * right inside the GUI: 5 threads simultaneously run BookingTask for the same seat.
 * Because Seat.book() and ReservationSystem.bookFlight() are synchronized,
 * at most ONE thread succeeds and the others receive SeatUnavailableException.
 */
public class RaceTestHandler implements EventHandler<ActionEvent> {

    private ReservationSystem system;
    private BookingPane bookingPane;
    private Runnable onDataChanged;

    public RaceTestHandler(ReservationSystem system, BookingPane bookingPane, Runnable onDataChanged) {
        this.system = system;
        this.bookingPane = bookingPane;
        this.onDataChanged = onDataChanged;
    }

    @Override
    public void handle(ActionEvent e) {
        String flightNo = bookingPane.getFlightNumber().trim();
        String seatNo = bookingPane.getSeatNumber().trim();
        if (flightNo.isEmpty() || seatNo.isEmpty()) {
            bookingPane.showError("Enter a flight number and seat (e.g. MS101 and 2A) to run the 5-thread race.");
            return;
        }

        try {
            Flight flight = system.findFlightByNumber(flightNo);
            Seat seat = flight.findSeat(seatNo);
            if (seat == null) {
                bookingPane.showError("Seat " + seatNo + " does not exist on flight " + flightNo + ".");
                return;
            }

            bookingPane.clearRaceLog("Launching 5 concurrent threads for "
                    + flight.getFlightNumber() + " seat " + seat.getSeatNumber() + "...");
            bookingPane.showMessage("5-thread race started on " + flight.getFlightNumber()
                    + " seat " + seat.getSeatNumber() + " — watch the live log on the right.");

            ExecutorService pool = Executors.newFixedThreadPool(5);
            for (int i = 1; i <= 5; i++) {
                Passenger racer = new Passenger(
                        "Racer" + i, "racer" + i + "@test.com", "0100000" + i,
                        "RACE-" + flight.getFlightNumber() + "-" + seat.getSeatNumber() + "-" + i,
                        "Egyptian");
                Consumer<String> listener = msg -> Platform.runLater(() -> {
                    bookingPane.appendRaceLog(msg);
                    if (onDataChanged != null) {
                        onDataChanged.run();
                    }
                });
                pool.execute(new BookingTask(system, racer, flight, seat, listener));
            }
            pool.shutdown();

        } catch (AirlineException ex) {
            bookingPane.showError(ex.getMessage());
        }
    }
}
