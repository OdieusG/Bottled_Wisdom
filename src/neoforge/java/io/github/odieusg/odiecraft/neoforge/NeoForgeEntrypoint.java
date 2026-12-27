package io.github.odieusg.odiecraft.neoforge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.odiecraft.BuildInfo;
import io.github.odieusg.odiecraft.OdieCraftCommon;
import io.github.odieusg.odiecraft.core.OdieCraft;
import net.neoforged.fml.common.Mod;

@Mod(OdieCraft.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint() {
        OdieCraftCommon.logStartup(LogUtils.getLogger()::info, "NeoForge", BuildInfo.MINECRAFT_VERSION);
    }
}
