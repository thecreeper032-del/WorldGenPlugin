package de.worldgen.plugin.commands;

import de.worldgen.plugin.WorldGenPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class WgCommand implements CommandExecutor {

    private final WorldGenPlugin plugin;

    public WgCommand(WorldGenPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            s.sendMessage(ChatColor.GOLD + "§l/wg status §7- Plugin-Status");
            s.sendMessage(ChatColor.GOLD + "§l/wg reload §7- Config neu laden");
            s.sendMessage(ChatColor.GOLD + "§l/testdia [n] §7- Diamanten spawnen (OP)");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "status" -> {
                var dp  = plugin.getDiamondPopulator();
                var cfg = plugin.getConfig();
                s.sendMessage(ChatColor.GOLD    + "╔══════════════════════════════════════╗");
                s.sendMessage(ChatColor.GOLD    + "║  WorldGenPlugin — Helden 2 Status    ║");
                s.sendMessage(ChatColor.GOLD    + "╚══════════════════════════════════════╝");
                s.sendMessage(ChatColor.YELLOW  + "§l[ WorldGen - Paper 1.21.11 ]");
                s.sendMessage(ChatColor.GRAY    + "  Diamant-Chance: "
                        + ChatColor.GREEN + (int)(dp.getSpawnChance()*100) + "% §7pro Chunk");
                s.sendMessage(ChatColor.GRAY    + "  Adern/Chunk:   " + ChatColor.WHITE + dp.getMaxVeins());
                s.sendMessage(ChatColor.GRAY    + "  Erze/Ader:     " + ChatColor.WHITE + dp.getVeinSize());
                s.sendMessage(ChatColor.GRAY    + "  Y-Bereich:     " + ChatColor.WHITE
                        + dp.getMinY() + " → " + dp.getMaxY());
                s.sendMessage("");
                s.sendMessage(ChatColor.YELLOW  + "§l[ Regeln ]");
                s.sendMessage(flag(cfg.getBoolean("rules.disable-villagers"), "Villager",  "DEAKTIVIERT", "aktiv"));
                s.sendMessage(flag(cfg.getBoolean("rules.block-nether"),      "Nether",    "GESPERRT",    "offen"));
                s.sendMessage(flag(cfg.getBoolean("rules.ban-netherite"),     "Netherite", "VERBOTEN",    "erlaubt"));
            }
            case "reload" -> {
                plugin.pluginReload();
                s.sendMessage(ChatColor.GREEN + "✓ Config neu geladen!");
            }
            default -> s.sendMessage(ChatColor.RED + "Unbekannt. Nutze /wg help");
        }
        return true;
    }

    private String flag(boolean blocked, String name, String offTxt, String onTxt) {
        return ChatColor.GRAY + "  " + name + ": "
            + (blocked ? ChatColor.RED + "✗ " + offTxt : ChatColor.GREEN + "✓ " + onTxt);
    }
}
