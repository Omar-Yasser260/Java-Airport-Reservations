package javaproject;

import java.net.URL;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * AirlineApp - Multi-page JavaFX application for the Airline Reservation System.
 *
 * Pages:
 *   1. Flights     (FlightListPane)   - Browse/search/find/sort 105+ flights & interactive seat map
 *   2. Book        (BookingPane)      - Book seats (auto-redirects to Payment), cancel, 5-thread race test
 *   3. Payment     (PaymentPane)      - CreditCardPayment & CashPayment checkout, receipts & refunds
 *   4. Bookings    (BookingsListPane) - All bookings table with KPI stats, filters, Pay & Cancel actions
 *   5. Manage      (AdminPane)        - Airlines & Fleet, Add Flight (Dom/Int/Charter), Passengers & Agents
 */
public class AirlineApp extends Application {

    private ReservationSystem system;

    private BorderPane root;
    private FlightListPane flightPane;
    private BookingPane bookingPane;
    private PaymentPane paymentPane;
    private BookingsListPane bookingsListPane;
    private AdminPane adminPane;

    private Button navFlights;
    private Button navBooking;
    private Button navPayment;
    private Button navBookings;
    private Button navManage;

    @Override
    public void start(Stage stage) {
        system = new ReservationSystem();
        SampleData.load(system);

        // ---- Create all 5 pages ----
        flightPane = new FlightListPane();
        bookingPane = new BookingPane();
        paymentPane = new PaymentPane();
        bookingsListPane = new BookingsListPane(system);
        adminPane = new AdminPane(system);

        connectHandlers();
        refreshAllPages();

        // ---- Header with multi-page navigation bar ----
        Label title = new Label("Airline Reservation System");
        title.getStyleClass().add("app-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navFlights  = makeNavButton("1. Flights",        () -> showFlightsPage());
        navBooking  = makeNavButton("2. Book & Cancel",  () -> showBookingPage());
        navPayment  = makeNavButton("3. Payment",        () -> showPaymentPage());
        navBookings = makeNavButton("4. Bookings",       () -> showBookingsPage());
        navManage   = makeNavButton("5. Manage",         () -> showManagePage());

        HBox navBar = new HBox(6, navFlights, navBooking, navPayment, navBookings, navManage);
        navBar.setAlignment(Pos.CENTER_RIGHT);

        HBox header = new HBox(16, title, spacer, navBar);
        header.getStyleClass().add("header");

        root = new BorderPane();
        root.setTop(header);

        // Start on Page 1: Flights
        showFlightsPage();

        Scene scene = new Scene(root, 1220, 740);
        URL css = getClass().getResource("style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Airline Reservation System");
        stage.setScene(scene);
        stage.setMinWidth(1040);
        stage.setMinHeight(640);
        stage.show();
    }

    private Button makeNavButton(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("nav-button");
        b.setOnAction(e -> action.run());
        return b;
    }

    private void setActiveNav(Button active) {
        Button[] all = {navFlights, navBooking, navPayment, navBookings, navManage};
        for (int i = 0; i < all.length; i++) {
            all[i].getStyleClass().removeAll("nav-button", "nav-button-active");
            all[i].getStyleClass().add(all[i] == active ? "nav-button-active" : "nav-button");
        }
    }

    /** Wires every button and page-to-page redirect across all 5 pages. */
    private void connectHandlers() {
        // Page 1: Flights
        flightPane.getSearchButton().setOnAction(new SearchHandler(system, flightPane));
        flightPane.getFindButton().setOnAction(new FindFlightHandler(system, flightPane));
        flightPane.getSortButton().setOnAction(new SortHandler(system, flightPane));
        flightPane.getShowAllButton().setOnAction(new ShowAllHandler(system, flightPane));
        flightPane.setOnSeatChosen((flightNo, seatNo) -> goToBookingWithSeat(flightNo, seatNo));

        // Page 2: Book & Cancel
        bookingPane.getBookButton().setOnAction(new BookHandler(system, bookingPane, this));
        bookingPane.getRaceTestButton().setOnAction(new RaceTestHandler(system, bookingPane, this::refreshAllPages));
        bookingPane.getCancelButton().setOnAction(new CancelHandler(system, bookingPane, this::refreshAllPages));
        bookingPane.getBackFlightsButton().setOnAction(e -> showFlightsPage());
        bookingPane.getGoPaymentButton().setOnAction(e -> showPaymentPage());

        // Page 3: Payment
        paymentPane.getLoadButton().setOnAction(e -> handleLoadBookingOnPayment());
        paymentPane.getPayButton().setOnAction(new PayHandler(system, paymentPane, this::refreshAllPages));
        paymentPane.getCancelRefundButton().setOnAction(e -> handleCancelOnPayment());
        paymentPane.getBackBookingButton().setOnAction(e -> showBookingPage());
        paymentPane.getViewBookingsButton().setOnAction(e -> showBookingsPage());

        // Page 4: Bookings
        bookingsListPane.setOnPayRequested(id -> goToPayment(id, "Loaded Booking #" + id + " — choose a payment method below."));
        bookingsListPane.setOnNewBookingRequested(this::showFlightsPage);
        bookingsListPane.setOnDataChanged(this::refreshAllPages);

        // Page 5: Manage (Airlines, Flights, People)
        adminPane.setOnDataChanged(this::refreshAllPages);
        adminPane.setOnViewFlightsRequested(this::showFlightsPage);
    }

    private void handleLoadBookingOnPayment() {
        String text = paymentPane.getBookingIdText().trim();
        try {
            int id = Integer.parseInt(text);
            Booking b = system.findBookingById(id);
            paymentPane.refreshBookings(system.getBookings(), id);
            paymentPane.displayBooking(b);
            paymentPane.showMessage("Loaded Booking #" + id + ".");
        } catch (NumberFormatException ex) {
            paymentPane.showError("Enter a valid whole number Booking ID.");
        } catch (AirlineException ex) {
            paymentPane.showError(ex.getMessage());
        }
    }

    private void handleCancelOnPayment() {
        String text = paymentPane.getBookingIdText().trim();
        try {
            int id = Integer.parseInt(text);
            Booking b = system.findBookingById(id);
            boolean hadPayment = b.getPayment() != null && !b.getPayment().isRefunded();
            system.cancelBooking(id);
            refreshAllPages();
            paymentPane.refreshBookings(system.getBookings(), id);
            paymentPane.showMessage("Booking #" + id + " cancelled"
                    + (hadPayment ? " and refunded." : " and seat released."));
        } catch (NumberFormatException ex) {
            paymentPane.showError("Enter a valid Booking ID first.");
        } catch (AirlineException ex) {
            paymentPane.showError(ex.getMessage());
        }
    }

    // ================= PAGE NAVIGATION & REDIRECTS =================

    public void showFlightsPage() {
        flightPane.showFlights(system.getFlights());
        setCenterPage(flightPane);
        setActiveNav(navFlights);
    }

    public void showBookingPage() {
        bookingPane.refreshPassengers(system.getPassengers());
        setCenterPage(bookingPane);
        setActiveNav(navBooking);
    }

    public void goToBookingWithSeat(String flightNo, String seatNo) {
        bookingPane.refreshPassengers(system.getPassengers());
        bookingPane.prefillFlightAndSeat(flightNo, seatNo);
        setCenterPage(bookingPane);
        setActiveNav(navBooking);
    }

    public void showPaymentPage() {
        paymentPane.refreshBookings(system.getBookings(), -1);
        setCenterPage(paymentPane);
        setActiveNav(navPayment);
    }

    public void goToPayment(int bookingId, String bannerMsg) {
        paymentPane.refreshBookings(system.getBookings(), bookingId);
        if (bannerMsg != null && !bannerMsg.isEmpty()) {
            paymentPane.showMessage(bannerMsg);
        }
        setCenterPage(paymentPane);
        setActiveNav(navPayment);
    }

    public void showBookingsPage() {
        bookingsListPane.refresh();
        setCenterPage(bookingsListPane);
        setActiveNav(navBookings);
    }

    public void showManagePage() {
        adminPane.refresh();
        setCenterPage(adminPane);
        setActiveNav(navManage);
    }

    private void setCenterPage(javafx.scene.layout.Region page) {
        page.getStyleClass().remove("content");
        page.getStyleClass().add("content");
        root.setCenter(page);
    }

    /** Keeps all 5 pages synchronized after any booking, payment, cancel, or add. */
    public void refreshAllPages() {
        flightPane.showFlights(system.getFlights());
        bookingPane.refreshPassengers(system.getPassengers());
        paymentPane.refreshBookings(system.getBookings(), -1);
        bookingsListPane.refresh();
        adminPane.refresh();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
