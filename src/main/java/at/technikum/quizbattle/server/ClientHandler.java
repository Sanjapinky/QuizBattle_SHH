package at.technikum.quizbattle.server;

import at.technikum.quizbattle.model.Player;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final QuizServer server;

    private Player player;
    private BufferedWriter writer;

    public ClientHandler(Socket socket, QuizServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try (Socket client = socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(
                             client.getInputStream(),
                             StandardCharsets.UTF_8
                     )
             );
             BufferedWriter output = new BufferedWriter(
                     new OutputStreamWriter(
                             client.getOutputStream(),
                             StandardCharsets.UTF_8
                     )
             )) {

            writer = output;

            String message;

            while ((message = reader.readLine()) != null) {
                handleMessage(message);
            }

        } catch (IOException e) {
            System.err.println("Clientfehler: " + e.getMessage());
        } finally {
            if (player != null) {
                server.unregisterPlayer(player);
            }
        }
    }

    private void handleMessage(String message) throws IOException {
        String[] parts = message.split("\\|", -1);

        if (parts[0].equals("JOIN") && parts.length == 2) {
            registerPlayer(parts[1]);

        } else if (parts[0].equals("START") && parts.length == 1) {
            if (player == null) {
                sendMessage("ERROR|Bitte zuerst anmelden");
            } else {
                server.startGame(player, this);
            }

        } else if (parts[0].equals("ANSWER") && parts.length == 3) {
            handleAnswer(parts);

        } else {
            sendMessage("ERROR|Unbekannte Nachricht");
        }
    }

    private void registerPlayer(String playerName) throws IOException {
        if (player != null) {
            sendMessage("ERROR|Bereits registriert");
            return;
        }

        try {
            Player newPlayer = new Player(playerName);

            if (server.registerPlayer(newPlayer, this)) {
                player = newPlayer;
            }

        } catch (IllegalArgumentException e) {
            sendMessage("ERROR|Ungültiger Spielername");
        }
    }

    private void handleAnswer(String[] parts) throws IOException {
        if (player == null) {
            sendMessage("ERROR|Bitte zuerst anmelden");
            return;
        }

        try {
            int questionId = Integer.parseInt(parts[1]);
            int answerIndex = Integer.parseInt(parts[2]);

            server.submitAnswer(player, this, questionId, answerIndex);

        } catch (NumberFormatException e) {
            sendMessage("ERROR|Ungültiges Antwortformat");
        }
    }

    public synchronized void sendMessage(String message) throws IOException {
        writer.write(message);
        writer.newLine();
        writer.flush();
    }

    public void closeConnection() {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
