package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Random;

public class CascadeTNT extends CustomTNT implements Listener {

    private final Random random = new Random();

    public CascadeTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.GOLD + "Cascade TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "cascade";
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!isCustomTNT(meta, getId())) return;

        event.setCancelled(true);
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
        event.getBlock().setType(Material.AIR);

        TNTPrimed tnt = loc.getWorld().spawn(loc, TNTPrimed.class);
        tnt.setFuseTicks(60);
        tnt.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, getId()));
        tnt.setMetadata("cascadeGeneration", new FixedMetadataValue(plugin, 0));
    }

    @Override
    public void onExplode(Location loc) {
        World world = loc.getWorld();
        if (world == null) return;

        TNTPrimed originalTNT = null;

        for (Entity entity : world.getNearbyEntities(loc, 1.5, 1.5, 1.5)) {
            if (entity instanceof TNTPrimed tnt &&
                    tnt.hasMetadata("custom-tnt-id") &&
                    tnt.getMetadata("custom-tnt-id").get(0).asString().equals("cascade")) {
                originalTNT = tnt;
                break;
            }
        }

        if (originalTNT == null || !originalTNT.hasMetadata("cascadeGeneration")) return;

        int generation = originalTNT.getMetadata("cascadeGeneration").get(0).asInt();
        if (generation >= 2) return;

        for (int i = 0; i < 10; i++) {
            Vector dir = new Vector(
                    random.nextDouble() * 2 - 1,
                    random.nextDouble() * 0.5 + 0.5,
                    random.nextDouble() * 2 - 1
            ).normalize().multiply(0.7 + random.nextDouble() * 0.5);

            Location childLoc = loc.clone();
            TNTPrimed child = world.spawn(childLoc, TNTPrimed.class);
            child.setVelocity(dir);
            child.setFuseTicks(40 + random.nextInt(20));
            child.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, getId()));
            child.setMetadata("cascadeGeneration", new FixedMetadataValue(plugin, generation + 1));

            world.spawnParticle(Particle.EXPLOSION_HUGE, childLoc, 3);
            world.spawnParticle(Particle.LAVA, childLoc, 20, 1, 1, 1, 0.1);
            world.spawnParticle(Particle.FLAME, childLoc, 30, 1, 1, 1, 0.05);
            world.playSound(childLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 0.8F);
        }
    }
}
