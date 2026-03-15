package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Random;

public class FireballStormTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;
    private final Random random = new Random();

    public FireballStormTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.RED + "Fireball Storm TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "fireballstorm";
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!isCustomTNT(meta, getId())) return;

        event.setCancelled(true);
        event.getBlock().setType(Material.AIR);

        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SURVIVAL) {
            int amount = item.getAmount() - 1;
            if (amount > 0) {
                item.setAmount(amount);
            } else {
                player.getInventory().setItemInMainHand(null);
            }
        }

        Location loc = event.getBlock().getLocation().add(0.5, 0, 0.5);
        TNTPrimed tnt = loc.getWorld().spawn(loc, TNTPrimed.class);
        tnt.setFuseTicks(60);
        tnt.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, getId()));
    }

    @Override
    public void onExplode(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        World world = loc.getWorld();

        world.spawnParticle(Particle.EXPLOSION_HUGE, loc, 3, 1, 1, 1, 0.1);
        world.playSound(loc, Sound.ENTITY_GHAST_SHOOT, 5.0f, 0.8f);
        Bukkit.broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "Вогняна буря розпочалася!");

        int fireballCount = 150;

        for (int i = 0; i < fireballCount; i++) {
            int delay = random.nextInt(40);

            new BukkitRunnable() {
                @Override
                public void run() {
                    Vector dir = getRandomDirection();
                    Location fireballLoc = loc.clone().add(0, 1.5, 0);

                    Fireball fb = world.spawn(fireballLoc, Fireball.class);
                    fb.setYield(3f);
                    fb.setIsIncendiary(true);
                    fb.setDirection(dir);
                    fb.setVelocity(dir.multiply(1.1));

                    Location origin = fireballLoc.clone();

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (!fb.isValid()) {
                                cancel();
                                return;
                            }

                            double distance = fb.getLocation().distance(origin);
                            if (distance > 75) {
                                world.createExplosion(fb.getLocation(), 3.0f, true, true);
                                fb.remove();
                                cancel();
                            }
                        }
                    }.runTaskTimer(plugin, 0L, 2L);
                }
            }.runTaskLater(plugin, delay);
        }
    }

    private Vector getRandomDirection() {
        double x = random.nextDouble() * 2 - 1;
        double y = random.nextDouble() * 0.4 - 0.2;
        double z = random.nextDouble() * 2 - 1;
        return new Vector(x, y, z).normalize();
    }
}
