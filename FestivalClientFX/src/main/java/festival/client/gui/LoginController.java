package festival.client.gui;

import festival.model.Employee;
import festival.services.FestivalException;
import festival.services.IFestivalServices;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller responsible for the user authentication interface.
 * It captures credentials and delegates the login process to the network proxy.
 */
public class LoginController {

    // The network proxy interface, acting as the gateway to the Server
    private IFestivalServices server;
    private MainController mainController;

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    /**
     * Injects the server proxy dependency into the controller.
     */
    public void setServer(IFestivalServices server) {
        this.server = server;
    }

    /**
     * Handles the login button click event.
     * Attempts to authenticate the user and transitions to the main dashboard upon success.
     */
    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            Employee employeeToLogin = new Employee(username, password);

            // Pre-load the Main Dashboard view to pass it to the Server as an Observer
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/MainView.fxml"));
            Parent root = loader.load();
            mainController = loader.getController();

            // Execute the network request. The mainController acts as the listener for live updates.
            server.login(employeeToLogin, mainController);

            mainController.setServer(server, employeeToLogin);



            // Authentication succeeded, initialize the main stage
            Stage stage = new Stage();
            stage.setTitle("Festival Dashboard - Logged in as: " + username);
            stage.setScene(new Scene(root));
            stage.show();

            // Hide the login window safely
            ((Node)(event.getSource())).getScene().getWindow().hide();

        } catch (FestivalException | IOException e) {
            showError("Authentication Error", e.getMessage());
        }
    }

    /**
     * Helper method to display error dialogs to the user.
     */
    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}