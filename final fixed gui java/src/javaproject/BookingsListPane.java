package javaproject;

import java.time.format.DateTimeFormatter;
import java.util.function.IntConsumer;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * BookingsListPane - Page 4: View all bookings with live stats and filters,
 * redirect any unpaid booking straight to the Payment page, or cancel & refund.
 */
public class BookingsListPane extends BorderPane {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final String ROW_FORMAT =
            "%-5s %-10s %-16.16s %-7s %-6s %-12.12s %9s %-14s %-11s\n";

    private ReservationSystem system;
    private IntConsumer onPayRequested;
    private Runnable onNewBookingRequested;
    private Runnable onDataChanged;

    private Label lblStatTotal;
    private Label lblStatConfirmed;
    private Label lblStatPaid;
    private Label lblStatCancelled;

    private String currentFilter = "ALL";
    private TextArea taBookings;
    private ComboBox<String> cbSelectBooking;
    private Booking[] shownBookings = new Booking[0];
    private Label lblMessage;

    public BookingsListPane(ReservationSystem system) {
        this.system = system;

        // ---- KPI strip ----
        lblStatTotal = new Label("0");
        lblStatConfirmed = new Label("0");
        lblStatPaid = new Label("0");
        lblStatCancelled = new Label("0");

        HBox statsRow = new HBox(12,
                makeStatCard("Total Bookings", lblStatTotal),
                makeStatCard("Confirmed", lblStatConfirmed),
                makeStatCard("Paid", lblStatPaid),
                makeStatCard("Cancelled", lblStatCancelled));
        BorderPane.setMargin(statsRow, new Insets(0, 0, 12, 0));
        setTop(statsRow);

        // ---- Main card ----
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("All Bookings");
        title.getStyleClass().add("card-title");

        Button btAll = makeFilterButton("All", "ALL");
        Button btUnpaid = makeFilterButton("Unpaid", "UNPAID");
        Button btPaid = makeFilterButton("Paid", "PAID");
        Button btCancelled = makeFilterButton("Cancelled", "CANCELLED");

        Button btNew = new Button("+ Book New Flight");
        btNew.getStyleClass().add("button-green");
        btNew.setOnAction(e -> {
            if (onNewBookingRequested != null) onNewBookingRequested.run();
        });

        HBox filterBar = new HBox(8, btAll, btUnpaid, btPaid, btCancelled, btNew);

        taBookings = new TextArea();
        taBookings.setEditable(false);
        taBookings.getStyleClass().add("flight-text");
        VBox.setVgrow(taBookings, Priority.ALWAYS);

        // ---- Action row for selected booking ----
        cbSelectBooking = new ComboBox<>();
        cbSelectBooking.setPromptText("Select a booking...");
        cbSelectBooking.setPrefWidth(340);

        Button btPaySelected = new Button("Pay Selected ->");
        btPaySelected.getStyleClass().add("button-blue");
        btPaySelected.setOnAction(e -> paySelected());

        Button btCancelSelected = new Button("Cancel & Refund Selected");
        btCancelSelected.getStyleClass().add("button-red");
        btCancelSelected.setOnAction(e -> cancelSelected());

        HBox actionRow = new HBox(10, cbSelectBooking, btPaySelected, btCancelSelected);

        lblMessage = new Label();
        lblMessage.setWrapText(true);
        lblMessage.setMaxWidth(Double.MAX_VALUE);
        lblMessage.setVisible(false);
        lblMessage.setManaged(false);

        card.getChildren().addAll(title, filterBar, taBookings, actionRow, lblMessage);
        setCenter(card);
    }

