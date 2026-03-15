package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class ImpactTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;

    public ImpactTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.GOLD + "Impact TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "impact";
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!isCustomTNT(meta)) return;

        event.setCancelled(true);

        if (player.getGameMode() == GameMode.SURVIVAL) {
            if (item.getAmount() <= 1) {
                player.getInventory().setItemInMainHand(null);
            } else {
                item.setAmount(item.getAmount() - 1);
            }
        }

        Location loc = player.getEyeLocation().add(player.getLocation().getDirection().multiply(1));
        TNTPrimed tnt = loc.getWorld().spawn(loc, TNTPrimed.class);
        tnt.setFuseTicks(120);
        tnt.setVelocity(player.getLocation().getDirection().normalize().multiply(1.5));
        tnt.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, getId()));

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!tnt.isValid() || tnt.isDead()) {
                    cancel();
                    return;
                }

                if (tnt.getVelocity().length() < 0.3) {
                    explode(tnt);
                    cancel();
                    return;
                }

                for (Entity nearby : tnt.getNearbyEntities(0.5, 0.5, 0.5)) {
                    if (!(nearby instanceof TNTPrimed)) {
                        explode(tnt);
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(plugin, 10L, 2L);
    }

    private void explode(TNTPrimed tnt) {
        Location loc = tnt.getLocation();
        World world = loc.getWorld();
        if (world == null) return;

        world.createExplosion(loc, 4.0F, true, true);
        world.spawnParticle(Particle.EXPLOSION_NORMAL, loc, 20, 0.5, 0.5, 0.5, 0.1);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 4.0F, 1.0F);
        tnt.remove();
    }

    @Override
    public void onExplode(Location loc) {
    }
}
