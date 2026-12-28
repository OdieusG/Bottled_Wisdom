package io.github.odieusg.bottledwisdom;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.odieusg.bottledwisdom.core.ConfigException;
import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.BottledWisdomRuntime;
import io.github.odieusg.bottledwisdom.xp.XpAccess;
import io.github.odieusg.bottledwisdom.xp.XpTargets;
import io.github.odieusg.bottledwisdom.compat.Compat;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.function.Consumer;

public final class BottledWisdomCommands {
    private BottledWisdomCommands() {
    }

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher,
            ConfigManager config,
            Consumer<String> logger
    ) {
        LiteralArgumentBuilder<CommandSourceStack> setCommand = Commands.literal("set");
        for (String key : ConfigManager.keys()) {
            setCommand.then(Commands.literal(key)
                    .then(Commands.argument(
                            "value",
                            Compat.greedyString()
                    ).executes(context -> set(
                            context.getSource(),
                            config,
                            logger,
                            key,
                            context.getArgument("value", String.class)
                    ))));
        }
        dispatcher.register(Commands.literal(BottledWisdom.MOD_ID)
                .requires(Compat.operatorRequirement())
                .then(setCommand)
                .then(Commands.literal("reload")
                        .executes(context -> reload(context.getSource(), config)))
                .then(Commands.literal("xp")
                        .then(Commands.literal("entity")
                                .then(Commands.argument("target", EntityArgument.entity())
                                        .executes(context -> entityXp(context.getSource(),
                                                EntityArgument.getEntity(context, "target"), -1))
                                        .then(Commands.literal("set")
                                                .then(Commands.argument("amount", Compat.intArg(0))
                                                        .executes(context -> entityXp(context.getSource(),
                                                                EntityArgument.getEntity(context, "target"),
                                                                context.getArgument("amount", Integer.class)))))))
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .executes(context -> blockXp(
                                        context.getSource(),
                                        BlockPosArgument.getLoadedBlockPos(context, "pos"),
                                        -1
                                ))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", Compat.intArg(0))
                                                .executes(context -> blockXp(
                                                        context.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(context, "pos"),
                                                        context.getArgument("amount", Integer.class)
                                                )))))));
    }

    private static int set(
            CommandSourceStack source,
            ConfigManager config,
            Consumer<String> logger,
            String key,
            String value
    ) {
        if (!Compat.isOperator(source)) {
            source.sendFailure(Component.literal("You do not have permission to use this command."));
            return 0;
        }
        try {
            Object newValue = config.set(key, value);
            String displayedValue = ConfigManager.displayValue(newValue);
            logger.accept(BottledWisdom.MOD_NAME + " config: " + key + " = " + displayedValue);
            source.sendSuccess(() -> Component.literal(key + " = " + displayedValue), false);
            return 1;
        } catch (ConfigException | IOException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }

    /** Shows a block's stored XP, or sets it when {@code amount} is 0 or more. */
    private static int blockXp(CommandSourceStack source, BlockPos pos, int amount) {
        if (!BottledWisdomRuntime.settings().xpCommand()) {
            source.sendFailure(Component.literal("The xp command is turned off (xp_storage.xp_command)."));
            return 0;
        }
        ServerLevel level = source.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!XpTargets.canStore(blockEntity)) {
            source.sendFailure(Component.literal("That block can't store XP."));
            return 0;
        }
        String where = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        if (amount >= 0) {
            int value = Math.min(amount, BottledWisdomRuntime.settings().maxStoredPerBlock());
            BottledWisdomRuntime.store().set(blockEntity, value);
            source.sendSuccess(() -> Component.literal("Set stored XP at " + where + " to " + value), true);
            return value;
        }
        int stored = XpAccess.stored(blockEntity, level);
        int capacity = XpAccess.capacity(blockEntity, level);
        source.sendSuccess(() -> Component.literal("Stored XP at " + where + ": " + stored
                + " / " + capacity), false);
        return stored;
    }

    /** Shows a container entity's stored XP, or sets it when {@code amount} is 0 or more. */
    private static int entityXp(CommandSourceStack source, Entity entity, int amount) {
        if (!BottledWisdomRuntime.settings().xpCommand()) {
            source.sendFailure(Component.literal("The xp command is turned off (xp_storage.xp_command)."));
            return 0;
        }
        if (!XpTargets.canStore(entity)) {
            source.sendFailure(Component.literal("That entity can't store XP."));
            return 0;
        }
        if (amount >= 0) {
            int value = Math.min(amount, BottledWisdomRuntime.settings().maxStoredPerBlock());
            BottledWisdomRuntime.store().set(entity, value);
            source.sendSuccess(() -> Component.literal("Set stored XP on " + entity.getName().getString()
                    + " to " + value), true);
            return value;
        }
        int stored = XpAccess.stored(entity);
        source.sendSuccess(() -> Component.literal("Stored XP on " + entity.getName().getString() + ": "
                + stored + " / " + BottledWisdomRuntime.settings().maxStoredPerBlock()), false);
        return stored;
    }

    private static int reload(CommandSourceStack source, ConfigManager config) {
        if (!Compat.isOperator(source)) {
            source.sendFailure(Component.literal("You do not have permission to use this command."));
            return 0;
        }
        try {
            int changed = config.reload();
            source.sendSuccess(() -> Component.literal("Reloaded " + BottledWisdom.MOD_NAME + " config; "
                    + changed + " values changed."), false);
            return 1;
        } catch (ConfigException | IOException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }
}
