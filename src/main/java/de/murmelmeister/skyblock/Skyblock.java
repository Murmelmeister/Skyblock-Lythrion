package de.murmelmeister.skyblock;

import de.murmelmeister.skyblock.command.IslandCommand;
import de.murmelmeister.skyblock.command.WorldCommand;
import de.murmelmeister.skyblock.configs.PluginConfig;
import de.murmelmeister.skyblock.gemerators.VoidGenerator;
import de.murmelmeister.skyblock.islands.IslandProvider;
import de.murmelmeister.skyblock.listeners.ConnectionListener;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.List;

public final class Skyblock extends JavaPlugin {
    private PluginConfig pluginConfig;
    private IslandProvider islandProvider;

    @Override
    public void onLoad() {
        final Logger logger = getSLF4JLogger();
        this.pluginConfig = new PluginConfig(getDataPath());
        this.islandProvider = new IslandProvider(logger, getServer(), pluginConfig, this);
    }

    @Override
    public void onEnable() {
        // Plugin startup logic
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register(new WorldCommand().command().build());
            commands.register(new IslandCommand(islandProvider).command().build(), List.of("is"));
        });

        getServer().getPluginManager().registerEvents(new ConnectionListener(islandProvider), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    @Override
    public @NonNull ChunkGenerator getDefaultWorldGenerator(@NonNull String worldName, @Nullable String id) {
        return new VoidGenerator();
    }

    public static Skyblock getInstance() {
        return getPlugin(Skyblock.class);
    }
}
