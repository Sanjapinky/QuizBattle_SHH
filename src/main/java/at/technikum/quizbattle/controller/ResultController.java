package at.technikum.quizbattle.controller;

import at.technikum.quizbattle.Main;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controls the display of the final game results
 * and navigation back to the start view.
 */
public class ResultController {

    @FXML
    public Label statusLabel;

    @FXML
    private Label winnerLabel;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label rankingLabel;


    /**
     * Displays the winner, the player's final score
     * and the results of all players.
     *
     * @param winner the winner or tie message
     * @param score the player's final score
     * @param totalQuestions the total number of questions
     * @param ranking the results of all players
     */
    @FXML
    public void  showResult(String winner, int score, int totalQuestions, String ranking){
        winnerLabel.setText(winner);
        scoreLabel.setText(score+ "/"+ totalQuestions);
        rankingLabel.setText(ranking);
    }

    /**
     * Returns to the start view when the back button is clicked.
     *
     * @param event the action event triggered by the back button
     */
    @FXML
    public void onBackButtonClick(ActionEvent event){
        try {
            // Load the start view from the FXML file.
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("start-view.fxml"));
            Scene scene = new Scene(loader.load(), 800,600);

            // Get the current window and replace its scene.
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            statusLabel.setText("Startmenü konnte nicht geladen werden.");
        }


    }
}
