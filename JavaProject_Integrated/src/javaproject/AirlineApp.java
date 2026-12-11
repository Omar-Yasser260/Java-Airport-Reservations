package javaproject;

import java.net.URL;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

/**
 * AirlineApp - the main JavaFX class (Person 5).
 *
 * Application -> Stage -> Scene -> Pane -> Nodes:
 *   Stage  = the window
 *   Scene  = the content of the window
 *   Panes  = FlightListPane (left) and BookingPane (right)
 *
 * AirlineApp OWNS the two panes (composition) and uses ONE
 * ReservationSystem. The handlers are connected to the buttons here.
 */
public class AirlineApp extends Application {

    private ReservationSystem system;
    private FlightListPane flightPane;
    private BookingPane bookingPane;

    @Override
    public void start(Stage stage) {
        system = new ReservationSystem();
        SampleData.load(system);

        flightPane = new FlightListPane();
        bookingPane = new BookingPane();
        connectHandlers();
        flightPane.showFlights(system.getFlights());

        // ----- header bar -----
        Label title = new Label("Airline Reservation System");
        title.getStyleClass().add("app-title");
        HBox header = new HBox();
        header.getStyleClass().add("header");
        header.getChildren().add(title);

        // ----- the two cards side by side -----
        flightPane.setMinWidth(560);
        bookingPane.setMinWidth(340);
        bookingPane.setPrefWidth(340);

        HBox content = new HBox(16);
        content.getStyleClass().add("content");
        content.getChildren().addAll(flightPane, bookingPane);
        HBox.setHgrow(flightPane, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(content);

        Scene scene = new Scene(root, 1080, 640);
        URL css = getClass().getResource("style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Airline Reservation System");
        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(600);
        stage.show();
    }

    /** One handler object per button: setOnAction(handler). */
    private void connectHandlers() {
        flightPane.getSearchButton().setOnAction(new SearchHandler(system, flightPane));
        flightPane.getSortButton().setOnAction(new SortHandler(system, flightPane));
        flightPane.getShowAllButton().setOnAction(new ShowAllHandler(system, flightPane));
        bookingPane.getBookButton().setOnAction(new BookHandler(system, bookingPane));
        bookingPane.getCancelButton().setOnAction(new CancelHandler(system, bookingPane));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
