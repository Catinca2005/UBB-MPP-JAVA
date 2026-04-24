package festival.network.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Socket;

/**
 * An abstract implementation of a Concurrent Server.
 * For every incoming client connection, it spawns a new Thread, ensuring that multiple clients
 * can be handled simultaneously without blocking the main server loop.
 */
public abstract class AbsConcurrentServer extends AbstractServer {
    private static final Logger logger = LogManager.getLogger(AbsConcurrentServer.class);

    public AbsConcurrentServer(int port) {
        super(port);
    }

    /**
     * Processes the client request concurrently by wrapping the worker in a new Thread.
     */
    @Override
    protected void processRequest(Socket client) {
        Thread workerThread = createWorker(client);
        workerThread.start();
        logger.debug("Spawned new Worker Thread for client: {}", client.getInetAddress());
    }

    /**
     * Factory method to instantiate the specific worker type needed (e.g., JSON, RPC, Object).
     */
    protected abstract Thread createWorker(Socket client);
}