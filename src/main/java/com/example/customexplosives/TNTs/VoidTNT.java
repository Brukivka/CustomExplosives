package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Collection;

public class VoidTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;

    public VoidTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.DARK_PURPLE + "Void TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "void";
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
            if (amount > 0) {
                item.setAmount(amount);
            } else {
                event.getPlayer().getInventory().setItemInMainHand(null);
            }
        }

        Location loc = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
        spawnPrimedTNT(loc, 60);
    }

    @Override
    public void onExplode(Location loc) {
        World world = loc.getWorld();
        if (world == null) return;

        world.createExplosion(loc, 4.0F, false, false);

        world.spawnParticle(
                Particle.PORTAL,
                loc.getX(), loc.getY(), loc.getZ(),
                100,
                2.0, 2.0, 2.0,
                0.1,
                null
        );

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {

                if (tick >= 60) {
                    world.createExplosion(loc, 8F, true, true);

                    world.spawnParticle(
                            Particle.EXPLOSION_HUGE,
                            loc.getX(), loc.getY(), loc.getZ(),
                            1,
                            0.0, 0.0, 0.0,
                            0.0,
                            null
                    );

                    world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 10.0F, 0.5F);
                    Bukkit.broadcastMessage(ChatColor.DARK_PURPLE + "Void TNT поглинуло все навколо!");
                    cancel();
                    return;
                }

                Collection<Entity> entities = world.getNearbyEntities(loc, 8, 8, 8);
                for (Entity e : entities) {
                    Vector pull = loc.toVector()
                            .subtract(e.getLocation().toVector())
                            .normalize()
                            .multiply(0.5);
                    e.setVelocity(e.getVelocity().add(pull));
                }

                for (int x = -3; x <= 3; x++) {
                    for (int y = -3; y <= 3; y++) {
                        for (int z = -3; z <= 3; z++) {
                            Location bLoc = loc.clone().add(x, y, z);
                            Block block = world.getBlockAt(bLoc);

                            if (block.getType() != Material.AIR && block.getType() != Material.BEDROCK) {
                                block.setType(Material.AIR);

                                world.spawnParticle(
                                        Particle.SMOKE_LARGE,
                                        bLoc.getX(), bLoc.getY(), bLoc.getZ(),
                                        10,
                                        0.2, 0.2, 0.2,
                                        0.0,
                                        null
                                );
                            }
                        }
                    }
                }

                world.spawnParticle(
                        Particle.DRAGON_BREATH,
                        loc.getX(), loc.getY(), loc.getZ(),
                        50,
                        1.0, 1.0, 1.0,
                        0.05,
                        1.0f
                );

                tick += 5;
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }
}