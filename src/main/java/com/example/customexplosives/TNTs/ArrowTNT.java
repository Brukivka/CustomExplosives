package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class ArrowTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;

    public ArrowTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.GREEN + "Arrow TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "arrow";
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (!isCustomTNT(meta, "arrow")) return;

        event.setCancelled(true);
        event.getBlock().setType(Material.AIR);

        if (event.getPlayer().getGameMode() == GameMode.SURVIVAL) {
            ItemStack handItem = event.getPlayer().getInventory().getItemInMainHand();
            handItem.setAmount(handItem.getAmount() - 1);
            event.getPlayer().getInventory().setItemInMainHand(handItem.getAmount() > 0 ? handItem : null);
        }

        Location loc = event.getBlock().getLocation().add(0.5, 0, 0.5);
        World world = loc.getWorld();

        TNTPrimed tnt = world.spawn(loc, TNTPrimed.class);
        tnt.setFuseTicks(60);
        tnt.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, "arrow"));
    }

    @Override
    public void onExplode(Location loc) {
        World world = loc.getWorld();

        new BukkitRunnable() {
            int wave = 0;

            @Override
            public void run() {
                if (wave >= 10) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 11; i++) {
                    Arrow arrow = world.spawn(loc, Arrow.class);

                    double x = (Math.random() - 0.5) * 2;
                    double y = Math.random() * 1.5;
                    double z = (Math.random() - 0.5) * 2;

                    Vector velocity = new Vector(x, y, z).normalize().multiply(2);
                    arrow.setVelocity(velocity);
                    arrow.setCritical(true);
                }

                world.playSound(loc, Sound.ENTITY_ARROW_SHOOT, 2.0F, 1.0F);
                wave++;
            }
        }.runTaskTimer(plugin, 2L, 2L);
    }
}
