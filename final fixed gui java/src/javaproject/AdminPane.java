package javaproject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * AdminPane - Page 5: Full management for every remaining domain function:
 *   Tab 1: Airlines & Aircraft Fleet (Airline, Aircraft)
 *   Tab 2: Add New Flight (DomesticFlight, InternationalFlight, CharterFlight)
 *   Tab 3: Passengers & Booking Agents (Person, Passenger, Agent + booking history)
 */
public class AdminPane extends BorderPane {

    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ReservationSystem system;
    private Runnable onDataChanged;
    private Runnable onViewFlightsRequested;

    // Tab 1: Airlines & Fleet
    private TextField tfAirlineName;
    private TextField tfAirlineCode;
    private ComboBox<String> cbFleetAirline;
    private TextField tfAircraftModel;
    private TextField tfAircraftCap;
    private TextArea taAirlinesOverview;
    private Label lblAirlineMsg;

    // Tab 2: Add Flight
    private ComboBox<String> cbFlightType;
    private ComboBox<String> cbFlightAirline;
    private ComboBox<String> cbFlightAircraft;
    private TextField tfFlightNo;
    private TextField tfOrigin;
    private TextField tfDestination;
    private TextField tfDeparture;
    private TextField tfArrival;
    private TextField tfBasePrice;
    private TextField tfFirstSeats;
    private TextField tfBusSeats;
    private TextField tfEcoSeats;
    // Subclass-specific inputs
    private Label lblExtra1;
    private TextField tfExtra1;
    private Label lblExtra2;
    private TextField tfExtra2;
    private CheckBox chkVisa;
    private Label lblFlightMsg;

    // Tab 3: Passengers & Agents
    private TextField tfPName;
    private TextField tfPEmail;
    private TextField tfPPhone;
    private TextField tfPPassport;
    private TextField tfPNationality;
    private TextField tfAName;
    private TextField tfAEmail;
    private TextField tfAPhone;
    private TextField tfACode;
    private TextArea taPeopleList;
    private ComboBox<String> cbHistoryPassenger;
    private TextArea taPassengerHistory;
    private Label lblPeopleMsg;

    public AdminPane(ReservationSystem system) {
        this.system = system;

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabAirlines = new Tab("Airlines & Fleet", buildAirlinesTab());
        Tab tabAddFlight = new Tab("Add New Flight", buildAddFlightTab());
        Tab tabPeople = new Tab("Passengers & Agents", buildPeopleTab());

        tabs.getTabs().addAll(tabAirlines, tabAddFlight, tabPeople);
        setCenter(tabs);
    }

    public void setOnDataChanged(Runnable handler)          { this.onDataChanged = handler; }
    public void setOnViewFlightsRequested(Runnable handler) { this.onViewFlightsRequested = handler; }

