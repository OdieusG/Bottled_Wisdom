package io.github.odieusg.odiecraft.paper;

import io.github.odieusg.odiecraft.core.OdieCraft;
import io.github.odieusg.odiecraft.core.ConfigException;
import io.github.odieusg.odiecraft.core.ConfigManager;
import io.github.odieusg.odiecraft.core.XpSettings;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class PaperEntrypoint extends JavaPlugin implements TabExecutor {
    private ConfigManager config;
    private PaperXp xp;

    @Override
    public void onEnable() {
        getLogger().info(OdieCraft.loadMessage("Paper", getServer().getMinecraftVersion()));
        config = new ConfigManager(getDataFolder().toPath().resolve("config.toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            getLogger().severe("OdieCraft config could not be loaded, using defaults until it is fixed and reloaded: " + configError);
        }

        xp = new PaperXp(new XpSettings(config), new PaperXpStore(this));
        getServer().getPluginManager().registerEvents(new PaperXpListener(xp, new PaperBottles(this)), this);

        PluginCommand command = getCommand(OdieCraft.MOD_ID);
        if (command == null) {
            throw new IllegalStateException("OdieCraft command is missing from plugin.yml");
        }
        command.setExecutor(this);
        command.setTabCompleter(this);
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] arguments
    ) {
        if (!sender.hasPermission(OdieCraft.MOD_ID + ".admin")) {
            sender.sendMessage(Component.text("You do not have permission to use this command."));
            return true;
        }
        if (arguments.length == 1 && arguments[0].equalsIgnoreCase("reload")) {
            try {
                int changed = config.reload();
                sender.sendMessage(Component.text("Reloaded OdieCraft config; " + changed + " values changed."));
            } catch (ConfigException | IOException exception) {
                sender.sendMessage(Component.text(exception.getMessage()));
            }
            return true;
        }
        if (arguments.length >= 4 && arguments[0].equalsIgnoreCase("xp")) {
            showXp(sender, arguments);
            return true;
        }
        if (arguments.length >= 3 && arguments[0].equalsIgnoreCase("set")) {
            String key = arguments[1];
            String value = String.join(" ", Arrays.copyOfRange(arguments, 2, arguments.length));
            try {
                Object newValue = config.set(key, value);
                String displayedValue = ConfigManager.displayValue(newValue);
                getLogger().info("OdieCraft config: " + key + " = " + displayedValue);
                sender.sendMessage(Component.text(key + " = " + displayedValue));
            } catch (ConfigException | IOException exception) {
                sender.sendMessage(Component.text(exception.getMessage()));
            }
            return true;
        }
        sender.sendMessage(Component.text("Usage: /" + OdieCraft.MOD_ID + " set <key> <value> | reload | xp <x> <y> <z>"));
        return true;
    }

    private void showXp(CommandSender sender, String[] arguments) {
        if (!xp.settings().xpCommand()) {
            sender.sendMessage(Component.text("The xp command is turned off (xp_storage.xp_command)."));
            return;
        }
        int x;
        int y;
        int z;
        try {
            x = Integer.parseInt(arguments[1]);
            y = Integer.parseInt(arguments[2]);
            z = Integer.parseInt(arguments[3]);
        } catch (NumberFormatException exception) {
            sender.sendMessage(Component.text("Usage: /" + OdieCraft.MOD_ID + " xp <x> <y> <z>"));
            return;
        }
        World world = sender instanceof Entity entity ? entity.getWorld() : getServer().getWorlds().get(0);
        Block block = world.getBlockAt(x, y, z);
        if (!xp.canStore(block)) {
            sender.sendMessage(Component.text("That block can't store XP."));
            return;
        }
        sender.sendMessage(Component.text("Stored XP at " + x + " " + y + " " + z + ": "
                + xp.stored(block) + " / " + xp.settings().maxStoredPerBlock()));
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] arguments
    ) {
        if (arguments.length == 1) {
            String prefix = arguments[0].toLowerCase(Locale.ROOT);
            List<String> matches = new ArrayList<>();
            for (String subcommand : List.of("set", "reload", "xp")) {
                if (subcommand.startsWith(prefix)) {
                    matches.add(subcommand);
                }
            }
            return matches;
        }
        if (arguments.length == 2 && arguments[0].equalsIgnoreCase("set")) {
            String prefix = arguments[1].toLowerCase(Locale.ROOT);
            List<String> matches = new ArrayList<>();
            for (String key : ConfigManager.keys()) {
                if (key.startsWith(prefix)) {
                    matches.add(key);
                }
            }
            return matches;
        }
        return List.of();
    }
}
