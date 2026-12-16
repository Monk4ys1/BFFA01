package infinode.org.example.bFFA01.features;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureLogicTest {

    @Test
    void spawnGuardExpires() {
        SpawnGuard guard = new SpawnGuard();
        UUID id = UUID.randomUUID();
        guard.arm(id, 1_000L, 3);
        assertTrue(guard.isProtected(id, 3_999L));
        assertFalse(guard.isProtected(id, 4_000L));
    }

    @Test
    void pearlGateBlocksInsideWindow() {
        PearlGate gate = new PearlGate(2);
        UUID id = UUID.randomUUID();
        assertEquals(0L, gate.tryThrow(id, 1_000L));
        assertTrue(gate.tryThrow(id, 2_500L) > 0L);
        assertEquals(0L, gate.tryThrow(id, 3_000L));
    }

    @Test
    void buildCapRespectsMax() {
        BuildCap cap = new BuildCap();
        UUID id = UUID.randomUUID();
        assertTrue(cap.canPlace(id, 2, 3));
        assertTrue(cap.tryPlace(id, 2, 3));
        assertFalse(cap.canPlace(id, 2, 3));
        assertFalse(cap.tryPlace(id, 2, 3));
        cap.release(id, 1);
        assertEquals(1, cap.count(id));
        assertTrue(cap.tryPlace(id, 2, 3));
        assertEquals(3, cap.count(id));
    }

    @Test
    void bountyAndMultiKillMath() {
        assertEquals(0, BountyMath.bonusCoins(4, 5, 2));
        assertEquals(10, BountyMath.bonusCoins(5, 5, 2));
        MultiKillTracker tracker = new MultiKillTracker();
        UUID id = UUID.randomUUID();
        assertEquals(1, tracker.note(id, 1_000L, 8_000L));
        assertEquals(2, tracker.note(id, 2_000L, 8_000L));
        assertEquals("DOUBLE", MultiKillTracker.label(2));
        assertEquals(1, tracker.note(id, 20_000L, 8_000L));
    }

    @Test
    void firstBloodClaimsOnce() {
        FirstBlood blood = new FirstBlood();
        assertTrue(blood.claim());
        assertFalse(blood.claim());
        blood.reset();
        assertTrue(blood.claim());
    }

    @Test
    void sessionPlayDailyAfkCamp() {
        UUID id = UUID.randomUUID();
        SessionBook sessions = new SessionBook();
        sessions.join(id);
        sessions.kill(id);
        sessions.death(id);
        assertEquals(1, sessions.kills(id));
        assertEquals(1, sessions.deaths(id));

        PlayClock clock = new PlayClock();
        clock.addStored(id, 10L);
        clock.join(id, 0L);
        assertEquals(15L, clock.totalSeconds(id, 5_000L));
        assertEquals(5L, clock.leave(id, 5_000L));
        assertEquals(15L, clock.totalSeconds(id, 5_000L));

        assertTrue(DailyClaim.canClaim(1L, 2L));
        assertFalse(DailyClaim.canClaim(2L, 2L));
        DailyClaim daily = new DailyClaim();
        assertTrue(daily.tryClaim(id, 86_400_000L));
        assertFalse(daily.tryClaim(id, 86_400_000L));

        AfkWatch afk = new AfkWatch();
        afk.touch(id, 1_000L);
        assertFalse(afk.isAfk(id, 2_000L, 5));
        assertTrue(afk.isAfk(id, 7_000L, 5));

        assertTrue(AntiCampClock.isCamping(120, 100, 12));
        AntiCampClock.Progress progress = AntiCampClock.progress(true, 4_000L, 1_000L, 5);
        assertTrue(progress.punish());
    }

    @Test
    void featureSettingsLoadFromYaml() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("features.pearl-cooldown-seconds", 12);
        config.set("features.max-blocks-per-player", 10);
        config.set("features.killstreaks.7.item", "COBWEB");
        config.set("features.killstreaks.7.amount", 3);
        config.set("features.killstreaks.7.broadcast", true);
        FeatureSettings settings = FeatureSettings.from(config);
        assertEquals(12, settings.pearlCooldownSeconds());
        assertEquals(10, settings.maxBlocksPerPlayer());
        assertEquals("COBWEB", settings.killstreaks().get(7).item());
        assertEquals(3, FeatureSettings.defaults().spawnProtectionSeconds());
    }

    @Test
    void mapFreezeWindow() {
        MapFreeze freeze = new MapFreeze();
        freeze.arm(1_000L, 2);
        assertTrue(freeze.active(2_500L));
        assertFalse(freeze.active(3_000L));
    }
}
