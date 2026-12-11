package javaproject;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * BookingPane - Page 2: Book a flight (redirects straight to Payment on success),
 * cancel & refund a booking, and run the 5-thread concurrent booking race test.
 * Extends GridPane as required by the project brief.
 */
public class BookingPane extends GridPane {

    private ComboBox<String> cbPassengerPicker;
    private Passenger[] knownPassengers = new Passenger[0];

    private TextField tfName;
    private TextField tfEmail;
    private TextField tfPhone;
    private TextField tfPassport;
    private TextField tfNationality;
    private TextField tfFlightNo;
    private TextField tfSeat;
    private TextField tfBookingId;

    private Button btBook;
    private Button btRaceTest;
    private Button btCancel;
    private Button btBackFlights;
    private Button btGoPayment;

    private Label lblMessage;
    private TextArea taRaceLog;

    public BookingPane() {
        setHgap(16);
        setVgap(12);

        ColumnConstraints leftCol = new ColumnConstraints();
        leftCol.setPercentWidth(56);
        ColumnConstraints rightCol = new ColumnConstraints();
        rightCol.setPercentWidth(44);
        getColumnConstraints().addAll(leftCol, rightCol);

        // ================= LEFT CARD: BOOK A FLIGHT =================
        GridPane bookCard = new GridPane();
        bookCard.getStyleClass().add("card");
        bookCard.setHgap(10);
        bookCard.setVgap(10);

        ColumnConstraints lblCol = new ColumnConstraints();
        lblCol.setMinWidth(105);
        ColumnConstraints fldCol = new ColumnConstraints();
        fldCol.setHgrow(Priority.ALWAYS);
        bookCard.getColumnConstraints().addAll(lblCol, fldCol);

        Label bookTitle = new Label("Book a Flight");
        bookTitle.getStyleClass().add("card-title");
        bookCard.add(bookTitle, 0, 0, 2, 1);

        Label pickLbl = new Label("Quick fill");
        pickLbl.getStyleClass().add("field-label");
        cbPassengerPicker = new ComboBox<>();
        cbPassengerPicker.setMaxWidth(Double.MAX_VALUE);
        cbPassengerPicker.setPromptText("Choose existing passenger (or type new below)");
        cbPassengerPicker.setOnAction(e -> fillSelectedPassenger());
        bookCard.add(pickLbl, 0, 1);
        bookCard.add(cbPassengerPicker, 1, 1);

        tfName = new TextField();
        tfName.setPromptText("Full name");
        tfEmail = new TextField();
        tfEmail.setPromptText("email@example.com");
        tfPhone = new TextField();
        tfPhone.setPromptText("e.g. 0101000001");
        tfPassport = new TextField();
        tfPassport.setPromptText("e.g. A1234567");
        tfNationality = new TextField();
        tfNationality.setPromptText("e.g. Egyptian");
        tfFlightNo = new TextField();
        tfFlightNo.setPromptText("e.g. MS101");
        tfSeat = new TextField();
        tfSeat.setPromptText("e.g. 1A, 2A, E1");

        addField(bookCard, 2, "Passenger", tfName);
        addField(bookCard, 3, "Email", tfEmail);
        addField(bookCard, 4, "Phone", tfPhone);
        addField(bookCard, 5, "Passport", tfPassport);
        addField(bookCard, 6, "Nationality", tfNationality);
        addField(bookCard, 7, "Flight no.", tfFlightNo);
        addField(bookCard, 8, "Seat", tfSeat);

        btBook = new Button("Book & Go to Payment ->");
        btBook.getStyleClass().add("button-green");
        btBook.setMaxWidth(Double.MAX_VALUE);

        btRaceTest = new Button("Test 5-Thread Race on This Seat");
        btRaceTest.getStyleClass().add("button-amber");
        btRaceTest.setMaxWidth(Double.MAX_VALUE);

        HBox navButtons = new HBox(8);
        btBackFlights = new Button("<- Back to Flights");
        btBackFlights.getStyleClass().add("button-soft");
        btGoPayment = new Button("Go to Payment ->");
        btGoPayment.getStyleClass().add("button-blue");
        navButtons.getChildren().addAll(btBackFlights, btGoPayment);

        bookCard.add(btBook, 0, 9, 2, 1);
        bookCard.add(btRaceTest, 0, 10, 2, 1);
        bookCard.add(navButtons, 0, 11, 2, 1);

        lblMessage = new Label();
        lblMessage.setWrapText(true);
        lblMessage.setMaxWidth(Double.MAX_VALUE);
        lblMessage.setVisible(false);
        lblMessage.setManaged(false);
        GridPane.setMargin(lblMessage, new Insets(4, 0, 0, 0));
        bookCard.add(lblMessage, 0, 12, 2, 1);

        // ================= RIGHT COLUMN: CANCEL + CONCURRENCY LOG =================
        VBox rightColBox = new VBox(14);

        // Card A: Cancel Booking
        GridPane cancelCard = new GridPane();
        cancelCard.getStyleClass().add("card");
        cancelCard.setHgap(10);
        cancelCard.setVgap(10);
        ColumnConstraints cLbl = new ColumnConstraints();
        cLbl.setMinWidth(95);
        ColumnConstraints cFld = new ColumnConstraints();
        cFld.setHgrow(Priority.ALWAYS);
        cancelCard.getColumnConstraints().addAll(cLbl, cFld);

        Label cancelTitle = new Label("Cancel & Refund a Booking");
        cancelTitle.getStyleClass().add("card-title");
        cancelCard.add(cancelTitle, 0, 0, 2, 1);

        Label cancelNote = new Label("Cancelling frees the seat and automatically refunds any payment.");
        cancelNote.getStyleClass().add("note");
        cancelNote.setWrapText(true);
        cancelCard.add(cancelNote, 0, 1, 2, 1);

        tfBookingId = new TextField();
        tfBookingId.setPromptText("Booking ID (e.g. 1)");
        addField(cancelCard, 2, "Booking ID", tfBookingId);

        btCancel = new Button("Cancel & Refund Booking");
        btCancel.getStyleClass().add("button-red");
        btCancel.setMaxWidth(Double.MAX_VALUE);
        cancelCard.add(btCancel, 0, 3, 2, 1);

        // Card B: Multi-threaded Race Log (BookingTask + ExecutorService)
        VBox raceCard = new VBox(8);
        raceCard.getStyleClass().add("card");
        VBox.setVgrow(raceCard, Priority.ALWAYS);

        Label raceTitle = new Label("Thread-Safety Live Log");
        raceTitle.getStyleClass().add("card-title");
        Label raceNote = new Label("Uses Person 2's BookingTask + synchronized Seat.book() across 5 threads.");
        raceNote.getStyleClass().add("note");
        raceNote.setWrapText(true);

        taRaceLog = new TextArea();
        taRaceLog.setEditable(false);
        taRaceLog.setPromptText("Click 'Test 5-Thread Race on This Seat' to watch 5 passengers race for the same seat...");
        taRaceLog.getStyleClass().add("flight-text");
        VBox.setVgrow(taRaceLog, Priority.ALWAYS);

        raceCard.getChildren().addAll(raceTitle, raceNote, taRaceLog);

        rightColBox.getChildren().addAll(cancelCard, raceCard);

        add(bookCard, 0, 0);
        add(rightColBox, 1, 0);
        GridPane.setVgrow(bookCard, Priority.ALWAYS);
        GridPane.setVgrow(rightColBox, Priority.ALWAYS);
    }

