package com.example.customexplosives;

import com.example.customexplosives.TNTs.CustomTNT;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class TNTExplodeListener implements Listener {

    private final TNTManager tntManager;
    private final Plugin plugin;

    public TNTExplodeListener(TNTManager tntManager, Plugin plugin) {
        this.tntManager = tntManager;
        this.plugin = plugin;
    }

    @EventHandler
    public void onTNTExplode(EntityExplodeEvent event) {
        if (!(event.getEntity() instanceof TNTPrimed tnt)) return;

        if (!tnt.hasMetadata("custom-tnt-id")) return;

        String id = null;
        for (MetadataValue value : tnt.getMetadata("custom-tnt-id")) {
            if (value.getOwningPlugin().equals(plugin)) {
                id = value.asString();
                break;
            }
        }

        if (id == null) return;

        CustomTNT customTNT = tntManager.getTNT(id);
        if (customTNT != null) {
            if (customTNT.isSafe()) {
                event.blockList().clear();
            }

            customTNT.onExplode(tnt.getLocation());
        }
    }
}
