package at.technikum.quizbattle.model;


/**
 * Represents a registered quiz player.
 */
public class Player {

    private final String name;

    public Player(String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Ungültiger Spielername.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }
}
