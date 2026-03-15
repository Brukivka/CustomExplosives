package com.example.customexplosives;

import com.example.customexplosives.TNTs.CustomTNT;
import org.bukkit.Location;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class TNTManager {

    private final Map<String, CustomTNT> tntMap = new HashMap<>();

    public void registerTNT(CustomTNT tnt) {
        if (tnt == null || tnt.getId() == null) {
            throw new IllegalArgumentException("CustomTNT or its ID cannot be null");
        }
        tntMap.put(tnt.getId(), tnt);
    }

    public CustomTNT getTNT(String id) {
        if (id == null) return null;
        return tntMap.get(id.toLowerCase());
    }

    public void triggerExplosion(String id, Location location) {
        if (id == null || location == null) return;
        CustomTNT tnt = getTNT(id);
        if (tnt != null) {
            tnt.onExplode(location);
        }
    }

    public Map<String, CustomTNT> getAllTNTs() {
        return Collections.unmodifiableMap(tntMap);
    }
}
