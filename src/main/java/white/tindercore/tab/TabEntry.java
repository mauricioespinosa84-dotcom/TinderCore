package white.tindercore.tab;

import java.util.UUID;

public class TabEntry {

    private final UUID uuid;
    private String name;
    private int points;
    private int lives;
    private int winHearts;

    public TabEntry(UUID uuid, String name) {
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

    public void setPoints(int points) {
        this.points = points;
    }

    public void addPoints(int amount) {
        this.points += amount;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public void decrementLife() {
        if (this.lives > 0) {
            this.lives--;
        }
    }

    public int getWinHearts() {
        return winHearts;
    }

    public void addWinHeart() {
        this.winHearts++;
    }

    public void resetWinHearts() {
        this.winHearts = 0;
    }
}