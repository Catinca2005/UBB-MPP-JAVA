package festival.client;

import festival.client.gui.LoginController;
import festival.network.jsonprotocol.FestivalServicesJsonProxy;
import festival.services.IFestivalServices;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Properties;

/**
 * Main entry point for the JavaFX Client Application.
 * Initializes the UI, reads network configuration, and establishes the connection to the Server.
 */
public class StartJsonClientFX extends Application {
    private static final int DEFAULT_PORT = 55555;
    private static final String DEFAULT_SERVER = "localhost";

    private static final Logger logger = LogManager.getLogger(StartJsonClientFX.class);

    @Override
    public void start(Stage primaryStage) throws Exception {
        logger.info("Starting JavaFX Client Application...");

        // 1. Load the network configuration properties
        Properties clientProps = new Properties();
        try {
            clientProps.load(StartJsonClientFX.class.getResourceAsStream("/festivalclient.properties"));
            logger.info("Client properties loaded successfully.");
        } catch (IOException e) {
            logger.fatal("Cannot find festivalclient.properties. Ensure it is in the resources folder.", e);
            return;
        }

        // 2. Extract Server IP and Port
        String serverIP = clientProps.getProperty("festival.server.host", DEFAULT_SERVER);
        int serverPort = DEFAULT_PORT;
        try {
            serverPort = Integer.parseInt(clientProps.getProperty("festival.server.port"));
        } catch (NumberFormatException ex) {
            logger.warn("Wrong port number format in properties. Falling back to default: {}", DEFAULT_PORT);
        }

        logger.info("Configured to connect to Server at {}:{}", serverIP, serverPort);

        // 3. Initialize the JSON Network Proxy (The "Illusionist")
        // This object pretends to be the database but actually routes everything over TCP.
        IFestivalServices serverProxy = new FestivalServicesJsonProxy(serverIP, serverPort);

        // 4. Load the initial Login UI and inject the Proxy
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginView.fxml"));
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setServer(serverProxy);

        // 5. Display the window
        primaryStage.setTitle("Festival Ticketing System - Login");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Launches the JavaFX lifecycle
        launch(args);
    }
}