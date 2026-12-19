package at.technikum.quizbattle.controller;

import at.technikum.quizbattle.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controls the quiz view, answer selection, score display
 * and navigation to the result view.
 */
public class QuizController {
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

    /**
     * Initializes the quiz view after loading the FXML file.
     */
    @FXML
    private void initialize() {
        playerLabel.setText("Spieler: Sanja");
        scoreLabel.setText("Punkte: 0");
        progressLabel.setText("Frage 1 von 5");

        // Temporary sample question for local GUI testing.
        // TODO: Receive quiz questions from the server.
        showQuestion("Was bedeutet JVM?",
                "Java Virtual Machine",
                "Java Variable Method",
                "Java Visual Manager",
                "Java Verified Module");
        updateScore(0);
        updateProgress(1, 5);
    }

    /**
     * Displays a new question with four answer options
     * and enables answer selection.
     *
     * @param question the question text
     * @param a the first answer option
     * @param b the second answer option
     * @param c the third answer option
     * @param d the fourth answer option
     */
    public void showQuestion(String question, String a, String b, String c, String d) {
        questionLabel.setText(question);
        answerA.setText(a);
        answerB.setText(b);
        answerC.setText(c);
        answerD.setText(d);

        answerGroup.selectToggle(null);

        answerA.setDisable(false);
        answerB.setDisable(false);
        answerC.setDisable(false);
        answerD.setDisable(false);

        submitButton.setDisable(false);
        statusLabel.setText("");
    }

    /**
     * Validates the selected answer and prevents
     * multiple submissions for the same question.
     */
    @FXML
    private void onSubmitAnswer()  {
        RadioButton selectedAnswer = (RadioButton)  answerGroup.getSelectedToggle();

        // Check if an answer has been selected.
        if (selectedAnswer == null) {
            statusLabel.setText("Bitte eine Antwort auswählen.\n");
            return;
        }
        statusLabel.setText("Ausgewählte Antwort: " + selectedAnswer.getText());

        // TODO: Send the selected answer to the server.
        // Disable further submissions for the current question.
        submitButton.setDisable(true);

        answerA.setDisable(true);
        answerB.setDisable(true);
        answerC.setDisable(true);
        answerD.setDisable(true);

    }

    /**
     * Displays the current player's name.
     *
     * @param playerName the name of the player
     */
    public void setPlayerName(String playerName) {
        playerLabel.setText("Spieler" + playerName);
    }


    /**
     * Updates the player's current score.
     *
     * @param score the current number of points
     */
    public void updateScore(int score) {
        scoreLabel.setText("Punkte: " + score);
    }


    /**
     * Updates the question progress display.
     *
     * @param current the current question number
     * @param total the total number of questions
     */
    public void updateProgress(int current, int total) {
        progressLabel.setText("Frage " + current + "/" + total);
    }


    /**
     * Opens the result view and passes the final game results
     * to the ResultController.
     *
     * @param winner the winner or tie message
     * @param score the player's final score
     * @param totalQuestions the total number of questions
     * @param ranking the results of all players
     */
    public void openResultView(String winner, int score, int totalQuestions, String ranking) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("result-view.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);

            // Pass the game results to the ResultController.
            ResultController controller = loader.getController();
            controller.showResult(winner, score, totalQuestions,ranking);

            // Get the current window and replace its scene.
            Stage stage = (Stage) submitButton.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            statusLabel.setText("Ergebnisfenster konnte nicht geladen werden.");
        }
    }

}
