package io.github.odieusg.bottledwisdom.fabric;

import com.mojang.logging.LogUtils;
import io.github.odieusg.bottledwisdom.BuildInfo;
import io.github.odieusg.bottledwisdom.BottledWisdomCommands;
import io.github.odieusg.bottledwisdom.BottledWisdomCommon;
import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.BottledWisdomRuntime;
import io.github.odieusg.bottledwisdom.xp.XpInteractions;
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
        BottledWisdomCommon.logStartup(LogUtils.getLogger()::info, "Fabric", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(
                FabricLoader.getInstance().getConfigDir().resolve(BottledWisdom.MOD_ID + ".toml")
        );
        String configError = config.loadOrCreate();
        if (configError != null) {
            LogUtils.getLogger().error(BottledWisdom.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: {}", configError);
        }
        BottledWisdomRuntime.init(config, new FabricXpStore());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                BottledWisdomCommands.register(dispatcher, config, LogUtils.getLogger()::info));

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
