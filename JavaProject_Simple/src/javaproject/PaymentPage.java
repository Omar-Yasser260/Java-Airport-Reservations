package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Page 3: Checkout & Payment page.
 * Demonstrates polymorphism on Payment (CreditCardPayment vs CashPayment)
 * and exception handling (PaymentFailedException & InvalidBookingException).
 */
public class PaymentPage extends GridPane {

    private ReservationSystem system;
    private AirlineApp app;

    private TextField tfBookingId = new TextField();
    private Label lblSummary = new Label("No booking loaded yet.");
    private RadioButton rbCard = new RadioButton("Credit Card (16 digits)");
    private RadioButton rbCash = new RadioButton("Cash");
    private TextField tfCardNumber = new TextField();
    private TextField tfHolderName = new TextField();
    private TextField tfCashAmount = new TextField();
    private Label lblResult = new Label("");

    public PaymentPage(ReservationSystem system, AirlineApp app) {
        this.system = system;
        this.app = app;

        setHgap(10);
        setVgap(10);
        setPadding(new Insets(15));

        tfBookingId.setPromptText("Booking ID (e.g. 1)");
        tfCardNumber.setPromptText("16 digits, e.g. 1234567812345678");
        tfHolderName.setPromptText("Cardholder name");
        tfCashAmount.setPromptText("Cash given, e.g. 500");

        ToggleGroup group = new ToggleGroup();
        rbCard.setToggleGroup(group);
        rbCash.setToggleGroup(group);
        rbCard.setSelected(true);

        Button btLoad = new Button("Load Booking");
        btLoad.setOnAction(new LoadHandler());

        Button btPay = new Button("Pay Now");
        btPay.setOnAction(new PayHandler());

        Button btBackBooking = new Button("<- Back to Bookings");
        btBackBooking.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                app.showBookingPage();
            }
        });

        Button btBackFlights = new Button("<- Back to Flights");
        btBackFlights.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                app.showFlightsPage();
            }
        });

        add(new Label("Payment Checkout"), 0, 0);
        add(new Label("Booking ID:"), 0, 1);
        add(new HBox(8, tfBookingId, btLoad), 1, 1);
        add(new Label("Summary:"), 0, 2);
        add(lblSummary, 1, 2);

        add(new Label("Method:"), 0, 3);
        add(new HBox(15, rbCard, rbCash), 1, 3);

        add(new Label("Card Number:"), 0, 4);    add(tfCardNumber, 1, 4);
        add(new Label("Holder Name:"), 0, 5);    add(tfHolderName, 1, 5);
        add(new Label("Cash Tendered:"), 0, 6);  add(tfCashAmount, 1, 6);

        add(new HBox(10, btPay, btBackBooking, btBackFlights), 1, 7);
        add(lblResult, 0, 8, 2, 1);
    }

    public void loadBooking(int bookingId) {
        tfBookingId.setText(String.valueOf(bookingId));
        try {
            Booking b = system.findBookingById(bookingId);
            lblSummary.setText("Booking #" + b.getBookingId()
                    + " | Passenger: " + b.getPassenger().getName()
                    + " | Flight: " + b.getFlight().getFlightNumber()
                    + " | Seat: " + b.getSeat().getSeatNumber() + " (" + b.getSeat().getSeatClass() + ")"
                    + " | TOTAL: $" + b.calculateTotal());
            tfHolderName.setText(b.getPassenger().getName());
            lblResult.setText("Booking #" + bookingId + " loaded. Choose Credit Card or Cash and click Pay Now.");
        } catch (AirlineException ex) {
            lblSummary.setText("Not found.");
            lblResult.setText("Error: " + ex.getMessage());
        }
    }

    class LoadHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            try {
                int id = Integer.parseInt(tfBookingId.getText().trim());
                loadBooking(id);
            } catch (NumberFormatException ex) {
                lblResult.setText("Error: Booking ID must be a number.");
            }
        }
    }

    class PayHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            try {
                int id = Integer.parseInt(tfBookingId.getText().trim());
                Payment payment;

                if (rbCard.isSelected()) {
                    payment = new CreditCardPayment(
                            tfCardNumber.getText().trim(), tfHolderName.getText().trim());
                } else {
                    double cashGiven = Double.parseDouble(tfCashAmount.getText().trim());
                    payment = new CashPayment(cashGiven);
                }

                system.payBooking(id, payment);

                if (payment instanceof CashPayment) {
                    CashPayment cp = (CashPayment) payment;
                    lblResult.setText("Payment #" + cp.getPaymentId()
                            + " succeeded! Change: $" + cp.getChange());
                } else {
                    lblResult.setText("Credit card Payment #" + payment.getPaymentId()
                            + " approved for Booking #" + id + "!");
                }
            } catch (NumberFormatException ex) {
                lblResult.setText("Error: Please enter valid numbers for Booking ID / Cash.");
            } catch (AirlineException ex) {
                lblResult.setText("Error: " + ex.getMessage());
            }
        }
    }
}
