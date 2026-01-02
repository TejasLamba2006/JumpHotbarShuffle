package com.github.tejaslamba2006.jumphotbarshuffle.commands;

import com.github.tejaslamba2006.jumphotbarshuffle.JumpHotbarShuffle;
import com.github.tejaslamba2006.jumphotbarshuffle.managers.ShuffleManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Main command handler for JumpHotbarShuffle
 */
public class JumpHotbarShuffleCommand implements CommandExecutor, TabCompleter {
    
    private final JumpHotbarShuffle plugin;
    
    public JumpHotbarShuffleCommand(JumpHotbarShuffle plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("jumphotbarshuffle.admin")) {
            sender.sendMessage(plugin.getMessage("no-permission"));
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "toggle" -> handleToggle(sender);
            case "start", "enable", "on" -> handleStart(sender);
            case "stop", "disable", "off" -> handleStop(sender);
            case "mode" -> handleMode(sender, args);
            case "status" -> handleStatus(sender);
            case "reload" -> handleReload(sender);
            case "help" -> sendHelp(sender);
            default -> sendHelp(sender);
        }
        
        return true;
    }
    
    /**
     * Toggle shuffle on/off
     */
    private void handleToggle(CommandSender sender) {
        plugin.getShuffleManager().toggle();
    }
    
    /**
     * Enable shuffling
     */
    private void handleStart(CommandSender sender) {
        if (plugin.getShuffleManager().isEnabled()) {
            sender.sendMessage(plugin.getMessage("already-enabled"));
            return;
        }
        plugin.getShuffleManager().setEnabled(true);
    }
    
    /**
     * Disable shuffling
     */
    private void handleStop(CommandSender sender) {
        if (!plugin.getShuffleManager().isEnabled()) {
            sender.sendMessage(plugin.getMessage("already-disabled"));
            return;
        }
        plugin.getShuffleManager().setEnabled(false);
    }
    
    /**
     * Set or view shuffle mode
     */
    private void handleMode(CommandSender sender, String[] args) {
        if (args.length < 2) {
            // Show current mode
            sender.sendMessage(plugin.getMessage("mode-current", 
                "{mode}", plugin.getShuffleManager().getMode().name()));
            return;
        }
        
        String modeStr = args[1].toUpperCase();
        try {
            ShuffleManager.ShuffleMode mode = ShuffleManager.ShuffleMode.valueOf(modeStr);
            plugin.getShuffleManager().setMode(mode);
            sender.sendMessage(plugin.getMessage("mode-changed", "{mode}", mode.name()));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(plugin.getMessage("invalid-mode"));
        }
    }
    
    /**
     * Show current status
     */
    private void handleStatus(CommandSender sender) {
        boolean enabled = plugin.getShuffleManager().isEnabled();
        String mode = plugin.getShuffleManager().getMode().name();
        
        sender.sendMessage(plugin.colorize("&8&m----------&r &d&lJumpHotbarShuffle &8&m----------"));
        sender.sendMessage(plugin.colorize("&7Status: " + (enabled ? "&aENABLED" : "&cDISABLED")));
        sender.sendMessage(plugin.colorize("&7Mode: &f" + mode));
        sender.sendMessage(plugin.colorize("&8&m-----------------------------------------"));
    }
    
    /**
     * Reload configuration
     */
    private void handleReload(CommandSender sender) {
        plugin.reload();
        sender.sendMessage(plugin.getMessage("reload"));
    }
    
    /**
     * Send help message
     */
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(plugin.colorize("&8&m----------&r &d&lJumpHotbarShuffle &8&m----------"));
        sender.sendMessage(plugin.colorize("&d/jhs toggle &8- &7Toggle shuffle on/off"));
        sender.sendMessage(plugin.colorize("&d/jhs start &8- &7Enable shuffling"));
        sender.sendMessage(plugin.colorize("&d/jhs stop &8- &7Disable shuffling"));
        sender.sendMessage(plugin.colorize("&d/jhs mode <mode> &8- &7Set shuffle mode"));
        sender.sendMessage(plugin.colorize("&7  Modes: HOTBAR, INVENTORY, BOTH"));
        sender.sendMessage(plugin.colorize("&d/jhs status &8- &7Show current status"));
        sender.sendMessage(plugin.colorize("&d/jhs reload &8- &7Reload configuration"));
        sender.sendMessage(plugin.colorize("&8&m-----------------------------------------"));
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            completions = Arrays.asList("toggle", "start", "stop", "mode", "status", "reload", "help");
            return filter(completions, args[0]);
        }
        
        if (args.length == 2 && args[0].equalsIgnoreCase("mode")) {
            completions = Arrays.stream(ShuffleManager.ShuffleMode.values())
                .map(Enum::name)
                .collect(Collectors.toList());
            return filter(completions, args[1]);
        }
        
        return completions;
    }
    
    private List<String> filter(List<String> list, String prefix) {
        return list.stream()
            .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
            .collect(Collectors.toList());
    }
}
