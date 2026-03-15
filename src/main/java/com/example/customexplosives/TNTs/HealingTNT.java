package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class HealingTNT extends CustomTNT implements Listener {

    public HealingTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.GREEN + "Healing TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "healing";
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

        world.spawnParticle(Particle.EXPLOSION_NORMAL, loc, 15, 1, 1, 1, 0.05);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.9f);

        world.getNearbyEntities(loc, 6, 6, 6).forEach(entity -> {
            if (entity instanceof org.bukkit.entity.LivingEntity living) {
                living.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 10, 1));
            }
        });

        world.spawnParticle(Particle.VILLAGER_HAPPY, loc, 100, 1, 1, 1, 0.3);
        world.playSound(loc, Sound.BLOCK_GRASS_PLACE, 1.0f, 1.2f);

        Bukkit.broadcastMessage(ChatColor.GREEN + "Healing TNT створило зону зцілення!");
    }
}
