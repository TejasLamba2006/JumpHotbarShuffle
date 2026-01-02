package com.github.tejaslamba2006.jumphotbarshuffle.managers;

import com.github.tejaslamba2006.jumphotbarshuffle.JumpHotbarShuffle;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.*;

/**
 * Manages the inventory shuffling mechanics
 */
public class ShuffleManager {
    
    private final JumpHotbarShuffle plugin;
    private final Map<UUID, Long> cooldowns;
    private final Random random;
    private boolean enabled;
    private ShuffleMode mode;
    
    public enum ShuffleMode {
        HOTBAR,     // Only shuffle hotbar (slots 0-8)
        INVENTORY,  // Shuffle entire inventory (slots 0-35, excluding armor)
        BOTH        // Shuffle hotbar and main inventory together
    }
    
    public ShuffleManager(JumpHotbarShuffle plugin) {
        this.plugin = plugin;
        this.cooldowns = new HashMap<>();
        this.random = new Random();
        
        loadConfig();
    }
    
    /**
     * Load configuration
     */
    private void loadConfig() {
        enabled = plugin.getConfig().getBoolean("enabled", false);
        
        String modeStr = plugin.getConfig().getString("shuffle-mode", "HOTBAR");
        try {
            mode = ShuffleMode.valueOf(modeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            mode = ShuffleMode.HOTBAR;
            plugin.getLogger().warning("Invalid shuffle-mode in config: " + modeStr + ". Using HOTBAR.");
        }
    }
    
    /**
     * Check if shuffling is enabled
     */
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * Enable/disable shuffling
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        
        if (enabled && plugin.getConfig().getBoolean("game.show-title-on-start", true)) {
            showTitleToAll();
        }
        
        if (plugin.getConfig().getBoolean("game.broadcast-toggle", true)) {
            Bukkit.broadcast(plugin.getMessage(enabled ? "enabled" : "disabled"));
        }
    }
    
    /**
     * Toggle enabled state
     */
    public boolean toggle() {
        setEnabled(!enabled);
        return enabled;
    }
    
    /**
     * Get current shuffle mode
     */
    public ShuffleMode getMode() {
        return mode;
    }
    
    /**
     * Set shuffle mode
     */
    public void setMode(ShuffleMode mode) {
        this.mode = mode;
    }
    
    /**
     * Shuffle a player's inventory based on current mode
     */
    public void shuffle(Player player) {
        // Check if enabled
        if (!enabled) return;
        
        // Check bypass permission
        if (player.hasPermission("jumphotbarshuffle.bypass")) return;
        
        // Check world
        if (!isWorldEnabled(player.getWorld())) return;
        
        // Check cooldown
        if (isOnCooldown(player)) return;
        
        // Apply cooldown
        applyCooldown(player);
        
        // Perform shuffle based on mode
        switch (mode) {
            case HOTBAR -> shuffleHotbar(player);
            case INVENTORY -> shuffleInventory(player);
            case BOTH -> shuffleBoth(player);
        }
        
        // Visual effects
        playEffects(player);
    }
    
    /**
     * Shuffle only the hotbar (slots 0-8)
     */
    private void shuffleHotbar(Player player) {
        PlayerInventory inv = player.getInventory();
        List<Integer> slots = new ArrayList<>();
        
        // Get shuffleable slots (0-8 is hotbar)
        int heldSlot = inv.getHeldItemSlot();
        boolean protectHeld = plugin.getConfig().getBoolean("protection.protect-held-item", false);
        Set<Material> protectedItems = getProtectedItems();
        
        for (int i = 0; i <= 8; i++) {
            // Skip held item if protected
            if (protectHeld && i == heldSlot) continue;
            
            // Skip protected items
            ItemStack item = inv.getItem(i);
            if (item != null && protectedItems.contains(item.getType())) continue;
            
            slots.add(i);
        }
        
        // Shuffle the slots
        shuffleSlots(inv, slots);
    }
    
    /**
     * Shuffle entire inventory (slots 0-35, excluding armor and off-hand)
     */
    private void shuffleInventory(Player player) {
        PlayerInventory inv = player.getInventory();
        List<Integer> slots = new ArrayList<>();
        
        int heldSlot = inv.getHeldItemSlot();
        boolean protectHeld = plugin.getConfig().getBoolean("protection.protect-held-item", false);
        Set<Material> protectedItems = getProtectedItems();
        
        // Main inventory is slots 0-35 (0-8 hotbar, 9-35 main)
        for (int i = 0; i <= 35; i++) {
            if (protectHeld && i == heldSlot) continue;
            
            ItemStack item = inv.getItem(i);
            if (item != null && protectedItems.contains(item.getType())) continue;
            
            slots.add(i);
        }
        
        shuffleSlots(inv, slots);
    }
    
