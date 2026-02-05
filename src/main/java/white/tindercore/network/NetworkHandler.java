package white.tindercore.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import white.tindercore.player.PlayerStats;
import white.tindercore.tab.TabManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NetworkHandler {

    public static void registerServer() {
        PayloadTypeRegistry.playS2C().register(TabSyncPayload.ID, TabSyncPayload.CODEC);
    }

    public static TabSyncPayload buildPayload() {
        Map<UUID, TabSyncPayload.PlayerData> playerMap = new HashMap<>();
        for (Map.Entry<UUID, PlayerStats> entry : TabManager.getInstance().getAll().entrySet()) {
            PlayerStats stats = entry.getValue();
            playerMap.put(entry.getKey(), new TabSyncPayload.PlayerData(
                    stats.getName(),
                    stats.getPoints(),
                    stats.getLives(),
                    stats.getWinHearts()
            ));
        }
        return new TabSyncPayload(playerMap, TabManager.getInstance().isVisible());
    }

    public static void syncToPlayer(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, buildPayload());
    }

    public static void syncToAll(Iterable<ServerPlayerEntity> players) {
        TabSyncPayload payload = buildPayload();
        for (ServerPlayerEntity player : players) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
