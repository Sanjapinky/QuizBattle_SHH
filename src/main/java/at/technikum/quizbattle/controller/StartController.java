package at.technikum.quizbattle.controller;

import at.technikum.quizbattle.Main;
import at.technikum.quizbattle.network.QuizClient;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class StartController {

    private QuizClient quizClient;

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

    @FXML
    private void initialize() {
        serverIpField.setText("127.0.0.1");
        portField.setText("5000");

        startButton.setDisable(true);
        startButton.setText("Quiz starten");

        createQuestionButton.setDisable(true);

        statusLabel.setText("Nicht verbunden");
    }

    @FXML
    private void onConnectButtonClick() {
        String playerName = playerNameField.getText().trim();
        String serverIp = serverIpField.getText().trim();

        if (playerName.isEmpty()) {
            statusLabel.setText("Bitte Spielernamen eingeben.");
            return;
        }

        if (playerName.contains("|")) {
            statusLabel.setText("Spielername darf kein | enthalten.");
            return;
        }

        if (serverIp.isEmpty()) {
            statusLabel.setText("Bitte Server-IP eingeben.");
            return;
        }

        try {
            int port = Integer.parseInt(portField.getText().trim());

            if (port < 1 || port > 65535) {
                statusLabel.setText("Ungültige Portnummer.");
                return;
            }

            connectToServer(playerName, serverIp, port);

        } catch (NumberFormatException e) {
            statusLabel.setText("Portnummer muss eine Zahl sein.");
        }
    }

    @FXML
    private void onStartButtonClick(ActionEvent event) {
        QuizClient client = quizClient;

        if (client == null) {
            statusLabel.setText(
                    "Bitte zuerst mit dem Server verbinden."
            );
            return;
        }

        startButton.setDisable(true);
        statusLabel.setText("Spielstart wird angefragt ...");

        Task<Void> startTask = new Task<>() {
            @Override
            protected Void call() throws IOException {
                client.requestStart();
                return null;
            }
        };

        startTask.setOnFailed(e -> {
            statusLabel.setText(
                    "Fehler beim Starten: "
                            + startTask.getException().getMessage()
            );
            startButton.setDisable(false);
        });

        Thread thread = new Thread(startTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void connectToServer(
            String playerName,
            String host,
            int port
    ) {
        connectButton.setDisable(true);
        startButton.setDisable(true);

        playerNameField.setDisable(true);
        serverIpField.setDisable(true);
        portField.setDisable(true);

        statusLabel.setText("Verbindung wird aufgebaut ...");

        Task<QuizClient> connectionTask = new Task<>() {
            @Override
            protected QuizClient call() throws IOException {
                QuizClient client = new QuizClient();

                try {
                    client.connect(host, port);
                    client.join(playerName);

                    return client;

                } catch (IOException e) {
                    try {
                        client.close();
                    } catch (IOException closeError) {
                        e.addSuppressed(closeError);
                    }

                    throw e;
                }
            }
        };

        connectionTask.setOnSucceeded(event -> {
            quizClient = connectionTask.getValue();

            statusLabel.setText(
                    "Angemeldet als: " + playerName
            );

            startButton.setDisable(false);

            playerNameField.getScene()
                    .getWindow()
                    .setOnCloseRequest(e -> closeConnection());

            waitForGameStart(quizClient, playerName);
        });

        connectionTask.setOnFailed(event -> {
            Throwable error = connectionTask.getException();

            statusLabel.setText(
                    "Anmeldung fehlgeschlagen: "
                            + error.getMessage()
            );

            resetConnectionControls();
        });

        Thread thread = new Thread(connectionTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void waitForGameStart(
            QuizClient client,
            String playerName
    ) {
        Task<String[]> startListener = new Task<>() {
            @Override
            protected String[] call() throws IOException {
                String message;

                while ((message = client.receiveMessage()) != null) {

                    if (message.startsWith("ERROR|")) {
                        String error = message.substring(6);

                        Platform.runLater(() -> {
                            statusLabel.setText(error);
                            startButton.setDisable(false);
                        });

                    } else if (message.startsWith("START|")) {
                        String total = message.substring(6);

                        String question =
                                client.receiveMessage();

                        if (question == null) {
                            throw new IOException(
                                    "Server hat die Verbindung geschlossen."
                            );
                        }

                        String[] parts =
                                question.split("\\|", -1);

                        if (parts.length != 7
                                || !parts[0].equals("QUESTION")) {
                            throw new IOException(
                                    "Ungültige Frage vom Server."
                            );
                        }

                        return new String[] {
                                total,
                                parts[1],
                                decode(parts[2]),
                                decode(parts[3]),
                                decode(parts[4]),
                                decode(parts[5]),
                                decode(parts[6])
                        };
                    }
                }

                throw new IOException(
                        "Server hat die Verbindung geschlossen."
                );
            }
        };

        startListener.setOnSucceeded(event ->
                openQuizView(
                        playerName,
                        startListener.getValue()
                )
        );

        startListener.setOnFailed(event -> {
            statusLabel.setText(
                    "Verbindung verloren: "
                            + startListener.getException().getMessage()
            );

            closeConnection();
            resetConnectionControls();
        });

        Thread thread = new Thread(startListener);
        thread.setDaemon(true);
        thread.start();
    }

    private void openQuizView(
            String playerName,
            String[] question
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("quiz-view.fxml")
            );

            Scene scene = new Scene(
                    loader.load(),
                    800,
                    600
            );

            QuizController controller = loader.getController();

            controller.setPlayerName(playerName);
            controller.updateScore(0);

            int questionId = Integer.parseInt(question[1]);
            int totalQuestions = Integer.parseInt(question[0]);

            controller.updateProgress(
                    questionId,
                    totalQuestions
            );

            controller.showQuestion(
                    question[2],
                    question[3],
                    question[4],
                    question[5],
                    question[6]
            );

            Stage stage = (Stage) startButton
                    .getScene()
                    .getWindow();

            stage.setScene(scene);

            controller.startNetworkGame(
                    quizClient,
                    questionId,
                    totalQuestions
            );

        } catch (IOException | RuntimeException e) {
            System.err.println(e);

            statusLabel.setText(
                    "Quizfenster konnte nicht geladen werden."
            );

            closeConnection();
            resetConnectionControls();
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(
                value,
                StandardCharsets.UTF_8
        );
    }

    private void resetConnectionControls() {
        connectButton.setDisable(false);
        startButton.setDisable(true);

        playerNameField.setDisable(false);
        serverIpField.setDisable(false);
        portField.setDisable(false);
    }

    private void closeConnection() {
        if (quizClient == null) {
            return;
        }

        try {
            quizClient.close();

        } catch (IOException e) {
            System.err.println(
                    "Fehler beim Schließen der Verbindung: "
                            + e.getMessage()
            );

        } finally {
            quizClient = null;
        }
    }
}
