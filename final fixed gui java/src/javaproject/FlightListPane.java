package javaproject;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.function.BiConsumer;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * FlightListPane - Page 1: Browse, search, find by flight number, sort,
 * and inspect any flight's interactive visual seat map.
 * Clicking an available seat redirects directly to the Booking page.
 */
public class FlightListPane extends BorderPane {

    private static final String CURRENCY = "USD";
    private static final String ECONOMY = "Economy";
    private static final String BUSINESS = "Business";
    private static final String FIRST = "First Class";

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private static final String ROW_FORMAT =
            "%-7.7s %-5.5s %-10.10s %-10.10s %-11s %-6s %5s %8s %8s %8s\n";

    private TextArea taFlights;
    private TextField tfFrom;
    private TextField tfTo;
    private TextField tfFindNo;
    private Button btSearch;
    private Button btFind;
    private Button btSort;
    private Button btShowAll;
    private Label lblCount;
    private Label lblStatus;

    // Right side: flight detail + clickable visual seat map
    private ComboBox<String> cbFlightPicker;
    private Label lblFlightDetails;
    private FlowPane seatGrid;
    private Flight[] displayedFlights = new Flight[0];
    private BiConsumer<String, String> onSeatChosen;

    public FlightListPane() {
        setPadding(new Insets(0));

        // ================= LEFT CARD: FLIGHT TABLE & SEARCH =================
        VBox leftCard = new VBox(10);
        leftCard.getStyleClass().add("card");

        Label title = new Label("Available Flights");
        title.getStyleClass().add("card-title");

        lblCount = new Label("0 flights");
        lblCount.getStyleClass().add("note");

        HBox titleRow = new HBox(10, title, lblCount);
        titleRow.setStyle("-fx-alignment: center-left;");

        // Row 1: Route Search (From -> To)
        tfFrom = new TextField();
        tfFrom.setPromptText("From (e.g. Cairo)");
        tfTo = new TextField();
        tfTo.setPromptText("To (e.g. Dubai)");
        btSearch = new Button("Search Route");
        btSearch.getStyleClass().add("button-blue");

        HBox searchRow = new HBox(8, tfFrom, tfTo, btSearch);
        HBox.setHgrow(tfFrom, Priority.ALWAYS);
        HBox.setHgrow(tfTo, Priority.ALWAYS);

        // Row 2: Find by Flight Number + Sort + Show All
        tfFindNo = new TextField();
        tfFindNo.setPromptText("Find flight # (e.g. MS101)");
        btFind = new Button("Find #");
        btFind.getStyleClass().add("button-amber");

        btSort = new Button("Sort by departure");
        btSort.getStyleClass().add("button-blue");

        btShowAll = new Button("Show all");
        btShowAll.getStyleClass().add("button-soft");

        HBox actionRow = new HBox(8, tfFindNo, btFind, btSort, btShowAll);
        HBox.setHgrow(tfFindNo, Priority.ALWAYS);

        // Status banner (for FlightNotFoundException etc.)
        lblStatus = new Label();
        lblStatus.setWrapText(true);
        lblStatus.setMaxWidth(Double.MAX_VALUE);
        lblStatus.setVisible(false);
        lblStatus.setManaged(false);

        // Flight list TextArea
        taFlights = new TextArea();
        taFlights.setEditable(false);
        taFlights.getStyleClass().add("flight-text");
        VBox.setVgrow(taFlights, Priority.ALWAYS);

        Label note = new Label("Prices in " + CURRENCY
                + "  |  Types: DOM = Domestic, INT = International, CHR = Charter");
        note.getStyleClass().add("note");

        leftCard.getChildren().addAll(titleRow, searchRow, actionRow, lblStatus, taFlights, note);

        // ================= RIGHT CARD: INTERACTIVE SEAT MAP =================
        VBox rightCard = new VBox(10);
        rightCard.getStyleClass().add("card");
        rightCard.setPrefWidth(340);
        rightCard.setMinWidth(320);

        Label seatTitle = new Label("Flight Details & Seat Map");
        seatTitle.getStyleClass().add("card-title");

        Label pickLabel = new Label("Select a flight to inspect seats (click any free seat to book):");
        pickLabel.getStyleClass().add("note");
        pickLabel.setWrapText(true);

        cbFlightPicker = new ComboBox<>();
        cbFlightPicker.setMaxWidth(Double.MAX_VALUE);
        cbFlightPicker.setPromptText("Choose flight...");
        cbFlightPicker.setOnAction(e -> renderSelectedFlight());

        lblFlightDetails = new Label("Select a flight above.");
        lblFlightDetails.setWrapText(true);
        lblFlightDetails.getStyleClass().add("sub-card");
        lblFlightDetails.setMaxWidth(Double.MAX_VALUE);

        Label legend = new Label("Legend:  Gold = First  |  Blue = Business  |  Green = Economy  |  Red = Booked");
        legend.getStyleClass().add("note");
        legend.setWrapText(true);

        seatGrid = new FlowPane(8, 8);
        seatGrid.setPadding(new Insets(6));

        ScrollPane seatScroll = new ScrollPane(seatGrid);
        seatScroll.setFitToWidth(true);
        seatScroll.setStyle("-fx-background-color: transparent; -fx-background: #F8FAFD;");
        VBox.setVgrow(seatScroll, Priority.ALWAYS);

        rightCard.getChildren().addAll(seatTitle, pickLabel, cbFlightPicker, lblFlightDetails, legend, seatScroll);

        HBox layout = new HBox(16, leftCard, rightCard);
        HBox.setHgrow(leftCard, Priority.ALWAYS);
        setCenter(layout);
    }

