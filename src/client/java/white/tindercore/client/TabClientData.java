package white.tindercore.client;

import white.tindercore.player.PlayerStats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TabClientData {

    private static final Map<UUID, PlayerStats> clientPlayers = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> playerAddedTime = new ConcurrentHashMap<>();
    private static boolean visible = true;

    public static void setVisible(boolean value) {
        visible = value;
        System.out.println("[TabClientData] Visibility set to: " + value);
    }

    public static boolean isVisible() {
        return visible;
    }

    public static void updatePlayer(UUID uuid, String name, int points, int lives, int winHearts) {
        boolean isNew = !clientPlayers.containsKey(uuid);

        PlayerStats stats = clientPlayers.computeIfAbsent(uuid, id -> new PlayerStats(id, name));
        stats.setName(name);
        stats.setPoints(points);
        stats.setLives(lives);

        int currentHearts = stats.getWinHearts();
        for (int i = currentHearts; i < winHearts; i++) {
            stats.addWinHeart();
        }

        if (isNew) {
            playerAddedTime.put(uuid, System.currentTimeMillis());
        }

        System.out.println("[TabClientData] Updated player: " + name + " (" + points + " pts)");
    }

    public static float getAnimationProgress(UUID uuid) {
        Long addedTime = playerAddedTime.get(uuid);
        if (addedTime == null) return 1.0f;

        long elapsed = System.currentTimeMillis() - addedTime;
        float duration = 300f;

        if (elapsed >= duration) {
            playerAddedTime.remove(uuid);
            return 1.0f;
        }

        float progress = elapsed / duration;
        return 1.0f - (float) Math.pow(1.0f - progress, 3);
    }

    public static void removePlayer(UUID uuid) {
        clientPlayers.remove(uuid);
        playerAddedTime.remove(uuid);
    }

    public static void clearAll() {
        clientPlayers.clear();
        playerAddedTime.clear();
        System.out.println("[TabClientData] All players cleared");
    }

    public static List<PlayerStats> getOrderedPlayers(int limit) {
        List<PlayerStats> list = new ArrayList<>(clientPlayers.values());
        list.sort(Comparator
                .comparingInt(PlayerStats::getPoints).reversed()
                .thenComparingInt(PlayerStats::getWinHearts).reversed()
        );
        if (limit > 0 && list.size() > limit) {
            return list.subList(0, limit);
        }
        return list;
    }
}
