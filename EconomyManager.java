package com.devora.smp;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EconomyManager {
    private final DeVoraSMP plugin;
    private final File file;
    private final YamlConfiguration data;
    private final Map<UUID, Double> balances = new HashMap<>();

    public EconomyManager(DeVoraSMP plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "balances.yml");
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try { file.createNewFile(); } catch (IOException ignored) {}
        }
        this.data = YamlConfiguration.loadConfiguration(file);
        for (String key : data.getKeys(false)) {
            try { balances.put(UUID.fromString(key), data.getDouble(key)); } catch (Exception ignored) {}
        }
    }

    public double get(Player p) {
        return balances.computeIfAbsent(p.getUniqueId(),
                id -> plugin.getConfig().getDouble("start-balance", 1000.0));
    }

    public void set(Player p, double v) {
        balances.put(p.getUniqueId(), Math.max(0, v));
    }

    public void add(Player p, double v) { set(p, get(p) + v); }

    public boolean withdraw(Player p, double v) {
        if (get(p) < v) return false;
        set(p, get(p) - v);
        return true;
    }

    public void save() {
        for (Map.Entry<UUID, Double> e : balances.entrySet()) {
            data.set(e.getKey().toString(), e.getValue());
        }
        try { data.save(file); } catch (IOException ignored) {}
    }
}
