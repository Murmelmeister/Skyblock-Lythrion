package de.murmelmeister.skyblock.islands;

import de.murmelmeister.skyblock.Skyblock;
import de.murmelmeister.skyblock.configs.PluginConfig;
import de.murmelmeister.skyblock.gemerators.VoidGenerator;
import de.murmelmeister.skyblock.islands.templates.IslandTemplate;
import de.murmelmeister.skyblock.utils.Configs;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.zip.GZIPOutputStream;

public class IslandProvider {
    private final Logger logger;
    private final Server server;
    private final PluginConfig config;

    private final Plugin plugin;

    public IslandProvider(Logger logger, Server server, PluginConfig pluginConfig, Plugin plugin) {
        this.logger = logger;
        this.server = server;
        this.config = pluginConfig;
        this.plugin = plugin;
    }

    public void create(UUID playerId) {
        final NamespacedKey key = new NamespacedKey(plugin, playerId.toString());
        World world = server.getWorld(key);
        if (world != null) {
            logger.warn("The island '{}' exists", world.getName());
            return;
        }

        World island = WorldCreator.ofKey(key)
                .generator(new VoidGenerator())
                .createWorld();
        if (island == null) {
            logger.error("The island '{}' can not be created", key);
            return;
        }

        island.getBlockAt(0, 0, 0).setBlockData(server.createBlockData(Material.BEDROCK), false);
        IslandTemplate.read(island);
    }

    public void delete(UUID playerId) {
        final NamespacedKey key = new NamespacedKey(plugin, playerId.toString());
        World world = server.getWorld(key);
        if (world == null) {
            logger.error("The island '{}' does not exists", key);
            return;
        }

        World fallback = resolveFallbackWorld(world);
        List<Player> players = List.copyOf(world.getPlayers());
        for (Player player : players)
            if (!player.teleport(fallback.getSpawnLocation(), PlayerTeleportEvent.TeleportCause.PLUGIN))
                throw new RuntimeException("Can not teleport player '" + player.getName() + "' to fallback world: " + fallback.getName());

        if (!world.getPlayers().isEmpty())
            throw new RuntimeException("Can not unload island while players are still inside: " + key);

        if (!server.unloadWorld(world, false))
            throw new RuntimeException("Can not unload the island: " + key);

        try {
            deleteDirectory(world.getWorldPath());
        } catch (IOException e) {
            throw new RuntimeException("Can not delete the island: " + key, e);
        }
    }

    private void deleteDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) return;

        try (Stream<Path> paths = Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (RuntimeException e) {
            if (e.getCause() instanceof IOException ioException) {
                throw ioException;
            }
            throw e;
        }
    }

    private World resolveFallbackWorld(World islandWorld) {
        String fallbackName = config.getString(Configs.WORLD_FALLBACK);
        if (fallbackName == null || fallbackName.isBlank())
            throw new RuntimeException("Fallback world is not configured. Set '" + Configs.WORLD_FALLBACK.getPath() + "' in config.yml");

        World fallback = server.getWorld(fallbackName);
        if (fallback == null) {
            NamespacedKey fallbackKey = NamespacedKey.fromString(fallbackName);
            if (fallbackKey != null) {
                fallback = server.getWorld(fallbackKey);
            }
        }

        if (fallback == null)
            throw new RuntimeException("Fallback world was not found: " + fallbackName);

        if (fallback.equals(islandWorld))
            throw new RuntimeException("Fallback world points to the island itself: " + fallbackName);

        return fallback;
    }

    public Location getIsland(UUID playerId) {
        final NamespacedKey key = new NamespacedKey(plugin, playerId.toString());

        World world = server.getWorld(key);
        if (world == null) return null;

        Location location = IslandTemplate.getSpawnPoint(world);
        if (location == null)
            return new Location(world, 0.5D, world.getHighestBlockYAt(0, 0), 0.5D);

        logger.info("Spawn location: {}", location);
        return location;
    }

    public void loadIsland(UUID playerId) {
        final NamespacedKey key = new NamespacedKey(plugin, playerId.toString());
        World loaded = server.getWorld(key);
        if (loaded != null) return;

        Path islandPath = server.getLevelDirectory()
                .resolve("dimensions")
                .resolve(key.namespace())
                .resolve(key.value());
        if (!Files.isDirectory(islandPath))
            return;

        loaded = WorldCreator.ofKey(key)
                .generator(new VoidGenerator())
                .createWorld();
        if (loaded == null)
            throw new RuntimeException("Can not load the island: " + key);
    }

    public void zip(UUID playerId) {
        final NamespacedKey key = new NamespacedKey(plugin, playerId.toString());

        World world = server.getWorld(key);
        if (world == null) {
            logger.error("The island '{}' does not exists", key);
            return;
        }

        try (FileOutputStream out = (FileOutputStream) Files.newOutputStream(world.getWorldPath());
             GZIPOutputStream os = new GZIPOutputStream(out);
             FileInputStream in = (FileInputStream) Files.newInputStream(world.getWorldPath())) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0)
                os.write(buffer, 0, length);

            os.finish();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
