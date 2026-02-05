package white.tindercore.game;

import net.minecraft.server.MinecraftServer;

public interface IGameMode {

    GameType getType();

    void start(MinecraftServer server);

    void stop(MinecraftServer server);

    void reset();

    void tick(MinecraftServer server);

    String getState();
}
