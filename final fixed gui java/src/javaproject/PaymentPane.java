package javaproject;

import java.time.format.DateTimeFormatter;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * PaymentPane - Page 3: Dedicated Checkout & Payment page.
 * Supports both CreditCardPayment (16 digits) and CashPayment (with live change),
 * displays computed totals via Booking.calculateTotal(), and allows cancelling/refunding.
 */
public class PaymentPane extends BorderPane {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ComboBox<String> cbBookings;
    private Booking[] knownBookings = new Booking[0];
    private Booking currentBooking;

    private TextField tfBookingId;
    private Button btLoadBooking;

    private Label lblSummary;
    private Label lblTotal;
    private Label lblPayStatus;

    private RadioButton rbCard;
    private RadioButton rbCash;
    private VBox cardFieldsBox;
    private VBox cashFieldsBox;

    private TextField tfCardNumber;
    private TextField tfHolderName;
    private TextField tfCashTendered;
    private Label lblChangePreview;

    private Button btPay;
    private Button btCancelRefund;
    private Button btBackBooking;
    private Button btViewBookings;

    private Label lblMessage;

    public PaymentPane() {
        // ================= LEFT CARD: BOOKING SELECTION & SUMMARY =================
        VBox leftCard = new VBox(12);
        leftCard.getStyleClass().add("card");
        leftCard.setPrefWidth(460);

        Label sumTitle = new Label("1. Select Booking to Pay");
        sumTitle.getStyleClass().add("card-title");

        cbBookings = new ComboBox<>();
        cbBookings.setMaxWidth(Double.MAX_VALUE);
        cbBookings.setPromptText("Choose a booking...");
        cbBookings.setOnAction(e -> {
            int idx = cbBookings.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < knownBookings.length && knownBookings[idx] != null) {
                displayBooking(knownBookings[idx]);
            }
        });

        tfBookingId = new TextField();
        tfBookingId.setPromptText("Or type Booking ID (e.g. 1)");
        btLoadBooking = new Button("Load ID");
        btLoadBooking.getStyleClass().add("button-blue");
        HBox loadRow = new HBox(8, tfBookingId, btLoadBooking);
        HBox.setHgrow(tfBookingId, Priority.ALWAYS);

        Label orderHeader = new Label("Order Summary");
        orderHeader.getStyleClass().add("section-title");

        lblSummary = new Label("No booking loaded yet.\nBook a flight or choose a booking above.");
        lblSummary.setWrapText(true);
        lblSummary.getStyleClass().add("sub-card");
        lblSummary.setMaxWidth(Double.MAX_VALUE);

        lblPayStatus = new Label("Payment status: -");
        lblPayStatus.getStyleClass().add("field-label");

        lblTotal = new Label("Total Due: $0.00");
        lblTotal.getStyleClass().add("total-price");

        HBox navRow = new HBox(8);
        btBackBooking = new Button("<- Back to Booking");
        btBackBooking.getStyleClass().add("button-soft");
        btViewBookings = new Button("View All Bookings ->");
        btViewBookings.getStyleClass().add("button-soft");
        navRow.getChildren().addAll(btBackBooking, btViewBookings);

        leftCard.getChildren().addAll(
                sumTitle, cbBookings, loadRow,
                orderHeader, lblSummary, lblPayStatus, lblTotal, navRow);

        // ================= RIGHT CARD: PAYMENT METHOD & SUBMIT =================
        VBox rightCard = new VBox(12);
        rightCard.getStyleClass().add("card");

        Label payTitle = new Label("2. Choose Payment Method");
        payTitle.getStyleClass().add("card-title");

        ToggleGroup group = new ToggleGroup();
        rbCard = new RadioButton("Credit Card (CreditCardPayment - 16 digits)");
        rbCard.setToggleGroup(group);
        rbCard.setSelected(true);
        rbCash = new RadioButton("Cash (CashPayment - tendered >= total)");
        rbCash.setToggleGroup(group);

        HBox methodRow = new HBox(18, rbCard, rbCash);

        // Credit Card section
        GridPane cardGrid = new GridPane();
        cardGrid.setHgap(10);
        cardGrid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(115);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        cardGrid.getColumnConstraints().addAll(c1, c2);

        tfCardNumber = new TextField();
        tfCardNumber.setPromptText("16 digits, e.g. 1234567812345678");
        tfHolderName = new TextField();
        tfHolderName.setPromptText("Cardholder full name");