    // ================= TAB 1: AIRLINES & AIRCRAFT =================
    private HBox buildAirlinesTab() {
        VBox forms = new VBox(12);
        forms.setPrefWidth(370);

        // Card 1: Add Airline
        GridPane airlineCard = makeFormCard("Add Airline");
        tfAirlineName = new TextField();
        tfAirlineName.setPromptText("e.g. Qatar Airways");
        tfAirlineCode = new TextField();
        tfAirlineCode.setPromptText("e.g. QR");
        addRow(airlineCard, 1, "Airline name", tfAirlineName);
        addRow(airlineCard, 2, "IATA code", tfAirlineCode);
        Button btAddAirline = new Button("Add Airline");
        btAddAirline.getStyleClass().add("button-green");
        btAddAirline.setMaxWidth(Double.MAX_VALUE);
        btAddAirline.setOnAction(e -> handleAddAirline());
        airlineCard.add(btAddAirline, 0, 3, 2, 1);

        // Card 2: Add Aircraft to Airline
        GridPane fleetCard = makeFormCard("Add Aircraft to Fleet");
        cbFleetAirline = new ComboBox<>();
        cbFleetAirline.setMaxWidth(Double.MAX_VALUE);
        tfAircraftModel = new TextField();
        tfAircraftModel.setPromptText("e.g. Boeing 777-300ER");
        tfAircraftCap = new TextField();
        tfAircraftCap.setPromptText("e.g. 350");
        Label lAl = new Label("Airline");
        lAl.getStyleClass().add("field-label");
        fleetCard.add(lAl, 0, 1);
        fleetCard.add(cbFleetAirline, 1, 1);
        addRow(fleetCard, 2, "Model", tfAircraftModel);
        addRow(fleetCard, 3, "Capacity", tfAircraftCap);
        Button btAddPlane = new Button("Add Aircraft");
        btAddPlane.getStyleClass().add("button-blue");
        btAddPlane.setMaxWidth(Double.MAX_VALUE);
        btAddPlane.setOnAction(e -> handleAddAircraft());
        fleetCard.add(btAddPlane, 0, 4, 2, 1);

        lblAirlineMsg = makeMsgLabel();
        forms.getChildren().addAll(airlineCard, fleetCard, lblAirlineMsg);

        // Right card: overview
        VBox overviewCard = new VBox(10);
        overviewCard.getStyleClass().add("card");
        Label ovTitle = new Label("Airlines, Fleets & Flights");
        ovTitle.getStyleClass().add("card-title");
        taAirlinesOverview = new TextArea();
        taAirlinesOverview.setEditable(false);
        taAirlinesOverview.getStyleClass().add("flight-text");
        VBox.setVgrow(taAirlinesOverview, Priority.ALWAYS);
        overviewCard.getChildren().addAll(ovTitle, taAirlinesOverview);

        HBox box = new HBox(16, forms, overviewCard);
        box.setPadding(new Insets(12, 0, 0, 0));
        HBox.setHgrow(overviewCard, Priority.ALWAYS);
        return box;
    }

