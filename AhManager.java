package com.devora.smp;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

public class AhManager {
    public static class Lot {
        public UUID seller;
        public String sellerName;
        public ItemStack item;
        public double price;
    }

    private final DeVoraSMP plugin;
    private final File file;
    private final YamlConfiguration data;
    private final List<Lot> lots = new ArrayList<>();

    public AhManager(DeVoraSMP plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "ah.yml");
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try { file.createNewFile(); } catch (IOException ignored) {}
        }
        this.data = YamlConfiguration.loadConfiguration(file);
        for (String key : data.getKeys(false)) {
            try {
                Lot lot = new Lot();
                lot.seller = UUID.fromString(data.getString(key + ".seller"));
                lot.sellerName = data.getString(key + ".sellerName");
                lot.price = data.getDouble(key + ".price");
                lot.item = ItemStack.deserializeBytes(Base64.getDecoder().decode(data.getString(key + ".item")));
                lots.add(lot);
            } catch (Exception ignored) {}
        }
    }

    public List<Lot> lots() { return lots; }

    public void add(Player seller, ItemStack item, double price) {
        Lot lot = new Lot();
        lot.seller = seller.getUniqueId();
        lot.sellerName = seller.getName();
        lot.item = item.clone();
        lot.price = price;
        lots.add(lot);
        save();
    }

    public void remove(int index) {
        if (index >= 0 && index < lots.size()) {
            lots.remove(index);
            save();
        }
    }

    public void save() {
        for (String key : new ArrayList<>(data.getKeys(false))) data.set(key, null);
        int i = 0;
        for (Lot lot : lots) {
            String base = "lot" + (i++);
            data.set(base + ".seller", lot.seller.toString());
            data.set(base + ".sellerName", lot.sellerName);
            data.set(base + ".price", lot.price);
            data.set(base + ".item", Base64.getEncoder().encodeToString(lot.item.serializeAsBytes()));
        }
        try { data.save(file); } catch (IOException ignored) {}
    }
}
