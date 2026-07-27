package de.murmelmeister.skyblock.configs;

import de.murmelmeister.skyblock.utils.Configs;
import org.bukkit.configuration.file.YamlConfiguration;

import java.nio.file.Files;
import java.nio.file.Path;

public final class PluginConfig {
    private final Path path;
    private YamlConfiguration config;

    public PluginConfig(Path dataFolder) {
        this.path = dataFolder.resolve("config.yml");

        if (Files.notExists(path)) {
            try {
                if (Files.notExists(path.getParent()))
                    Files.createDirectories(path.getParent());
                Files.createFile(path);
            } catch (Exception e) {
                throw new RuntimeException("Failed to create config.yml", e);
            }
        }

        this.config = YamlConfiguration.loadConfiguration(path.toFile());
        loadDefaults();
    }

    public void save() {
        if (config == null)
            throw new IllegalStateException("Config is not loaded");

        try {
            config.save(path.toFile());
        } catch (Exception e) {
            throw new RuntimeException("Failed to save config.yml", e);
        }
    }

    private void loadDefaults() {
        int load = 0;
        for (Configs configs : Configs.VALUES)
            if (get(configs) == null) {
                set(configs);
                load++;
            }

        if (load > 0)
            save();
    }

    public void reload() {
        this.config = YamlConfiguration.loadConfiguration(path.toFile());
    }

    public void set(Configs configs) {
        config.set(configs.getPath(), configs.getValue());
    }

    public Object get(Configs configs) {
        return config.get(configs.getPath());
    }

    public String getString(Configs configs) {
        return config.getString(configs.getPath());
    }
}
