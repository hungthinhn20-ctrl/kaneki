package com.libra.kagune;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class KaguneState {
    public static final Set<UUID> ACTIVE_PLAYERS = new HashSet<>();

    public static boolean isActive(UUID uuid) {
        return ACTIVE_PLAYERS.contains(uuid);
    }

    public static boolean toggle(UUID uuid) {
        if (ACTIVE_PLAYERS.contains(uuid)) {
            ACTIVE_PLAYERS.remove(uuid);
            return false;
        } else {
            ACTIVE_PLAYERS.add(uuid);
            return true;
        }
    }

    // Payload gửi từ Client lên Server khi bấm phím R
    public record TogglePayload() implements CustomPayload {
        public static final Id<TogglePayload> ID = new Id<>(Identifier.of(KaguneMod.MOD_ID, "toggle_kagune"));
        public static final PacketCodec<RegistryByteBuf, TogglePayload> CODEC =
            PacketCodec.unit(new TogglePayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}
