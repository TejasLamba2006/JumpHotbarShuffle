package com.github.tejaslamba2006.jumphotbarshuffle;

import com.github.tejaslamba2006.jumphotbarshuffle.commands.JumpHotbarShuffleCommand;
import com.github.tejaslamba2006.jumphotbarshuffle.listeners.JumpListener;
import com.github.tejaslamba2006.jumphotbarshuffle.managers.ShuffleManager;
import com.github.tejaslamba2006.jumphotbarshuffle.utils.PluginAdvertiser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.plugin.java.JavaPlugin;

public class JumpHotbarShuffle extends JavaPlugin {

    private static JumpHotbarShuffle instance;
    private ShuffleManager shuffleManager;
    private MiniMessage miniMessage;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        miniMessage = MiniMessage.miniMessage();

        shuffleManager = new ShuffleManager(this);

        JumpHotbarShuffleCommand mainCommand = new JumpHotbarShuffleCommand(this);
        getCommand("jumphotbarshuffle").setExecutor(mainCommand);
        getCommand("jumphotbarshuffle").setTabCompleter(mainCommand);

        getServer().getPluginManager().registerEvents(new JumpListener(this), this);

        if (getConfig().getBoolean("show-advertisement", true)) {
            PluginAdvertiser.showEnableMessage(this);
        }

        boolean enabled = getConfig().getBoolean("enabled", false);
        String mode = getConfig().getString("shuffle-mode", "HOTBAR");
        getLogger()
                .info("JumpHotbarShuffle loaded! Status: " + (enabled ? "ENABLED" : "DISABLED") + " | Mode: " + mode);
    }

    @Override
    public void onDisable() {
        getLogger().info("JumpHotbarShuffle disabled!");
    }

    public static JumpHotbarShuffle getInstance() {
        return instance;
    }

    public ShuffleManager getShuffleManager() {
        return shuffleManager;
    }

    public void reload() {
        reloadConfig();
        shuffleManager.reload();
    }

    public Component colorize(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }

        String legacyText = text.replace('&', '§');

        if (text.contains("<") && text.contains(">")) {
            return miniMessage.deserialize(text);
        }

        return LegacyComponentSerializer.legacySection().deserialize(legacyText);
    }

    public Component getMessage(String key, String... replacements) {
        String prefix = getConfig().getString("messages.prefix", "&8[&d&lJHS&8] &7");
        String message = getConfig().getString("messages." + key, key);

        for (int i = 0; i < replacements.length - 1; i += 2) {
            message = message.replace(replacements[i], replacements[i + 1]);
        }

        return colorize(prefix + message);
    }
}
