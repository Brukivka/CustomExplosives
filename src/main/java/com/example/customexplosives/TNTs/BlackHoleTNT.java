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
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class BlackHoleTNT extends CustomTNT implements Listener {

    private final JavaPlugin plugin;
    private final Random random = new Random();
    private final Map<UUID, Location> previousLocations = new HashMap<>();
    private final Map<UUID, GameMode> previousGamemodes = new HashMap<>();

    public BlackHoleTNT(JavaPlugin plugin) {
        super(plugin, ChatColor.DARK_PURPLE + "Black Hole TNT", Material.TNT);
        this.plugin = plugin;
    }
    @Override
    public String getId() {
        return "blackhole";
    }
    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;
        String displayName = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        NamespacedKey key = new NamespacedKey(plugin, "custom-tnt");

        if (!meta.getPersistentDataContainer().has(key, PersistentDataType.STRING)) return;
        String type = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);

        if (!"blackhole".equals(type)) return;


        event.setCancelled(true);
        if (event.getPlayer().getGameMode() == GameMode.SURVIVAL) {
            int amount = item.getAmount() - 1;
            if (amount > 0) item.setAmount(amount);
            else event.getPlayer().getInventory().setItemInMainHand(null);
        }

        event.getBlock().setType(Material.AIR);
        Location loc = event.getBlock().getLocation().add(0.5, 0, 0.5);
        TNTPrimed tnt = loc.getWorld().spawn(loc, TNTPrimed.class);
        tnt.setFuseTicks(100);
        tnt.setMetadata("custom-tnt", new FixedMetadataValue(plugin, "blackhole"));
        Bukkit.getScheduler().runTaskLater(plugin, () -> onExplode(loc), tnt.getFuseTicks());
    }

    // WARNING: This feature is intentionally heavy.
