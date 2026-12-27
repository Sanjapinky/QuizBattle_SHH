
package at.technikum.quizbattle.network;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Manages the TCP connection and communication with the quiz server.
 */
public class QuizClient {

    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;

    /**
     * Establishes a TCP connection to the server.
     */
    public void connect(String host, int port) throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 5000);
        socket.setSoTimeout(5000);

        reader = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        writer = new BufferedWriter(
                new OutputStreamWriter(
                        socket.getOutputStream(),
                        StandardCharsets.UTF_8
                )
        );
    }

    /**
     * Registers the player on the server.
     */
    public void join(String playerName) throws IOException {
        sendMessage("JOIN|" + playerName);

        String response = receiveMessage();

        if (response == null) {
            throw new IOException(
                    "Server hat die Verbindung geschlossen."
            );
        }

        if (response.startsWith("ERROR|")) {
            throw new IOException(response.substring(6));
        }

        if (!response.equals("JOIN_OK|" + playerName)) {
            throw new IOException("Ungültige Serverantwort.");
        }

        socket.setSoTimeout(0);
    }

    /**
     * Requests the server to start the quiz.
     */
    public void requestStart() throws IOException {
        sendMessage("START");
    }

    /**
     * Sends the selected answer to the server.
     */
    public void sendAnswer(int questionId, int optionNumber)
            throws IOException {

        sendMessage("ANSWER|" + questionId + "|" + optionNumber);
    }

    /**
     * Receives a message from the server.
     */
    public String receiveMessage() throws IOException {
        return reader.readLine();
    }

    /**
     * Sends a complete protocol message.
     */
    private synchronized void sendMessage(String message)
            throws IOException {

        writer.write(message);
        writer.newLine();
        writer.flush();
    }

    /**
     * Closes the connection to the server.
     */
    public void close() throws IOException {
        if (socket != null) {
            socket.close();
        }
    }
}