        Label lCard = new Label("Card number");
        lCard.getStyleClass().add("field-label");
        Label lHolder = new Label("Holder name");
        lHolder.getStyleClass().add("field-label");
        cardGrid.add(lCard, 0, 0);
        cardGrid.add(tfCardNumber, 1, 0);
        cardGrid.add(lHolder, 0, 1);
        cardGrid.add(tfHolderName, 1, 1);

        Label cardHint = new Label("Tip: Enter fewer than 16 digits to test PaymentFailedException.");
        cardHint.getStyleClass().add("note");

        cardFieldsBox = new VBox(8, cardGrid, cardHint);
        cardFieldsBox.getStyleClass().add("sub-card");

        // Cash section
        GridPane cashGrid = new GridPane();
        cashGrid.setHgap(10);
        cashGrid.setVgap(10);
        ColumnConstraints k1 = new ColumnConstraints();
        k1.setMinWidth(115);
        ColumnConstraints k2 = new ColumnConstraints();
        k2.setHgrow(Priority.ALWAYS);
        cashGrid.getColumnConstraints().addAll(k1, k2);

        tfCashTendered = new TextField();
        tfCashTendered.setPromptText("e.g. 500.00");
        tfCashTendered.textProperty().addListener((obs, o, n) -> updateChangePreview());

        Label lCash = new Label("Cash tendered");
        lCash.getStyleClass().add("field-label");
        cashGrid.add(lCash, 0, 0);
        cashGrid.add(tfCashTendered, 1, 0);

        lblChangePreview = new Label("Estimated change: -");
        lblChangePreview.getStyleClass().add("note");

        cashFieldsBox = new VBox(8, cashGrid, lblChangePreview);
        cashFieldsBox.getStyleClass().add("sub-card");
        cashFieldsBox.setVisible(false);
        cashFieldsBox.setManaged(false);

        rbCard.setOnAction(e -> toggleMethod(true));
        rbCash.setOnAction(e -> toggleMethod(false));

        btPay = new Button("Pay Now");
        btPay.getStyleClass().add("button-green");
        btPay.setMaxWidth(Double.MAX_VALUE);

        btCancelRefund = new Button("Cancel & Refund This Booking");
        btCancelRefund.getStyleClass().add("button-red");
        btCancelRefund.setMaxWidth(Double.MAX_VALUE);

        lblMessage = new Label();
        lblMessage.setWrapText(true);
        lblMessage.setMaxWidth(Double.MAX_VALUE);
        lblMessage.setVisible(false);
        lblMessage.setManaged(false);

        rightCard.getChildren().addAll(
                payTitle, methodRow, cardFieldsBox, cashFieldsBox,
                btPay, btCancelRefund, lblMessage);

