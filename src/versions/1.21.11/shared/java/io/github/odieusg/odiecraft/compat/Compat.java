package io.github.odieusg.odiecraft.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

/** Small API differences between Minecraft versions (Minecraft 1.21.11). */
public final class Compat {
    private Compat() {
    }

    public static int getInt(CompoundTag tag, String key, int fallback) {
        return tag.getIntOr(key, fallback);
    }

    public static boolean isOperator(ServerPlayer player) {
        return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public static ArgumentType<Integer> intArg(int min) {
        return IntegerArgumentType.integer(min);
    }
}
