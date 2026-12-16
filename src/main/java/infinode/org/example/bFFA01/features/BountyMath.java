package infinode.org.example.bFFA01.features;

/** Extra coins for ending a high killstreak. */
public final class BountyMath {

    private BountyMath() {
    }

    public static int bonusCoins(int victimStreak, int minStreak, int coinsPerStreak) {
        if (victimStreak < Math.max(1, minStreak) || coinsPerStreak <= 0) {
            return 0;
        }
        long value = (long) victimStreak * (long) coinsPerStreak;
        return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
    }
}
