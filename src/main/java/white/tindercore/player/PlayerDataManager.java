package white.tindercore.player;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {

    private static PlayerDataManager instance;
    private final Map<UUID, PlayerRole> roles = new LinkedHashMap<>();

    private PlayerDataManager() {}

    public static PlayerDataManager getInstance() {
        if (instance == null) {
            instance = new PlayerDataManager();
        }
        return instance;
    }

    public PlayerRole getRole(ServerPlayerEntity player) {
        return getRole(player.getUuid());
    }

    public PlayerRole getRole(UUID uuid) {
        PlayerRole role = roles.get(uuid);
        if (role == null) {
            return PlayerRole.NONE;
        }
        return role;
    }

    public void setRole(ServerPlayerEntity player, PlayerRole role) {
        roles.put(player.getUuid(), role);
    }

    public void clearRole(ServerPlayerEntity player) {
        roles.remove(player.getUuid());
    }

    public Map<UUID, PlayerRole> getAllRoles() {
        return roles;
    }

    public void clearAll() {
        roles.clear();
    }
}
