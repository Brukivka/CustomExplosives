package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Random;

public class ShockwaveTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;
    private final Random random = new Random();

    public ShockwaveTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.BLUE + "Shockwave TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "shockwave";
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
    public void onExplode(Location center) {
        if (center == null || center.getWorld() == null) return;
        World world = center.getWorld();

        Bukkit.broadcastMessage(ChatColor.BLUE + "Shockwave TNT створює ударну хвилю!");
        world.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 3.0F, 0.8F);

        new BukkitRunnable() {
            int wave = 0;
            final int maxWaves = 8;

            @Override
            public void run() {
                if (wave > maxWaves) {
                    cancel();
                    return;
                }

                double radius = 2.5 + wave * 2.5;
                int particleCount = (int) (radius * 12);

                for (int i = 0; i < particleCount; i++) {
                    double angle = 2 * Math.PI * i / particleCount;
                    double x = center.getX() + radius * Math.cos(angle);
                    double z = center.getZ() + radius * Math.sin(angle);
                    Location effectLoc = new Location(world, x, center.getY(), z);

                    world.spawnParticle(Particle.EXPLOSION_NORMAL, effectLoc, 2, 0.1, 0.1, 0.1, 0.02);
                    if (random.nextDouble() < 0.1) {
                        world.spawnParticle(Particle.CLOUD, effectLoc, 1, 0, 0, 0, 0.02);
                    }
                }

                for (int i = 0; i < particleCount; i += 6) {
                    double angle = 2 * Math.PI * i / particleCount;
                    double x = center.getX() + radius * Math.cos(angle);
                    double z = center.getZ() + radius * Math.sin(angle);
                    Location explodeLoc = new Location(world, x, center.getY(), z);
                    world.createExplosion(explodeLoc, 3.0F, false, true);
                }

                for (Entity entity : world.getNearbyEntities(center, radius + 1, 3, radius + 1)) {

                    Vector push = entity.getLocation()
                            .toVector()
                            .subtract(center.toVector());

                    if (push.lengthSquared() > 0.0001) {
                        push.normalize().multiply(1.2);
                        entity.setVelocity(push);
                    }
                }

                world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 2.0F, 1.0F + (wave * 0.1f));
                wave++;
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }
}
