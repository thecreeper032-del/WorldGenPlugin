package de.worldgen.plugin.commands;

import de.worldgen.plugin.WorldGenPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TestDiaCommand implements CommandExecutor {

    private final WorldGenPlugin plugin;

    public TestDiaCommand(WorldGenPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Nur für Spieler!");
            return true;
        }
        if (!player.hasPermission("worldgen.admin")) {
            player.sendMessage(ChatColor.RED + "Kein Zugriff!");
            return true;
        }

        int count = 8;
        if (args.length > 0) {
            try { count = Math.max(1, Math.min(64, Integer.parseInt(args[0]))); }
            catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "Ungültige Zahl! Beispiel: /testdia 8");
                return true;
            }
        }

        int placed = plugin.getDiamondPopulator().spawnNearby(player.getLocation(), count);

        player.sendMessage(ChatColor.GOLD   + "╔════════════════════════════╗");
        player.sendMessage(ChatColor.AQUA   + "  §l💎 Diamant Test-Spawn");
        player.sendMessage(ChatColor.GRAY   + "  Angefragt: §f" + count);
        player.sendMessage(ChatColor.GRAY   + "  Platziert: §a" + placed);
        player.sendMessage(ChatColor.GRAY   + "  Chance/Chunk: §e"
                + (int)(plugin.getDiamondPopulator().getSpawnChance()*100) + "%");
        player.sendMessage(ChatColor.GOLD   + "╚════════════════════════════╝");
        return true;
    }
}
