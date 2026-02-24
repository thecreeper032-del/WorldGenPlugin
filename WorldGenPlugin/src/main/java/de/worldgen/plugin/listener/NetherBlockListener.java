package de.worldgen.plugin.listener;

import de.worldgen.plugin.WorldGenPlugin;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.block.Action;

/**
 * Sperrt den Nether komplett.
 *
 * Hinweis Paper 1.21.9+:
 *   Mojang hat "allow-nether" aus server.properties entfernt.
 *   Paper 1.21.9+ hat dafür eine neue Option in paper-global.yml:
 *       misc.enable-nether: false
 *   Diese Listener blockieren zusätzlich alle Portal-Versuche auf Plugin-Ebene.
 */
public class NetherBlockListener implements Listener {

    private final WorldGenPlugin plugin;

    public NetherBlockListener(WorldGenPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean enabled() {
        return plugin.getConfig().getBoolean("rules.block-nether", true);
    }

    private String msg() {
        return plugin.getConfig().getString("rules.nether-blocked-message",
            "§c✗ Der Nether ist gesperrt! (Helden-2 Regeln)");
    }

    /** Spieler-Portal (Nether & End) blocken */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent e) {
        if (!enabled()) return;
        TeleportCause cause = e.getCause();
        if (cause == TeleportCause.NETHER_PORTAL
                || cause == TeleportCause.END_PORTAL
                || cause == TeleportCause.END_GATEWAY) {
            e.setCancelled(true);
            e.getPlayer().sendMessage(msg());
        }
    }

    /** Entity-Portal blocken */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityPortal(EntityPortalEvent e) {
        if (!enabled()) return;
        e.setCancelled(true);
    }

    /** Portal-Zünden via Feuer blocken */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent e) {
        if (!enabled()) return;
        if (isNearObsidian(e.getBlock())) e.setCancelled(true);
    }

    /** Feuerzeug / Fire Charge auf Obsidian blocken */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFlintAndSteel(PlayerInteractEvent e) {
        if (!enabled()) return;
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (e.getItem() == null) return;

        Material item = e.getItem().getType();
        if (item == Material.FLINT_AND_STEEL || item == Material.FIRE_CHARGE) {
            Block clicked = e.getClickedBlock();
            if (clicked != null && clicked.getType() == Material.OBSIDIAN) {
                e.setCancelled(true);
                e.getPlayer().sendMessage(msg());
            }
        }
    }

    private boolean isNearObsidian(Block b) {
        int[][] d = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        for (int[] o : d) {
            if (b.getWorld()
                 .getBlockAt(b.getX()+o[0], b.getY()+o[1], b.getZ()+o[2])
                 .getType() == Material.OBSIDIAN) return true;
        }
        return false;
    }
}
