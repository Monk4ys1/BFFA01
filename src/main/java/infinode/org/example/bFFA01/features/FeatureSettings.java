package infinode.org.example.bFFA01.features;

import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tunables under {@code features:} in config.yml. Missing keys keep the defaults below.
 */
public final class FeatureSettings {

    private final int spawnProtectionSeconds;
    private final int pearlCooldownSeconds;
    private final int maxBlocksPerPlayer;
    private final boolean killRekit;
    private final int killRekitBlocks;
    private final boolean killRekitArrows;
    private final boolean bountyEnabled;
    private final int bountyMinStreak;
    private final int bountyCoinsPerStreak;
    private final long multiKillWindowMillis;
    private final boolean firstBlood;
    private final int firstBloodCoins;
    private final boolean dailyRewardEnabled;
    private final int dailyRewardCoins;
    private final int afkSeconds;
    private final int streakGlowAt;
    private final int antiCampSeconds;
    private final int antiCampYOffset;
    private final double antiCampDamage;
    private final int mapFreezeSeconds;
    private final boolean spectateEnabled;
    private final boolean sessionStats;
    private final boolean playtime;
    private final Map<Integer, KillstreakTable.Reward> killstreaks;

    private FeatureSettings(
            int spawnProtectionSeconds,
            int pearlCooldownSeconds,
            int maxBlocksPerPlayer,
            boolean killRekit,
            int killRekitBlocks,
            boolean killRekitArrows,
            boolean bountyEnabled,
            int bountyMinStreak,
            int bountyCoinsPerStreak,
            long multiKillWindowMillis,
            boolean firstBlood,
            int firstBloodCoins,
            boolean dailyRewardEnabled,
            int dailyRewardCoins,
            int afkSeconds,
            int streakGlowAt,
            int antiCampSeconds,
            int antiCampYOffset,
            double antiCampDamage,
            int mapFreezeSeconds,
            boolean spectateEnabled,
            boolean sessionStats,
            boolean playtime,
            Map<Integer, KillstreakTable.Reward> killstreaks
    ) {
        this.spawnProtectionSeconds = Math.max(0, spawnProtectionSeconds);
        this.pearlCooldownSeconds = Math.max(0, pearlCooldownSeconds);
        this.maxBlocksPerPlayer = Math.max(0, maxBlocksPerPlayer);
        this.killRekit = killRekit;
        this.killRekitBlocks = Math.max(0, killRekitBlocks);
        this.killRekitArrows = killRekitArrows;
        this.bountyEnabled = bountyEnabled;
        this.bountyMinStreak = Math.max(1, bountyMinStreak);
        this.bountyCoinsPerStreak = Math.max(0, bountyCoinsPerStreak);
        this.multiKillWindowMillis = Math.max(0L, multiKillWindowMillis);
        this.firstBlood = firstBlood;
        this.firstBloodCoins = Math.max(0, firstBloodCoins);
        this.dailyRewardEnabled = dailyRewardEnabled;
        this.dailyRewardCoins = Math.max(0, dailyRewardCoins);
        this.afkSeconds = Math.max(0, afkSeconds);
        this.streakGlowAt = Math.max(0, streakGlowAt);
        this.antiCampSeconds = Math.max(0, antiCampSeconds);
        this.antiCampYOffset = Math.max(0, antiCampYOffset);
        this.antiCampDamage = Math.max(0.0, antiCampDamage);
        this.mapFreezeSeconds = Math.max(0, mapFreezeSeconds);
        this.spectateEnabled = spectateEnabled;
        this.sessionStats = sessionStats;
        this.playtime = playtime;
        this.killstreaks = killstreaks;
    }

    public static FeatureSettings defaults() {
        return from((Configuration) null);
    }

    public static FeatureSettings from(Configuration config) {
        ConfigurationSection section = config == null ? null : config.getConfigurationSection("features");
        return fromSection(section);
    }

    public static FeatureSettings fromSection(ConfigurationSection section) {
        Map<Integer, KillstreakTable.Reward> table = KillstreakTable.parse(
                section == null ? null : section.getConfigurationSection("killstreaks"));
        if (section == null) {
            return new FeatureSettings(
                    3, 8, 48, true, 16, true, true, 5, 2, 8_000L,
                    true, 5, true, 25, 0, 10, 0, 12, 2.0, 2,
                    true, true, true, table
            );
        }
        return new FeatureSettings(
                section.getInt("spawn-protection-seconds", 3),
                section.getInt("pearl-cooldown-seconds", 8),
                section.getInt("max-blocks-per-player", 48),
                section.getBoolean("kill-rekit", true),
                section.getInt("kill-rekit-blocks", 16),
                section.getBoolean("kill-rekit-arrows", true),
                section.getBoolean("bounty-enabled", true),
                section.getInt("bounty-min-streak", 5),
                section.getInt("bounty-coins-per-streak", 2),
                section.getLong("multi-kill-window-millis", 8_000L),
                section.getBoolean("first-blood", true),
                section.getInt("first-blood-coins", 5),
                section.getBoolean("daily-reward-enabled", true),
                section.getInt("daily-reward-coins", 25),
                section.getInt("afk-seconds", 0),
                section.getInt("streak-glow-at", 10),
                section.getInt("anti-camp-seconds", 0),
                section.getInt("anti-camp-y-offset", 12),
                section.getDouble("anti-camp-damage", 2.0),
                section.getInt("map-freeze-seconds", 2),
                section.getBoolean("spectate-enabled", true),
                section.getBoolean("session-stats", true),
                section.getBoolean("playtime", true),
                table
        );
    }

