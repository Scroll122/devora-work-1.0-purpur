package com.devora.smp;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class TabManager {
    private final DeVoraSMP plugin;

    public TabManager(DeVoraSMP plugin) { this.plugin = plugin; }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            String header = color(plugin.getConfig().getString("tab.header", ""));
            String footer = color(plugin.getConfig().getString("tab.footer", ""));
            for (Player p : Bukkit.getOnlinePlayers()) {
                String h = header.replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                        .replace("%player%", p.getName())
                        .replace("%balance%", String.valueOf(plugin.economy().get(p)))
                        .replace("%currency%", plugin.getConfig().getString("currency", "$"));
                String f = footer.replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                        .replace("%player%", p.getName())
                        .replace("%balance%", String.valueOf(plugin.economy().get(p)))
                        .replace("%currency%", plugin.getConfig().getString("currency", "$"));
                p.setPlayerListHeaderFooter(color(h), color(f));
            }
        }, 0, 40);
    }

    public static String color(String s) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', s);
    }
}
