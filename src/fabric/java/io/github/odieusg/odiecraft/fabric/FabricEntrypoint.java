package io.github.odieusg.odiecraft.fabric;

import com.mojang.logging.LogUtils;
import io.github.odieusg.odiecraft.BuildInfo;
import io.github.odieusg.odiecraft.OdieCraftCommon;
import io.github.odieusg.odiecraft.OdieCraftCommands;
import io.github.odieusg.odiecraft.core.ConfigException;
import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.OdieCraft;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;

public final class FabricEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        OdieCraftCommon.logStartup(LogUtils.getLogger()::info, "Fabric", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(
                FabricLoader.getInstance().getConfigDir().resolve(OdieCraft.MOD_ID + ".toml")
        );
        try {
            config.loadOrCreate();
        } catch (ConfigException | IOException exception) {
            throw new IllegalStateException("Could not load OdieCraft config: " + exception.getMessage(), exception);
        }
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                OdieCraftCommands.register(dispatcher, config, LogUtils.getLogger()::info));
    }
}