    /** Registers callback triggered when a user clicks an available seat button. */
    public void setOnSeatChosen(BiConsumer<String, String> handler) {
        this.onSeatChosen = handler;
    }

    /** Writes flights into the table and updates the seat-map dropdown. */
    public void showFlights(Flight[] flights) {
        hideStatus();
        if (flights == null || flights.length == 0) {
            displayedFlights = new Flight[0];
            lblCount.setText("0 flights");
            taFlights.setText("No flights found.");
            cbFlightPicker.getItems().clear();
            lblFlightDetails.setText("No flight selected.");
            seatGrid.getChildren().clear();
            return;
        }

        displayedFlights = flights;
        String previousSelection = cbFlightPicker.getValue();

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(ROW_FORMAT,
                "FLIGHT", "TYPE", "FROM", "TO", "DEPARTS", "DUR", "FREE", "ECO", "BUS", "FIRST"));
        sb.append("--------------------------------------------------------------------------------------\n");

        int realCount = 0;
        cbFlightPicker.getItems().clear();

        for (int i = 0; i < flights.length; i++) {
            Flight f = flights[i];
            if (f == null) continue;
            realCount++;

            String departs = (f.getDeparture() != null) ? f.getDeparture().format(TIME_FORMAT) : "-";
            String durText = "-";
            if (f.getDeparture() != null && f.getArrival() != null) {
                Duration d = f.getDuration();
                durText = d.toHours() + "h" + String.format("%02d", d.toMinutesPart());
            }
            String freeText = f.getAvailableSeats().length + "/" + f.getSeats().length;

            sb.append(String.format(ROW_FORMAT,
                    f.getFlightNumber(), shortType(f), f.getOrigin(), f.getDestination(),
                    departs, durText, freeText,
                    priceText(f, ECONOMY), priceText(f, BUSINESS), priceText(f, FIRST)));

            cbFlightPicker.getItems().add(f.getFlightNumber() + " (" + f.getOrigin() + " -> " + f.getDestination() + ")");
        }

        lblCount.setText(realCount + " flight" + (realCount == 1 ? "" : "s"));
        taFlights.setText(sb.toString());

