package io.github.odieusg.odiecraft;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.odieusg.odiecraft.core.ConfigException;
import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.OdieCraft;
import io.github.odieusg.odiecraft.xp.OdieCraftRuntime;
import io.github.odieusg.odiecraft.xp.XpAccess;
import io.github.odieusg.odiecraft.xp.XpTargets;
import io.github.odieusg.odiecraft.compat.Compat;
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
import java.lang.reflect.Method;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class OdieCraftCommands {
    private OdieCraftCommands() {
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
                            stringArgument("greedyString", StringArgumentType.greedyString())
                    ).executes(context -> set(
                            context.getSource(),
                            config,
                            logger,
                            key,
                            StringArgumentType.getString(context, "value")
                    ))));
        }
        dispatcher.register(Commands.literal(OdieCraft.MOD_ID)
                .requires(operatorRequirement())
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

    private static Predicate<CommandSourceStack> operatorRequirement() {
        try {
            Class<?> permissionClass = Class.forName("net.minecraft.server.permissions.Permission");
            Object gamemaster = Class.forName("net.minecraft.server.permissions.Permissions")
                    .getField("COMMANDS_GAMEMASTER")
                    .get(null);
            Class<?> permissionCheckClass =
                    Class.forName("net.minecraft.server.permissions.PermissionCheck");
            Object permissionCheck = Class.forName("net.minecraft.server.permissions.PermissionCheck$Require")
                    .getConstructor(permissionClass)
                    .newInstance(gamemaster);
            Object requirement = Class.forName("net.minecraft.server.permissions.PermissionProviderCheck")
                    .getConstructor(permissionCheckClass)
                    .newInstance(permissionCheck);
            if (requirement instanceof Predicate<?> predicate) {
                return castRequirement(predicate);
            }
            throw new IllegalStateException("Minecraft returned an incompatible command permission check.");
        } catch (ClassNotFoundException exception) {
            return OdieCraftCommands::hasOperatorPermission;
        } catch (ReflectiveOperationException | LinkageError exception) {
            throw new IllegalStateException("Could not create Minecraft operator command permission check.", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static Predicate<CommandSourceStack> castRequirement(Predicate<?> predicate) {
        return (Predicate<CommandSourceStack>) predicate;
    }

    private static int set(
            CommandSourceStack source,
            ConfigManager config,
            Consumer<String> logger,
            String key,
            String value
    ) {
        if (!hasOperatorPermission(source)) {
            source.sendFailure(Component.literal("You do not have permission to use this command."));
            return 0;
        }
        try {
            Object newValue = config.set(key, value);
            String displayedValue = ConfigManager.displayValue(newValue);
            logger.accept("OdieCraft config: " + key + " = " + displayedValue);
            source.sendSuccess(() -> Component.literal(key + " = " + displayedValue), false);
            return 1;
        } catch (ConfigException | IOException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }

    /** Shows a block's stored XP, or sets it when {@code amount} is 0 or more. */
    private static int blockXp(CommandSourceStack source, BlockPos pos, int amount) {
        if (!OdieCraftRuntime.settings().xpCommand()) {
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
            int value = Math.min(amount, OdieCraftRuntime.settings().maxStoredPerBlock());
            OdieCraftRuntime.store().set(blockEntity, value);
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
        if (!OdieCraftRuntime.settings().xpCommand()) {
            source.sendFailure(Component.literal("The xp command is turned off (xp_storage.xp_command)."));
            return 0;
        }
        if (!XpTargets.canStore(entity)) {
            source.sendFailure(Component.literal("That entity can't store XP."));
            return 0;
        }
        if (amount >= 0) {
            int value = Math.min(amount, OdieCraftRuntime.settings().maxStoredPerBlock());
            OdieCraftRuntime.store().set(entity, value);
            source.sendSuccess(() -> Component.literal("Set stored XP on " + entity.getName().getString()
                    + " to " + value), true);
            return value;
        }
        int stored = XpAccess.stored(entity);
        source.sendSuccess(() -> Component.literal("Stored XP on " + entity.getName().getString() + ": "
                + stored + " / " + OdieCraftRuntime.settings().maxStoredPerBlock()), false);
        return stored;
    }

    private static int reload(CommandSourceStack source, ConfigManager config) {
        if (!hasOperatorPermission(source)) {
            source.sendFailure(Component.literal("You do not have permission to use this command."));
            return 0;
        }
        try {
            int changed = config.reload();
            source.sendSuccess(() -> Component.literal("Reloaded OdieCraft config; "
                    + changed + " values changed."), false);
            return 1;
        } catch (ConfigException | IOException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }

    private static boolean hasOperatorPermission(CommandSourceStack source) {
        try {
            Method numericPermission = source.getClass().getMethod("hasPermission", int.class);
            return (boolean) numericPermission.invoke(source, 2);
        } catch (NoSuchMethodException exception) {
            return hasNamedOperatorPermission(source);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not determine OdieCraft command permission.", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static ArgumentType<String> stringArgument(String methodName, ArgumentType<String> legacyArgument) {
        try {
            Object argument = Class.forName("net.minecraft.commands.arguments.StringArgument")
                    .getMethod(methodName)
                    .invoke(null);
            if (argument instanceof ArgumentType<?> argumentType) {
                return (ArgumentType<String>) argumentType;
            }
            throw new IllegalStateException("Minecraft returned an incompatible string argument type.");
        } catch (ClassNotFoundException exception) {
            return legacyArgument;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not create the Minecraft string argument type.", exception);
        }
    }

    private static boolean hasNamedOperatorPermission(CommandSourceStack source) {
        try {
            Class<?> supplier = Class.forName("net.minecraft.server.permissions.PermissionSetSupplier");
            Object permissionSet = supplier.getMethod("permissions").invoke(source);
            Class<?> permission = Class.forName("net.minecraft.server.permissions.Permission");
            Object gamemaster = Class.forName("net.minecraft.server.permissions.Permissions")
                    .getField("COMMANDS_GAMEMASTER")
                    .get(null);
            return (boolean) Class.forName("net.minecraft.server.permissions.PermissionSet")
                    .getMethod("hasPermission", permission)
                    .invoke(permissionSet, gamemaster);
        } catch (ReflectiveOperationException | LinkageError exception) {
            throw new IllegalStateException("Could not determine OdieCraft operator permission.", exception);
        }
    }
}
