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
        
        // Save default config
        saveDefaultConfig();
        
        // Initialize MiniMessage
        miniMessage = MiniMessage.miniMessage();
        
        // Initialize managers
        shuffleManager = new ShuffleManager(this);
        
        // Register commands
        JumpHotbarShuffleCommand mainCommand = new JumpHotbarShuffleCommand(this);
        getCommand("jumphotbarshuffle").setExecutor(mainCommand);
        getCommand("jumphotbarshuffle").setTabCompleter(mainCommand);
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new JumpListener(this), this);
        
        // Show advertisement
        if (getConfig().getBoolean("show-advertisement", true)) {
            PluginAdvertiser.showEnableMessage(this);
        }
        
        // Log status
        boolean enabled = getConfig().getBoolean("enabled", false);
        String mode = getConfig().getString("shuffle-mode", "HOTBAR");
        getLogger().info("JumpHotbarShuffle loaded! Status: " + (enabled ? "ENABLED" : "DISABLED") + " | Mode: " + mode);
    }
    
    @Override
    public void onDisable() {
        getLogger().info("JumpHotbarShuffle disabled!");
    }
    
    /**
     * Get plugin instance
     */
    public static JumpHotbarShuffle getInstance() {
        return instance;
    }
    
    /**
     * Get shuffle manager
     */
    public ShuffleManager getShuffleManager() {
        return shuffleManager;
    }
    
    /**
     * Reload configuration
     */
    public void reload() {
        reloadConfig();
        shuffleManager.reload();
    }
    
    /**
     * Colorize text with legacy color codes and MiniMessage
     */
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
    
    /**
     * Get a message from config with prefix
     */
    public Component getMessage(String key, String... replacements) {
        String prefix = getConfig().getString("messages.prefix", "&8[&d&lJHS&8] &7");
        String message = getConfig().getString("messages." + key, key);
        
        for (int i = 0; i < replacements.length - 1; i += 2) {
            message = message.replace(replacements[i], replacements[i + 1]);
        }
        
        return colorize(prefix + message);
    }
}
