package io.github.odieusg.odiecraft.neoforge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.odiecraft.BuildInfo;
import io.github.odieusg.odiecraft.OdieCraftCommon;
import io.github.odieusg.odiecraft.OdieCraftCommands;
import io.github.odieusg.odiecraft.core.ConfigException;
import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.OdieCraft;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.io.IOException;

@Mod(OdieCraft.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint() {
        OdieCraftCommon.logStartup(LogUtils.getLogger()::info, "NeoForge", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(FMLPaths.CONFIGDIR.get().resolve(OdieCraft.MOD_ID + ".toml"));
        try {
            config.loadOrCreate();
        } catch (ConfigException | IOException exception) {
            throw new IllegalStateException("Could not load OdieCraft config: " + exception.getMessage(), exception);
        }
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                OdieCraftCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
    }
}
