package io.github.odieusg.odiecraft.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Small API differences between Minecraft versions (1.21.1 side). */
public final class Compat {
    private Compat() {
    }

    public static int getInt(CompoundTag tag, String key, int fallback) {
        return tag.contains(key) ? tag.getInt(key) : fallback;
    }

    public static boolean isOperator(ServerPlayer player) {
        return player.hasPermissions(2);
    }
}
