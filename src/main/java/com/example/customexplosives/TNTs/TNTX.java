package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class TNTX extends CustomTNT implements Listener {

    public TNTX(JavaPlugin plugin) {
        super(plugin, ChatColor.RED + "TNTX", Material.TNT);
    }

    @Override
    public String getId() {
        return "tntx";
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
        spawnPrimedTNT(loc, 80);
    }

    @Override
    public void onExplode(Location loc) {
        World world = loc.getWorld();
        if (world == null) return;

        world.createExplosion(loc, 8.0F, true, true);

        world.spawnParticle(Particle.EXPLOSION_HUGE, loc, 30, 1, 1, 1, 0.1);
        world.spawnParticle(Particle.FLAME, loc, 200, 1, 1, 1, 0.05);
        world.spawnParticle(Particle.SMOKE_LARGE, loc, 100, 2, 2, 2, 0.1);

        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 10.0F, 0.8F);
    }
}
