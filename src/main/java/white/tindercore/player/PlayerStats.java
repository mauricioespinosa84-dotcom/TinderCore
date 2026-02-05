package white.tindercore.player;

import java.util.UUID;

public class PlayerStats {

    private final UUID uuid;
    private String name;
    private int points;
    private int lives;
    private int winHearts;

    public PlayerStats(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.points = 0;
        this.lives = 5;
        this.winHearts = 0;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoints() {
        return points;
    }

    public void addPoints(int amount) {
        this.points += amount;
        if (this.points < 0) this.points = 0;
    }

    public void setPoints(int value) {
        this.points = Math.max(0, value);
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = Math.max(0, lives);
    }

    public void decrementLife() {
        if (this.lives > 0) {
            this.lives -= 1;
        }
    }

    public int getWinHearts() {
        return winHearts;
    }

    public void addWinHeart() {
        this.winHearts += 1;
    }

    public void resetWinHearts() {
        this.winHearts = 0;
    }
}
