package com.example.customexplosives.TNTs;

import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Random;

public class StarlightTNT extends CustomTNT implements Listener {

    private final Random random = new Random();

    public StarlightTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.LIGHT_PURPLE + "Starlight TNT", Material.TNT);
    }

    @Override
    public String getId() {
        return "starlight";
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
        world.createExplosion(loc, 0.0F, false, false);

        for (int i = 0; i < 6; i++) {
            Firework firework = world.spawn(loc, Firework.class);
            FireworkMeta meta = firework.getFireworkMeta();

            FireworkEffect effect = FireworkEffect.builder()
                    .withColor(Color.fromRGB(random.nextInt(256), random.nextInt(256), random.nextInt(256)))
                    .with(FireworkEffect.Type.BALL_LARGE)
                    .withFlicker()
                    .withTrail()
                    .build();

            meta.addEffect(effect);
            meta.setPower(1);
            firework.setFireworkMeta(meta);
        }

        for (int i = 0; i < 100; i++) {
            double offsetX = (random.nextDouble() - 0.5) * 4;
            double offsetY = random.nextDouble() * 2;
            double offsetZ = (random.nextDouble() - 0.5) * 4;

            Location particleLoc = loc.clone().add(offsetX, offsetY, offsetZ);
            world.spawnParticle(Particle.END_ROD, particleLoc, 10, 0.1, 0.1, 0.1, 0);
            world.spawnParticle(Particle.FIREWORKS_SPARK, particleLoc, 5, 0.1, 0.1, 0.1, 0);
            world.spawnParticle(Particle.PORTAL, particleLoc, 3, 0.2, 0.2, 0.2, 0);
        }

        world.playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.5f, 1.0f);
        world.playSound(loc, Sound.BLOCK_BEACON_POWER_SELECT, 2.0f, 1.2f);

        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "Starlight TNT освітило небо магічним зорепадом!");
    }
}
