package io.github.odieusg.odiecraft.paper;

import io.github.odieusg.odiecraft.core.OdieCraft;
import org.bukkit.plugin.java.JavaPlugin;

public final class PaperEntrypoint extends JavaPlugin {
    @Override
    public void onEnable() {
        getLogger().info(OdieCraft.loadMessage("Paper", getServer().getMinecraftVersion()));
    }
}