    // ================= TAB 2: ADD NEW FLIGHT =================
    private VBox buildAddFlightTab() {
        GridPane card = makeFormCard("Create a New Flight (Domestic / International / Charter)");
        card.setHgap(12);
        card.setVgap(10);

        cbFlightType = new ComboBox<>();
        cbFlightType.getItems().addAll("DomesticFlight", "InternationalFlight", "CharterFlight");
        cbFlightType.setValue("DomesticFlight");
        cbFlightType.setMaxWidth(Double.MAX_VALUE);
        cbFlightType.setOnAction(e -> updateFlightTypeFields());

        cbFlightAirline = new ComboBox<>();
        cbFlightAirline.setMaxWidth(Double.MAX_VALUE);
        cbFlightAirline.setOnAction(e -> refreshAircraftComboForSelectedAirline());

        cbFlightAircraft = new ComboBox<>();
        cbFlightAircraft.setMaxWidth(Double.MAX_VALUE);

        tfFlightNo = new TextField();
        tfFlightNo.setPromptText("e.g. MS777");
        tfOrigin = new TextField();
        tfOrigin.setPromptText("e.g. Cairo");
        tfDestination = new TextField();
        tfDestination.setPromptText("e.g. Tokyo");
        tfDeparture = new TextField("2026-12-20 09:00");
        tfArrival = new TextField("2026-12-20 12:30");
        tfBasePrice = new TextField("150.0");
        tfFirstSeats = new TextField("2");
        tfBusSeats = new TextField("2");
        tfEcoSeats = new TextField("8");

        lblExtra1 = new Label("Domestic tax");
        lblExtra1.getStyleClass().add("field-label");
        tfExtra1 = new TextField("15.0");

        lblExtra2 = new Label("Charter fee");
        lblExtra2.getStyleClass().add("field-label");
        tfExtra2 = new TextField("2400.0");

        chkVisa = new CheckBox("Visa required");
        chkVisa.setSelected(true);

        // Two-column form layout
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        for (int c = 0; c < 4; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            if (c % 2 == 1) cc.setHgrow(Priority.ALWAYS);
            else cc.setMinWidth(115);
            grid.getColumnConstraints().add(cc);
        }

        addPair(grid, 0, 0, "Flight type", cbFlightType);
        addPair(grid, 2, 0, "Airline", cbFlightAirline);
        addPair(grid, 0, 1, "Flight number", tfFlightNo);
        addPair(grid, 2, 1, "Aircraft", cbFlightAircraft);
        addPair(grid, 0, 2, "Origin", tfOrigin);
        addPair(grid, 2, 2, "Destination", tfDestination);
        addPair(grid, 0, 3, "Departure", tfDeparture);
        addPair(grid, 2, 3, "Arrival", tfArrival);
        addPair(grid, 0, 4, "Base price ($)", tfBasePrice);
        HBox seatCounts = new HBox(6,
                new Label("First:"), tfFirstSeats,
                new Label("Bus:"), tfBusSeats,
                new Label("Eco:"), tfEcoSeats);
        tfFirstSeats.setPrefWidth(48);
        tfBusSeats.setPrefWidth(48);
        tfEcoSeats.setPrefWidth(48);
        addPair(grid, 2, 4, "Seat counts", seatCounts);

        grid.add(lblExtra1, 0, 5);
        grid.add(tfExtra1, 1, 5);
        grid.add(lblExtra2, 2, 5);
        grid.add(tfExtra2, 3, 5);
        grid.add(chkVisa, 2, 6, 2, 1);

        Button btCreate = new Button("Create Flight");
        btCreate.getStyleClass().add("button-green");
        btCreate.setOnAction(e -> handleCreateFlight());

        Button btViewFlights = new Button("View on Flights Page ->");
        btViewFlights.getStyleClass().add("button-blue");
        btViewFlights.setOnAction(e -> {
            if (onViewFlightsRequested != null) onViewFlightsRequested.run();
        });

        HBox buttons = new HBox(10, btCreate, btViewFlights);
        lblFlightMsg = makeMsgLabel();

        VBox wrap = new VBox(12);
        wrap.getStyleClass().add("card");
        Label heading = new Label("Add a New Flight");
        heading.getStyleClass().add("card-title");
        Label hint = new Label("Date format: yyyy-MM-dd HH:mm (e.g. 2026-12-20 09:00)");
        hint.getStyleClass().add("note");

        wrap.getChildren().addAll(heading, hint, grid, buttons, lblFlightMsg);
        VBox outer = new VBox(wrap);
        outer.setPadding(new Insets(12, 0, 0, 0));

        updateFlightTypeFields();
        return outer;
    }

    private void addPair(GridPane g, int col, int row, String label, javafx.scene.Node node) {
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        g.add(l, col, row);
        g.add(node, col + 1, row);
    }

    private void updateFlightTypeFields() {
        String type = cbFlightType.getValue();
        if ("DomesticFlight".equals(type)) {
            lblExtra1.setText("Domestic tax ($)");
            tfExtra1.setText("15.0");
            setVisibleManaged(lblExtra2, false);
            setVisibleManaged(tfExtra2, false);
            setVisibleManaged(chkVisa, false);
        } else if ("InternationalFlight".equals(type)) {
            lblExtra1.setText("Customs fee ($)");
            tfExtra1.setText("40.0");
            setVisibleManaged(lblExtra2, false);
            setVisibleManaged(tfExtra2, false);
            setVisibleManaged(chkVisa, true);
        } else {
            lblExtra1.setText("Client name");
            tfExtra1.setText("VIP Client");
            lblExtra2.setText("Charter fee ($)");
            tfExtra2.setText("2400.0");
            setVisibleManaged(lblExtra2, true);
            setVisibleManaged(tfExtra2, true);
            setVisibleManaged(chkVisa, false);
        }
    }

