    package com.example.customexplosives.Items;

    import org.bukkit.*;
    import org.bukkit.block.Block;
    import org.bukkit.block.BlockFace;
    import org.bukkit.enchantments.Enchantment;
    import org.bukkit.entity.Player;
    import org.bukkit.event.EventHandler;
    import org.bukkit.event.Listener;
    import org.bukkit.event.block.BlockBreakEvent;
    import org.bukkit.inventory.ItemStack;
    import org.bukkit.inventory.meta.ItemMeta;
    import org.bukkit.persistence.PersistentDataType;
    import org.bukkit.plugin.java.JavaPlugin;

    import java.util.HashSet;
    import java.util.Set;
    import java.util.UUID;

    public class WideShovel implements Listener {

        private final JavaPlugin plugin;
        private final NamespacedKey key;
        private final Set<UUID> currentlyBreaking = new HashSet<>();

        public WideShovel(JavaPlugin plugin) {
            this.plugin = plugin;
            this.key = new NamespacedKey(plugin, "wide_shovel");
        }

        public ItemStack createWideShovel() {
            ItemStack shovel = new ItemStack(Material.NETHERITE_SHOVEL);
            ItemMeta meta = shovel.getItemMeta();
            meta.setDisplayName(ChatColor.DARK_GREEN + "Лопата 6×1×6");
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, "yes");
            meta.addEnchant(Enchantment.DIG_SPEED, 255, true);
            meta.addEnchant(Enchantment.DURABILITY, 255, true);
            meta.addEnchant(Enchantment.MENDING, 255, true);
            meta.addEnchant(Enchantment.LOOT_BONUS_BLOCKS, 5, true);
            meta.setUnbreakable(false);
            shovel.setItemMeta(meta);
            return shovel;
        }

        private boolean isWideShovel(ItemStack item) {
            if (item == null || !item.hasItemMeta()) return false;
            return item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.STRING);
        }

        private boolean isDiggable(Material type) {
            return switch (type) {
                case DIRT, GRASS_BLOCK, COARSE_DIRT, ROOTED_DIRT, PODZOL,
                     MUD, MYCELIUM, FARMLAND, DIRT_PATH, SAND, RED_SAND, CLAY -> true;
                default -> false;
            };
        }

        private BlockFace getBlockFace(Player player) {
            float pitch = player.getLocation().getPitch();
            if (pitch < -45) return BlockFace.UP;
            if (pitch > 45) return BlockFace.DOWN;
            return player.getFacing();
        }

        @EventHandler
        public void onBlockBreak(BlockBreakEvent event) {
            Player player = event.getPlayer();
            UUID uuid = player.getUniqueId();

            if (currentlyBreaking.contains(uuid)) return;

            ItemStack item = player.getInventory().getItemInMainHand();
            if (!isWideShovel(item)) return;

            Block mainBlock = event.getBlock();
            if (!isDiggable(mainBlock.getType())) return;

            Location origin = mainBlock.getLocation();
            World world = mainBlock.getWorld();
            BlockFace face = getBlockFace(player);

            int[][] bounds = switch (face) {
                case UP, DOWN -> new int[][]{{-3, 0, -3}, {3, 0, 3}};
                case EAST, WEST -> new int[][]{{0, -3, -3}, {0, 3, 3}};
                default -> new int[][]{{-3, -3, 0}, {3, 3, 0}};
            };

            int broken = 0;
            currentlyBreaking.add(uuid);

            try {
                for (int dx = bounds[0][0]; dx <= bounds[1][0]; dx++) {
                    for (int dy = bounds[0][1]; dy <= bounds[1][1]; dy++) {
                        for (int dz = bounds[0][2]; dz <= bounds[1][2]; dz++) {
                            Block block = world.getBlockAt(origin.clone().add(dx, dy, dz));
                            if (!isDiggable(block.getType())) continue;
                            if (block.equals(mainBlock)) continue;

                            BlockBreakEvent fakeEvent = new BlockBreakEvent(block, player);
                            plugin.getServer().getPluginManager().callEvent(fakeEvent);
                            if (fakeEvent.isCancelled()) continue;

                            if (block.breakNaturally(item)) {
                                broken++;
                            }
                        }
                    }
                }

                if (player.getGameMode() != GameMode.CREATIVE) {
                    player.damageItemStack(item, 1);
                }

            } finally {
                currentlyBreaking.remove(uuid);
            }
        }
    }
