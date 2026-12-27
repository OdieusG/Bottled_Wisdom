package io.github.odieusg.odiecraft.xp;

import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.XpSettings;

/** Shared state set up once by each loader's entry point. */
public final class OdieCraftRuntime {
    private static ConfigManager config;
    private static XpSettings settings;
    private static XpStore store;

    private OdieCraftRuntime() {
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
