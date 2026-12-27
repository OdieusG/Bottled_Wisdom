package io.github.odieusg.odiecraft;

import io.github.odieusg.odiecraft.core.OdieCraft;
import java.util.function.Consumer;

public final class OdieCraftCommon {
    private OdieCraftCommon() {
    }

    public static void logStartup(Consumer<String> logger, String loader, String minecraftVersion) {
        logger.accept(OdieCraft.loadMessage(loader, minecraftVersion));
    }
}