// Designed for fun servers only.
// May cause temporary server freeze.
    @Override
    public void onExplode(Location loc) {
        World world = loc.getWorld();
        if (world == null) return;

        for (Player p : Bukkit.getOnlinePlayers()) {
            previousGamemodes.put(p.getUniqueId(), p.getGameMode());
            previousLocations.put(p.getUniqueId(), p.getLocation());
            p.setGameMode(GameMode.SPECTATOR);
            p.teleport(loc.clone().add(0, 25, 0));
            p.sendTitle(ChatColor.DARK_PURPLE + "Чорна діра активована!", ChatColor.GRAY + "Простір викривлюється...", 20, 80, 20);
        }

        new BukkitRunnable() {
            int t = 0;
            @Override
            public void run() {
                if (t >= 60) {
                    cancel();
                    return;
                }

                world.spawnParticle(Particle.PORTAL, loc, 100, 6, 6, 6, 0.3);
                world.spawnParticle(Particle.END_ROD, loc, 40, 3, 3, 3, 0.1);
                world.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 5.0f, 0.7f);
                t += 10;
            }
        }.runTaskTimer(plugin, 0L, 10L);

        new BukkitRunnable() {
            int strikes = 0;
            @Override
            public void run() {
                if (strikes++ >= 10) return;
                Location strike = loc.clone().add(random.nextInt(100) - 50, 0, random.nextInt(100) - 50);
                world.strikeLightningEffect(strike);
            }
        }.runTaskTimer(plugin, 60L, 10L);

        List<Block> blocks = new ArrayList<>();
        for (int x = -60; x <= 60; x++) {
            for (int y = -40; y <= 40; y++) {
                for (int z = -60; z <= 60; z++) {
                    Block b = loc.clone().add(x, y, z).getBlock();
                    if (b.getType().isSolid() && b.getType() != Material.BEDROCK) {
                        blocks.add(b);
                    }
                }
            }
        }
        blocks.sort(Comparator.comparingDouble(b -> b.getLocation().distance(loc)));
        for (int i = 0; i < blocks.size(); i++) {
            int delay = i / 4;
            if (delay > 120) break;
            Block block = blocks.get(i);
            Bukkit.getScheduler().runTaskLater(plugin, () -> spawnFallingBlock(world, loc, block), 80 + delay);
        }

        new BukkitRunnable() {
            int time = 0;
            @Override
            public void run() {
                if (time++ > 100) {
                    cancel();
                    return;
                }
                for (Entity entity : world.getNearbyEntities(loc, 80, 80, 80)) {
                    if (entity instanceof Player p && (p.getGameMode() == GameMode.SPECTATOR || p.getGameMode() == GameMode.CREATIVE)) continue;
                    Vector pull = loc.toVector().subtract(entity.getLocation().toVector()).normalize().multiply(1.2);
                    entity.setVelocity(pull);
                }
                world.spawnParticle(Particle.ASH, loc, 80, 5, 5, 5, 0.2);
                world.playSound(loc, Sound.AMBIENT_BASALT_DELTAS_ADDITIONS, 2.0f, 0.4f);
            }
        }.runTaskTimer(plugin, 80L, 2L);

        new BukkitRunnable() {
            @Override
            public void run() {
                for (int x = -125; x <= 125; x++) {
                    for (int y = -60; y <= 100; y++) {
                        for (int z = -125; z <= 125; z++) {
                            Block b = loc.clone().add(x, y, z).getBlock();
                            Material type = b.getType();

                            if (type == Material.KELP_PLANT|| type == Material.GLOW_LICHEN|| type == Material.BUBBLE_COLUMN||type == Material.FROSTED_ICE || type == Material.TALL_SEAGRASS || type == Material.SEAGRASS || type == Material.SNOW || type == Material.SNOW_BLOCK|| type == Material.WATER || type == Material.ICE || type == Material.POWDER_SNOW || type == Material.PACKED_ICE || type == Material.BLUE_ICE) {
                                b.setType(Material.AIR);
                                if (type == Material.WATER)
                                    b.setType(Material.AIR);
                            }
                        }
                    }
                }
                for (int x = -125; x <= 125; x++) {
                    for (int y = -60; y <= 100; y++) {
                        for (int z = -125; z <= 125; z++) {
                            Block b = loc.clone().add(x, y, z).getBlock();
                            Material type = b.getType();

                            if (type == Material.WATER) {
                                b.setType(Material.AIR);
                            }
                        }
                    }
                }

                int r = 22;
                for (double x = -r; x <= r; x += 4)
                    for (double y = -r; y <= r; y += 4)
                        for (double z = -r; z <= r; z += 4)
                            if (x * x + y * y + z * z <= r * r)
                                world.createExplosion(loc.clone().add(x, y, z), 7.0F, true, true);

                for (int x = -45; x <= 45; x++)
                    for (int y = -40; y <= 40; y++)
                        for (int z = -45; z <= 45; z++)
                            if (x * x + y * y + z * z <= 1600) {
                                Block b = loc.clone().add(x, y, z).getBlock();
                                if (b.getType() != Material.BEDROCK) b.setType(Material.AIR);
                            }

                for (int x = -50; x <= 50; x++)
                    for (int y = -40; y <= 20; y++)
                        for (int z = -50; z <= 50; z++) {
                            Block b = loc.clone().add(x, y, z).getBlock();
                            if (b.getType().isSolid() && random.nextDouble() < 0.75) {
                                b.setType(randomObsidianLikeMaterial());
                            }
                        }

                for (int x = -150; x <= 150; x++)
                    for (int y = -60; y <= 80; y++)
                        for (int z = -125; z <= 125; z++) {
                            Block b = loc.clone().add(x, y, z).getBlock();
                            if (b.getType() == Material.GRASS_BLOCK) {
                                b.setType(Material.DIRT);
                            }
                        }

                for (int x = -120; x <= 120; x++)
                    for (int z = -120; z <= 120; z++) {
                        double dist = Math.sqrt(x * x + z * z);
                        if (dist >= 80 && dist <= 110) {
                            Location base = loc.clone().add(x, -1, z);
                            for (int y = 40; y >= -30; y--) {
                                Location check = base.clone().add(0, y, 0);
                                Block b = check.getBlock();
                                if (b.getType().isSolid()) {
                                    Block above = b.getRelative(0, 1, 0);
                                    if (above.getType() == Material.AIR) {
                                        above.setType(random.nextBoolean() ? Material.OBSIDIAN : Material.BLACK_CONCRETE);
                                    }
                                    break;
                                }
                            }
                        }
                    }

                for (int y = -30; y <= 30; y++)
                    for (int x = -200; x <= 200; x++)
                        for (int z = -200; z <= 200; z++) {
                            Block b = loc.clone().add(x, y, z).getBlock();
                            Block above = b.getRelative(0, 1, 0);
                            if (b.getType().isSolid() && above.getType() == Material.AIR) {
                                if (random.nextDouble() < 0.6) {
                                    above.setType(Material.FIRE);
                                }
                            }
                        }

                for (Entity entity : world.getNearbyEntities(loc, 500, 500, 500)) {
                    if (entity instanceof LivingEntity le && !(le instanceof Player p && p.getGameMode() == GameMode.SPECTATOR)) {
                        le.damage(1000.0);
                    }
                }

                for (Player p : Bukkit.getOnlinePlayers()) {
                    UUID uuid = p.getUniqueId();
                    if (previousGamemodes.containsKey(uuid) && previousLocations.containsKey(uuid)) {
                        p.setGameMode(previousGamemodes.get(uuid));
                        p.teleport(previousLocations.get(uuid));
                    }
                }

                Bukkit.broadcastMessage(ChatColor.DARK_PURPLE + "" + ChatColor.BOLD +
                        "Чорна діра зрівняла з землею все навколо... на координатах" +
                        ChatColor.GRAY + "[" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + "]");

            }
        }.runTaskLater(plugin, 160L);
    }

    private void spawnFallingBlock(World world, Location center, Block block) {
        Material mat = block.getType();
        Location loc = block.getLocation();
        block.setType(Material.AIR);
        FallingBlock fb = world.spawnFallingBlock(loc, mat.createBlockData());
        fb.setGravity(false);
        fb.setDropItem(false);
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!fb.isValid()) {
                    cancel();
                    return;
                }
                Vector dir = center.toVector().subtract(fb.getLocation().toVector()).normalize().multiply(0.6);
                fb.setVelocity(dir);
                if (fb.getLocation().distance(center) < 1.5) {
                    fb.remove();
                    world.spawnParticle(Particle.PORTAL, fb.getLocation(), 30, 0.2, 0.2, 0.2, 0.1);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private Material randomObsidianLikeMaterial() {
        Material[] options = {
                Material.OBSIDIAN,
                Material.BLACK_CONCRETE,
                Material.COAL_BLOCK,
                Material.BASALT,
                Material.POLISHED_BASALT,
                Material.DEEPSLATE
        };
        return options[random.nextInt(options.length)];
    }
}
