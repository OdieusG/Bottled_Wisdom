package io.github.odieusg.odiecraft.compat;

import net.minecraft.commands.arguments.IntegerArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

/** Small API differences between Minecraft versions (26.x side). */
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
        return IntegerArgument.integer(min);
    }
}
