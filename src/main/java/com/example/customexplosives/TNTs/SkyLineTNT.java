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

public class SkyLineTNT extends CustomTNT implements Listener {

    private final Random random = new Random();

    public SkyLineTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.AQUA + "SkyLine TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "skyline";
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

        world.createExplosion(loc, 0.0F, false, false);
        world.spawnParticle(Particle.CLOUD, loc, 100, 2, 2, 2, 0.1);
        world.playSound(loc, Sound.ENTITY_ENDER_DRAGON_GROWL, 2.0F, 0.5F);
        Bukkit.broadcastMessage(ChatColor.AQUA + "SkyLine TNT активовано! Приготуйтеся до каскаду вибухів!");

        int minY = -60;
        int maxY = 320;
        int total = maxY - minY;
        Location base = loc.clone();

        new BukkitRunnable() {
            int y = maxY;

            @Override
            public void run() {
                if (y < minY) {
                    cancel();
                    return;
                }

                double xOffset = random.nextDouble() * 8 - 4;
                double zOffset = random.nextDouble() * 8 - 4;

                Location spawnLoc = new Location(
                        base.getWorld(),
                        base.getX() + xOffset,
                        y + 0.5,
                        base.getZ() + zOffset
                );

                TNTPrimed tnt = base.getWorld().spawn(spawnLoc, TNTPrimed.class);
                tnt.setFuseTicks(40);

                y--;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
