package white.tindercore.tab;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import white.tindercore.player.PlayerStats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TabManager {

    private static TabManager instance;
    private final Map<UUID, PlayerStats> players = new LinkedHashMap<>();
    private TabMode currentMode = TabMode.POINTS;
    private boolean visible = true;

    private TabManager() {}

    public static TabManager getInstance() {
        if (instance == null) {
            instance = new TabManager();
        }
        return instance;
    }

    public static void init() {
        getInstance();
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean value) {
        visible = value;
    }

    public TabMode getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(TabMode mode) {
        currentMode = mode;
    }

    public PlayerStats getOrCreate(ServerPlayerEntity player) {
        return getOrCreate(player.getUuid(), player.getGameProfile().getName());
    }

    public PlayerStats getOrCreate(UUID uuid, String name) {
        PlayerStats stats = players.get(uuid);
        if (stats == null) {
            stats = new PlayerStats(uuid, name);
            players.put(uuid, stats);
        } else {
            stats.setName(name);
        }
        return stats;
    }

    public PlayerStats get(UUID uuid) {
        return players.get(uuid);
    }

    public void remove(UUID uuid) {
        players.remove(uuid);
    }

    public List<PlayerStats> getOrderedForDisplay(int limit) {
        List<PlayerStats> list = new ArrayList<>(players.values());
        list.sort(
                Comparator
                        .comparingInt(PlayerStats::getPoints).reversed()
                        .thenComparingInt(PlayerStats::getWinHearts).reversed()
        );
        if (limit > 0 && list.size() > limit) {
            return list.subList(0, limit);
        }
        return list;
    }

    public List<PlayerStats> getAllOrderedByWins() {
        List<PlayerStats> list = new ArrayList<>(players.values());
        list.sort(
                Comparator
                        .comparingInt(PlayerStats::getWinHearts).reversed()
                        .thenComparingInt(PlayerStats::getPoints).reversed()
        );
        return list;
    }

    public void clear() {
        players.clear();
    }

    public Map<UUID, PlayerStats> getAll() {
        return players;
    }

    public void syncWithOnlinePlayers(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            getOrCreate(player);
        }
    }

    public void resetAll() {
        clear();
    }
}
