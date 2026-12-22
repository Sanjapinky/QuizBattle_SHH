package at.technikum.quizbattle.server;

import at.technikum.quizbattle.model.Player;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Handles incoming messages from a connected client.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final QuizServer server;

    private Player player;
    private BufferedWriter writer;

    public ClientHandler(Socket socket, QuizServer server) {
     this.socket = socket;
     this.server = server;
    }

    /**
     * Reads incoming client messages until the connection is closed.
     */
    @Override
    public void run() {

        try (Socket client = socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter output = new BufferedWriter(
                     new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8))) {

            writer = output;

            String message;

            while ((message = reader.readLine()) != null) {

                System.out.println("Empfangen: " + message);

                handleMessage(message);
            }

        } catch (IOException e) {
            System.err.println("Clientfehler: " + e.getMessage());

        } finally {

            if (player != null) {
                server.unregisterPlayer(player);
            }

            System.out.println("Client getrennt.");
        }
    }

    /**
     * Processes incoming protocol messages.
     */
    private void handleMessage(String message) throws IOException {
        String[]  parts = message.split("\\|", -1);

        if(parts[0].equals("JOIN")&& parts.length == 2 ) {
            registerPlayer(parts[1]);
        }else {
            sendMessage("Error|Unbekannte Nachricht");
        }
    }
    /**
     * Registers the player and sends a confirmation.
     */
    private void registerPlayer(String playerName) throws IOException {

        if(player != null){
            sendMessage("Error|Bereits registriert");
            return;
        }
        try {
            Player newPlayer = new Player(playerName);
            if(server.registerPlayer(newPlayer,this)){
                player = newPlayer;
                sendMessage("JOIN_OK| " + newPlayer.getName());
            }else {
                sendMessage("Error|Name bereits vergeben");
            }
        } catch (IllegalArgumentException e) {
            sendMessage("Error|Ungültiger Spielername");
        }
    }
    /**
     * Sends a text message to the connected client.
     */
    public synchronized void sendMessage(String message) throws IOException {
        writer.write(message);
        writer.newLine();
        writer.flush();

    }
}

