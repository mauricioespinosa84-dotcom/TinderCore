package white.tindercore;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import white.tindercore.command.GameCommand;
import white.tindercore.command.TabCommand;
import white.tindercore.game.GameManager;
import white.tindercore.game.GameRegistry;
import white.tindercore.network.NetworkHandler;
import white.tindercore.tab.TabManager;

public class TinderCore implements ModInitializer {

    public static final String MOD_ID = "tindercore";

    @Override
    public void onInitialize() {
        GameRegistry.init();
        TabManager.init();
        NetworkHandler.registerServer();
        GameManager.register();
        GameCommand.register();
        TabCommand.register();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            NetworkHandler.syncToPlayer(handler.player);
        });
    }
}
