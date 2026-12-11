package javaproject;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/**
 * BookingPane - the right card of the window (Person 5).
 * It extends GridPane: labels in column 0, text fields in column 1.
 *
 *   Book a flight      name, passport, flight number, seat  + Book button
 *   Cancel a booking   booking number                       + Cancel button
 *   a message label at the bottom (green = ok, red = error)
 *
 * Like FlightListPane, it only draws. The handlers read the fields
 * with the getters and call showMessage() / showError().
 */
public class BookingPane extends GridPane {

    private TextField tfName;
    private TextField tfPassport;
    private TextField tfFlightNo;
    private TextField tfSeat;
    private TextField tfBookingId;
    private Button btBook;
    private Button btCancel;
    private Label lblMessage;

    public BookingPane() {
        getStyleClass().add("card");
        setHgap(10);
        setVgap(10);

        // column 0 = labels, column 1 = text fields (takes the free space)
        ColumnConstraints labelColumn = new ColumnConstraints();
        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        getColumnConstraints().addAll(labelColumn, fieldColumn);

        // ----- Book a flight -----
        Label bookTitle = new Label("Book a flight");
        bookTitle.getStyleClass().add("card-title");
        add(bookTitle, 0, 0, 2, 1);

        tfName = new TextField();
        tfName.setPromptText("Full name");
        tfPassport = new TextField();
        tfPassport.setPromptText("e.g. A1234567");
        tfFlightNo = new TextField();
        tfFlightNo.setPromptText("e.g. MS101");
        tfSeat = new TextField();
        tfSeat.setPromptText("e.g. E4");

        addField(1, "Passenger", tfName);
        addField(2, "Passport", tfPassport);
        addField(3, "Flight no.", tfFlightNo);
        addField(4, "Seat", tfSeat);

        btBook = new Button("Book");
        btBook.getStyleClass().add("button-green");
        btBook.setMaxWidth(Double.MAX_VALUE);
        add(btBook, 0, 5, 2, 1);

        // ----- Cancel a booking -----
        Label cancelTitle = new Label("Cancel a booking");
        cancelTitle.getStyleClass().add("card-title");
        GridPane.setMargin(cancelTitle, new Insets(14, 0, 0, 0));
        add(cancelTitle, 0, 6, 2, 1);

        tfBookingId = new TextField();
        tfBookingId.setPromptText("Number from the confirmation");
        addField(7, "Booking no.", tfBookingId);

        btCancel = new Button("Cancel booking");
        btCancel.getStyleClass().add("button-red");
        btCancel.setMaxWidth(Double.MAX_VALUE);
        add(btCancel, 0, 8, 2, 1);

        // ----- message label (hidden until there is something to say) -----
        lblMessage = new Label();
        lblMessage.setWrapText(true);
        lblMessage.setMaxWidth(Double.MAX_VALUE);
        lblMessage.setVisible(false);
        lblMessage.setManaged(false);
        GridPane.setMargin(lblMessage, new Insets(6, 0, 0, 0));
        add(lblMessage, 0, 9, 2, 1);
    }

    /** Adds one "label + text field" row. */
    private void addField(int row, String labelText, TextField field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        add(label, 0, row);
        add(field, 1, row);
    }

    /** Green message: something worked. */
    public void showMessage(String msg) {
        show(msg, "message-ok");
    }

    /** Red message: something went wrong. */
    public void showError(String msg) {
        show(msg, "message-error");
    }

    private void show(String msg, String styleClass) {
        lblMessage.getStyleClass().remove("message-ok");
        lblMessage.getStyleClass().remove("message-error");
        lblMessage.getStyleClass().add(styleClass);
        lblMessage.setText(msg);
        lblMessage.setManaged(true);
        lblMessage.setVisible(true);
    }

    public String getPassengerName()  { return tfName.getText(); }
    public String getPassport()       { return tfPassport.getText(); }
    public String getFlightNumber()   { return tfFlightNo.getText(); }
    public String getSeatNumber()     { return tfSeat.getText(); }
    public String getBookingIdText()  { return tfBookingId.getText(); }
    public Button getBookButton()     { return btBook; }
    public Button getCancelButton()   { return btCancel; }
}