    // ================= TAB 3: PASSENGERS & AGENTS =================
    private HBox buildPeopleTab() {
        VBox leftForms = new VBox(12);
        leftForms.setPrefWidth(360);

        // Passenger form
        GridPane pCard = makeFormCard("Register Passenger");
        tfPName = new TextField(); tfPName.setPromptText("Full name");
        tfPEmail = new TextField(); tfPEmail.setPromptText("email@mail.com");
        tfPPhone = new TextField(); tfPPhone.setPromptText("Phone");
        tfPPassport = new TextField(); tfPPassport.setPromptText("Passport #");
        tfPNationality = new TextField(); tfPNationality.setPromptText("Nationality");
        addRow(pCard, 1, "Name", tfPName);
        addRow(pCard, 2, "Email", tfPEmail);
        addRow(pCard, 3, "Phone", tfPPhone);
        addRow(pCard, 4, "Passport", tfPPassport);
        addRow(pCard, 5, "Nationality", tfPNationality);
        Button btAddP = new Button("Add Passenger");
        btAddP.getStyleClass().add("button-green");
        btAddP.setMaxWidth(Double.MAX_VALUE);
        btAddP.setOnAction(e -> handleAddPassenger());
        pCard.add(btAddP, 0, 6, 2, 1);

        // Agent form
        GridPane aCard = makeFormCard("Register Booking Agent");
        tfAName = new TextField(); tfAName.setPromptText("Agent full name");
        tfAEmail = new TextField(); tfAEmail.setPromptText("agent@airline.com");
        tfAPhone = new TextField(); tfAPhone.setPromptText("Phone");
        tfACode = new TextField(); tfACode.setPromptText("e.g. AGT-03");
        addRow(aCard, 1, "Name", tfAName);
        addRow(aCard, 2, "Email", tfAEmail);
        addRow(aCard, 3, "Phone", tfAPhone);
        addRow(aCard, 4, "Emp. code", tfACode);
        Button btAddA = new Button("Add Agent");
        btAddA.getStyleClass().add("button-blue");
        btAddA.setMaxWidth(Double.MAX_VALUE);
        btAddA.setOnAction(e -> handleAddAgent());
        aCard.add(btAddA, 0, 5, 2, 1);

        lblPeopleMsg = makeMsgLabel();
        leftForms.getChildren().addAll(pCard, aCard, lblPeopleMsg);

        // Right column: People directory + Passenger bookings history
        VBox rightCol = new VBox(12);
        VBox dirCard = new VBox(8);
        dirCard.getStyleClass().add("card");
        VBox.setVgrow(dirCard, Priority.ALWAYS);
        Label dirTitle = new Label("People Directory (Polymorphic Person.getRole())");
        dirTitle.getStyleClass().add("card-title");
        taPeopleList = new TextArea();
        taPeopleList.setEditable(false);
        taPeopleList.getStyleClass().add("flight-text");
        VBox.setVgrow(taPeopleList, Priority.ALWAYS);
        dirCard.getChildren().addAll(dirTitle, taPeopleList);

        VBox histCard = new VBox(8);
        histCard.getStyleClass().add("card");
        histCard.setPrefHeight(210);
        Label histTitle = new Label("Passenger Booking History (Passenger.getBookings())");
        histTitle.getStyleClass().add("card-title");
        cbHistoryPassenger = new ComboBox<>();
        cbHistoryPassenger.setMaxWidth(Double.MAX_VALUE);
        cbHistoryPassenger.setOnAction(e -> renderPassengerHistory());
        taPassengerHistory = new TextArea();
        taPassengerHistory.setEditable(false);
        taPassengerHistory.getStyleClass().add("flight-text");
        VBox.setVgrow(taPassengerHistory, Priority.ALWAYS);
        histCard.getChildren().addAll(histTitle, cbHistoryPassenger, taPassengerHistory);

        rightCol.getChildren().addAll(dirCard, histCard);

        HBox box = new HBox(16, leftForms, rightCol);
        box.setPadding(new Insets(12, 0, 0, 0));
        HBox.setHgrow(rightCol, Priority.ALWAYS);
        return box;
    }

    // ================= ACTIONS =================

