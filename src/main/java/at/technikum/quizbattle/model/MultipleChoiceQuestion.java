package at.technikum.quizbattle.model;

public class MultipleChoiceQuestion extends Question {

    private final String[] answers;
    private final int correctAnswerIndex;

    public MultipleChoiceQuestion(String text, String[] answers,
                                  int correctAnswerIndex) {
        super(text);

        if (answers == null || answers.length != 4) {
            throw new IllegalArgumentException(
                    "Exactly four answers are required.");
        }

        if (correctAnswerIndex < 0 || correctAnswerIndex >= 4) {
            throw new IllegalArgumentException(
                    "Invalid correct answer index.");
        }

        this.answers = answers.clone();
        this.correctAnswerIndex = correctAnswerIndex;
    }

    public String[] getAnswers() {
        return answers.clone();
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    @Override
    public boolean isCorrect(int selectedAnswerIndex) {
        return selectedAnswerIndex == correctAnswerIndex;
    }
}