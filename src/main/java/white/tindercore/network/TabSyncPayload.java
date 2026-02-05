package white.tindercore.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import white.tindercore.TinderCore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record TabSyncPayload(Map<UUID, PlayerData> players, boolean visible) implements CustomPayload {

    public static final CustomPayload.Id<TabSyncPayload> ID = new CustomPayload.Id<>(Identifier.of(TinderCore.MOD_ID, "tab_sync"));

    public static final PacketCodec<RegistryByteBuf, TabSyncPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.map(HashMap::new, Uuids.PACKET_CODEC, PlayerData.CODEC), TabSyncPayload::players,
            PacketCodecs.BOOL, TabSyncPayload::visible,
            TabSyncPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public record PlayerData(String name, int points, int lives, int winHearts) {
        public static final PacketCodec<RegistryByteBuf, PlayerData> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, PlayerData::name,
                PacketCodecs.INTEGER, PlayerData::points,
                PacketCodecs.INTEGER, PlayerData::lives,
                PacketCodecs.INTEGER, PlayerData::winHearts,
                PlayerData::new
        );
    }
}