    /**
     * Shuffle both hotbar and inventory
     */
    private void shuffleBoth(Player player) {
        // Same as shuffleInventory - shuffles all main slots
        shuffleInventory(player);
    }
    
    /**
     * Shuffle items in the given slots
     */
    private void shuffleSlots(PlayerInventory inv, List<Integer> slots) {
        if (slots.size() < 2) return;
        
        // Get items from slots
        List<ItemStack> items = new ArrayList<>();
        for (int slot : slots) {
            items.add(inv.getItem(slot));
        }
        
        // Shuffle items
        Collections.shuffle(items, random);
        
        // Put items back
        for (int i = 0; i < slots.size(); i++) {
            inv.setItem(slots.get(i), items.get(i));
        }
    }
    
    /**
     * Get set of protected item materials
     */
    private Set<Material> getProtectedItems() {
        Set<Material> protected_items = new HashSet<>();
        List<String> protectedList = plugin.getConfig().getStringList("protection.protected-items");
        
        for (String matName : protectedList) {
            try {
                Material mat = Material.valueOf(matName.toUpperCase());
                protected_items.add(mat);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid material in protected-items: " + matName);
            }
        }
        
        return protected_items;
    }
    
    /**
     * Check if world is enabled
     */
    private boolean isWorldEnabled(World world) {
        boolean defaultEnabled = plugin.getConfig().getBoolean("worlds.default", true);
        return plugin.getConfig().getBoolean("worlds." + world.getName(), defaultEnabled);
    }
    
    /**
     * Check if player is on cooldown
     */
    private boolean isOnCooldown(Player player) {
        Long cooldownEnd = cooldowns.get(player.getUniqueId());
        if (cooldownEnd == null) return false;
        return System.currentTimeMillis() < cooldownEnd;
    }
    
    /**
     * Apply cooldown to player
     */
    private void applyCooldown(Player player) {
        int cooldownTicks = plugin.getConfig().getInt("shuffle.cooldown", 5);
        long cooldownMs = cooldownTicks * 50L; // Convert ticks to milliseconds
        cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + cooldownMs);
    }
    
    /**
     * Play shuffle effects
     */
    private void playEffects(Player player) {
        // Sound
        if (plugin.getConfig().getBoolean("shuffle.sound.enabled", true)) {
            String soundName = plugin.getConfig().getString("shuffle.sound.type", "ENTITY_SHULKER_TELEPORT");
            float volume = (float) plugin.getConfig().getDouble("shuffle.sound.volume", 0.5);
            float pitch = (float) plugin.getConfig().getDouble("shuffle.sound.pitch", 1.2);
            
            try {
                Sound sound = Sound.valueOf(soundName.toUpperCase());
                player.playSound(player.getLocation(), sound, volume, pitch);
            } catch (IllegalArgumentException e) {
                player.playSound(player.getLocation(), Sound.ENTITY_SHULKER_TELEPORT, volume, pitch);
            }
        }
        
        // Particles
        if (plugin.getConfig().getBoolean("shuffle.particles.enabled", true)) {
            String particleType = plugin.getConfig().getString("shuffle.particles.type", "ENCHANT");
            int count = plugin.getConfig().getInt("shuffle.particles.count", 15);
            
            try {
                Particle particle = Particle.valueOf(particleType.toUpperCase());
                player.getWorld().spawnParticle(particle, player.getLocation().add(0, 1, 0), count, 0.3, 0.3, 0.3, 0.1);
            } catch (IllegalArgumentException e) {
                player.getWorld().spawnParticle(Particle.ENCHANT, player.getLocation().add(0, 1, 0), count, 0.3, 0.3, 0.3, 0.1);
            }
        }
    }
    
    /**
     * Show title to all players
     */
    private void showTitleToAll() {
        String mainTitle = plugin.getConfig().getString("game.title.main", "&c&lJUMP SHUFFLE");
        String subTitle = plugin.getConfig().getString("game.title.sub", "&7Every jump shuffles your hotbar!");
        int fadeIn = plugin.getConfig().getInt("game.title.fade-in", 10);
        int stay = plugin.getConfig().getInt("game.title.stay", 40);
        int fadeOut = plugin.getConfig().getInt("game.title.fade-out", 10);
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showTitle(net.kyori.adventure.title.Title.title(
                plugin.colorize(mainTitle),
                plugin.colorize(subTitle),
                net.kyori.adventure.title.Title.Times.times(
                    java.time.Duration.ofMillis(fadeIn * 50L),
                    java.time.Duration.ofMillis(stay * 50L),
                    java.time.Duration.ofMillis(fadeOut * 50L)
                )
            ));
        }
    }
    
    /**
     * Reload manager configuration
     */
    public void reload() {
        loadConfig();
    }
}