    private void handleAddAirline() {
        String name = tfAirlineName.getText().trim();
        String code = tfAirlineCode.getText().trim().toUpperCase();
        if (name.isEmpty() || code.isEmpty()) {
            showMsg(lblAirlineMsg, "Enter both airline name and code.", true);
            return;
        }
        system.addAirline(new Airline(name, code));
        tfAirlineName.clear();
        tfAirlineCode.clear();
        showMsg(lblAirlineMsg, "Added airline: " + name + " (" + code + ").", false);
        refresh();
        notifyChanged();
    }

    private void handleAddAircraft() {
        int idx = cbFleetAirline.getSelectionModel().getSelectedIndex();
        Airline[] airlines = system.getAirlines();
        if (idx < 0 || idx >= airlines.length) {
            showMsg(lblAirlineMsg, "Choose an airline first.", true);
            return;
        }
        String model = tfAircraftModel.getText().trim();
        String capText = tfAircraftCap.getText().trim();
        if (model.isEmpty() || capText.isEmpty()) {
            showMsg(lblAirlineMsg, "Enter aircraft model and seat capacity.", true);
            return;
        }
        try {
            int cap = Integer.parseInt(capText);
            if (cap <= 0) throw new NumberFormatException();
            airlines[idx].addAircraft(new Aircraft(model, cap));
            tfAircraftModel.clear();
            tfAircraftCap.clear();
            showMsg(lblAirlineMsg, "Added " + model + " (" + cap + " seats) to " + airlines[idx].getName() + ".", false);
            refresh();
            notifyChanged();
        } catch (NumberFormatException ex) {
            showMsg(lblAirlineMsg, "Capacity must be a positive whole number.", true);
        }
    }

    private void handleCreateFlight() {
        String no = tfFlightNo.getText().trim().toUpperCase();
        String from = tfOrigin.getText().trim();
        String to = tfDestination.getText().trim();
        if (no.isEmpty() || from.isEmpty() || to.isEmpty()) {
            showMsg(lblFlightMsg, "Flight number, origin, and destination are required.", true);
            return;
        }
        try {
            LocalDateTime dep = LocalDateTime.parse(tfDeparture.getText().trim(), INPUT_FMT);
            LocalDateTime arr = LocalDateTime.parse(tfArrival.getText().trim(), INPUT_FMT);
            double base = Double.parseDouble(tfBasePrice.getText().trim());
            int first = Integer.parseInt(tfFirstSeats.getText().trim());
            int bus = Integer.parseInt(tfBusSeats.getText().trim());
            int eco = Integer.parseInt(tfEcoSeats.getText().trim());
            if (first + bus + eco <= 0) {
                showMsg(lblFlightMsg, "Flight must have at least 1 seat.", true);
                return;
            }
            Seat[] seats = SampleData.makeSeats(first, bus, eco);

            Flight flight;
            String type = cbFlightType.getValue();
            if ("DomesticFlight".equals(type)) {
                double tax = Double.parseDouble(tfExtra1.getText().trim());
                flight = new DomesticFlight(no, from, to, dep, arr, base, seats, tax);
            } else if ("InternationalFlight".equals(type)) {
                double customs = Double.parseDouble(tfExtra1.getText().trim());
                flight = new InternationalFlight(no, from, to, dep, arr, base, seats, chkVisa.isSelected(), customs);
            } else {
                String client = tfExtra1.getText().trim();
                double fee = Double.parseDouble(tfExtra2.getText().trim());
                flight = new CharterFlight(no, from, to, dep, arr, base, seats, client, fee);
            }

            Airline[] airlines = system.getAirlines();
            int alIdx = cbFlightAirline.getSelectionModel().getSelectedIndex();
            if (alIdx >= 0 && alIdx < airlines.length) {
                Airline al = airlines[alIdx];
                al.addFlight(flight);
                Aircraft[] fleet = al.getFleet();
                int acIdx = cbFlightAircraft.getSelectionModel().getSelectedIndex();
                if (acIdx >= 0 && acIdx < fleet.length) {
                    flight.setAircraft(fleet[acIdx]);
                }
            }

            system.addFlight(flight);
            tfFlightNo.clear();
            showMsg(lblFlightMsg, "Created " + type + " " + no + " (" + from + " -> " + to
                    + ") with " + seats.length + " seats.", false);
            refresh();
            notifyChanged();
        } catch (DateTimeParseException ex) {
            showMsg(lblFlightMsg, "Invalid date/time. Use yyyy-MM-dd HH:mm (e.g. 2026-12-20 09:00).", true);
        } catch (NumberFormatException ex) {
            showMsg(lblFlightMsg, "Price, tax/fee, and seat counts must be valid numbers.", true);
        }
    }

