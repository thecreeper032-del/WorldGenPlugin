package de.worldgen.plugin.listener;

import de.worldgen.plugin.WorldGenPlugin;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.world.ChunkLoadEvent;

import java.util.Set;

/**
 * Deaktiviert Villager + Wandering Trader komplett.
 */
public class VillagerBlockListener implements Listener {

    private final WorldGenPlugin plugin;

    private static final Set<EntityType> BLOCKED = Set.of(
        EntityType.VILLAGER,
        EntityType.WANDERING_TRADER,
        EntityType.TRADER_LLAMA
    );

    public VillagerBlockListener(WorldGenPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean enabled() {
        return plugin.getConfig().getBoolean("rules.disable-villagers", true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent e) {
        if (!enabled()) return;
        if (BLOCKED.contains(e.getEntityType())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntitySpawn(EntitySpawnEvent e) {
        if (!enabled()) return;
        if (BLOCKED.contains(e.getEntityType())) e.setCancelled(true);
    }

    /** Bestehende Villager beim Chunk-Laden entfernen */
    @EventHandler(priority = EventPriority.NORMAL)
    public void onChunkLoad(ChunkLoadEvent e) {
        if (!enabled()) return;
        for (var entity : e.getChunk().getEntities()) {
            if (entity instanceof Villager || entity instanceof WanderingTrader) {
                entity.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent e) {
        if (!enabled()) return;
        var clicked = e.getRightClicked();
        if (clicked instanceof Villager || clicked instanceof WanderingTrader) {
            e.setCancelled(true);
            e.getPlayer().sendMessage(
                plugin.getConfig().getString("rules.villager-blocked-message",
                    "§7Villager sind deaktiviert.")
            );
        }
    }
}
