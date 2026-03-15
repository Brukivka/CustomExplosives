package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class LavaTNT extends CustomTNT implements Listener {

    public LavaTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.RED + "Lava TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "lava";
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

        world.createExplosion(loc, 5F, true, true);

        int radius = 5;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -1; y <= 2; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Location blockLoc = loc.clone().add(x, y, z);
                    Block block = blockLoc.getBlock();

                    if (block.getType() == Material.AIR &&
                            block.getRelative(0, -1, 0).getType().isSolid()) {
                        block.setType(Material.LAVA);
                    }
                }
            }
        }

        world.spawnParticle(Particle.LAVA, loc, 150, 2, 2, 2, 0.05);
        world.playSound(loc, Sound.BLOCK_LAVA_EXTINGUISH, 2.0f, 0.6f);
    }
}
