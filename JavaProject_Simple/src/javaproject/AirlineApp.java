package javaproject;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * AirlineApp - main JavaFX Application with 4 simple pages:
 *   1. FlightsPage  (browse, search, sort 105 flights)
 *   2. BookingPage  (book a seat -> redirects to PaymentPage, or cancel)
 *   3. PaymentPage  (pay with CreditCardPayment or CashPayment)
 *   4. ManagePage   (add new flights, airlines, passengers, agents)
 */
public class AirlineApp extends Application {

    private ReservationSystem system;
    private BorderPane root;

    private FlightsPage flightsPage;
    private BookingPage bookingPage;
    private PaymentPage paymentPage;
    private ManagePage managePage;

    @Override
    public void start(Stage primaryStage) {
        system = new ReservationSystem();
        SampleData.load(system);

        // Create the 4 pages
        flightsPage = new FlightsPage(system, this);
        bookingPage = new BookingPage(system, this);
        paymentPage = new PaymentPage(system, this);
        managePage  = new ManagePage(system, this);

        // Simple top navigation bar to switch between pages
        Button btFlights = new Button("1. Flights");
        Button btBooking = new Button("2. Book & Cancel");
        Button btPayment = new Button("3. Payment");
        Button btManage  = new Button("4. Manage");

        btFlights.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                showFlightsPage();
            }
        });
        btBooking.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                showBookingPage();
            }
        });
        btPayment.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                showPaymentPage(-1);
            }
        });
        btManage.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                showManagePage();
            }
        });

        HBox navBar = new HBox(10, btFlights, btBooking, btPayment, btManage);
        navBar.setPadding(new Insets(12));
        navBar.setStyle("-fx-background-color: #1F2A44;");

        root = new BorderPane();
        root.setTop(navBar);

        showFlightsPage(); // Start on Page 1

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setTitle("Airline Reservation System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void showFlightsPage() {
        flightsPage.showFlights(system.getFlights());
        root.setCenter(flightsPage);
    }

    public void showBookingPage() {
        bookingPage.refreshBookings();
        root.setCenter(bookingPage);
    }

    /** Redirects straight to the Payment page (and loads bookingId if > 0). */
    public void showPaymentPage(int bookingId) {
        if (bookingId > 0) {
            paymentPage.loadBooking(bookingId);
        }
        root.setCenter(paymentPage);
    }

    public void showManagePage() {
        managePage.refreshSummary();
        root.setCenter(managePage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
