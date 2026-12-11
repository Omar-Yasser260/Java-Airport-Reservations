package javaproject;

import java.time.format.DateTimeFormatter;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * FlightListPane - the left card of the window (Person 5).
 * It extends BorderPane: search boxes on top, the flight list in the
 * center, the Sort / Show all buttons at the bottom.
 *
 * This pane only DRAWS things. It does not know the ReservationSystem.
 * The handlers (SearchHandler, SortHandler, ...) do the work and then
 * call showFlights() to display the result.
 */
public class FlightListPane extends BorderPane {

    // Change this one word if your group uses another currency.
    private static final String CURRENCY = "USD";

    // The names that Person 2's seat classes return from getSeatClass().
    private static final String ECONOMY = "Economy";
    private static final String BUSINESS = "Business";
    private static final String FIRST = "First Class";

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM HH:mm");

    // One row of the table: flight, from, to, departs, 3 prices.
    private static final String ROW_FORMAT = "%-7.7s %-9.9s %-9.9s %-11s %8s %8s %8s\n";

    private TextArea taFlights;
    private TextField tfFrom;
    private TextField tfTo;
    private Button btSearch;
    private Button btSort;
    private Button btShowAll;

    public FlightListPane() {
        getStyleClass().add("card");

        // ----- top: title and search row -----
        Label title = new Label("Available flights");
        title.getStyleClass().add("card-title");

        tfFrom = new TextField();
        tfFrom.setPromptText("From");
        tfTo = new TextField();
        tfTo.setPromptText("To");
        btSearch = new Button("Search");
        btSearch.getStyleClass().add("button-blue");

        HBox searchRow = new HBox(8);
        searchRow.getChildren().addAll(tfFrom, tfTo, btSearch);
        HBox.setHgrow(tfFrom, Priority.ALWAYS);
        HBox.setHgrow(tfTo, Priority.ALWAYS);

        VBox top = new VBox(10);
        top.getChildren().addAll(title, searchRow);
        BorderPane.setMargin(top, new Insets(0, 0, 10, 0));
        setTop(top);

        // ----- center: the flight list -----
        taFlights = new TextArea();
        taFlights.setEditable(false);
        taFlights.getStyleClass().add("flight-text");
        setCenter(taFlights);

        // ----- bottom: note and buttons -----
        Label note = new Label("Price for each seat class, in " + CURRENCY);
        note.getStyleClass().add("note");

        btSort = new Button("Sort by departure");
        btSort.getStyleClass().add("button-blue");
        btShowAll = new Button("Show all");
        btShowAll.getStyleClass().add("button-soft");

        HBox buttonRow = new HBox(8);
        buttonRow.getChildren().addAll(btSort, btShowAll);

        VBox bottom = new VBox(10);
        bottom.getChildren().addAll(note, buttonRow);
        BorderPane.setMargin(bottom, new Insets(10, 0, 0, 0));
        setBottom(bottom);
    }

    /** Writes the flights into the text area, one flight per line. */
    public void showFlights(Flight[] flights) {
        if (flights == null || flights.length == 0) {
            taFlights.setText("No flights found.");
            return;
        }

        String text = String.format(ROW_FORMAT,
                "FLIGHT", "FROM", "TO", "DEPARTS", "ECO", "BUS", "FIRST");

        for (int i = 0; i < flights.length; i++) {
            Flight f = flights[i];
            if (f == null) {
                continue;                       // skip empty array slots
            }
            String departs = "-";
            if (f.getDeparture() != null) {
                departs = f.getDeparture().format(TIME_FORMAT);
            }
            text = text + String.format(ROW_FORMAT,
                    f.getFlightNumber(), f.getOrigin(), f.getDestination(), departs,
                    priceText(f, ECONOMY), priceText(f, BUSINESS), priceText(f, FIRST));
        }
        taFlights.setText(text);
    }

    /** Shows a plain message instead of the flight list. */
    public void showMessage(String msg) {
        taFlights.setText(msg);
    }

    /**
     * Price of this flight for one seat class.
     * We take the first seat of that class and ask the flight for its price.
     * Each flight type calculates it in its own way (polymorphism).
     */
    private String priceText(Flight flight, String seatClass) {
        Seat[] seats = flight.getSeats();
        for (int i = 0; i < seats.length; i++) {
            if (seats[i] != null && seats[i].getSeatClass().equals(seatClass)) {
                return String.format("%.2f", flight.calculatePrice(seats[i]));
            }
        }
        return "-";                             // this flight has no seat of that class
    }

    public void clearSearch() {
        tfFrom.setText("");
        tfTo.setText("");
    }

    public String getFrom()          { return tfFrom.getText(); }
    public String getTo()            { return tfTo.getText(); }
    public Button getSearchButton()  { return btSearch; }
    public Button getSortButton()    { return btSort; }
    public Button getShowAllButton() { return btShowAll; }
}
