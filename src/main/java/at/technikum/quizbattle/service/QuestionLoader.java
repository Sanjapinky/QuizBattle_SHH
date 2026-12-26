
package at.technikum.quizbattle.service;

import at.technikum.quizbattle.model.Question;
import at.technikum.quizbattle.model.MultipleChoiceQuestion;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class QuestionLoader {

    public List<Question> loadQuestions() throws IOException {

        List<Question> questions = new ArrayList<>();

        InputStream inputStream =
                getClass().getResourceAsStream("/questions.csv");

        if (inputStream == null) {
            throw new IOException("questions.csv not found");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream,
                        StandardCharsets.UTF_8))) {

            // Skip the CSV header
            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(";");

                String text = parts[0];

                String[] answers = {
                        parts[1],
                        parts[2],
                        parts[3],
                        parts[4]
                };

                int correctAnswerIndex =
                        Integer.parseInt(parts[5]);

                Question question = new MultipleChoiceQuestion(
                        text, answers, correctAnswerIndex
                );

                questions.add(question);
            }
        }

        return questions;
    }
}
