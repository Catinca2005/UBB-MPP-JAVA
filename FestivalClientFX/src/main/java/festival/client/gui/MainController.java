package festival.client.gui;

import festival.model.Employee;
import festival.model.Show;
import festival.model.Ticket;
import festival.services.FestivalException;
import festival.services.IFestivalObserver;
import festival.services.IFestivalServices;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Main dashboard controller for managing festival operations.
 * Implements IFestivalObserver to receive real-time network updates asynchronously.
 */
public class MainController implements IFestivalObserver {

    private IFestivalServices server;
    private Employee loggedEmployee;
    private final ObservableList<Show> showsModel = FXCollections.observableArrayList();

    @FXML
    private TableView<Show> showsTable;
    @FXML
    private TableColumn<Show, String> artistColumn;
    @FXML
    private TableColumn<Show, Integer> availableColumn;
    @FXML
    private TableColumn<Show, String> locationColumn;
    @FXML
    private TableColumn<Show, Integer> soldColumn;

    @FXML
    private DatePicker searchDatePicker;
    @FXML
    private TextField buyerNameField;
    @FXML
    private TextField ticketQuantityField;

    /**
     * Initializes the controller with the server proxy and the authenticated user.
     */
    public void setServer(IFestivalServices server, Employee employee) {
        this.server = server;
        this.loggedEmployee = employee;
        loadAllShows();
    }

    /**
     * Binds the JavaFX TableView columns to the domain model properties.
     */
    @FXML
    public void initialize() {
        artistColumn.setCellValueFactory(new PropertyValueFactory<>("artistId"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        availableColumn.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));
        soldColumn.setCellValueFactory(new PropertyValueFactory<>("soldSeats"));

        // Highlight sold-out shows visually
        showsTable.setRowFactory(tv -> new TableRow<Show>() {
            @Override
            protected void updateItem(Show item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getAvailableSeats() == 0) {
                    setStyle("-fx-background-color: #ffcccc;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    /**
     * Fetches all available shows from the server via network request.
     */
    private void loadAllShows() {
        try {
            List<Show> shows = (List<Show>) server.getAllShows();
            showsModel.setAll(shows);
            showsTable.setItems(showsModel);
        } catch (FestivalException e) {
            showAlert("Load Error", "Could not load shows from server: " + e.getMessage());
        }
    }

    /**
     * Triggers a network request to filter the shows by the selected date.
     */
    @FXML
    public void handleSearchByDate() {
        LocalDate date = searchDatePicker.getValue();
        if (date != null) {
            try {
                showsModel.setAll((List<Show>) server.getShowsByDate(date));
            } catch (FestivalException e) {
                showAlert("Search Error", e.getMessage());
            }
        }
    }

    /**
     * Constructs a Ticket object and sends a purchase request to the server.
     */
    @FXML
    public void handleBuyTicket() {
        Show selected = showsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a show from the table.");
            return;
        }

        try {
            String buyerName = buyerNameField.getText();
            int quantity = Integer.parseInt(ticketQuantityField.getText());

            Ticket ticket = new Ticket(selected.getId(),buyerName, quantity);

            // Execute remote purchase procedure
            server.buyTicket(ticket);

            buyerNameField.clear();
            ticketQuantityField.clear();
            showAlert("Success", "Tickets purchased successfully!");

        } catch (NumberFormatException e) {
            showAlert("Input Error", "Please enter a valid number of seats.");
        } catch (FestivalException e) {
            showAlert("Transaction Failed", e.getMessage());
        }
    }

    // ====================================================================================
    // OBSERVER IMPLEMENTATION (Handling asynchronous push notifications from the Server)
    // ====================================================================================

    /**
     * Callback triggered by the background network thread when a live update is received.
     * Must use Platform.runLater to safely modify the JavaFX UI thread.
     */
    @Override
    public void ticketSold(Show updatedShow) throws FestivalException {
        Platform.runLater(() -> {
            loadAllShows();
        });
    }

    /**
     * Safely notifies the server of the logout event and closes the window.
     */
    @FXML
    public void handleLogout() {
        try {
            server.logout(loggedEmployee, this);
            showsTable.getScene().getWindow().hide();
        } catch (FestivalException e) {
            showAlert("Logout Error", e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}