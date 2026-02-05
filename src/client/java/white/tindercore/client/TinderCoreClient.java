package white.tindercore.client;

import net.fabricmc.api.ClientModInitializer;
import white.tindercore.client.hud.TabHudRenderer;
import white.tindercore.client.network.ClientNetworkHandler;

public class TinderCoreClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientNetworkHandler.register();
        TabHudRenderer.register();
    }
}
