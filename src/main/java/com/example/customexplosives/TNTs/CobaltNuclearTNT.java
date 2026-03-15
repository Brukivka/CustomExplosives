package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Random;

public class CobaltNuclearTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;
    private final Random random = new Random();

    public CobaltNuclearTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.DARK_BLUE + "Cobalt Nuclear TNT", Material.TNT);
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "cobaltnuclear";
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
        TNTPrimed tnt = loc.getWorld().spawn(loc, TNTPrimed.class);
        tnt.setFuseTicks(60);
        tnt.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, getId()));
    }

    // WARNING: This feature is intentionally heavy.
// Designed for fun servers only.
// May cause temporary server freeze.

    @Override
    public void onExplode(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        World world = loc.getWorld();

        for (int i = 0; i < 5; i++) {
            Location offsetLoc = loc.clone().add(
                    random.nextDouble() * 4 - 2,
                    random.nextDouble() * 4 - 2,
                    random.nextDouble() * 4 - 2
            );
            world.createExplosion(offsetLoc, 15.0F, true, true);
        }

        for (int i = 0; i < 300; i++) {
            double x = loc.getX() + random.nextInt(100) - 50;
            double y = loc.getY() + random.nextInt(40) - 20;
            double z = loc.getZ() + random.nextInt(100) - 50;
            TNTPrimed tnt = world.spawn(new Location(world, x, y, z), TNTPrimed.class);
            tnt.setFuseTicks(10 + random.nextInt(20));
        }

        int radius = 100;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -20; y <= 20; y++) {
                    Block block = world.getBlockAt(loc.clone().add(x, y, z));
                    if (random.nextFloat() < 0.25) {
                        Block above = block.getRelative(0, 1, 0);
                        if (above.getType() == Material.AIR) {
                            above.setType(Material.FIRE);
                        }
                    }
                }
            }
        }

        for (Entity entity : world.getNearbyEntities(loc, 150, 150, 150)) {
            if (entity instanceof Player player) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 20 * 30, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 20 * 15, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 20 * 30, 0));
                player.sendMessage(ChatColor.DARK_GREEN + "Радіаційна хвиля накрила вас! Ви отруєні!");
            }
        }

        for (int i = 0; i < 40; i++) {
            world.spawnParticle(Particle.EXPLOSION_HUGE, loc.clone().add(0, i * 0.5, 0), 20, 0.5, 0.5, 0.5, 0.2);
        }
        world.spawnParticle(Particle.SMOKE_LARGE, loc, 500, 50, 20, 50, 0.2);
        world.spawnParticle(Particle.ASH, loc, 300, 20, 10, 20, 0.5);
        world.spawnParticle(Particle.FLAME, loc, 500, 50, 10, 50, 0.3);

        for (int i = 0; i < 247; i++) {
            world.playSound(loc, Sound.ENTITY_ENDER_DRAGON_GROWL, 20.0F, 0.4F);
        }
        Bukkit.broadcastMessage(ChatColor.DARK_BLUE + "" + ChatColor.BOLD + "Епічний кобальтовий вибух знищив усе навколо!");

        for (int i = 0; i < 10; i++) {
            world.strikeLightningEffect(loc.clone().add(random.nextInt(50) - 25, 0, random.nextInt(50) - 25));
        }
    }
}
