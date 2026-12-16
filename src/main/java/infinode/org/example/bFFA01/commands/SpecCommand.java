package infinode.org.example.bFFA01.commands;

import infinode.org.example.bFFA01.BFFA01;
import infinode.org.example.bFFA01.features.FeatureHub;
import infinode.org.example.bFFA01.text.TextLines;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Toggle spectator mode, optionally targeting another player.
 */
public final class SpecCommand implements CommandExecutor, TabCompleter {

    private final BFFA01 plugin;

    public SpecCommand(BFFA01 plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (CommandAccess.refuse(plugin, sender, "bffa.spec")) {
            return true;
        }
        Player player = (Player) sender;
        FeatureHub features = plugin.features();
        if (features == null || !features.settings().spectateEnabled()) {
            player.sendMessage(TextLines.render(plugin, "spec-disabled",
                    "&cSpectate is disabled.", Map.of()));
            return true;
        }
        if (features.spectating(player.getUniqueId())) {
            leave(player, features);
            return true;
        }
        Player target = player;
        if (args.length >= 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null || !target.isOnline()) {
                player.sendMessage(TextLines.render(plugin, "player-not-found",
                        "&cPlayer not found or offline.", Map.of()));
                return true;
            }
        }
        if (features.inCombat(player)) {
            player.sendMessage(TextLines.render(plugin, "spec-combat",
                    "&cYou cannot spectate while in combat.", Map.of()));
            return true;
        }
        enter(player, target, features);
        return true;
    }

    private void enter(Player player, Player target, FeatureHub features) {
        features.enterSpectate(player.getUniqueId());
        try {
            player.setGameMode(GameMode.SPECTATOR);
            if (!target.getUniqueId().equals(player.getUniqueId())) {
                player.setSpectatorTarget(target);
            }
        } catch (Throwable ignored) {
            // Older servers may reject spectator target.
        }
        player.sendMessage(TextLines.render(plugin, "spec-enter",
                "&7Spectating. Use &e/spec &7again to leave.",
                Map.of("player", target.getName() == null ? "" : target.getName())));
    }

    private void leave(Player player, FeatureHub features) {
        features.leaveSpectate(player.getUniqueId());
        try {
            player.setGameMode(GameMode.SURVIVAL);
            player.setSpectatorTarget(null);
        } catch (Throwable ignored) {
            // Leave best-effort.
        }
        if (plugin.getMapManager() != null) {
            plugin.getMapManager().teleportToCurrentSpawn(player);
        }
        if (plugin.getKitManager() != null) {
            plugin.getKitManager().giveKit(player);
        }
        player.sendMessage(TextLines.render(plugin, "spec-leave",
                "&7Back in the fight.", Map.of()));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            String name = online.getName();
            if (name != null && name.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                out.add(name);
            }
        }
        return out;
    }
}
