package festival.network.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * A generic Abstract Server template.
 * It manages the lifecycle of the ServerSocket and continuously listens for incoming connections.
 */
public abstract class AbstractServer {
    private final int port;
    private ServerSocket server;

    private static final Logger logger = LogManager.getLogger(AbstractServer.class);

    public AbstractServer(int port) {
        this.port = port;
    }

    /**
     * Starts the server and enters an infinite loop, accepting incoming client connections.
     */
    public void start() throws ServerException {
        try {
            server = new ServerSocket(port);
            logger.info("Server started successfully. Listening on port: {}", port);

            while (true) {
                logger.debug("Waiting for new clients to connect...");
                // The accept() method blocks the thread until a client attempts to connect
                Socket client = server.accept();
                logger.info("New client connected from: {}", client.getInetAddress());

                // Delegate the processing of the client to the child classes
                processRequest(client);
            }
        } catch (IOException e) {
            throw new ServerException("Failed to start the server on port " + port, e);
        } finally {
            stop();
        }
    }

    /**
     * Template method meant to be overridden by subclasses to define how a client is handled
     * (e.g., sequentially or concurrently).
     * * @param client The newly accepted client Socket.
     */
    protected abstract void processRequest(Socket client);

    /**
     * Stops the server and releases the bound port.
     */
    public void stop() {
        try {
            if (server != null && !server.isClosed()) {
                server.close();
                logger.info("Server stopped gracefully.");
            }
        } catch (IOException e) {
            logger.error("Error occurred while closing the server socket", e);
        }
    }
}