package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Page 2: Book a flight (automatically redirects to PaymentPage on success),
 * cancel an existing booking, and see all bookings.
 */
public class BookingPage extends GridPane {

    private ReservationSystem system;
    private AirlineApp app;

    private TextField tfName = new TextField();
    private TextField tfPassport = new TextField();
    private TextField tfFlightNo = new TextField();
    private TextField tfSeatNo = new TextField();
    private TextField tfCancelId = new TextField();
    private Label lblMessage = new Label("Enter details to book a seat, then proceed to payment.");
    private TextArea taBookings = new TextArea();

    public BookingPage(ReservationSystem system, AirlineApp app) {
        this.system = system;
        this.app = app;

        setHgap(10);
        setVgap(10);
        setPadding(new Insets(15));

        tfName.setPromptText("e.g. Ahmed Hany");
        tfPassport.setPromptText("e.g. A1234567");
        tfFlightNo.setPromptText("e.g. MS101");
        tfSeatNo.setPromptText("1A, 1B, 2A, 2B, or E1..E6");
        tfCancelId.setPromptText("Booking ID (e.g. 1)");

        Button btBook = new Button("Book & Go to Payment ->");
        btBook.setOnAction(new BookHandler());

        Button btCancel = new Button("Cancel & Refund Booking");
        btCancel.setOnAction(new CancelHandler());

        Button btBack = new Button("<- Back to Flights");
        btBack.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                app.showFlightsPage();
            }
        });

        // Book form
        add(new Label("Book a Flight"), 0, 0);
        add(new Label("Passenger Name:"), 0, 1);  add(tfName, 1, 1);
        add(new Label("Passport No.:"), 0, 2);    add(tfPassport, 1, 2);
        add(new Label("Flight Number:"), 0, 3);   add(tfFlightNo, 1, 3);
        add(new Label("Seat Number:"), 0, 4);     add(tfSeatNo, 1, 4);
        add(new HBox(10, btBook, btBack), 1, 5);

        // Cancel form
        add(new Label("Cancel a Booking"), 0, 6);
        add(new Label("Booking ID:"), 0, 7);      add(tfCancelId, 1, 7);
        add(btCancel, 1, 8);

        add(lblMessage, 0, 9, 2, 1);

        // Bookings list
        taBookings.setEditable(false);
        taBookings.setPrefSize(840, 210);
        taBookings.setStyle("-fx-font-family: Consolas;");
        add(new Label("Current Bookings:"), 0, 10);
        add(taBookings, 0, 11, 2, 1);
    }

    public void refreshBookings() {
        Booking[] list = system.getBookings();
        if (list.length == 0) {
            taBookings.setText("No bookings yet.");
            return;
        }
        String text = "";
        for (int i = 0; i < list.length; i++) {
            Booking b = list[i];
            String paidText = "UNPAID";
            if (b.getPayment() != null) {
                paidText = b.getPayment().isRefunded() ? "REFUNDED" : "PAID";
            }
            text += "Booking #" + b.getBookingId()
                    + " [" + b.getStatus() + " / " + paidText + "]  "
                    + b.getPassenger().getName()
                    + "  |  Flight " + b.getFlight().getFlightNumber()
                    + "  |  Seat " + b.getSeat().getSeatNumber()
                    + " (" + b.getSeat().getSeatClass() + ")"
                    + "  |  Total: $" + b.calculateTotal() + "\n";
        }
        taBookings.setText(text);
    }

    class BookHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            String name = tfName.getText().trim();
            String passport = tfPassport.getText().trim();
            String flightNo = tfFlightNo.getText().trim();
            String seatNo = tfSeatNo.getText().trim();

            if (name.isEmpty() || passport.isEmpty() || flightNo.isEmpty() || seatNo.isEmpty()) {
                lblMessage.setText("Error: Please fill in all booking fields.");
                return;
            }

            try {
                Flight f = system.findFlightByNumber(flightNo);
                Seat s = f.findSeat(seatNo);
                if (s == null) {
                    lblMessage.setText("Error: Seat " + seatNo + " does not exist on " + flightNo + ".");
                    return;
                }
                Passenger p = system.findOrCreatePassenger(name, passport);
                Booking b = system.bookFlight(p, f, s);
                refreshBookings();
                lblMessage.setText("Booked! Redirecting to Payment for Booking #" + b.getBookingId());

                // Automatically redirect user to the Payment page!
                app.showPaymentPage(b.getBookingId());
            } catch (AirlineException ex) {
                lblMessage.setText("Error: " + ex.getMessage());
            }
        }
    }

    class CancelHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            try {
                int id = Integer.parseInt(tfCancelId.getText().trim());
                system.cancelBooking(id);
                lblMessage.setText("Booking #" + id + " cancelled, seat released, and payment refunded.");
                refreshBookings();
            } catch (NumberFormatException ex) {
                lblMessage.setText("Error: Booking ID must be a number.");
            } catch (AirlineException ex) {
                lblMessage.setText("Error: " + ex.getMessage());
            }
        }
    }
}
