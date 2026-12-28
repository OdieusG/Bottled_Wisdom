package io.github.odieusg.bottledwisdom.forge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.bottledwisdom.BuildInfo;
import io.github.odieusg.bottledwisdom.BottledWisdomCommon;
import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.BottledWisdomRuntime;
import net.minecraftforge.fml.loading.FMLPaths;

/** Start-up shared by every Forge version; the per-version entrypoint adds the event listeners. */
final class ForgeCommon {
    private ForgeCommon() {
    }

    static ConfigManager init() {
        BottledWisdomCommon.logStartup(LogUtils.getLogger()::info, "Forge", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(FMLPaths.CONFIGDIR.get().resolve(BottledWisdom.MOD_ID + ".toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            LogUtils.getLogger().error(BottledWisdom.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: {}", configError);
        }
        BottledWisdomRuntime.init(config, new ForgeXpStore());
        return config;
    }
}
