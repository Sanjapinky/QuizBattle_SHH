
package at.technikum.quizbattle.controller;

import at.technikum.quizbattle.Main;
import at.technikum.quizbattle.network.QuizClient;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class QuizController {

    private QuizClient quizClient;

    private final IntegerProperty currentQuestion =
            new SimpleIntegerProperty(0);

    private final IntegerProperty totalQuestions =
            new SimpleIntegerProperty(0);

    @FXML
    private Label playerLabel;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label progressLabel;

    @FXML
    private Label questionLabel;

    @FXML
    private RadioButton answerA;

    @FXML
    private RadioButton answerB;

    @FXML
    private RadioButton answerC;

    @FXML
    private RadioButton answerD;

    @FXML
    private ToggleGroup answerGroup;

    @FXML
    private Button submitButton;

    @FXML
    private Label statusLabel;

    @FXML
    private void initialize() {
        playerLabel.setText("Spieler:");
        scoreLabel.setText("Punkte: 0");
        questionLabel.setText("Warte auf Quizfrage ...");

        progressLabel.textProperty().bind(
                Bindings.format(
                        "Frage %d/%d",
                        currentQuestion,
                        totalQuestions
                )
        );

        setAnswersDisabled(true);
    }

    public void startNetworkGame(
            QuizClient client,
            int questionId,
            int total
    ) {
        this.quizClient = client;

        updateProgress(questionId, total);

        listenForServerMessages();
    }

    public void showQuestion(
            String question,
            String a,
            String b,
            String c,
            String d
    ) {
        questionLabel.setText(question);

        answerA.setText(a);
        answerB.setText(b);
        answerC.setText(c);
        answerD.setText(d);

        answerGroup.selectToggle(null);

        setAnswersDisabled(false);
        statusLabel.setText("");
    }

    @FXML
    private void onSubmitAnswer() {

        if (quizClient == null) {
            statusLabel.setText("Keine Serververbindung.");
            return;
        }

        RadioButton selectedAnswer =
                (RadioButton) answerGroup.getSelectedToggle();

        if (selectedAnswer == null) {
            statusLabel.setText("Bitte eine Antwort auswählen.");
            return;
        }

        int answerIndex;

        if (selectedAnswer == answerA) {
            answerIndex = 0;
        } else if (selectedAnswer == answerB) {
            answerIndex = 1;
        } else if (selectedAnswer == answerC) {
            answerIndex = 2;
        } else {
            answerIndex = 3;
        }

        setAnswersDisabled(true);

        statusLabel.setText("Warte auf andere Spieler ...");

        int questionId = currentQuestion.get();

        QuizClient client = quizClient;

        Task<Void> answerTask = new Task<>() {

            @Override
            protected Void call() throws IOException {
                client.sendAnswer(questionId, answerIndex);
                return null;
            }
        };

        answerTask.setOnFailed(event -> {
            statusLabel.setText(
                    "Fehler beim Senden der Antwort: "
                            + answerTask.getException().getMessage()
            );

            setAnswersDisabled(true);
            closeConnection();
        });

        Thread thread = new Thread(answerTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void listenForServerMessages() {

        QuizClient client = quizClient;

        Task<Void> listenerTask = new Task<>() {

            @Override
            protected Void call() throws IOException {

                String message;

                while ((message = client.receiveMessage()) != null) {

                    String[] parts = message.split("\\|", -1);

                    switch (parts[0]) {

                        case "QUESTION":

                            if (parts.length != 7) {
                                throw new IOException(
                                        "Ungültiges Frageformat."
                                );
                            }

                            int questionId =
                                    Integer.parseInt(parts[1]);

                            String question = decode(parts[2]);
                            String a = decode(parts[3]);
                            String b = decode(parts[4]);
                            String c = decode(parts[5]);
                            String d = decode(parts[6]);

                            Platform.runLater(() -> {

                                QuizController.this.updateProgress(
                                        questionId,
                                        totalQuestions.get()
                                );

                                showQuestion(question, a, b, c, d);
                            });

                            break;

                        case "SCORE":

                            if (parts.length != 2) {
                                throw new IOException(
                                        "Ungültiges Punkteformat."
                                );
                            }

                            int score = Integer.parseInt(parts[1]);

                            Platform.runLater(() -> {
                                updateScore(score);

                                statusLabel.setText(
                                        "Warte auf andere Spieler ..."
                                );
                            });

                            break;

                        case "RESULT":

                            if (parts.length != 5) {
                                throw new IOException(
                                        "Ungültiges Ergebnisformat."
                                );
                            }

                            String winner = decode(parts[1]);
                            int finalScore = Integer.parseInt(parts[2]);
                            int total = Integer.parseInt(parts[3]);
                            String ranking = decode(parts[4]);

                            Platform.runLater(() -> {

                                setAnswersDisabled(true);

                                openResultView(
                                        winner,
                                        finalScore,
                                        total,
                                        ranking
                                );

                                closeConnection();
                            });

                            return null;

                        case "ERROR":

                            String error = message.substring(6);

                            Platform.runLater(() ->
                                    statusLabel.setText(error)
                            );

                            break;

                        default:

                            throw new IOException(
                                    "Unbekannte Servernachricht."
                            );
                    }
                }

                throw new IOException(
                        "Server hat die Verbindung geschlossen."
                );
            }
        };

        listenerTask.setOnFailed(event -> {

            statusLabel.setText(
                    "Verbindung verloren: "
                            + listenerTask.getException().getMessage()
            );

            setAnswersDisabled(true);
            closeConnection();
        });

        Thread thread = new Thread(listenerTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void setAnswersDisabled(boolean disabled) {
        answerA.setDisable(disabled);
        answerB.setDisable(disabled);
        answerC.setDisable(disabled);
        answerD.setDisable(disabled);
        submitButton.setDisable(disabled);
    }

    public void setPlayerName(String playerName) {
        playerLabel.setText("Spieler: " + playerName);
    }

    public void updateScore(int score) {
        scoreLabel.setText("Punkte: " + score);
    }

    public void updateProgress(int current, int total) {
        currentQuestion.set(current);
        totalQuestions.set(total);
    }

    public void openResultView(
            String winner,
            int score,
            int totalQuestions,
            String ranking
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("result-view.fxml")
            );

            Scene scene = new Scene(loader.load(), 800, 600);

            ResultController controller = loader.getController();

            controller.showResult(
                    winner,
                    score,
                    totalQuestions,
                    ranking
            );

            Stage stage =
                    (Stage) submitButton.getScene().getWindow();

            stage.setScene(scene);

        } catch (IOException e) {

            statusLabel.setText(
                    "Ergebnisfenster konnte nicht geladen werden."
            );
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private void closeConnection() {

        if (quizClient == null) {
            return;
        }

        try {
            quizClient.close();

        } catch (IOException e) {
            System.err.println(e.getMessage());

        } finally {
            quizClient = null;
        }
    }
}