    private void addField(GridPane grid, int row, String labelText, TextField field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        grid.add(label, 0, row);
        grid.add(field, 1, row);
    }

    /** Refreshes the existing-passenger quick-fill dropdown. */
    public void refreshPassengers(Passenger[] passengers) {
        knownPassengers = (passengers == null) ? new Passenger[0] : passengers;
        cbPassengerPicker.getItems().clear();
        for (int i = 0; i < knownPassengers.length; i++) {
            Passenger p = knownPassengers[i];
            if (p != null) {
                cbPassengerPicker.getItems().add(p.getName() + " (" + p.getPassportNumber() + ")");
            }
        }
    }

    private void fillSelectedPassenger() {
        int idx = cbPassengerPicker.getSelectionModel().getSelectedIndex();
        if (idx >= 0 && idx < knownPassengers.length && knownPassengers[idx] != null) {
            Passenger p = knownPassengers[idx];
            tfName.setText(p.getName());
            tfEmail.setText(p.getEmail());
            tfPhone.setText(p.getPhone());
            tfPassport.setText(p.getPassportNumber());
            tfNationality.setText(p.getNationality());
        }
    }

    /** Pre-fills Flight # and Seat # when redirected from the Flights seat map. */
    public void prefillFlightAndSeat(String flightNo, String seatNo) {
        tfFlightNo.setText(flightNo);
        tfSeat.setText(seatNo);
        showMessage("Selected flight " + flightNo + ", seat " + seatNo + ". Choose or enter passenger details and click Book.");
    }

    public void clearRaceLog(String header) {
        taRaceLog.setText(header + "\n");
    }

    public void appendRaceLog(String line) {
        taRaceLog.appendText(line + "\n");
    }

    public void showMessage(String msg) {
        show(msg, "message-ok");
    }

    public void showError(String msg) {
        show(msg, "message-error");
    }

    private void show(String msg, String styleClass) {
        lblMessage.getStyleClass().removeAll("message-ok", "message-error");
        lblMessage.getStyleClass().add(styleClass);
        lblMessage.setText(msg);
        lblMessage.setManaged(true);
        lblMessage.setVisible(true);
    }

    public String getPassengerName()    { return tfName.getText(); }
    public String getEmail()            { return tfEmail.getText(); }
    public String getPhone()            { return tfPhone.getText(); }
    public String getPassport()         { return tfPassport.getText(); }
    public String getNationality()      { return tfNationality.getText(); }
    public String getFlightNumber()     { return tfFlightNo.getText(); }
    public String getSeatNumber()       { return tfSeat.getText(); }
    public String getBookingIdText()    { return tfBookingId.getText(); }

    public Button getBookButton()       { return btBook; }
    public Button getRaceTestButton()   { return btRaceTest; }
    public Button getCancelButton()     { return btCancel; }
    public Button getBackFlightsButton(){ return btBackFlights; }
    public Button getGoPaymentButton()  { return btGoPayment; }
}
