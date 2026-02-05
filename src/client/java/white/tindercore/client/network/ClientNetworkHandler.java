package white.tindercore.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import white.tindercore.client.TabClientData;
import white.tindercore.network.TabSyncPayload;

import java.util.Map;
import java.util.UUID;

public class ClientNetworkHandler {

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(TabSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                TabClientData.setVisible(payload.visible());
                TabClientData.clearAll();

                for (Map.Entry<UUID, TabSyncPayload.PlayerData> entry : payload.players().entrySet()) {
                    TabSyncPayload.PlayerData data = entry.getValue();
                    TabClientData.updatePlayer(entry.getKey(), data.name(), data.points(), data.lives(), data.winHearts());
                }
            });
        });
    }
}