    public int spawnProtectionSeconds() {
        return spawnProtectionSeconds;
    }

    public int pearlCooldownSeconds() {
        return pearlCooldownSeconds;
    }

    public int maxBlocksPerPlayer() {
        return maxBlocksPerPlayer;
    }

    public boolean killRekit() {
        return killRekit;
    }

    public int killRekitBlocks() {
        return killRekitBlocks;
    }

    public boolean killRekitArrows() {
        return killRekitArrows;
    }

    public boolean bountyEnabled() {
        return bountyEnabled;
    }

    public int bountyMinStreak() {
        return bountyMinStreak;
    }

    public int bountyCoinsPerStreak() {
        return bountyCoinsPerStreak;
    }

    public long multiKillWindowMillis() {
        return multiKillWindowMillis;
    }

    public boolean firstBlood() {
        return firstBlood;
    }

    public int firstBloodCoins() {
        return firstBloodCoins;
    }

    public boolean dailyRewardEnabled() {
        return dailyRewardEnabled;
    }

    public int dailyRewardCoins() {
        return dailyRewardCoins;
    }

    public int afkSeconds() {
        return afkSeconds;
    }

    public int streakGlowAt() {
        return streakGlowAt;
    }

    public int antiCampSeconds() {
        return antiCampSeconds;
    }

    public int antiCampYOffset() {
        return antiCampYOffset;
    }

    public double antiCampDamage() {
        return antiCampDamage;
    }

    public int mapFreezeSeconds() {
        return mapFreezeSeconds;
    }

    public boolean spectateEnabled() {
        return spectateEnabled;
    }

    public boolean sessionStats() {
        return sessionStats;
    }

    public boolean playtime() {
        return playtime;
    }

    public Map<Integer, KillstreakTable.Reward> killstreaks() {
        return killstreaks;
    }

    /**
     * Configurable killstreak milestones. Empty section keeps the classic 3 / 5 / 10 rewards.
     */
    public static final class KillstreakTable {

        public record Reward(
                String messageKey,
                boolean broadcast,
                String item,
                int amount,
                String effect,
                int amplifier,
                int durationTicks
        ) {
        }

        private KillstreakTable() {
        }

        public static Map<Integer, Reward> parse(ConfigurationSection section) {
            if (section == null || section.getKeys(false).isEmpty()) {
                return defaults();
            }
            Map<Integer, Reward> out = new LinkedHashMap<>();
            List<String> keys = new ArrayList<>(section.getKeys(false));
            Collections.sort(keys);
            for (String key : keys) {
                int streak;
                try {
                    streak = Integer.parseInt(key);
                } catch (NumberFormatException ex) {
                    continue;
                }
                if (streak < 1) {
                    continue;
                }
                ConfigurationSection row = section.getConfigurationSection(key);
                if (row == null) {
                    continue;
                }
                String item = row.getString("item", "");
                if (item != null) {
                    item = item.trim().toUpperCase(Locale.ROOT);
                    if (item.isEmpty()) {
                        item = null;
                    }
                }
                String effect = row.getString("effect", "");
                if (effect != null) {
                    effect = effect.trim().toLowerCase(Locale.ROOT);
                    if (effect.isEmpty()) {
                        effect = null;
                    }
                }
                out.put(streak, new Reward(
                        row.getString("message-key", "killstreak-generic"),
                        row.getBoolean("broadcast", streak >= 10),
                        item,
                        Math.max(0, row.getInt("amount", 1)),
                        effect,
                        Math.max(0, row.getInt("amplifier", 0)),
                        Math.max(0, row.getInt("duration-ticks", 0))
                ));
            }
            return out.isEmpty() ? defaults() : Map.copyOf(out);
        }

        public static Map<Integer, Reward> defaults() {
            Map<Integer, Reward> out = new LinkedHashMap<>();
            out.put(3, new Reward("killstreak-3", false, null, 0, "speed", 1, 200));
            out.put(5, new Reward("killstreak-5", false, "COBWEB", 5, null, 0, 0));
            out.put(10, new Reward("killstreak-10", true, "GOLDEN_APPLE", 1, null, 0, 0));
            return Map.copyOf(out);
        }

        public static Reward reward(Map<Integer, Reward> table, int streak) {
            if (table == null || streak < 1) {
                return null;
            }
            Reward exact = table.get(streak);
            if (exact != null) {
                return exact;
            }
            if (streak > 3 && streak % 5 == 0) {
                return new Reward("killstreak-generic", true, null, 0, null, 0, 0);
            }
            return null;
        }
    }
}
