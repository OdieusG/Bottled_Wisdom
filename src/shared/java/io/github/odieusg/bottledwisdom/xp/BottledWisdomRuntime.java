package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.XpSettings;

/** Shared state set up once by each loader's entry point. */
public final class BottledWisdomRuntime {
    private static ConfigManager config;
    private static XpSettings settings;
    private static XpStore store;

    private BottledWisdomRuntime() {
    }

    public static void init(ConfigManager configManager, XpStore xpStore) {
        config = configManager;
        settings = new XpSettings(configManager);
        store = xpStore;
    }

    public static ConfigManager config() {
        return config;
    }

    public static XpSettings settings() {
        return settings;
    }

    public static XpStore store() {
        return store;
    }

    public static boolean ready() {
        return settings != null && store != null;
    }
}
