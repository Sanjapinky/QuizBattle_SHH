package at.technikum.quizbattle.controller;

import at.technikum.quizbattle.Main;
import at.technikum.quizbattle.network.QuizClient;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controls the start view, validates user input
 * and opens the quiz view.
 */
public class StartController {

    @FXML
    private TextField serverIpField;

    @FXML
    private TextField playerNameField;

    @FXML
    private TextField portField;

    @FXML
    private Button connectButton;

    @FXML
    private Button startButton;

    @FXML
    private Button createQuestionButton;

    @FXML
    private Label statusLabel;

    /**
     * Initializes the start view with default values.
     */
    @FXML
    private void initialize() {

        serverIpField.setText("127.0.0.1");
        portField.setText("5000");

        // Temporarily enable the start button for local GUI testing.
        startButton.setDisable(false);
        startButton.setText("Quiz lokal testen");

        // Question creation is not available yet.
        createQuestionButton.setDisable(true);

        statusLabel.setText("Nicht verbunden");
    }

    /**
     * Validates the player name, server address
     * and port number before connecting.
     */
    @FXML
    private void onConnectButtonClick() {

        String playerName = playerNameField.getText().trim();
        String serverIP = serverIpField.getText().trim();

        if (playerName.isEmpty()) {
            statusLabel.setText("Bitte Spielernamen eingeben.");
            return;
        }
        if (serverIP.isEmpty()) {
            statusLabel.setText("Bitte Server-IP eingeben.");
            return;
        }

        try {
            int port = Integer.parseInt(portField.getText().trim());

            if (port < 1 || port > 65535) {
                statusLabel.setText("Ungültige Portnummer.");
                return;
            }

            connectToServer(serverIP, port);

        } catch (NumberFormatException e) {
            statusLabel.setText("Portnummer muss eine Zahl sein.");
        }
    }


    /**
     * Opens the quiz view and passes the player's name
     * to the QuizController.
     *
     * @param event the action event triggered by the start button
     */
    @FXML
    private void onStartButtonClick(ActionEvent event) {

        String playerName = playerNameField.getText().trim();

        if (playerName.isEmpty()) {
            statusLabel.setText("Bitte Spielernamen eingeben.");
            return;
        }
        try {

            // Load the quiz view from the FXML file.
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("quiz-view.fxml"));

            Scene scene = new Scene(loader.load(), 800, 600);

            // Pass the player's name to the QuizController.
            QuizController controller = loader.getController();
            controller.setPlayerName(playerName);

            // Get the current window and replace its scene.
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            statusLabel.setText("Quizfenster konnte nicht geladen werden.");
        }
    }

    private void connectToServer(String serverIP, int port) {
        connectButton.setDisable(true);
        statusLabel.setText("Verbindung wird aufgebaut ...");
        Task<Void> connetionTask = new Task<>() {

            @Override
            protected Void call() throws IOException {
                QuizClient client = new QuizClient();
                try {
                    client.connect(serverIP, port);
                }finally {
                    client.close();
                }
                return null;
            }
        };
        connetionTask.setOnSucceeded(event -> {statusLabel.setText("TCP-Verbindungstest erfolgreich.");
            connectButton.setDisable(false);
        });
        connetionTask.setOnFailed(event -> {statusLabel.setText("Verbindung zum Server fehlgeschlagen.");
        connectButton.setDisable(false);
        });
        Thread thread = new Thread(connetionTask);
        thread.setDaemon(true);
        thread.start();


    }
}