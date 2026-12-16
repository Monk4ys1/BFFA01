package infinode.org.example.bFFA01.managers;

import infinode.org.example.bFFA01.BFFA01;
import infinode.org.example.bFFA01.hooks.MatchEvents;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class KillstreakManager {
    private final BFFA01 plugin;
    private final Map<UUID, Integer> streaks = new ConcurrentHashMap<>();

    public KillstreakManager(BFFA01 plugin) {
        this.plugin = plugin;
    }

    public void adopt(Player player, int stored) {
        if (player == null) {
            return;
        }
        streaks.put(player.getUniqueId(), Math.max(0, stored));
    }

    public void addKill(Player player) {
        UUID uuid = player.getUniqueId();
        int streak = streaks.getOrDefault(uuid, 0) + 1;
        streaks.put(uuid, streak);
        if (plugin.getDataManager() != null) {
            plugin.getDataManager().setStreak(uuid, streak);
        }

        boolean milestone = false;
        if (plugin.features() != null) {
            var reward = infinode.org.example.bFFA01.features.FeatureSettings.KillstreakTable.reward(
                    plugin.features().settings().killstreaks(), streak);
            if (reward != null) {
                milestone = true;
                plugin.features().applyStreakEffects(player, streak);
            }
        } else if (streak == 3 || streak == 5 || streak == 10 || (streak > 3 && streak % 5 == 0)) {
            milestone = true;
        }
        if (milestone) {
            MatchEvents.streak(plugin, player, streak, false);
            if (plugin.network() != null) {
                plugin.network().publishStreak(player.getName(), streak);
            }
        }
        if (plugin.presentation() != null) {
            plugin.presentation().onStreak(player, streak);
        }
    }

    public void resetStreak(Player player) {
        UUID uuid = player.getUniqueId();
        int streak = streaks.getOrDefault(uuid, 0);
        streaks.put(uuid, 0);
        if (plugin.getDataManager() != null) {
            plugin.getDataManager().setStreak(uuid, 0);
        }
        if (streak >= 5) {
            String message = infinode.org.example.bFFA01.text.TextLines.render(plugin, "killstreak-ruined",
                    "&c%player%'s Killstreak of %streak% was ruined!",
                    Map.of("player", player.getName(), "streak", Integer.toString(streak)));
            infinode.org.example.bFFA01.compat.ServerScheduler scheduler = plugin.scheduler();
            for (Player online : org.bukkit.Bukkit.getOnlinePlayers()) {
                if (scheduler == null) {
                    online.sendMessage(message);
                } else {
                    scheduler.runOnEntity(online, () -> online.sendMessage(message));
                }
            }
            MatchEvents.streak(plugin, player, streak, true);
        }
        try {
            player.setGlowing(false);
        } catch (Throwable ignored) {
            // Optional cosmetic.
        }
    }

    public int getStreak(Player player) {
        return streaks.getOrDefault(player.getUniqueId(), 0);
    }
}
