package com.devora.smp;

import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HomeManager {
    private final DeVoraSMP plugin;
    private final File file;
    private final YamlConfiguration data;
    private final Map<UUID, Map<String, Location>> homes = new HashMap<>();

    public HomeManager(DeVoraSMP plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "homes.yml");
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try { file.createNewFile(); } catch (IOException ignored) {}
        }
        this.data = YamlConfiguration.loadConfiguration(file);
        for (String uuid : data.getKeys(false)) {
            Map<String, Location> map = new HashMap<>();
            if (data.getConfigurationSection(uuid) != null) {
                for (String name : data.getConfigurationSection(uuid).getKeys(false)) {
                    map.put(name, data.getLocation(uuid + "." + name));
                }
            }
            try { homes.put(UUID.fromString(uuid), map); } catch (Exception ignored) {}
        }
    }

    public void set(Player p, String name, Location loc) {
        homes.computeIfAbsent(p.getUniqueId(), k -> new HashMap<>()).put(name.toLowerCase(), loc);
        save();
    }

    public Location get(Player p, String name) {
        Map<String, Location> m = homes.get(p.getUniqueId());
        return m == null ? null : m.get(name.toLowerCase());
    }

    public boolean del(Player p, String name) {
        Map<String, Location> m = homes.get(p.getUniqueId());
        if (m == null) return false;
        boolean ok = m.remove(name.toLowerCase()) != null;
        if (ok) save();
        return ok;
    }

    public void save() {
        for (String key : new java.util.ArrayList<>(data.getKeys(false))) data.set(key, null);
        for (Map.Entry<UUID, Map<String, Location>> e : homes.entrySet()) {
            for (Map.Entry<String, Location> h : e.getValue().entrySet()) {
                data.set(e.getKey() + "." + h.getKey(), h.getValue());
            }
        }
        try { data.save(file); } catch (IOException ignored) {}
    }
}
