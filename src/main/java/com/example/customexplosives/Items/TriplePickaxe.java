package com.example.customexplosives.Items;

import org.bukkit.*;
import org.bukkit.block.Block;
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

public class TriplePickaxe implements Listener {

    private final JavaPlugin plugin;
    private final NamespacedKey key;
    private final Set<UUID> currentlyBreaking = new HashSet<>();

    public TriplePickaxe(JavaPlugin plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "triple_pickaxe");
    }

    public ItemStack createTriplePickaxe() {
        ItemStack pickaxe = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = pickaxe.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Кайло 3×3×3");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, "yes");
        meta.addEnchant(Enchantment.DIG_SPEED, 255, true);
        meta.addEnchant(Enchantment.DURABILITY, 255, true);
        meta.addEnchant(Enchantment.MENDING, 255, true);
        meta.addEnchant(Enchantment.LOOT_BONUS_BLOCKS, 5, true);
        meta.setUnbreakable(false);
        pickaxe.setItemMeta(meta);
        return pickaxe;
    }

    private boolean isTriplePickaxe(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }

    private boolean isUnbreakable(Material mat) {
        return switch (mat) {
            case BEDROCK, BARRIER, END_PORTAL_FRAME, COMMAND_BLOCK,
                 REPEATING_COMMAND_BLOCK, CHAIN_COMMAND_BLOCK,
                 STRUCTURE_BLOCK, STRUCTURE_VOID, END_GATEWAY -> true;
            default -> false;
        };
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (currentlyBreaking.contains(uuid)) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!isTriplePickaxe(item)) return;

        Block center = event.getBlock();
        Material centerType = center.getType();
        Location origin = center.getLocation();
        World world = center.getWorld();

        currentlyBreaking.add(uuid);
        int broken = 0;

        try {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        Block target = world.getBlockAt(origin.clone().add(dx, dy, dz));
                        if (target.equals(center)) continue;
                        if (target.getType() != centerType) continue;
                        if (isUnbreakable(target.getType())) continue;

                        BlockBreakEvent fakeEvent = new BlockBreakEvent(target, player);
                        plugin.getServer().getPluginManager().callEvent(fakeEvent);
                        if (fakeEvent.isCancelled()) continue;

                        if (target.breakNaturally(item)) {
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
