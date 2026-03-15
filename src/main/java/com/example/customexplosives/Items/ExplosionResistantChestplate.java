package com.example.customexplosives.Items;

import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.persistence.PersistentDataType;

public class ExplosionResistantChestplate implements Listener {

    private final JavaPlugin plugin;
    private final NamespacedKey protectionKey;

    public ExplosionResistantChestplate(JavaPlugin plugin) {
        this.plugin = plugin;
        this.protectionKey = new NamespacedKey(plugin, "explosion_protection");
    }

    public ItemStack createChestplate(double protectionPercent) {
        ItemStack item = new ItemStack(Material.NETHERITE_CHESTPLATE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_RED + "Противибуховий нагрудник");

        meta.addEnchant(Enchantment.PROTECTION_EXPLOSIONS, 10, true);
        meta.setUnbreakable(true);

        meta.getPersistentDataContainer().set(protectionKey, PersistentDataType.DOUBLE, protectionPercent);

        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onExplosionDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (event.getCause() != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION &&
                event.getCause() != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) return;

        ItemStack chest = player.getInventory().getChestplate();
        if (chest == null || !chest.hasItemMeta()) return;

        ItemMeta meta = chest.getItemMeta();
        if (!meta.getPersistentDataContainer().has(protectionKey, PersistentDataType.DOUBLE)) return;

        double protection = meta.getPersistentDataContainer().get(protectionKey, PersistentDataType.DOUBLE);
        if (protection < 0 || protection > 1) return;

        double reduced = event.getDamage() * (1 - protection);
        event.setDamage(reduced);

        player.getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.0f, 0.8f);
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1, 0), 10, 0.3, 0.3, 0.3);
    }
}
