package white.tindercore.game;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public class GameManager {

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(GameManager::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        GameRegistry registry = GameRegistry.getInstance();
        if (registry.isGameActive()) {
            IGameMode mode = registry.getActiveGameMode();
            if (mode != null) {
                mode.tick(server);
            }
        }
    }
}
