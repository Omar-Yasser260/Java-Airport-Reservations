package javaproject;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Page 1: View all flights, search by route, find by flight number, and sort by departure.
 */
public class FlightsPage extends VBox {

    private ReservationSystem system;
    private AirlineApp app;

    private TextField tfFrom = new TextField();
    private TextField tfTo = new TextField();
    private TextField tfFlightNo = new TextField();
    private TextArea taFlights = new TextArea();
    private Label lblStatus = new Label("Showing all flights.");

    public FlightsPage(ReservationSystem system, AirlineApp app) {
        this.system = system;
        this.app = app;

        setSpacing(10);
        setPadding(new Insets(15));

        tfFrom.setPromptText("From (e.g. Cairo)");
        tfTo.setPromptText("To (e.g. Dubai)");
        Button btSearch = new Button("Search Route");
        btSearch.setOnAction(new SearchHandler());

        tfFlightNo.setPromptText("Flight # (e.g. MS101)");
        Button btFind = new Button("Find by #");
        btFind.setOnAction(new FindHandler());

        Button btSort = new Button("Sort by Departure");
        btSort.setOnAction(new SortHandler());

        Button btShowAll = new Button("Show All");
        btShowAll.setOnAction(new ShowAllHandler());

        Button btGoBook = new Button("Book a Flight ->");
        btGoBook.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                app.showBookingPage();
            }
        });

        HBox row1 = new HBox(8, new Label("From:"), tfFrom, new Label("To:"), tfTo, btSearch);
        HBox row2 = new HBox(8, new Label("Find #:"), tfFlightNo, btFind, btSort, btShowAll, btGoBook);

        taFlights.setEditable(false);
        taFlights.setPrefHeight(420);
        taFlights.setStyle("-fx-font-family: Consolas;");

        getChildren().addAll(new Label("Available Flights (105 loaded)"), row1, row2, taFlights, lblStatus);
    }

    public void showFlights(Flight[] list) {
        if (list.length == 0) {
            taFlights.setText("No flights found.");
            lblStatus.setText("0 flights found.");
            return;
        }
        String text = "FLIGHT  | TYPE          | ROUTE                 | DEPARTS          | FREE  | ECO    | BUS    | FIRST\n";
        text += "--------------------------------------------------------------------------------------------------------\n";
        for (int i = 0; i < list.length; i++) {
            Flight f = list[i];
            String type = "Flight";
            if (f instanceof DomesticFlight) type = "Domestic";
            else if (f instanceof InternationalFlight) type = "International";
            else if (f instanceof CharterFlight) type = "Charter";

            double eco = f.calculatePrice(new EconomySeat("E1"));
            double bus = f.calculatePrice(new BusinessSeat("2A"));
            double fst = f.calculatePrice(new FirstClassSeat("1A"));

            text += String.format("%-7s | %-13s | %-21s | %-16s | %2d/%-2d | $%-5.0f | $%-5.0f | $%-5.0f\n",
                    f.getFlightNumber(), type, f.getOrigin() + " -> " + f.getDestination(),
                    f.getDeparture().toString(), f.getAvailableSeatCount(), f.getSeats().length,
                    eco, bus, fst);
        }
        taFlights.setText(text);
        lblStatus.setText("Showing " + list.length + " flight(s). Seats available: 1A, 1B, 2A, 2B, E1..E6");
    }

    // ---- Inner EventHandler classes (Chapter 15 style) ----

    class SearchHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            Flight[] results = system.searchFlights(tfFrom.getText().trim(), tfTo.getText().trim());
            showFlights(results);
        }
    }

    class FindHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            try {
                Flight f = system.findFlightByNumber(tfFlightNo.getText().trim());
                showFlights(new Flight[] { f });
                lblStatus.setText("Found flight " + f.getFlightNumber() + "!");
            } catch (FlightNotFoundException ex) {
                lblStatus.setText("Error: " + ex.getMessage());
            }
        }
    }

    class SortHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            system.sortFlights(); // calls SortUtil.sort(flights)
            showFlights(system.getFlights());
            lblStatus.setText("Sorted all flights by departure time using SortUtil.sort()!");
        }
    }

    class ShowAllHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            tfFrom.clear();
            tfTo.clear();
            tfFlightNo.clear();
            showFlights(system.getFlights());
        }
    }
}
