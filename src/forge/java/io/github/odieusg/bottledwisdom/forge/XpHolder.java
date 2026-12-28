package io.github.odieusg.bottledwisdom.forge;

import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

/** The XP stored in one container block, attached as a Forge capability. */
@AutoRegisterCapability
public final class XpHolder {
    public static final Capability<XpHolder> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {
    });

    int xp;
}
