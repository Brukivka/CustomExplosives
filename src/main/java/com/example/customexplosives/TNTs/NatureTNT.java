package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Random;

public class NatureTNT extends CustomTNT implements Listener {

    private final Random random = new Random();

    public NatureTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.GREEN + "Nature TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "nature";
    }

    @Override
    public boolean isSafe() {
        return true;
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

        world.spawnParticle(Particle.EXPLOSION_NORMAL, loc, 20, 1, 1, 1, 0.1);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                Location checkLoc = loc.clone().add(x, -1, z);
                Block ground = checkLoc.getBlock();
                Block above = ground.getRelative(0, 1, 0);

                Material groundType = ground.getType();
                Material aboveType = above.getType();

                if (aboveType != Material.AIR) continue;

                if (groundType == Material.DIRT || groundType == Material.STONE || groundType == Material.SAND) {
                    ground.setType(Material.GRASS_BLOCK);
                    placePlants(world, above);
                } else if (groundType.isSolid()) {
                    above.setType(Material.GRASS_BLOCK);
                    Block above2 = above.getRelative(0, 1, 0);
                    if (above2.getType() == Material.AIR) {
                        placePlants(world, above2);
                    }
                }
            }
        }

        for (int i = 0; i < 30; i++) {
            Vector dir = new Vector(
                    random.nextDouble() * 2 - 1,
                    random.nextDouble(),
                    random.nextDouble() * 2 - 1
            ).normalize().multiply(0.7);

            world.spawnParticle(
                    Particle.VILLAGER_HAPPY,
                    loc.clone(),
                    0,
                    dir.getX(),
                    dir.getY(),
                    dir.getZ(),
                    1
            );
        }

        world.playSound(loc, Sound.BLOCK_GRASS_PLACE, 1.0f, 1.0f);
        Bukkit.broadcastMessage(ChatColor.GREEN + "Nature TNT вдихнуло життя у світ!");
    }

    private void placePlants(World world, Block block) {
        double chance = random.nextDouble();
        if (chance < 0.15) {
            world.generateTree(block.getLocation(), TreeType.TREE);
        } else if (chance < 0.3) {
            block.setType(Material.OAK_SAPLING);
        } else if (chance < 0.6) {
            block.setType(Material.SHORT_GRASS);
        }
    }
}
