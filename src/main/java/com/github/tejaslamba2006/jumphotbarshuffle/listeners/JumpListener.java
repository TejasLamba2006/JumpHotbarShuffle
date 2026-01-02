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

public class JumpListener implements Listener {

    private final JumpHotbarShuffle plugin;
    private final Map<UUID, Boolean> wasOnGround;
    private final Map<UUID, Long> lastJumpTime;

    public JumpListener(JumpHotbarShuffle plugin) {
        this.plugin = plugin;
        this.wasOnGround = new HashMap<>();
        this.lastJumpTime = new HashMap<>();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!plugin.getShuffleManager().isEnabled())
            return;
        if (!plugin.getConfig().getBoolean("triggers.on-jump", true))
            return;

        Player player = event.getPlayer();
        Location from = event.getFrom();
        Location to = event.getTo();

        if (to == null)
            return;

        UUID playerId = player.getUniqueId();
        boolean wasGrounded = wasOnGround.getOrDefault(playerId, true);
        boolean isGrounded = player.isOnGround();

        wasOnGround.put(playerId, isGrounded);

        if (wasGrounded && !isGrounded) {
            double yVelocity = player.getVelocity().getY();
            double minVelocity = plugin.getConfig().getDouble("shuffle.min-jump-velocity", 0.3);

            if (yVelocity >= minVelocity) {
                if (plugin.getConfig().getBoolean("shuffle.require-ground-start", true)) {
                    long now = System.currentTimeMillis();
                    Long lastJump = lastJumpTime.get(playerId);
                    if (lastJump != null && now - lastJump < 100) {
                        return; // Too soon, probably same jump
                    }
                    lastJumpTime.put(playerId, now);
                }

                plugin.getShuffleManager().shuffle(player);
            }
        }

        if (plugin.getConfig().getBoolean("triggers.on-bounce", false)) {
            if (!wasGrounded && isGrounded && from.getY() > to.getY()) {
                org.bukkit.block.Block below = player.getLocation().subtract(0, 0.1, 0).getBlock();
                if (below.getType() == org.bukkit.Material.SLIME_BLOCK ||
                        below.getType().name().contains("BED")) {
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRiptide(PlayerRiptideEvent event) {
        if (!plugin.getShuffleManager().isEnabled())
            return;
        if (!plugin.getConfig().getBoolean("triggers.on-riptide", false))
            return;

        plugin.getShuffleManager().shuffle(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDamage(EntityDamageEvent event) {
        if (!plugin.getShuffleManager().isEnabled())
            return;
        if (!plugin.getConfig().getBoolean("triggers.on-wind-charge", true))
            return;

        if (!(event.getEntity() instanceof Player player))
            return;

        if (event.getCause() == EntityDamageEvent.DamageCause.FLY_INTO_WALL) {
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (player.getVelocity().getY() > 0.5) {
                    plugin.getShuffleManager().shuffle(player);
                }
            }, 1L);
        }
    }
}
