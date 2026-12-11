package javaproject;

import java.time.LocalDateTime;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Page 4: Add a new Flight (Domestic / International / Charter), Airline,
 * Passenger, or Booking Agent, and view them all in one summary box.
 */
public class ManagePage extends GridPane {

    private ReservationSystem system;
    private AirlineApp app;

    private ComboBox<String> cbType = new ComboBox<>();
    private TextField tfFlightNo = new TextField();
    private TextField tfOrigin = new TextField();
    private TextField tfDest = new TextField();
    private TextField tfPrice = new TextField("150");

    private TextField tfAirlineName = new TextField();
    private TextField tfAirlineCode = new TextField();

    private TextField tfAgentName = new TextField();
    private TextField tfAgentCode = new TextField();

    private Label lblStatus = new Label("");
    private TextArea taSummary = new TextArea();

    public ManagePage(ReservationSystem system, AirlineApp app) {
        this.system = system;
        this.app = app;

        setHgap(10);
        setVgap(8);
        setPadding(new Insets(15));

        cbType.getItems().addAll("Domestic", "International", "Charter");
        cbType.setValue("Domestic");

        tfFlightNo.setPromptText("e.g. MS777");
        tfOrigin.setPromptText("e.g. Cairo");
        tfDest.setPromptText("e.g. Madrid");
        tfAirlineName.setPromptText("e.g. Qatar Airways");
        tfAirlineCode.setPromptText("e.g. QR");
        tfAgentName.setPromptText("Agent name");
        tfAgentCode.setPromptText("e.g. AGT-02");

        Button btAddFlight = new Button("Add Flight");
        btAddFlight.setOnAction(new AddFlightHandler());

        Button btAddAirline = new Button("Add Airline");
        btAddAirline.setOnAction(new AddAirlineHandler());

        Button btAddAgent = new Button("Add Agent");
        btAddAgent.setOnAction(new AddAgentHandler());

        Button btBack = new Button("<- View Flights");
        btBack.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                app.showFlightsPage();
            }
        });

        add(new Label("Add New Flight"), 0, 0);
        add(new HBox(8, cbType, tfFlightNo, tfOrigin, tfDest, tfPrice, btAddFlight, btBack), 0, 1);

        add(new Label("Add Airline & Booking Agent"), 0, 2);
        add(new HBox(8, tfAirlineName, tfAirlineCode, btAddAirline, tfAgentName, tfAgentCode, btAddAgent), 0, 3);

        add(lblStatus, 0, 4);

        taSummary.setEditable(false);
        taSummary.setPrefSize(850, 340);
        taSummary.setStyle("-fx-font-family: Consolas;");
        add(taSummary, 0, 5);
    }

    public void refreshSummary() {
        String text = "=== AIRLINES & FLEET ===\n";
        Airline[] airlines = system.getAirlines();
        for (int i = 0; i < airlines.length; i++) {
            text += "- " + airlines[i] + " | Aircraft: " + airlines[i].getFleet().length
                    + " | Flights: " + airlines[i].getFlights().length + "\n";
        }

        text += "\n=== PEOPLE (Polymorphism: Person.getRole()) ===\n";
        Passenger[] passengers = system.getPassengers();
        for (int i = 0; i < passengers.length; i++) {
            text += "- [" + passengers[i].getRole() + "] " + passengers[i].getName()
                    + " (Passport: " + passengers[i].getPassportNumber()
                    + ", Bookings: " + passengers[i].getBookings().length + ")\n";
        }
        Agent[] agents = system.getAgents();
        for (int i = 0; i < agents.length; i++) {
            text += "- [" + agents[i].getRole() + "] " + agents[i].getName()
                    + " (Code: " + agents[i].getEmployeeCode() + ")\n";
        }
        taSummary.setText(text);
    }

    class AddFlightHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            try {
                String no = tfFlightNo.getText().trim();
                String from = tfOrigin.getText().trim();
                String to = tfDest.getText().trim();
                double price = Double.parseDouble(tfPrice.getText().trim());
                if (no.isEmpty() || from.isEmpty() || to.isEmpty()) {
                    lblStatus.setText("Error: Fill in flight #, origin, and destination.");
                    return;
                }
                LocalDateTime dep = LocalDateTime.of(2026, 12, 20, 12, 0);
                Seat[] seats = SampleData.makeSeats();
                Flight f;
                if (cbType.getValue().equals("Domestic")) {
                    f = new DomesticFlight(no, from, to, dep, price, seats, 15.0);
                } else if (cbType.getValue().equals("International")) {
                    f = new InternationalFlight(no, from, to, dep, price, seats, true, 40.0);
                } else {
                    f = new CharterFlight(no, from, to, dep, price, seats, "VIP Client", 2400.0);
                }
                system.addFlight(f);
                lblStatus.setText("Added " + cbType.getValue() + " flight " + no + "!");
                tfFlightNo.clear();
                refreshSummary();
            } catch (NumberFormatException ex) {
                lblStatus.setText("Error: Price must be a number.");
            }
        }
    }

    class AddAirlineHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            String name = tfAirlineName.getText().trim();
            String code = tfAirlineCode.getText().trim();
            if (name.isEmpty() || code.isEmpty()) {
                lblStatus.setText("Error: Enter airline name and code.");
                return;
            }
            system.addAirline(new Airline(name, code));
            lblStatus.setText("Added airline " + name + " (" + code + ").");
            tfAirlineName.clear();
            tfAirlineCode.clear();
            refreshSummary();
        }
    }

    class AddAgentHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent e) {
            String name = tfAgentName.getText().trim();
            String code = tfAgentCode.getText().trim();
            if (name.isEmpty() || code.isEmpty()) {
                lblStatus.setText("Error: Enter agent name and code.");
                return;
            }
            system.addAgent(new Agent(name, "", "", code));
            lblStatus.setText("Added booking agent " + name + " (" + code + ").");
            tfAgentName.clear();
            tfAgentCode.clear();
            refreshSummary();
        }
    }
}
