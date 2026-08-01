package de.murmelmeister.skyblock.islands.templates;

import de.murmelmeister.skyblock.Skyblock;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

public class IslandTemplate {
    private static final Path TEMPLATE_PATH = Skyblock.getInstance().getDataPath().resolve("island_template.csv");

    /*
    CSV File:
    # flag,x,y,z,blockData
    0,0,0,0,minecraft:grass_block
    flag = 0 ; block area
    flag = 1 ; spawn point
     */

    public static long write(Location loc1, Location loc2) {
        Objects.requireNonNull(loc1, "Location 1 must not be null");
        Objects.requireNonNull(loc2, "Location 2 must not be null");
        if (!loc1.isWorldLoaded() || !loc2.isWorldLoaded())
            throw new IllegalArgumentException("Both locations must be in loaded worlds");

        World world = Objects.requireNonNull(loc1.getWorld(), "Location 1 world must not be null");
        World world2 = Objects.requireNonNull(loc2.getWorld(), "Location 2 world must not be null");

        if (!world.getUID().equals(world2.getUID()))
            throw new IllegalArgumentException("Locations must be in the same world");

        int minX = Math.min(loc1.getBlockX(), loc2.getBlockX());
        int minY = Math.min(loc1.getBlockY(), loc2.getBlockY());
        int minZ = Math.min(loc1.getBlockZ(), loc2.getBlockZ());

        int maxX = Math.max(loc1.getBlockX(), loc2.getBlockX());
        int maxY = Math.max(loc1.getBlockY(), loc2.getBlockY());
        int maxZ = Math.max(loc1.getBlockZ(), loc2.getBlockZ());

        if (minY < world.getMinHeight() || maxY > world.getMaxHeight())
            throw new IllegalArgumentException("Locations must be within the world height limits: " + world.getMinHeight() + " to " + (world.getMaxHeight() - 1));

        long sizeX = (long) maxX - minX + 1;
        long sizeY = (long) maxY - minY + 1;
        long sizeZ = (long) maxZ - minZ + 1;

        long blockCount = Math.multiplyExact(Math.multiplyExact(sizeX, sizeY), sizeZ);

        boolean exist = Files.exists(TEMPLATE_PATH);

        try (BufferedWriter writer = Files.newBufferedWriter(
                TEMPLATE_PATH.toAbsolutePath().normalize(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            if (!exist) {
                writer.write("# flag,x,y,z,blockData");
                writer.newLine();
            }

            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        Block block = world.getBlockAt(x, y, z);
                        if (block.getType().isAir()) continue;

                        String blockData = block.getBlockData().getAsString();
                        writer.write(String.format("0,%d,%d,%d,%s", x - minX, y - minY, z - minZ, blockData));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return blockCount;
    }

    public static void setSpawnPoint(Location location) {
        Objects.requireNonNull(location, "Location must not be null");
        if (!location.isWorldLoaded())
            throw new IllegalArgumentException("Location must be in a loaded world");

        boolean exist = Files.exists(TEMPLATE_PATH);

        try (BufferedWriter writer = Files.newBufferedWriter(
                TEMPLATE_PATH.toAbsolutePath().normalize(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            if (!exist) {
                writer.write("# flag,x,y,z,blockData");
                writer.newLine();
            }

            writer.write(String.format("1,%.2f,%.2f,%.2f,", location.getBlockX() + 0.5D, location.getBlockY() + 0.25D, location.getBlockZ() + 0.5D));
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Location getSpawnPoint(World world) {
        if (Files.notExists(TEMPLATE_PATH)) return null;
        try (BufferedReader reader = Files.newBufferedReader(TEMPLATE_PATH, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isBlank() || line.startsWith("#")) continue;

                String[] parts = line.split(",", 5);
                if (parts.length < 5)
                    throw new IllegalStateException("Invalid line in island template at line " + lineNumber + ": " + line);

                int flag = Integer.parseInt(parts[0]);
                if (flag == 1) {
                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);
                    double z = Double.parseDouble(parts[3]);
                    return new Location(world, x, y, z);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public static void read(World world) {
        if (Files.notExists(TEMPLATE_PATH)) return;
        try (BufferedReader reader = Files.newBufferedReader(TEMPLATE_PATH, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isBlank() || line.startsWith("#")) continue;

                String[] parts = line.split(",", 5);
                if (parts.length < 5)
                    throw new IllegalStateException("Invalid line in island template at line " + lineNumber + ": " + line);

                int flag = Integer.parseInt(parts[0]);
                if (flag == 0) {
                    int x = Integer.parseInt(parts[1]);
                    int y = Integer.parseInt(parts[2]);
                    int z = Integer.parseInt(parts[3]);
                    String blockDataString = parts[4];

                    world.getBlockAt(x, y, z).setBlockData(
                            Skyblock.getInstance().getServer().createBlockData(blockDataString),
                            false
                    );
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
