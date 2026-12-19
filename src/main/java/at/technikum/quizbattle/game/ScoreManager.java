package at.technikum.quizbattle.game;

import java.util.*;

/**
 * Manages the scores of all players during a quiz game.
 */
public class ScoreManager {

    private final Map<String,Integer> scores = new LinkedHashMap<>();


    /**
     * Registers a player with an initial score of zero.
     *
     * @param playerName the name of the player
     */
    public synchronized void registerPlayer(String playerName) {
        scores.putIfAbsent(playerName,0);
    }

    /**
     * Awards one point for a correct answer.
     *
     * @param playerName the name of the player
     * @param correct whether the answer is correct
     */
    public synchronized void addAnswer(String playerName, boolean correct){
        if(!scores.containsKey(playerName)){
            throw new IllegalArgumentException("Unbekannte Spieler");
        }
        if (correct){
            scores.put(playerName,scores.get(playerName) + 1);
        }
    }

    /**
     * Returns the current score of a registered player.
     */
    public synchronized int getScore(String playerName){
        if(!scores.containsKey(playerName)){
            throw new IllegalArgumentException("Unbekannte Spieler");
        }
        return scores.get(playerName);
    }

    /**
     * Returns a copy of all player scores.
     */
    public synchronized Map<String, Integer> getScores() {
        return new LinkedHashMap<>(scores);
    }

    /**
     * Returns all players with the highest score.
     *
     * @return the winners of the quiz game
     */
    public synchronized List<String> getWinners(){
        List<String> winners = new ArrayList<>();
        if(scores.isEmpty()){
            return winners;
        }
        int highestScore = Collections.max(scores.values());
        for(Map.Entry<String, Integer> entry : scores.entrySet()){
            if(entry.getValue() == highestScore){
                winners.add(entry.getKey());
            }
        }
        return winners;

    }

    /**
     * Returns a message describing the winner or a tie.
     */
    public synchronized String getWinnerText(){
        List<String> winners = getWinners();

        if(winners.isEmpty()){
            return "Keine Spieler vorhanden";
        }
        if(winners.size() == 1){
            return "Gewinner: "+winners.get(0);
        }
        return "Gleichstand: "+String.join(", ", winners);
    }

}
