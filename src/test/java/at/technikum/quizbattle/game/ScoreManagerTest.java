package at.technikum.quizbattle.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests score management and winner determination.
 */
public class ScoreManagerTest {
    private ScoreManager scoreManager;

    @BeforeEach
    void setup() {
        scoreManager = new ScoreManager();
    }

    @Test
    void testRegisterPlayer() {
        scoreManager.registerPlayer("Sanja");
        assertEquals(0, scoreManager.getScore("Sanja"));

    }

    @Test
    void testCorrectAnswer() {
        scoreManager.registerPlayer("Sanja");
        scoreManager.addAnswer("Sanja", true);
        assertEquals(1, scoreManager.getScore("Sanja"));
    }

    @Test
    void testWrongAnswer() {
        scoreManager.registerPlayer("Sanja");
        scoreManager.addAnswer("Sanja", false);
        assertEquals(0, scoreManager.getScore("Sanja"));
    }

    @Test
    void testDuplicateAnswer() {
        scoreManager.registerPlayer("Sanja");
        scoreManager.addAnswer("Sanja", true);
        scoreManager.registerPlayer("Sanja");
        assertEquals(1, scoreManager.getScore("Sanja"));
    }

    @Test
    void testUnknownPlayer() {
        assertThrows(IllegalArgumentException.class,
                () -> scoreManager.getScore("Unknown"));
        assertThrows(IllegalArgumentException.class,
                () -> scoreManager.addAnswer("Unknown", true));
    }



    @Test
    void testSingleWinner(){
        scoreManager.registerPlayer("Sanja");
        scoreManager.registerPlayer("Haril");
        scoreManager.addAnswer("Haril", true);
        assertEquals(List.of("Haril"), scoreManager.getWinners());
        assertEquals("Gewinner: Haril", scoreManager.getWinnerText());
    }

    @Test
    void testTie(){
        scoreManager.registerPlayer("Sanja");
        scoreManager.registerPlayer("Hesam");
        scoreManager.registerPlayer("Harir");

        scoreManager.addAnswer("Sanja", true);
        scoreManager.addAnswer("Harir", true);
        assertEquals(List.of("Sanja", "Harir"), scoreManager.getWinners());
        assertEquals("Gleichstand: Sanja, Harir", scoreManager.getWinnerText());
    }

    @Test
    void testNoPlayers(){
        assertTrue(scoreManager.getWinners().isEmpty());
        assertEquals("Keine Spieler vorhanden", scoreManager.getWinnerText());
    }

    @Test
    void testScoreCopy(){
        scoreManager.registerPlayer("Sanja");
        Map<String, Integer> copy = scoreManager.getScores();
        copy.put("Sanja", 100);
        assertEquals(0, scoreManager.getScore("Sanja"));

    }


}

