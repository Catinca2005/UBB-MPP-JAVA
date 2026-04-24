package festival.network.utils;

import festival.network.jsonprotocol.FestivalClientJsonWorker;
import festival.services.IFestivalServices;

import java.net.Socket;

/**
 * Concrete implementation of the Concurrent Server tailored for the Festival Application.
 * It uses JSON as the communication protocol by injecting FestivalClientJsonWorkers into each Thread.
 */
public class FestivalJsonConcurrentServer extends AbsConcurrentServer {
    private final IFestivalServices festivalServerLogic;

    /**
     * @param port The port to listen on.
     * @param festivalServerLogic The actual business logic implementation (from the Server module)
     * that will execute the database operations.
     */
    public FestivalJsonConcurrentServer(int port, IFestivalServices festivalServerLogic) {
        super(port);
        this.festivalServerLogic = festivalServerLogic;
    }

    /**
     * Instantiates a FestivalClientJsonWorker to handle the specific client connection.
     */
    @Override
    protected Thread createWorker(Socket client) {
        FestivalClientJsonWorker worker = new FestivalClientJsonWorker(festivalServerLogic, client);
        return new Thread(worker);
    }
}