        if (previousSelection != null && cbFlightPicker.getItems().contains(previousSelection)) {
            cbFlightPicker.setValue(previousSelection);
        } else if (!cbFlightPicker.getItems().isEmpty()) {
            cbFlightPicker.getSelectionModel().selectFirst();
        }
        renderSelectedFlight();
    }

    /** Selects a specific flight in the seat map panel by flight number. */
    public void selectFlight(Flight flight) {
        if (flight == null) return;
        String label = flight.getFlightNumber() + " (" + flight.getOrigin() + " -> " + flight.getDestination() + ")";
        if (cbFlightPicker.getItems().contains(label)) {
            cbFlightPicker.setValue(label);
            renderSelectedFlight();
        }
    }

    /** Draws flight metadata and interactive seat buttons for the selected flight. */
    private void renderSelectedFlight() {
        int idx = cbFlightPicker.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= displayedFlights.length || displayedFlights[idx] == null) {
            return;
        }
        Flight f = displayedFlights[idx];

        StringBuilder info = new StringBuilder();
        info.append(f.getFlightNumber()).append("  |  ")
            .append(f.getOrigin()).append(" -> ").append(f.getDestination()).append("\n");
        if (f.getDeparture() != null && f.getArrival() != null) {
            Duration d = f.getDuration();
            info.append("Departs: ").append(f.getDeparture().format(TIME_FORMAT))
                .append("  |  Duration: ").append(d.toHours()).append("h ").append(d.toMinutesPart()).append("m\n");
        }
        if (f.getAircraft() != null) {
            info.append("Aircraft: ").append(f.getAircraft().toString()).append("\n");
        }
        if (f instanceof DomesticFlight) {
            DomesticFlight df = (DomesticFlight) f;
            info.append("Type: Domestic  |  Tax: $").append(String.format("%.2f", df.getDomesticTax())).append("\n");
        } else if (f instanceof InternationalFlight) {
            InternationalFlight inf = (InternationalFlight) f;
            info.append("Type: International  |  Visa: ").append(inf.isVisaRequired() ? "Required" : "Not required")
                .append("  |  Customs: $").append(String.format("%.2f", inf.getCustomsFee())).append("\n");
        } else if (f instanceof CharterFlight) {
            CharterFlight cf = (CharterFlight) f;
            info.append("Type: Charter (").append(cf.getClientName())
                .append(")  |  Fee: $").append(String.format("%.2f", cf.getCharterFee())).append("\n");
        }
        info.append("Available seats: ").append(f.getAvailableSeats().length)
            .append(" / ").append(f.getSeats().length);

        lblFlightDetails.setText(info.toString());

        seatGrid.getChildren().clear();
        Seat[] seats = f.getSeats();
        for (int i = 0; i < seats.length; i++) {
            Seat s = seats[i];
            if (s == null) continue;

            double price = f.calculatePrice(s);
            String extra = "";
            if (s instanceof FirstClassSeat && ((FirstClassSeat) s).hasPrivateSuite()) {
                extra = " (Suite)";
            } else if (s instanceof BusinessSeat && ((BusinessSeat) s).hasLoungeAccess()) {
                extra = " (Lounge)";
            }

            Button btn = new Button(s.getSeatNumber() + "\n$" + String.format("%.0f", price));
            btn.setPrefWidth(72);
            btn.setTooltip(new Tooltip(s.getSeatClass() + " seat " + s.getSeatNumber()
                    + extra + " - $" + String.format("%.2f", price)
                    + (s.isBooked() ? " [BOOKED]" : " [Click to book]")));

            if (s.isBooked()) {
                btn.getStyleClass().add("seat-booked");
                btn.setDisable(true);
            } else {
                if (FIRST.equals(s.getSeatClass())) {
                    btn.getStyleClass().add("seat-first");
                } else if (BUSINESS.equals(s.getSeatClass())) {
                    btn.getStyleClass().add("seat-business");
                } else {
                    btn.getStyleClass().add("seat-economy");
                }
                final String flightNo = f.getFlightNumber();
                final String seatNo = s.getSeatNumber();
                btn.setOnAction(ev -> {
                    if (onSeatChosen != null) {
                        onSeatChosen.accept(flightNo, seatNo);
                    }
                });
            }
            seatGrid.getChildren().add(btn);
        }
    }

    public void showMessage(String msg) {
        taFlights.setText(msg);
    }

    public void showOkStatus(String msg) {
        lblStatus.getStyleClass().removeAll("message-ok", "message-error");
        lblStatus.getStyleClass().add("message-ok");
        lblStatus.setText(msg);
        lblStatus.setVisible(true);
        lblStatus.setManaged(true);
    }

    public void showErrorStatus(String msg) {
        lblStatus.getStyleClass().removeAll("message-ok", "message-error");
        lblStatus.getStyleClass().add("message-error");
        lblStatus.setText(msg);
        lblStatus.setVisible(true);
        lblStatus.setManaged(true);
    }

    public void hideStatus() {
        lblStatus.setVisible(false);
        lblStatus.setManaged(false);
    }

    private String shortType(Flight f) {
        if (f instanceof DomesticFlight) return "DOM";
        if (f instanceof InternationalFlight) return "INT";
        if (f instanceof CharterFlight) return "CHR";
        return "FLT";
    }

    private String priceText(Flight flight, String seatClass) {
        Seat[] seats = flight.getSeats();
        for (int i = 0; i < seats.length; i++) {
            if (seats[i] != null && seats[i].getSeatClass().equals(seatClass)) {
                return String.format("%.2f", flight.calculatePrice(seats[i]));
            }
        }
        return "-";
    }

    public void clearSearch() {
        tfFrom.setText("");
        tfTo.setText("");
        tfFindNo.setText("");
        hideStatus();
    }

    public String getFrom()          { return tfFrom.getText(); }
    public String getTo()            { return tfTo.getText(); }
    public String getFindFlightNo()  { return tfFindNo.getText(); }
    public Button getSearchButton()  { return btSearch; }
    public Button getFindButton()    { return btFind; }
    public Button getSortButton()    { return btSort; }
    public Button getShowAllButton() { return btShowAll; }
}
