package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.core.ConfigException;
import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.XpSettings;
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
        getLogger().info(BottledWisdom.loadMessage("Paper", getServer().getMinecraftVersion()));
        config = new ConfigManager(getDataFolder().toPath().resolve("config.toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            getLogger().severe(BottledWisdom.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: " + configError);
        }

        xp = new PaperXp(new XpSettings(config), new PaperXpStore(this), getServer());
        getServer().getPluginManager().registerEvents(new PaperXpListener(xp, new PaperBottles(this)), this);
        getServer().getPluginManager().registerEvents(new PaperRemovalListener(xp), this);
        getServer().getPluginManager().registerEvents(new PaperTransferListener(this, xp, new PaperBottles(this)), this);
        getServer().getScheduler().runTaskTimer(this, new PaperOrbTask(xp), 1L, 1L);
        getServer().getPluginManager().registerEvents(new PaperAnvilListener(xp, new PaperBottles(this)), this);
        getServer().getScheduler().runTaskTimer(this, new PaperLookPopupTask(xp, getServer()), 5L, 5L);

        PluginCommand command = getCommand(BottledWisdom.MOD_ID);
        if (command == null) {
            throw new IllegalStateException(BottledWisdom.MOD_ID + " command is missing from plugin.yml");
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
        if (!sender.hasPermission(BottledWisdom.MOD_ID + ".admin")) {
            sender.sendMessage(Component.text("You do not have permission to use this command."));
            return true;
        }
        if (arguments.length == 1 && arguments[0].equalsIgnoreCase("reload")) {
            try {
                int changed = config.reload();
                sender.sendMessage(Component.text("Reloaded " + BottledWisdom.MOD_NAME + " config; " + changed + " values changed."));
            } catch (ConfigException | IOException exception) {
                sender.sendMessage(Component.text(exception.getMessage()));
            }
            return true;
        }
        if (arguments.length >= 3 && arguments[0].equalsIgnoreCase("xp") && arguments[1].equalsIgnoreCase("entity")) {
            entityXp(sender, arguments);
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
                getLogger().info(BottledWisdom.MOD_NAME + " config: " + key + " = " + displayedValue);
                sender.sendMessage(Component.text(key + " = " + displayedValue));
            } catch (ConfigException | IOException exception) {
                sender.sendMessage(Component.text(exception.getMessage()));
            }
            return true;
        }
        sender.sendMessage(Component.text("Usage: /" + BottledWisdom.MOD_ID + " set <key> <value> | reload | xp <x> <y> <z>"));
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
        Integer amount = null;
        try {
            x = Integer.parseInt(arguments[1]);
            y = Integer.parseInt(arguments[2]);
            z = Integer.parseInt(arguments[3]);
            if (arguments.length >= 6 && arguments[4].equalsIgnoreCase("set")) {
                amount = Math.max(0, Integer.parseInt(arguments[5]));
            }
        } catch (NumberFormatException exception) {
            sender.sendMessage(Component.text("Usage: /" + BottledWisdom.MOD_ID + " xp <x> <y> <z> [set <amount>]"));
            return;
        }
        World world = sender instanceof Entity entity ? entity.getWorld() : getServer().getWorlds().get(0);
        Block block = world.getBlockAt(x, y, z);
        if (!xp.canStore(block)) {
            sender.sendMessage(Component.text("That block can't store XP."));
            return;
        }
        String where = x + " " + y + " " + z;
        if (amount != null) {
            int value = Math.min(amount, xp.settings().maxStoredPerBlock());
            xp.store().set(block, value);
            sender.sendMessage(Component.text("Set stored XP at " + where + " to " + value));
            return;
        }
        sender.sendMessage(Component.text("Stored XP at " + where + ": "
                + xp.stored(block) + " / " + xp.capacity(block)));
    }

    private void entityXp(CommandSender sender, String[] arguments) {
        if (!xp.settings().xpCommand()) {
            sender.sendMessage(Component.text("The xp command is turned off (xp_storage.xp_command)."));
            return;
        }
        List<Entity> found;
        try {
            found = getServer().selectEntities(sender, arguments[2]);
        } catch (IllegalArgumentException exception) {
            sender.sendMessage(Component.text(String.valueOf(exception.getMessage())));
            return;
        }
        if (found.size() != 1 || !xp.canStore(found.get(0))) {
            sender.sendMessage(Component.text("That entity can't store XP."));
            return;
        }
        Entity entity = found.get(0);
        if (arguments.length >= 5 && arguments[3].equalsIgnoreCase("set")) {
            int value;
            try {
                value = Math.min(Math.max(0, Integer.parseInt(arguments[4])), xp.settings().maxStoredPerBlock());
            } catch (NumberFormatException exception) {
                sender.sendMessage(Component.text("Usage: /" + BottledWisdom.MOD_ID + " xp entity <target> [set <amount>]"));
                return;
            }
            xp.store().set(entity, value);
            sender.sendMessage(Component.text("Set stored XP on " + entity.getName() + " to " + value));
            return;
        }
        sender.sendMessage(Component.text("Stored XP on " + entity.getName() + ": "
                + xp.stored(entity) + " / " + xp.settings().maxStoredPerBlock()));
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
