package de.murmelmeister.skyblock.listeners;

import de.murmelmeister.skyblock.islands.IslandProvider;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ConnectionListener implements Listener {
    private final IslandProvider provider;

    public ConnectionListener(IslandProvider provider) {
        this.provider = provider;
    }

    @EventHandler
    public void handlePlayerJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        provider.loadIsland(player.getUniqueId());
    }
}