    private VBox makeStatCard(String labelText, Label valueLabel) {
        valueLabel.getStyleClass().add("stat-value");
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("stat-label");
        VBox box = new VBox(2, valueLabel, lbl);
        box.getStyleClass().add("stat-card");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private Button makeFilterButton(String text, String filterCode) {
        Button b = new Button(text);
        b.getStyleClass().add("button-soft");
        b.setOnAction(e -> {
            currentFilter = filterCode;
            refresh();
        });
        return b;
    }

    public void setOnPayRequested(IntConsumer handler)        { this.onPayRequested = handler; }
    public void setOnNewBookingRequested(Runnable handler)    { this.onNewBookingRequested = handler; }
    public void setOnDataChanged(Runnable handler)            { this.onDataChanged = handler; }

    public void refresh() {
        Booking[] all = system.getBookings();
        int total = all.length;
        int confirmed = 0;
        int paid = 0;
        int cancelled = 0;

        for (int i = 0; i < all.length; i++) {
            Booking b = all[i];
            if (b == null) continue;
            if (Booking.CONFIRMED.equals(b.getStatus())) confirmed++;
            if (Booking.CANCELLED.equals(b.getStatus())) cancelled++;
            if (b.getPayment() != null && !b.getPayment().isRefunded()) paid++;
        }

        lblStatTotal.setText(String.valueOf(total));
        lblStatConfirmed.setText(String.valueOf(confirmed));
        lblStatPaid.setText(String.valueOf(paid));
        lblStatCancelled.setText(String.valueOf(cancelled));

        // Filter into a plain array (matching course array rule)
        int matchCount = 0;
        for (int i = 0; i < all.length; i++) {
            if (matchesFilter(all[i])) matchCount++;
        }
        shownBookings = new Booking[matchCount];
        int k = 0;
        for (int i = 0; i < all.length; i++) {
            if (matchesFilter(all[i])) {
                shownBookings[k++] = all[i];
            }
        }

        cbSelectBooking.getItems().clear();
        if (shownBookings.length == 0) {
            taBookings.setText("No bookings match filter: " + currentFilter
                    + ".\nBook a seat from the Flights or Book & Cancel page to see it here.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(ROW_FORMAT,
                "ID", "STATUS", "PASSENGER", "FLIGHT", "SEAT", "CLASS", "TOTAL", "PAYMENT", "BOOKED AT"));
        sb.append("-----------------------------------------------------------------------------------------------\n");

        for (int i = 0; i < shownBookings.length; i++) {
            Booking b = shownBookings[i];
            String payText = describePayment(b);
            sb.append(String.format(ROW_FORMAT,
                    "#" + b.getBookingId(),
                    b.getStatus(),
                    b.getPassenger().getName(),
                    b.getFlight().getFlightNumber(),
                    b.getSeat().getSeatNumber(),
                    b.getSeat().getSeatClass(),
                    "$" + String.format("%.2f", b.calculateTotal()),
                    payText,
                    b.getBookedAt().format(FMT)));

            cbSelectBooking.getItems().add("#" + b.getBookingId() + " - "
                    + b.getPassenger().getName() + " (" + b.getFlight().getFlightNumber()
                    + " " + b.getSeat().getSeatNumber() + ", " + payText + ")");
        }

        taBookings.setText(sb.toString());
        cbSelectBooking.getSelectionModel().selectLast();
    }

    private boolean matchesFilter(Booking b) {
        if (b == null) return false;
        if ("ALL".equals(currentFilter)) return true;
        if ("CANCELLED".equals(currentFilter)) return Booking.CANCELLED.equals(b.getStatus());
        boolean isPaid = b.getPayment() != null && !b.getPayment().isRefunded();
        if ("PAID".equals(currentFilter)) return isPaid;
        if ("UNPAID".equals(currentFilter)) return !isPaid && !Booking.CANCELLED.equals(b.getStatus());
        return true;
    }

    private String describePayment(Booking b) {
        Payment p = b.getPayment();
        if (p == null) return "UNPAID";
        if (p.isRefunded()) return "REFUNDED";
        return (p instanceof CreditCardPayment) ? "PAID (Card)" : "PAID (Cash)";
    }

    private void paySelected() {
        int idx = cbSelectBooking.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= shownBookings.length) {
            showError("Select a booking first.");
            return;
        }
        Booking b = shownBookings[idx];
        if (onPayRequested != null) {
            onPayRequested.accept(b.getBookingId());
        }
    }

    private void cancelSelected() {
        int idx = cbSelectBooking.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= shownBookings.length) {
            showError("Select a booking first.");
            return;
        }
        Booking b = shownBookings[idx];
        try {
            boolean hadPayment = b.getPayment() != null && !b.getPayment().isRefunded();
            system.cancelBooking(b.getBookingId());
            showMessage("Booking #" + b.getBookingId() + " cancelled. Seat "
                    + b.getSeat().getSeatNumber() + " is free again"
                    + (hadPayment ? " and payment was refunded." : "."));
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        } catch (AirlineException ex) {
            showError(ex.getMessage());
        }
    }

    private void showMessage(String msg) {
        lblMessage.getStyleClass().removeAll("message-ok", "message-error");
        lblMessage.getStyleClass().add("message-ok");
        lblMessage.setText(msg);
        lblMessage.setVisible(true);
        lblMessage.setManaged(true);
    }

    private void showError(String msg) {
        lblMessage.getStyleClass().removeAll("message-ok", "message-error");
        lblMessage.getStyleClass().add("message-error");
        lblMessage.setText(msg);
        lblMessage.setVisible(true);
        lblMessage.setManaged(true);
    }
}
