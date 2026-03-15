package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

public class ThrowableTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;

    public ThrowableTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.YELLOW + "Throwable TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "throwable";
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!isCustomTNT(meta)) return;

        Player player = event.getPlayer();
        event.setCancelled(true);

        if (player.getGameMode() != GameMode.CREATIVE) {
            int amount = item.getAmount();
            if (amount <= 1) {
                player.getInventory().setItemInMainHand(null);
            } else {
                item.setAmount(amount - 1);
            }
        }

        Location loc = player.getEyeLocation().add(player.getLocation().getDirection().multiply(0.5));
        TNTPrimed tnt = loc.getWorld().spawn(loc, TNTPrimed.class);
        tnt.setVelocity(loc.getDirection().multiply(1.1));
        tnt.setFuseTicks(40);
        tnt.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, getId()));

        loc.getWorld().playSound(loc, Sound.ENTITY_TNT_PRIMED, 1.0F, 1.0F);
        loc.getWorld().spawnParticle(Particle.SMOKE_NORMAL, loc, 10, 0.1, 0.1, 0.1, 0.01);
    }

    @Override
    public void onExplode(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        loc.getWorld().createExplosion(loc, 4.0F, true, true);
    }
}
