package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Random;

public class LaunchTNT extends CustomTNT implements Listener {

    private final Random random = new Random();

    public LaunchTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.AQUA + "Launch TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "launch";
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!isCustomTNT(meta, getId())) return;

        event.setCancelled(true);
        event.getBlock().setType(Material.AIR);

        if (event.getPlayer().getGameMode() == GameMode.SURVIVAL) {
            int amount = item.getAmount() - 1;
            if (amount > 0) item.setAmount(amount);
            else event.getPlayer().getInventory().setItemInMainHand(null);
        }

        Location loc = event.getBlock().getLocation().add(0.5, 0, 0.5);
        spawnPrimedTNT(loc, 60);
    }

    @Override
    public void onExplode(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        World world = loc.getWorld();

        world.createExplosion(loc, 4F, true, true);
        world.createExplosion(loc, 2F, false, false);

        double radius = 30.0;
        for (Entity entity : world.getNearbyEntities(loc, radius, radius, radius)) {
            Vector dir = entity.getLocation().toVector().subtract(loc.toVector());
            if (dir.lengthSquared() == 0) {
                dir = new Vector(random.nextDouble() - 0.5, 0.5, random.nextDouble() - 0.5).normalize();
            } else {
                dir = dir.normalize();
            }

            Vector velocity = dir.multiply(3.0).setY(2);
            entity.setVelocity(velocity);

            if (entity instanceof Player player) {
                player.sendMessage(ChatColor.AQUA + "Launch TNT підкинуло вас дуже далеко!");
            }
        }

        world.spawnParticle(Particle.EXPLOSION_HUGE, loc, 10, 1, 1, 1, 0.1);
        world.spawnParticle(Particle.CLOUD, loc, 200, 1, 1, 1, 0.05);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 4.0F, 1.0F);
    }
}