        HBox layout = new HBox(16, leftCard, rightCard);
        HBox.setHgrow(rightCard, Priority.ALWAYS);
        setCenter(layout);
    }

    private void toggleMethod(boolean isCard) {
        cardFieldsBox.setVisible(isCard);
        cardFieldsBox.setManaged(isCard);
        cashFieldsBox.setVisible(!isCard);
        cashFieldsBox.setManaged(!isCard);
        updateChangePreview();
    }

    private void updateChangePreview() {
        if (currentBooking == null) {
            lblChangePreview.setText("Estimated change: -");
            return;
        }
        try {
            double tendered = Double.parseDouble(tfCashTendered.getText().trim());
            double diff = tendered - currentBooking.calculateTotal();
            if (diff >= 0) {
                lblChangePreview.setText("Estimated change: $" + String.format("%.2f", diff));
            } else {
                lblChangePreview.setText("Short by: $" + String.format("%.2f", -diff)
                        + " (will throw PaymentFailedException)");
            }
        } catch (NumberFormatException ex) {
            lblChangePreview.setText("Enter a valid cash amount.");
        }
    }

    /** Refreshes the bookings list and keeps/selects a target booking ID if given. */
    public void refreshBookings(Booking[] bookings, int selectId) {
        knownBookings = (bookings == null) ? new Booking[0] : bookings;
        cbBookings.getItems().clear();

        int targetIndex = -1;
        for (int i = 0; i < knownBookings.length; i++) {
            Booking b = knownBookings[i];
            if (b == null) continue;
            String payTag = getPaymentTag(b);
            cbBookings.getItems().add("#" + b.getBookingId() + " | "
                    + b.getPassenger().getName() + " | "
                    + b.getFlight().getFlightNumber() + " " + b.getSeat().getSeatNumber()
                    + " [" + b.getStatus() + " / " + payTag + "]");
            if (b.getBookingId() == selectId) {
                targetIndex = i;
            }
        }

        if (targetIndex >= 0) {
            cbBookings.getSelectionModel().select(targetIndex);
            displayBooking(knownBookings[targetIndex]);
        } else if (knownBookings.length > 0 && currentBooking == null) {
            cbBookings.getSelectionModel().select(knownBookings.length - 1);
            displayBooking(knownBookings[knownBookings.length - 1]);
        } else if (currentBooking != null) {
            displayBooking(currentBooking);
        }
    }

    /** Displays full details of one Booking on the checkout summary card. */
    public void displayBooking(Booking b) {
        this.currentBooking = b;
        if (b == null) {
            lblSummary.setText("No booking loaded.");
            lblTotal.setText("Total Due: $0.00");
            lblPayStatus.setText("Payment status: -");
            return;
        }
        tfBookingId.setText(String.valueOf(b.getBookingId()));
        if (tfHolderName.getText().trim().isEmpty()) {
            tfHolderName.setText(b.getPassenger().getName());
        }

        Seat s = b.getSeat();
        String perks = "";
        if (s instanceof FirstClassSeat && ((FirstClassSeat) s).hasPrivateSuite()) {
            perks = " (Private Suite)";
        } else if (s instanceof BusinessSeat && ((BusinessSeat) s).hasLoungeAccess()) {
            perks = " (Lounge Access)";
        }

        String summary = "Booking #" + b.getBookingId() + "   [" + b.getStatus() + "]\n"
                + "Passenger : " + b.getPassenger().getName()
                + " (Passport: " + b.getPassenger().getPassportNumber() + ")\n"
                + "Flight    : " + b.getFlight().getFlightNumber()
                + " (" + b.getFlight().getOrigin() + " -> " + b.getFlight().getDestination() + ")\n"
                + "Seat      : " + s.getSeatNumber() + " - " + s.getSeatClass() + perks + "\n"
                + "Booked at : " + b.getBookedAt().format(FMT);

        lblSummary.setText(summary);
        lblTotal.setText("Total Due: $" + String.format("%.2f", b.calculateTotal()));
        lblPayStatus.setText("Payment status: " + describePayment(b));
        updateChangePreview();
    }

    private String getPaymentTag(Booking b) {
        Payment p = b.getPayment();
        if (p == null) return "UNPAID";
        if (p.isRefunded()) return "REFUNDED";
        return "PAID";
    }

    private String describePayment(Booking b) {
        Payment p = b.getPayment();
        if (p == null) return "UNPAID";
        String type = (p instanceof CreditCardPayment) ? "Credit Card" : "Cash";
        if (p.isRefunded()) {
            return "REFUNDED (" + type + " Payment #" + p.getPaymentId() + ")";
        }
        String at = (p.getPaidAt() != null) ? p.getPaidAt().format(FMT) : "-";
        return "PAID via " + type + " (Payment #" + p.getPaymentId() + " at " + at + ")";
    }

    public void showMessage(String msg) {
        lblMessage.getStyleClass().removeAll("message-ok", "message-error");
        lblMessage.getStyleClass().add("message-ok");
        lblMessage.setText(msg);
        lblMessage.setManaged(true);
        lblMessage.setVisible(true);
    }

    public void showError(String msg) {
        lblMessage.getStyleClass().removeAll("message-ok", "message-error");
        lblMessage.getStyleClass().add("message-error");
        lblMessage.setText(msg);
        lblMessage.setManaged(true);
        lblMessage.setVisible(true);
    }

    public void clearMessage() {
        lblMessage.setVisible(false);
        lblMessage.setManaged(false);
    }

    public boolean isCreditCardSelected() { return rbCard.isSelected(); }
    public String getBookingIdText()      { return tfBookingId.getText(); }
    public String getCardNumber()         { return tfCardNumber.getText(); }
    public String getHolderName()         { return tfHolderName.getText(); }
    public String getCashTenderedText()   { return tfCashTendered.getText(); }

    public Button getLoadButton()         { return btLoadBooking; }
    public Button getPayButton()          { return btPay; }
    public Button getCancelRefundButton() { return btCancelRefund; }
    public Button getBackBookingButton()  { return btBackBooking; }
    public Button getViewBookingsButton() { return btViewBookings; }
}
