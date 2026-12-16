
package at.technikum.quizbattle.controller;

import at.technikum.quizbattle.model.Question;
import at.technikum.quizbattle.service.QuestionLoader;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;
import java.util.List;

public class QuizController {

    @FXML
    private Label progressLabel;

    @FXML
    private Label questionLabel;

    @FXML
    private Label feedbackLabel;

    @FXML
    private Button answerButton1;

    @FXML
    private Button answerButton2;

    @FXML
    private Button answerButton3;

    @FXML
    private Button answerButton4;

    @FXML
    private Button nextButton;

    private List<Question> questions;
    private int currentQuestionIndex = 0;

    @FXML
    public void initialize() {

        try {
            QuestionLoader loader = new QuestionLoader();
            questions = loader.loadQuestions();

            if (!questions.isEmpty()) {
                showQuestion();
            } else {
                questionLabel.setText("Keine Fragen vorhanden.");
                setAnswersDisabled(true);
                nextButton.setDisable(true);
            }

        } catch (IOException e) {
            questionLabel.setText("Fehler beim Laden der Fragen.");
            setAnswersDisabled(true);
            nextButton.setDisable(true);
        }
    }

    private void showQuestion() {

        Question question = questions.get(currentQuestionIndex);

        progressLabel.setText(
                "Frage " + (currentQuestionIndex + 1)
                        + " von " + questions.size()
        );

        questionLabel.setText(question.getText());

        String[] answers = question.getAnswers();

        answerButton1.setText(answers[0]);
        answerButton2.setText(answers[1]);
        answerButton3.setText(answers[2]);
        answerButton4.setText(answers[3]);

        feedbackLabel.setText("");

        setAnswersDisabled(false);
        nextButton.setDisable(true);
    }

    @FXML
    private void onAnswer1() {
        checkAnswer(0);
    }

    @FXML
    private void onAnswer2() {
        checkAnswer(1);
    }

    @FXML
    private void onAnswer3() {
        checkAnswer(2);
    }

    @FXML
    private void onAnswer4() {
        checkAnswer(3);
    }

    private void checkAnswer(int selectedIndex) {

        Question question = questions.get(currentQuestionIndex);

        if (question.isCorrect(selectedIndex)) {
            feedbackLabel.setText("Richtig!");
        } else {
            feedbackLabel.setText("Falsch!");
        }

        setAnswersDisabled(true);
        nextButton.setDisable(false);
    }

    @FXML
    private void onNextQuestion() {

        currentQuestionIndex++;

        if (currentQuestionIndex < questions.size()) {
            showQuestion();
        } else {
            progressLabel.setText("Quiz beendet");
            questionLabel.setText("Alle Fragen beantwortet!");
            feedbackLabel.setText("");

            setAnswersDisabled(true);
            nextButton.setDisable(true);
        }
    }

    private void setAnswersDisabled(boolean disabled) {

        answerButton1.setDisable(disabled);
        answerButton2.setDisable(disabled);
        answerButton3.setDisable(disabled);
        answerButton4.setDisable(disabled);
    }
}
