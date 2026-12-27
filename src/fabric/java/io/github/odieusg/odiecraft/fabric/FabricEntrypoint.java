package io.github.odieusg.odiecraft.fabric;

import com.mojang.logging.LogUtils;
import io.github.odieusg.odiecraft.BuildInfo;
import io.github.odieusg.odiecraft.OdieCraftCommon;
import net.fabricmc.api.ModInitializer;

public final class FabricEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        OdieCraftCommon.logStartup(LogUtils.getLogger()::info, "Fabric", BuildInfo.MINECRAFT_VERSION);
    }
}
