package at.technikum.quizbattle.server;

import at.technikum.quizbattle.game.ScoreManager;
import at.technikum.quizbattle.model.MultipleChoiceQuestion;
import at.technikum.quizbattle.model.Player;
import at.technikum.quizbattle.model.Question;
import at.technikum.quizbattle.service.QuestionLoader;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class QuizServer {

    private static final int ROUND_SIZE = 5;

    private final int port;
    private final Map<String, ClientHandler> players = new LinkedHashMap<>();
    private final Set<String> answeredPlayers = new HashSet<>();

    private List<Question> roundQuestions = List.of();
    private ScoreManager scoreManager;
    private int currentQuestion;
    private boolean roundFinished;

    public QuizServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Quiz server läuft auf port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler =
                        new ClientHandler(clientSocket, this);
                new Thread(clientHandler).start();
            }
        }
    }

    public static void main(String[] args) {
        QuizServer server = new QuizServer(5000);

        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Serverfehler: " + e.getMessage());
        }
    }

    public synchronized boolean registerPlayer(
            Player player, ClientHandler clientHandler
    ) throws IOException {

        if (!roundQuestions.isEmpty()) {
            clientHandler.sendMessage("ERROR|Spiel läuft bereits");
            return false;
        }

        if (players.containsKey(player.getName())) {
            clientHandler.sendMessage("ERROR|Name bereits vergeben");
            return false;
        }

        clientHandler.sendMessage("JOIN_OK|" + player.getName());
        players.put(player.getName(), clientHandler);
        System.out.println("Spieler registriert: " + player.getName());

        return true;
    }

    public synchronized void unregisterPlayer(Player player) {
        players.remove(player.getName());
        answeredPlayers.remove(player.getName());

        if (players.isEmpty()) {
            roundQuestions = List.of();
            scoreManager = null;
            currentQuestion = 0;
            roundFinished = false;
            answeredPlayers.clear();
        } else if (!roundQuestions.isEmpty() && !roundFinished) {
            advanceRoundIfEveryoneAnswered();
        }

        System.out.println("Spieler abgemeldet: " + player.getName());
    }

    public synchronized void startGame(
            Player player, ClientHandler requester
    ) throws IOException {

        if (players.get(player.getName()) != requester) {
            requester.sendMessage("ERROR|Bitte zuerst anmelden");
            return;
        }

        if (!roundQuestions.isEmpty()) {
            requester.sendMessage("ERROR|Spiel läuft bereits");
            return;
        }

        if (players.size() < 2) {
            requester.sendMessage(
                    "ERROR|Mindestens zwei Spieler erforderlich"
            );
            return;
        }

        List<Question> availableQuestions;

        try {
            availableQuestions = new QuestionLoader().loadQuestions();
        } catch (IOException | RuntimeException e) {
            requester.sendMessage(
                    "ERROR|Quizfragen konnten nicht geladen werden"
            );
            return;
        }

        if (availableQuestions.size() < ROUND_SIZE) {
            requester.sendMessage(
                    "ERROR|Mindestens fünf Quizfragen erforderlich"
            );
            return;
        }

        roundQuestions = List.copyOf(
                availableQuestions.subList(0, ROUND_SIZE)
        );

        scoreManager = new ScoreManager();
        currentQuestion = 0;
        roundFinished = false;
        answeredPlayers.clear();

        for (String playerName : players.keySet()) {
            scoreManager.registerPlayer(playerName);
        }

        broadcast("START|" + ROUND_SIZE);
        broadcast(createQuestionMessage(currentQuestion));
    }

    public synchronized void submitAnswer(
            Player player,
            ClientHandler requester,
            int questionId,
            int answerIndex
    ) throws IOException {

        if (players.get(player.getName()) != requester
                || roundQuestions.isEmpty()
                || roundFinished) {
            requester.sendMessage("ERROR|Kein aktives Spiel");
            return;
        }

        if (questionId != currentQuestion + 1) {
            requester.sendMessage("ERROR|Ungültige Fragennummer");
            return;
        }

        if (answerIndex < 0 || answerIndex > 3) {
            requester.sendMessage("ERROR|Ungültige Antwort");
            return;
        }

        if (!answeredPlayers.add(player.getName())) {
            requester.sendMessage("ERROR|Frage bereits beantwortet");
            return;
        }

        boolean correct =
                roundQuestions.get(currentQuestion).isCorrect(answerIndex);

        scoreManager.addAnswer(player.getName(), correct);

        requester.sendMessage(
                "SCORE|" + scoreManager.getScore(player.getName())
        );

        advanceRoundIfEveryoneAnswered();
    }

    private void advanceRoundIfEveryoneAnswered() {
        if (!answeredPlayers.containsAll(players.keySet())) {
            return;
        }

        answeredPlayers.clear();
        currentQuestion++;

        if (currentQuestion < roundQuestions.size()) {
            broadcast(createQuestionMessage(currentQuestion));
        } else {
            sendFinalResults();
        }
    }

    private void sendFinalResults() {
        roundFinished = true;

        Map<String, Integer> scores = scoreManager.getScores();

        String ranking = scores.entrySet().stream()
                .sorted(
                        Map.Entry.<String, Integer>comparingByValue()
                                .reversed()
                )
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining("\n"));

        String winner = encode(scoreManager.getWinnerText());

        for (Map.Entry<String, ClientHandler> entry : players.entrySet()) {
            String result = "RESULT|"
                    + winner + "|"
                    + scores.get(entry.getKey()) + "|"
                    + roundQuestions.size() + "|"
                    + encode(ranking);

            try {
                entry.getValue().sendMessage(result);
            } catch (IOException e) {
                entry.getValue().closeConnection();
            }
        }
    }

    private String createQuestionMessage(int index) {
        MultipleChoiceQuestion question =
                (MultipleChoiceQuestion) roundQuestions.get(index);

        StringBuilder message =
                new StringBuilder("QUESTION|").append(index + 1);

        message.append("|").append(encode(question.getText()));

        for (String answer : question.getAnswers()) {
            message.append("|").append(encode(answer));
        }

        return message.toString();
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private void broadcast(String message) {
        for (ClientHandler handler : players.values()) {
            try {
                handler.sendMessage(message);
            } catch (IOException e) {
                handler.closeConnection();
            }
        }
    }
}
