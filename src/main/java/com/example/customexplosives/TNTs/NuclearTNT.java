package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class NuclearTNT extends CustomTNT implements Listener {

    private final Random random = new Random();

    public NuclearTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.DARK_GREEN + "Nuclear TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "nuclear";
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
        spawnPrimedTNT(loc, 140);
    }

    @Override
    public void onExplode(Location center) {
        World world = center.getWorld();
        if (world == null) return;

        Bukkit.broadcastMessage(ChatColor.DARK_GREEN + "Nuclear TNT активовано!");

        world.playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 10f, 0.2f);
        world.spawnParticle(Particle.VILLAGER_ANGRY, center, 100, 3, 2, 3, 0.2);

        new BukkitRunnable() {
            @Override
            public void run() {
                world.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 10f, 0.5f);
                world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 10f, 0.5f);
                world.spawnParticle(Particle.EXPLOSION_HUGE, center, 5, 2, 2, 2, 0.1);
                world.spawnParticle(Particle.FLAME, center, 300, 5, 5, 5, 0.05);
                world.spawnParticle(Particle.ASH, center, 200, 8, 5, 8, 0.05);
                world.spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, center, 100, 6, 4, 6, 0.01);

                int radius = 30;
                int depth = 30;
                for (int x = -radius; x <= radius; x++) {
                    for (int z = -radius; z <= radius; z++) {
                        for (int y = -depth; y <= depth; y++) {
                            Location blockLoc = center.clone().add(x, y, z);
                            double dist = blockLoc.distance(center);
                            if (dist <= radius) {
                                Block block = blockLoc.getBlock();
                                if (block.getType() != Material.BEDROCK) {
                                    block.setType(Material.AIR);
                                }
                            }
                        }
                    }
                }

                for (int i = 0; i < 500; i++) {
                    double angle = random.nextDouble() * 2 * Math.PI;
                    double r = radius - 1;
                    double x = center.getX() + r * Math.cos(angle);
                    double z = center.getZ() + r * Math.sin(angle);
                    Location fireLoc = new Location(world, x, center.getY(), z).getBlock().getLocation();
                    fireLoc.getBlock().setType(Material.FIRE);
                }

                world.getNearbyEntities(center, 75, 75, 75).forEach(entity -> {
                    if (entity instanceof LivingEntity living) {
                        living.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 400, 1));
                        living.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 500, 2));
                        living.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 400, 1));
                        living.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 1));
                    }
                });

                Bukkit.broadcastMessage(ChatColor.DARK_RED + "Ядерна зона утворена. Радіус зараження: 75 блоків!");
            }
        }.runTaskLater(plugin, 5L);
    }
}
