package infinode.org.example.bFFA01.features;

import infinode.org.example.bFFA01.BFFA01;
import infinode.org.example.bFFA01.compat.PotionEffects;
import infinode.org.example.bFFA01.compat.ServerScheduler;
import infinode.org.example.bFFA01.text.TextLines;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime state for the 4.0 feature pack. GameListener and managers call into this.
 */
public final class FeatureHub {

    private final BFFA01 plugin;
    private volatile FeatureSettings settings;
    private final SpawnGuard spawnGuard = new SpawnGuard();
    private final PearlGate pearlGate;
    private final BuildCap buildCap = new BuildCap();
    private final MultiKillTracker multiKills = new MultiKillTracker();
    private final FirstBlood firstBlood = new FirstBlood();
    private final SessionBook sessions = new SessionBook();
    private final PlayClock playClock = new PlayClock();
    private final DailyClaim dailyClaim = new DailyClaim();
    private final AfkWatch afkWatch = new AfkWatch();
    private final MapFreeze mapFreeze = new MapFreeze();
    private final FeatureMeta meta;
    private final Set<UUID> spectating = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<UUID, Long> campElapsed = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Long> campCheckedAt = new ConcurrentHashMap<>();
    public FeatureHub(BFFA01 plugin) {
        this.plugin = plugin;
        this.settings = FeatureSettings.from(plugin.getConfig());
        this.pearlGate = new PearlGate(settings.pearlCooldownSeconds());
        this.meta = new FeatureMeta(plugin.getDataFolder().toPath().resolve("feature-meta.yml"), plugin.getLogger());
    }

    public void reload() {
        settings = FeatureSettings.from(plugin.getConfig());
        pearlGate.resize(settings.pearlCooldownSeconds());
    }

    public FeatureSettings settings() {
        return settings;
    }

    public SpawnGuard spawnGuard() {
        return spawnGuard;
    }

    public PearlGate pearlGate() {
        return pearlGate;
    }

    public BuildCap buildCap() {
        return buildCap;
    }

    public FirstBlood firstBlood() {
        return firstBlood;
    }

    public SessionBook sessions() {
        return sessions;
    }

    public PlayClock playClock() {
        return playClock;
    }

    public MapFreeze mapFreeze() {
        return mapFreeze;
    }

    public boolean spectating(UUID id) {
        return id != null && spectating.contains(id);
    }

    public void enterSpectate(UUID id) {
        if (id != null) {
            spectating.add(id);
            spawnGuard.clear(id);
        }
    }

    public void leaveSpectate(UUID id) {
        if (id != null) {
            spectating.remove(id);
        }
    }

    public boolean inCombat(Player player) {
        return plugin.getGameListener() != null && plugin.getGameListener().inCombat(player);
    }

    public void onJoin(Player player, long nowMillis) {
        if (player == null) {
            return;
        }
        UUID id = player.getUniqueId();
        sessions.join(id);
        if (settings.playtime()) {
            playClock.clear(id);
            playClock.addStored(id, meta.playtimeSeconds(id));
            playClock.join(id, nowMillis);
        }
        long remembered = meta.dailyDay(id);
        if (remembered != Long.MIN_VALUE) {
            dailyClaim.remember(id, remembered);
        }
        afkWatch.touch(id, nowMillis);
        spawnGuard.arm(id, nowMillis, settings.spawnProtectionSeconds());
        if (settings.dailyRewardEnabled() && settings.dailyRewardCoins() > 0 && dailyClaim.tryClaim(id, nowMillis)) {
            meta.writeDaily(id, DailyClaim.todayUtc(nowMillis));
            if (plugin.getDataManager() != null) {
                plugin.getDataManager().addCoins(id, settings.dailyRewardCoins());
            }
            player.sendMessage(TextLines.render(plugin, "daily-reward",
                    "&aDaily reward: &e%amount% &acoins.",
                    Map.of("amount", Integer.toString(settings.dailyRewardCoins()))));
        }
    }

    public void onQuit(Player player, long nowMillis) {
        if (player == null) {
            return;
        }
        UUID id = player.getUniqueId();
        if (settings.sessionStats()) {
            int kills = sessions.kills(id);
            int deaths = sessions.deaths(id);
            if (kills > 0 || deaths > 0) {
                player.sendMessage(TextLines.render(plugin, "session-summary",
                        "&7Session: &a%kills% &7kills, &c%deaths% &7deaths.",
                        Map.of("kills", Integer.toString(kills), "deaths", Integer.toString(deaths))));
            }
        }
        if (settings.playtime()) {
            playClock.leave(id, nowMillis);
            meta.writePlaytime(id, playClock.totalSeconds(id, nowMillis));
            playClock.clear(id);
        }
        forget(id);
        if (spectating.remove(id)) {
            try {
                player.setGameMode(GameMode.SURVIVAL);
            } catch (Throwable ignored) {
                // Best effort on quit.
            }
        }
    }

    public void onRespawn(Player player, long nowMillis) {
        if (player == null) {
            return;
        }
        spawnGuard.arm(player.getUniqueId(), nowMillis, settings.spawnProtectionSeconds());
        afkWatch.touch(player.getUniqueId(), nowMillis);
        campElapsed.remove(player.getUniqueId());
    }

