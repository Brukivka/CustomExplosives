package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class RainTNT extends CustomTNT implements Listener {

    private final Random random = new Random();

    public RainTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.AQUA + "Rain TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "rain";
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
        World world = loc.getWorld();
        if (world == null) return;

        Bukkit.broadcastMessage(ChatColor.AQUA + "Почався TNT-дощ!");
        world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 3.0f, 0.8f);

        new BukkitRunnable() {
            int i = 0;
            @Override
            public void run() {
                if (i >= 50) {
                    cancel();
                    return;
                }

                Location spawnLoc = loc.clone().add(
                        random.nextDouble() * 20 - 10,
                        20 + random.nextDouble() * 10,
                        random.nextDouble() * 20 - 10
                );

                TNTPrimed tnt = spawnLoc.getWorld().spawn(spawnLoc, TNTPrimed.class);
                tnt.setFuseTicks(40 + random.nextInt(20));

                spawnLoc.getWorld().spawnParticle(Particle.CLOUD, spawnLoc, 10, 0.5, 0.5, 0.5, 0.05);
                i++;
            }
        }.runTaskTimer(plugin, 0L, 4L);

        new BukkitRunnable() {
            int j = 0;
            @Override
            public void run() {
                if (j >= 5) {
                    cancel();
                    return;
                }
                Location lightningLoc = loc.clone().add(
                        random.nextDouble() * 30 - 15,
                        0,
                        random.nextDouble() * 30 - 15
                );
                world.strikeLightning(lightningLoc);
                j++;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}
