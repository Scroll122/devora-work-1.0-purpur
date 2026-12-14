package com.devora.smp;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TpaManager {
    private final Map<UUID, UUID> requests = new HashMap<>();

    public void request(Player from, Player to) {
        requests.put(to.getUniqueId(), from.getUniqueId());
    }

    public Player getRequester(Player target) {
        UUID id = requests.get(target.getUniqueId());
        return id == null ? null : Bukkit.getPlayer(id);
    }

    public void clear(Player target) {
        requests.remove(target.getUniqueId());
    }
}