    public void onMapSwap(long nowMillis) {
        firstBlood.reset();
        mapFreeze.arm(nowMillis, settings.mapFreezeSeconds());
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online == null) {
                continue;
            }
            spawnGuard.arm(online.getUniqueId(), nowMillis, settings.spawnProtectionSeconds());
            campElapsed.remove(online.getUniqueId());
        }
    }

    public void touch(Player player, long nowMillis) {
        if (player != null) {
            afkWatch.touch(player.getUniqueId(), nowMillis);
        }
    }

    public boolean blockPearl(Player player, long nowMillis) {
        if (player == null || settings.pearlCooldownSeconds() <= 0) {
            return false;
        }
        long remaining = pearlGate.tryThrow(player.getUniqueId(), nowMillis);
        if (remaining <= 0L) {
            return false;
        }
        String seconds = formatTenths(remaining);
        player.sendMessage(TextLines.render(plugin, "pearl-cooldown",
                "&cEnder pearl ready in &e%seconds%s&c.",
                Map.of("seconds", seconds)));
        return true;
    }

    public boolean blockPlace(Player player, int amount) {
        if (player == null) {
            return false;
        }
        if (!buildCap.canPlace(player.getUniqueId(), amount, settings.maxBlocksPerPlayer())) {
            player.sendMessage(TextLines.render(plugin, "build-cap",
                    "&cBlock limit reached (%max%).",
                    Map.of("max", Integer.toString(settings.maxBlocksPerPlayer()))));
            return true;
        }
        return false;
    }

    public void commitBlocks(UUID id, int amount) {
        buildCap.tryPlace(id, amount, settings.maxBlocksPerPlayer());
    }

    public void releaseBlocks(UUID id, int amount) {
        buildCap.release(id, amount);
    }

    public void clearBuildCaps() {
        buildCap.clearAll();
    }

    public void onKill(Player killer, Player victim, int victimStreak, long nowMillis) {
        if (killer == null) {
            return;
        }
        UUID id = killer.getUniqueId();
        sessions.kill(id);
        afkWatch.touch(id, nowMillis);
        campElapsed.remove(id);

        if (settings.firstBlood() && firstBlood.claim()) {
            if (settings.firstBloodCoins() > 0 && plugin.getDataManager() != null) {
                plugin.getDataManager().addCoins(id, settings.firstBloodCoins());
            }
            announce("first-blood", "&6%player% drew first blood!",
                    Map.of("player", nameOf(killer), "amount", Integer.toString(settings.firstBloodCoins())));
        }

        if (settings.bountyEnabled()) {
            int bonus = BountyMath.bonusCoins(victimStreak, settings.bountyMinStreak(), settings.bountyCoinsPerStreak());
            if (bonus > 0 && plugin.getDataManager() != null) {
                plugin.getDataManager().addCoins(id, bonus);
                killer.sendMessage(TextLines.render(plugin, "bounty-claimed",
                        "&6Bounty claimed: &e%amount% &6coins (streak %streak%).",
                        Map.of("amount", Integer.toString(bonus), "streak", Integer.toString(victimStreak))));
            }
        }

        int multi = multiKills.note(id, nowMillis, settings.multiKillWindowMillis());
        String multiKey = MultiKillTracker.messageKey(multi);
        if (!multiKey.isEmpty()) {
            announce(multiKey, "&e%player% &7scored a &6%label%&7!",
                    Map.of("player", nameOf(killer), "label", MultiKillTracker.label(multi),
                            "count", Integer.toString(multi)));
        }
    }

    public void onDeath(Player dead) {
        if (dead == null) {
            return;
        }
        sessions.death(dead.getUniqueId());
        multiKills.clear(dead.getUniqueId());
        campElapsed.remove(dead.getUniqueId());
        clearGlow(dead);
    }

    public void applyStreakEffects(Player player, int streak) {
        if (player == null) {
            return;
        }
        FeatureSettings.KillstreakTable.Reward reward =
                FeatureSettings.KillstreakTable.reward(settings.killstreaks(), streak);
        if (reward != null) {
            String key = reward.messageKey() == null || reward.messageKey().isBlank()
                    ? "killstreak-generic" : reward.messageKey();
            player.sendMessage(TextLines.render(plugin, key, "&bKillstreak: %streak%!",
                    Map.of("streak", Integer.toString(streak))));
            if (reward.item() != null && reward.amount() > 0) {
                Material material = Material.matchMaterial(reward.item());
                if (material != null) {
                    player.getInventory().addItem(new ItemStack(material, reward.amount()));
                }
            }
            if (reward.effect() != null && reward.durationTicks() > 0) {
                PotionEffectType type = effect(reward.effect());
                if (type != null) {
                    player.addPotionEffect(new PotionEffect(type, reward.durationTicks(), reward.amplifier()));
                }
            }
            if (reward.broadcast()) {
                announce("killstreak-broadcast", "&6%player% is on a %streak% Killstreak!",
                        Map.of("player", nameOf(player), "streak", Integer.toString(streak)));
            }
        }
        int glowAt = settings.streakGlowAt();
        if (glowAt > 0 && streak >= glowAt) {
            try {
                player.setGlowing(true);
            } catch (Throwable ignored) {
                // Optional cosmetic.
            }
        }
    }

    public boolean shouldHandleKillstreakRewards() {
        return true;
    }

    public void tick(long nowMillis) {
        int afkLimit = settings.afkSeconds();
        int campSeconds = settings.antiCampSeconds();
        Location spawn = plugin.getMapManager() == null ? null : plugin.getMapManager().spawn();
        double spawnY = spawn == null ? 0.0 : spawn.getY();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player == null || spectating(player.getUniqueId())) {
                continue;
            }
            UUID id = player.getUniqueId();
            if (afkLimit > 0 && afkWatch.isAfk(id, nowMillis, afkLimit)) {
                ServerScheduler scheduler = plugin.scheduler();
                Runnable kick = () -> {
                    if (player.isOnline()) {
                        player.kickPlayer(TextLines.render(plugin, "afk-kick",
                                "&cKicked for being AFK.", Map.of()));
                    }
                };
                if (scheduler == null) {
                    kick.run();
                } else {
                    scheduler.runOnEntity(player, kick);
                }
                continue;
            }
            if (campSeconds <= 0 || spawn == null) {
                continue;
            }
            boolean camping = AntiCampClock.isCamping(player.getLocation().getY(), spawnY, settings.antiCampYOffset());
            Long previousChecked = campCheckedAt.put(id, nowMillis);
            long delta = previousChecked == null ? 0L : Math.max(0L, nowMillis - previousChecked);
            long previous = campElapsed.getOrDefault(id, 0L);
            AntiCampClock.Progress progress = AntiCampClock.progress(camping, previous, delta, campSeconds);
            if (progress.punish()) {
                campElapsed.put(id, 0L);
                double damage = settings.antiCampDamage();
                if (damage > 0.0) {
                    ServerScheduler scheduler = plugin.scheduler();
                    Runnable hurt = () -> {
                        if (player.isOnline() && !player.isDead()) {
                            player.damage(damage);
                            player.sendMessage(TextLines.render(plugin, "anti-camp",
                                    "&cStop camping the height!", Map.of()));
                        }
                    };
                    if (scheduler == null) {
                        hurt.run();
                    } else {
                        scheduler.runOnEntity(player, hurt);
                    }
                }
            } else {
                campElapsed.put(id, progress.elapsedMillis());
            }
        }
    }

    public boolean freezeBlocks(Player player, long nowMillis) {
        if (!mapFreeze.active(nowMillis)) {
            return false;
        }
        if (player != null) {
            player.sendMessage(TextLines.render(plugin, "map-freeze",
                    "&cWait for the map freeze to end.", Map.of()));
        }
        return true;
    }

    public boolean freezeMove(Player player, Location from, Location to, long nowMillis) {
        if (player == null || from == null || to == null || !mapFreeze.active(nowMillis)) {
            return false;
        }
        if (from.getX() == to.getX() && from.getZ() == to.getZ()) {
            return false;
        }
        to.setX(from.getX());
        to.setZ(from.getZ());
        return true;
    }

    public int sessionKills(UUID id) {
        return sessions.kills(id);
    }

    public int sessionDeaths(UUID id) {
        return sessions.deaths(id);
    }

    public long playtimeSeconds(UUID id, long nowMillis) {
        return playClock.totalSeconds(id, nowMillis);
    }

    private void forget(UUID id) {
        spawnGuard.clear(id);
        buildCap.clear(id);
        multiKills.clear(id);
        sessions.clear(id);
        afkWatch.clear(id);
        campElapsed.remove(id);
        campCheckedAt.remove(id);
    }

    private void clearGlow(Player player) {
        try {
            player.setGlowing(false);
        } catch (Throwable ignored) {
            // Optional.
        }
    }

    private void announce(String key, String fallback, Map<String, String> values) {
        String message = TextLines.render(plugin, key, fallback, values);
        ServerScheduler scheduler = plugin.scheduler();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (scheduler == null) {
                online.sendMessage(message);
            } else {
                scheduler.runOnEntity(online, () -> online.sendMessage(message));
            }
        }
    }

    private static String nameOf(Player player) {
        try {
            String name = player.getName();
            return name == null ? "" : name;
        } catch (Throwable ex) {
            return "";
        }
    }

    private static PotionEffectType effect(String name) {
        if (name == null) {
            return null;
        }
        if ("speed".equalsIgnoreCase(name)) {
            return PotionEffects.speed();
        }
        if ("jump".equalsIgnoreCase(name) || "jump_boost".equalsIgnoreCase(name)) {
            return PotionEffects.jumpBoost();
        }
        try {
            return PotionEffectType.getByName(name.toUpperCase());
        } catch (Throwable ex) {
            return null;
        }
    }

    static String formatTenths(long remainingMillis) {
        long tenths = Math.max(0L, (remainingMillis + 50L) / 100L);
        return (tenths / 10L) + "." + (tenths % 10L);
    }
}
