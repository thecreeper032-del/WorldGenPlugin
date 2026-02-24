package de.worldgen.plugin.listener;

import de.worldgen.plugin.WorldGenPlugin;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldInitEvent;

public class WorldInitListener implements Listener {

    private final WorldGenPlugin plugin;

    public WorldInitListener(WorldGenPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onWorldInit(WorldInitEvent e) {
        World world = e.getWorld();
        if (world.getEnvironment() != World.Environment.NORMAL) return;

        String target = plugin.getConfig().getString("worldgen.target-world", "world");
        if (!target.equals("*") && !world.getName().equals(target)) return;

        var pop = plugin.getDiamondPopulator();
        if (!world.getPopulators().contains(pop)) {
            world.getPopulators().add(pop);
            plugin.getLogger().info("DiamondPopulator → " + world.getName());
        }
    }
}
