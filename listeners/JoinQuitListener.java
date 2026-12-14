package com.devora.smp.listeners;

import com.devora.smp.DeVoraSMP;
import com.devora.smp.TabManager;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinQuitListener implements Listener {
    private final DeVoraSMP plugin;

    public JoinQuitListener(DeVoraSMP plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        String currency = plugin.getConfig().getString("currency", "$");
        int online = Bukkit.getOnlinePlayers().size();

        String joinMsg = plugin.getConfig().getString("messages.join", "&8[&a+&8] &f%player%");
        e.joinMessage(TabManager.color(joinMsg.replace("%player%", p.getName())));

        String welcome = plugin.getConfig().getString("messages.welcome", "&6Добро пожаловать, %player%");
        for (String line : welcome.split("\n")) {
            p.sendMessage(TabManager.color(line
                    .replace("%player%", p.getName())
                    .replace("%online%", String.valueOf(online))
                    .replace("%balance%", String.valueOf(plugin.economy().get(p)))
                    .replace("%currency%", currency)));
        }

        p.sendTitle(
                TabManager.color(plugin.getConfig().getString("messages.title", "&6DeVoraSMP")),
                TabManager.color(plugin.getConfig().getString("messages.subtitle", "&7Приятной игры!")),
                10, 60, 10);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);

        if (!p.hasPlayedBefore()) {
            double bonus = plugin.getConfig().getDouble("first-join-bonus", 500.0);
            plugin.economy().add(p, bonus);
            p.sendMessage(TabManager.color("&aБонус за первый вход: &e" + bonus + " " + currency));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        String quitMsg = plugin.getConfig().getString("messages.quit", "&8[&c-&8] &f%player%");
        e.quitMessage(TabManager.color(quitMsg.replace("%player%", e.getPlayer().getName())));
    }
}
