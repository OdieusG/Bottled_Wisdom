package io.github.odieusg.bottledwisdom;

import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import java.util.function.Consumer;

public final class BottledWisdomCommon {
    private BottledWisdomCommon() {
    }

    public static void logStartup(Consumer<String> logger, String loader, String minecraftVersion) {
        logger.accept(BottledWisdom.loadMessage(loader, minecraftVersion));
    }
}
