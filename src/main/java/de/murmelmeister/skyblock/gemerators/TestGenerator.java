package de.murmelmeister.skyblock.gemerators;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class TestGenerator extends ChunkGenerator {
    @Override
    public void generateNoise(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull ChunkData chunkData) {
        SimplexOctaveGenerator generator = new SimplexOctaveGenerator(worldInfo.getSeed(), 6);
        generator.setScale(0.008);

        int worldX = chunkX * 16;
        int worldZ = chunkZ * 16;

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                double noiseValue = generator.noise(worldX + x, worldZ + z, 0.5, 0.5, true);
                int height = (int) (noiseValue * 15) + 64; // Adjust the height as needed
                if (height > chunkData.getMaxHeight())
                    height = chunkData.getMaxHeight();

                for (int y = 0; y < height; y++) {
                    chunkData.setBlock(x, y, z, Material.STONE);
                }
            }
        }
    }
}
