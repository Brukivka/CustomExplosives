package com.example.customexplosives.TNTs;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public abstract class CustomTNT {
    protected final JavaPlugin plugin;
    protected final String name;
    protected final Material displayItem;

    public CustomTNT(JavaPlugin plugin, String name, Material displayItem) {
        this.plugin = plugin;
        this.name = name;
        this.displayItem = displayItem;
    }

    public abstract String getId();

    public abstract void onExplode(Location location);

    public void onPlace(BlockPlaceEvent event) {
    }

    public boolean isSafe() {
        return false;
    }

    public ItemStack getItem() {
        ItemStack item = new ItemStack(displayItem);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.RESET + name);
            meta.getPersistentDataContainer().set(getKey(), PersistentDataType.STRING, getId());
            item.setItemMeta(meta);
        }
        return item;
    }

    public TNTPrimed spawnPrimedTNT(Location location, int fuseTicks) {
        TNTPrimed tnt = location.getWorld().spawn(location, TNTPrimed.class);
        tnt.setFuseTicks(fuseTicks);
        tnt.setMetadata("custom-tnt-id", new FixedMetadataValue(plugin, getId()));
        return tnt;
    }

    protected NamespacedKey getKey() {
        return new NamespacedKey(plugin, "custom-tnt");
    }

    public boolean isCustomTNT(ItemMeta meta, String expectedId) {
        if (meta == null) return false;
        if (!meta.getPersistentDataContainer().has(getKey(), PersistentDataType.STRING)) return false;
        String actualId = meta.getPersistentDataContainer().get(getKey(), PersistentDataType.STRING);
        return expectedId.equals(actualId);
    }

    public boolean isCustomTNT(ItemMeta meta) {
        if (meta == null) return false;
        if (!meta.getPersistentDataContainer().has(getKey(), PersistentDataType.STRING)) return false;
        String actualId = meta.getPersistentDataContainer().get(getKey(), PersistentDataType.STRING);
        return getId().equals(actualId);
    }

    public static String getTNTIdFromEntity(JavaPlugin plugin, TNTPrimed tnt) {
        if (tnt == null || !tnt.hasMetadata("custom-tnt-id")) return null;
        for (MetadataValue value : tnt.getMetadata("custom-tnt-id")) {
            if (value.getOwningPlugin().equals(plugin)) {
                return value.asString();
            }
        }
        return null;
    }
}
