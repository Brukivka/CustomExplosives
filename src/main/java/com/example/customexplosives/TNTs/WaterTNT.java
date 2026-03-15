package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class WaterTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;

    public WaterTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.BLUE + "Water TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "water";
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

        world.createExplosion(loc, 0F, false, false);

        int radius = 5;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -1; y <= 2; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Location blockLoc = loc.clone().add(x, y, z);
                    Block block = blockLoc.getBlock();
                    if (block.getType() == Material.AIR) {
                        block.setType(Material.WATER);
                    }
                }
            }
        }

        world.spawnParticle(Particle.WATER_SPLASH, loc, 100, 1, 1, 1, 0.1);
        world.playSound(loc, Sound.ENTITY_GENERIC_SPLASH, 2.0F, 0.7F);

        Bukkit.broadcastMessage(ChatColor.BLUE + "Water TNT розлило воду навколо!");
    }
}
