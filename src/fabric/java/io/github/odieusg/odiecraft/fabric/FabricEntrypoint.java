package io.github.odieusg.odiecraft.fabric;

import com.mojang.logging.LogUtils;
import io.github.odieusg.odiecraft.BuildInfo;
import io.github.odieusg.odiecraft.OdieCraftCommands;
import io.github.odieusg.odiecraft.OdieCraftCommon;
import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.OdieCraft;
import io.github.odieusg.odiecraft.xp.OdieCraftRuntime;
import io.github.odieusg.odiecraft.xp.XpInteractions;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

public final class FabricEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        OdieCraftCommon.logStartup(LogUtils.getLogger()::info, "Fabric", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(
                FabricLoader.getInstance().getConfigDir().resolve(OdieCraft.MOD_ID + ".toml")
        );
        String configError = config.loadOrCreate();
        if (configError != null) {
            LogUtils.getLogger().error(OdieCraft.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: {}", configError);
        }
        OdieCraftRuntime.init(config, new FabricXpStore());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                OdieCraftCommands.register(dispatcher, config, LogUtils.getLogger()::info));

        FabricUseGuard.register();
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel
                    && XpInteractions.useBlock(serverPlayer, serverLevel, hand, hit.getBlockPos())) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel
                    && XpInteractions.useEntity(serverPlayer, hand, entity)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }
}
