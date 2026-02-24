package de.worldgen.plugin.listener;

import de.worldgen.plugin.WorldGenPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

/**
 * Verbietet alle Netherite-Items.
 * Aufheben / Craften / Schmieden / Inventar-Klick → alles geblockt.
 */
public class NetheriteBlockListener implements Listener {

    private final WorldGenPlugin plugin;

    private static final Set<Material> NETHERITE = Set.of(
        Material.NETHERITE_INGOT,
        Material.NETHERITE_SCRAP,
        Material.NETHERITE_SWORD,
        Material.NETHERITE_PICKAXE,
        Material.NETHERITE_AXE,
        Material.NETHERITE_SHOVEL,
        Material.NETHERITE_HOE,
        Material.NETHERITE_HELMET,
        Material.NETHERITE_CHESTPLATE,
        Material.NETHERITE_LEGGINGS,
        Material.NETHERITE_BOOTS,
        Material.NETHERITE_BLOCK,
        Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE
    );

    public NetheriteBlockListener(WorldGenPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean enabled() {
        return plugin.getConfig().getBoolean("rules.ban-netherite", true);
    }

    private void warn(Player p) {
        p.sendMessage(plugin.getConfig().getString(
            "rules.netherite-banned-message",
            "§c✗ Netherite ist verboten! (Helden-2 Regeln)"));
    }

    private boolean isNetherite(ItemStack i) {
        return i != null && NETHERITE.contains(i.getType());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent e) {
        if (!enabled()) return;
        if (!(e.getEntity() instanceof Player p)) return;
        if (isNetherite(e.getItem().getItemStack())) {
            e.setCancelled(true);
            warn(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCraft(CraftItemEvent e) {
        if (!enabled()) return;
        if (isNetherite(e.getCurrentItem())) {
            e.setCancelled(true);
            if (e.getWhoClicked() instanceof Player p) warn(p);
            return;
        }
        for (ItemStack item : e.getInventory().getMatrix()) {
            if (isNetherite(item)) {
                e.setCancelled(true);
                if (e.getWhoClicked() instanceof Player p) warn(p);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSmith(SmithItemEvent e) {
        if (!enabled()) return;
        for (ItemStack item : e.getInventory().getContents()) {
            if (isNetherite(item)) {
                e.setCancelled(true);
                if (e.getWhoClicked() instanceof Player p) warn(p);
                return;
            }
        }
        if (isNetherite(e.getCurrentItem())) {
            e.setCancelled(true);
            if (e.getWhoClicked() instanceof Player p) warn(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInvClick(InventoryClickEvent e) {
        if (!enabled()) return;
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (isNetherite(e.getCurrentItem()) || isNetherite(e.getCursor())) {
            e.setCancelled(true);
            warn(p);
        }
    }
}