    private void handleAddPassenger() {
        String name = tfPName.getText().trim();
        String passport = tfPPassport.getText().trim();
        if (name.isEmpty() || passport.isEmpty()) {
            showMsg(lblPeopleMsg, "Passenger name and passport are required.", true);
            return;
        }
        Passenger p = new Passenger(name, tfPEmail.getText().trim(), tfPPhone.getText().trim(),
                passport, tfPNationality.getText().trim());
        system.addPassenger(p);
        tfPName.clear(); tfPEmail.clear(); tfPPhone.clear(); tfPPassport.clear(); tfPNationality.clear();
        showMsg(lblPeopleMsg, "Added Passenger #" + p.getId() + ": " + p.getName() + ".", false);
        refresh();
        notifyChanged();
    }

    private void handleAddAgent() {
        String name = tfAName.getText().trim();
        String code = tfACode.getText().trim();
        if (name.isEmpty() || code.isEmpty()) {
            showMsg(lblPeopleMsg, "Agent name and employee code are required.", true);
            return;
        }
        Agent a = new Agent(name, tfAEmail.getText().trim(), tfAPhone.getText().trim(), code);
        system.addAgent(a);
        tfAName.clear(); tfAEmail.clear(); tfAPhone.clear(); tfACode.clear();
        showMsg(lblPeopleMsg, "Added Booking Agent #" + a.getId() + ": " + a.getName() + " (" + code + ").", false);
        refresh();
        notifyChanged();
    }

    // ================= REFRESH VIEWS =================

    public void refresh() {
        Airline[] airlines = system.getAirlines();
        cbFleetAirline.getItems().clear();
        cbFlightAirline.getItems().clear();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < airlines.length; i++) {
            Airline al = airlines[i];
            String label = al.getName() + " (" + al.getCode() + ")";
            cbFleetAirline.getItems().add(label);
            cbFlightAirline.getItems().add(label);

            sb.append(label).append("\n");
            sb.append("  Fleet (").append(al.getFleet().length).append("): ");
            Aircraft[] fleet = al.getFleet();
            if (fleet.length == 0) {
                sb.append("none");
            } else {
                for (int j = 0; j < fleet.length; j++) {
                    if (j > 0) sb.append(", ");
                    sb.append(fleet[j].toString());
                }
            }
            sb.append("\n  Flights operated: ").append(al.getFlights().length).append("\n\n");
        }
        taAirlinesOverview.setText(sb.toString());

        if (!cbFleetAirline.getItems().isEmpty()) {
            cbFleetAirline.getSelectionModel().selectFirst();
            cbFlightAirline.getSelectionModel().selectFirst();
            refreshAircraftComboForSelectedAirline();
        }

        // Refresh people directory using Person[] polymorphism
        Passenger[] passengers = system.getPassengers();
        Agent[] agents = system.getAgents();
        Person[] everyone = new Person[passengers.length + agents.length];
        int pIdx = 0;
        for (int i = 0; i < passengers.length; i++) everyone[pIdx++] = passengers[i];
        for (int i = 0; i < agents.length; i++) everyone[pIdx++] = agents[i];

