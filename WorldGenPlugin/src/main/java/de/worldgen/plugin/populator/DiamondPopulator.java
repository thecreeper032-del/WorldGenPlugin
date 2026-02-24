package de.worldgen.plugin.populator;

import de.worldgen.plugin.WorldGenPlugin;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.generator.BlockPopulator;

import java.util.Random;

/**
 * DiamondPopulator
 * Paper 1.21.11 | Java 21
 *
 * Jeder neue Chunk hat 10% Chance auf Extra-Diamant-Adern.
 * Deepslate-Variante unter Y=0, normale Diamanten ab Y=0.
 */
public class DiamondPopulator extends BlockPopulator {

    private final WorldGenPlugin plugin;

    private double spawnChance;
    private int    maxVeins;
    private int    veinSize;
    private int    minY;
    private int    maxY;

    public DiamondPopulator(WorldGenPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    // ----------------------------------------------------------------
    //  BlockPopulator — wird von Paper bei NEUER Chunk-Generierung aufgerufen
    // ----------------------------------------------------------------

    @Override
    public void populate(World world, Random random, Chunk chunk) {

        // ══════════════════════════════
        //  10% Chance pro Chunk
        // ══════════════════════════════
        if (random.nextDouble() >= spawnChance) return;

        int veins = 1 + random.nextInt(maxVeins);

        for (int v = 0; v < veins; v++) {
            int wx = chunk.getX() * 16 + random.nextInt(16);
            int wz = chunk.getZ() * 16 + random.nextInt(16);
            int wy = minY + random.nextInt(maxY - minY + 1);
            placeVein(world, wx, wy, wz, random);
        }
    }

    private void placeVein(World world, int sx, int sy, int sz, Random rng) {
        for (int i = 0; i < veinSize; i++) {
            int bx = sx + rng.nextInt(3) - 1;
            int by = clamp(sy + rng.nextInt(3) - 1, minY, maxY);
            int bz = sz + rng.nextInt(3) - 1;

            Block b = world.getBlockAt(bx, by, bz);
            if (canReplace(b.getType())) {
                // Deepslate-Diamant unter Y=0
                b.setType(by < 0
                    ? Material.DEEPSLATE_DIAMOND_ORE
                    : Material.DIAMOND_ORE, false);
            }
        }
    }

    private boolean canReplace(Material m) {
        return switch (m) {
            case STONE, DEEPSLATE, TUFF, GRANITE,
                 DIORITE, ANDESITE, CALCITE, SMOOTH_BASALT -> true;
            default -> false;
        };
    }

    // ----------------------------------------------------------------
    //  Für /testdia: Diamanten manuell spawnen
    // ----------------------------------------------------------------

    public int spawnNearby(Location center, int count) {
        World w = center.getWorld();
        if (w == null) return 0;

        var rng   = new Random();
        int placed = 0, tries = 0;

        while (placed < count && tries < count * 20) {
            tries++;
            int x = center.getBlockX() + rng.nextInt(11) - 5;
            int y = clamp(center.getBlockY() - 2 - rng.nextInt(8), minY, maxY);
            int z = center.getBlockZ() + rng.nextInt(11) - 5;

            Block b = w.getBlockAt(x, y, z);
            if (canReplace(b.getType())) {
                b.setType(y < 0
                    ? Material.DEEPSLATE_DIAMOND_ORE
                    : Material.DIAMOND_ORE, false);
                placed++;
            }
        }
        return placed;
    }

    private int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public void loadConfig() {
        var cfg     = plugin.getConfig();
        spawnChance = cfg.getDouble("worldgen.diamond-chance",    0.10);
        maxVeins    = cfg.getInt   ("worldgen.diamond-veins",     3);
        veinSize    = cfg.getInt   ("worldgen.diamond-vein-size", 4);
        minY        = cfg.getInt   ("worldgen.diamond-min-y",    -64);
        maxY        = cfg.getInt   ("worldgen.diamond-max-y",     16);
    }

    public double getSpawnChance() { return spawnChance; }
    public int    getMaxVeins()    { return maxVeins; }
    public int    getVeinSize()    { return veinSize; }
    public int    getMinY()        { return minY; }
    public int    getMaxY()        { return maxY; }
}
