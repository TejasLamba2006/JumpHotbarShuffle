package com.github.tejaslamba2006.jumphotbarshuffle.listeners;

import com.github.tejaslamba2006.jumphotbarshuffle.JumpHotbarShuffle;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRiptideEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Listens for jump events to trigger inventory shuffling
 */
public class JumpListener implements Listener {
    
    private final JumpHotbarShuffle plugin;
    private final Map<UUID, Boolean> wasOnGround;
    private final Map<UUID, Long> lastJumpTime;
    
    public JumpListener(JumpHotbarShuffle plugin) {
        this.plugin = plugin;
        this.wasOnGround = new HashMap<>();
        this.lastJumpTime = new HashMap<>();
    }
    
    /**
     * Detect jumps through movement events
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!plugin.getShuffleManager().isEnabled()) return;
        if (!plugin.getConfig().getBoolean("triggers.on-jump", true)) return;
        
        Player player = event.getPlayer();
        Location from = event.getFrom();
        Location to = event.getTo();
        
        // Skip if no actual movement
        if (to == null) return;
        
        UUID playerId = player.getUniqueId();
        boolean wasGrounded = wasOnGround.getOrDefault(playerId, true);
        boolean isGrounded = player.isOnGround();
        
        // Update ground state
        wasOnGround.put(playerId, isGrounded);
        
        // Check for jump: was on ground, now has positive Y velocity
        if (wasGrounded && !isGrounded) {
            double yVelocity = player.getVelocity().getY();
            double minVelocity = plugin.getConfig().getDouble("shuffle.min-jump-velocity", 0.3);
            
            // Only count as jump if Y velocity is positive and significant
            if (yVelocity >= minVelocity) {
                // Check if require ground start
                if (plugin.getConfig().getBoolean("shuffle.require-ground-start", true)) {
                    // Prevent duplicate triggers
                    long now = System.currentTimeMillis();
                    Long lastJump = lastJumpTime.get(playerId);
                    if (lastJump != null && now - lastJump < 100) {
                        return; // Too soon, probably same jump
                    }
                    lastJumpTime.put(playerId, now);
                }
                
                // Trigger shuffle
                plugin.getShuffleManager().shuffle(player);
            }
        }
        
        // Check for bounce triggers (slime blocks, beds)
        if (plugin.getConfig().getBoolean("triggers.on-bounce", false)) {
            if (!wasGrounded && isGrounded && from.getY() > to.getY()) {
                // Just landed - check if bouncing
                org.bukkit.block.Block below = player.getLocation().subtract(0, 0.1, 0).getBlock();
                if (below.getType() == org.bukkit.Material.SLIME_BLOCK || 
                    below.getType().name().contains("BED")) {
                    // Will bounce - shuffle on next upward movement
                }
            }
        }
    }
    
    /**
     * Handle riptide events (trident flying)
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRiptide(PlayerRiptideEvent event) {
        if (!plugin.getShuffleManager().isEnabled()) return;
        if (!plugin.getConfig().getBoolean("triggers.on-riptide", false)) return;
        
        plugin.getShuffleManager().shuffle(event.getPlayer());
    }
    
    /**
     * Handle wind charge launching (1.21+)
     * Wind charges cause damage event when player is launched
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onDamage(EntityDamageEvent event) {
        if (!plugin.getShuffleManager().isEnabled()) return;
        if (!plugin.getConfig().getBoolean("triggers.on-wind-charge", true)) return;
        
        if (!(event.getEntity() instanceof Player player)) return;
        
        // Check if this is wind charge damage
        if (event.getCause() == EntityDamageEvent.DamageCause.FLY_INTO_WALL) {
            // This happens when launched by wind charge
            // Schedule a check for when player is actually moving upward
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (player.getVelocity().getY() > 0.5) {
                    plugin.getShuffleManager().shuffle(player);
                }
            }, 1L);
        }
    }
}
