package io.github.odieusg.odiecraft.forge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.odiecraft.BuildInfo;
import io.github.odieusg.odiecraft.OdieCraftCommon;
import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.OdieCraft;
import io.github.odieusg.odiecraft.xp.OdieCraftRuntime;
import net.minecraftforge.fml.loading.FMLPaths;

/** Start-up shared by every Forge version; the per-version entrypoint adds the event listeners. */
final class ForgeCommon {
    private ForgeCommon() {
    }

    static ConfigManager init() {
        OdieCraftCommon.logStartup(LogUtils.getLogger()::info, "Forge", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(FMLPaths.CONFIGDIR.get().resolve(OdieCraft.MOD_ID + ".toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            LogUtils.getLogger().error(OdieCraft.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: {}", configError);
        }
        OdieCraftRuntime.init(config, new ForgeXpStore());
        return config;
    }
}
