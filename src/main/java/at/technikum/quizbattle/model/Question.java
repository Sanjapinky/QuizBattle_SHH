package at.technikum.quizbattle.model;

public abstract class Question {

    private String text;

    public Question(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public abstract boolean isCorrect(int selectedAnswerIndex);
}