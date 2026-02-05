package white.tindercore.game;

import java.util.HashMap;
import java.util.Map;

public class GameRegistry {

    private static GameRegistry instance;
    private GameType activeGame = GameType.NONE;
    private final Map<GameType, IGameMode> registeredGames = new HashMap<>();

    private GameRegistry() {}

    public static GameRegistry getInstance() {
        if (instance == null) {
            instance = new GameRegistry();
        }
        return instance;
    }

    public static void init() {
        getInstance();
    }

    public void registerGame(GameType type, IGameMode mode) {
        registeredGames.put(type, mode);
    }

    public IGameMode getGame(GameType type) {
        return registeredGames.get(type);
    }

    public GameType getActiveGame() {
        return activeGame;
    }

    public void setActiveGame(GameType type) {
        this.activeGame = type;
    }

    public boolean isGameActive() {
        return activeGame != GameType.NONE;
    }

    public void clearActiveGame() {
        this.activeGame = GameType.NONE;
    }

    public IGameMode getActiveGameMode() {
        return registeredGames.get(activeGame);
    }
}
