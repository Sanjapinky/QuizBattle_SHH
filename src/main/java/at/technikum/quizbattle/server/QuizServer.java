package at.technikum.quizbattle.server;

import at.technikum.quizbattle.model.Player;
import at.technikum.quizbattle.network.QuizClient;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Accepts TCP connections and starts a handler for each client.
 */
public class QuizServer {
    private final int port;
    private final Map<String, ClientHandler> players = new LinkedHashMap<>();

    public QuizServer(int port) {
        this.port = port;
    }

    /**
     * Starts the server and accepts incoming client connections.
     */
    public void start() throws IOException {
        try(ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Quiz server läuft auf port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client verbunden: " +clientSocket.getRemoteSocketAddress());
                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        }
    }

    static void main(String[] args)  {
        QuizServer server = new QuizServer(5000);
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Serverfehler: " +e.getMessage());
        }

    }

    /**
     * Registers a player if the name is not already in use.
     */
    public synchronized boolean registerPlayer(Player player, ClientHandler clientHandler) {

        if (players.containsKey(player.getName())) {
            return false;
        }
        players.put(player.getName(), clientHandler);
        System.out.println("Spieler registriert: " + player.getName());

        return true;
    }

    /**
     * Removes a player when the client disconnects.
     */
    public synchronized void unregisterPlayer(Player player) {
        players.remove(player.getName());
        System.out.println("Spieler abgemeldet: " + player.getName());
    }
}
