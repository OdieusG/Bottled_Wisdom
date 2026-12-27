package io.github.odieusg.odiecraft.neoforge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.odiecraft.BuildInfo;
import io.github.odieusg.odiecraft.OdieCraftCommon;
import io.github.odieusg.odiecraft.OdieCraftCommands;
import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.OdieCraft;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;


@Mod(OdieCraft.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint() {
        OdieCraftCommon.logStartup(LogUtils.getLogger()::info, "NeoForge", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(FMLPaths.CONFIGDIR.get().resolve(OdieCraft.MOD_ID + ".toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            LogUtils.getLogger().error("OdieCraft config could not be loaded, using defaults until it is fixed and reloaded: {}", configError);
        }
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                OdieCraftCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
    }
}