        StringBuilder peopleSb = new StringBuilder();
        peopleSb.append(String.format("%-4s %-14s %-18s %-18s %-14s\n",
                "ID", "ROLE", "NAME", "EMAIL", "DETAIL"));
        peopleSb.append("------------------------------------------------------------------------\n");
        for (int i = 0; i < everyone.length; i++) {
            Person p = everyone[i];
            String detail = "";
            if (p instanceof Passenger) {
                Passenger pass = (Passenger) p;
                detail = "Pass: " + pass.getPassportNumber() + " (" + pass.getBookings().length + " bkg)";
            } else if (p instanceof Agent) {
                Agent ag = (Agent) p;
                detail = "Emp: " + ag.getEmployeeCode();
            }
            peopleSb.append(String.format("%-4d %-14s %-18.18s %-18.18s %s\n",
                    p.getId(), p.getRole(), p.getName(), p.getEmail(), detail));
        }
        taPeopleList.setText(peopleSb.toString());

        cbHistoryPassenger.getItems().clear();
        for (int i = 0; i < passengers.length; i++) {
            cbHistoryPassenger.getItems().add(passengers[i].getName()
                    + " (" + passengers[i].getPassportNumber() + ")");
        }
        if (!cbHistoryPassenger.getItems().isEmpty()) {
            cbHistoryPassenger.getSelectionModel().selectFirst();
            renderPassengerHistory();
        }
    }

    private void refreshAircraftComboForSelectedAirline() {
        cbFlightAircraft.getItems().clear();
        Airline[] airlines = system.getAirlines();
        int idx = cbFlightAirline.getSelectionModel().getSelectedIndex();
        if (idx >= 0 && idx < airlines.length) {
            Aircraft[] fleet = airlines[idx].getFleet();
            for (int i = 0; i < fleet.length; i++) {
                cbFlightAircraft.getItems().add(fleet[i].toString());
            }
            if (!cbFlightAircraft.getItems().isEmpty()) {
                cbFlightAircraft.getSelectionModel().selectFirst();
            }
        }
    }

    private void renderPassengerHistory() {
        Passenger[] passengers = system.getPassengers();
        int idx = cbHistoryPassenger.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= passengers.length) {
            taPassengerHistory.setText("");
            return;
        }
        Passenger p = passengers[idx];
        Booking[] list = p.getBookings();
        if (list.length == 0) {
            taPassengerHistory.setText(p.getName() + " has no bookings yet.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.length; i++) {
            Booking b = list[i];
            sb.append("#").append(b.getBookingId())
              .append("  ").append(b.getFlight().getFlightNumber())
              .append("  seat ").append(b.getSeat().getSeatNumber())
              .append(" (").append(b.getSeat().getSeatClass()).append(")")
              .append("  $").append(String.format("%.2f", b.calculateTotal()))
              .append("  [").append(b.getStatus()).append("]\n");
        }
        taPassengerHistory.setText(sb.toString());
    }

    // ---- helpers ----

    private GridPane makeFormCard(String titleText) {
        GridPane g = new GridPane();
        g.getStyleClass().add("card");
        g.setHgap(10);
        g.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(95);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(c1, c2);
        Label title = new Label(titleText);
        title.getStyleClass().add("card-title");
        g.add(title, 0, 0, 2, 1);
        return g;
    }

    private void addRow(GridPane g, int row, String label, TextField tf) {
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        g.add(l, 0, row);
        g.add(tf, 1, row);
    }

    private Label makeMsgLabel() {
        Label l = new Label();
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setVisible(false);
        l.setManaged(false);
        return l;
    }

    private void showMsg(Label lbl, String msg, boolean error) {
        lbl.getStyleClass().removeAll("message-ok", "message-error");
        lbl.getStyleClass().add(error ? "message-error" : "message-ok");
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private void setVisibleManaged(javafx.scene.Node node, boolean flag) {
        node.setVisible(flag);
        node.setManaged(flag);
    }

    private void notifyChanged() {
        if (onDataChanged != null) onDataChanged.run();
    }
}
