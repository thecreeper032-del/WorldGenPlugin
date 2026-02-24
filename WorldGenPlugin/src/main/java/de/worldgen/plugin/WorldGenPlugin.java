package de.worldgen.plugin;

import de.worldgen.plugin.commands.TestDiaCommand;
import de.worldgen.plugin.commands.WgCommand;
import de.worldgen.plugin.listener.NetherBlockListener;
import de.worldgen.plugin.listener.NetheriteBlockListener;
import de.worldgen.plugin.listener.VillagerBlockListener;
import de.worldgen.plugin.listener.WorldInitListener;
import de.worldgen.plugin.populator.DiamondPopulator;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * WorldGenPlugin — Helden 2 MC Projekt
 * Paper 1.21.11 | Java 21
 *
 * Features:
 *   ✔  10% Diamant-Spawn-Chance (Custom WorldGen)
 *   ✔  Villager komplett deaktiviert
 *   ✔  Nether gesperrt
 *   ✔  Netherite verboten
 */
public class WorldGenPlugin extends JavaPlugin {

    private static WorldGenPlugin instance;
    private DiamondPopulator diamondPopulator;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        printBanner();

        diamondPopulator = new DiamondPopulator(this);
        registerPopulators();

        var pm = Bukkit.getPluginManager();
        pm.registerEvents(new WorldInitListener(this),      this);
        pm.registerEvents(new VillagerBlockListener(this),  this);
        pm.registerEvents(new NetherBlockListener(this),    this);
        pm.registerEvents(new NetheriteBlockListener(this), this);

        getCommand("wg").setExecutor(new WgCommand(this));
        getCommand("testdia").setExecutor(new TestDiaCommand(this));

        getLogger().info("Plugin aktiv! Paper 1.21.11 | Java 21");
    }

    @Override
    public void onDisable() {
        getLogger().info("WorldGenPlugin deaktiviert.");
    }

    /** DiamondPopulator in die Zielwelt eintragen */
    public void registerPopulators() {
        String target = getConfig().getString("worldgen.target-world", "world");
        for (World w : Bukkit.getWorlds()) {
            if (w.getEnvironment() != World.Environment.NORMAL) continue;
            if (!target.equals("*") && !w.getName().equals(target)) continue;
            if (!w.getPopulators().contains(diamondPopulator)) {
                w.getPopulators().add(diamondPopulator);
                getLogger().info("DiamondPopulator registriert → " + w.getName());
            }
        }
    }

    /** Config reload */
    public void pluginReload() {
        reloadConfig();
        diamondPopulator.loadConfig();
        registerPopulators();
        getLogger().info("Config neu geladen.");
    }

    private void printBanner() {
        getLogger().info("╔══════════════════════════════════════════╗");
        getLogger().info("║    WorldGenPlugin — Helden 2 Projekt     ║");
        getLogger().info("║    Paper 1.21.11 | Java 21               ║");
        getLogger().info("║  💎 10% Diamant-Spawn-Chance             ║");
        getLogger().info("║  🚫 Villager deaktiviert                 ║");
        getLogger().info("║  🚫 Nether gesperrt                      ║");
        getLogger().info("║  🚫 Netherite verboten                   ║");
        getLogger().info("╚══════════════════════════════════════════╝");
    }

    public static WorldGenPlugin getInstance()    { return instance; }
    public DiamondPopulator getDiamondPopulator() { return diamondPopulator; }
}
