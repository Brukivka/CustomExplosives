package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class LightningTNT extends CustomTNT implements Listener {

    public LightningTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.YELLOW + "Lightning TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "lightning";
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
        world.createExplosion(loc, 4F);

        world.strikeLightning(loc);

        for (int i = 0; i < 8; i++) {
            Location randomLoc = loc.clone().add(Math.random() * 6 - 3, 0, Math.random() * 6 - 3);
            world.strikeLightning(randomLoc);
            world.spawnParticle(Particle.ELECTRIC_SPARK, randomLoc, 50, 0.5, 0.5, 0.5, 0.1);
        }

        world.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 10.0f, 0.5f);
        world.spawnParticle(Particle.FLASH, loc, 10);
        world.spawnParticle(Particle.EXPLOSION_LARGE, loc, 10, 1, 1, 1, 0.2);

        for (Player player : world.getPlayers()) {
            if (player.getLocation().distance(loc) <= 8) {
                Vector dir = player.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.2);
                player.setVelocity(dir);
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 1));
            }
        }

        for (int i = 0; i < 10; i++) {
            Location fireLoc = loc.clone().add(Math.random() * 6 - 3, 0, Math.random() * 6 - 3);
            if (fireLoc.getBlock().getType() == Material.AIR) {
                fireLoc.getBlock().setType(Material.FIRE);
            }
        }

        Bukkit.broadcastMessage(ChatColor.YELLOW + "Грім розколов землю!");
    }
}
