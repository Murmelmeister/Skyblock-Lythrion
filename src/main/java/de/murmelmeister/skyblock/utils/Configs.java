package de.murmelmeister.skyblock.utils;

public enum Configs {
    WORLD_FALLBACK("world.fallback", "minecraft:overworld")
    ;
    public static final Configs[] VALUES = values();

    private final String path;
    private final Object value;

    Configs(String path, Object value) {
        this.path = path;
        this.value = value;
    }

    public String getPath() {
        return path;
    }

    public Object getValue() {
        return value;
    }
}
