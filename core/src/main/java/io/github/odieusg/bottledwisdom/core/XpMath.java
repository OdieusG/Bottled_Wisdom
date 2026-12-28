package io.github.odieusg.bottledwisdom.core;

/** Platform-free XP arithmetic shared by every loader. */
public final class XpMath {
    private XpMath() {
    }

    /** How much one bottle takes from a store. */
    public static int bottleTake(int stored, int maxPerBottle) {
        return Math.max(0, Math.min(stored, maxPerBottle));
    }

    /** How much more a store can accept before reaching its cap. */
    public static int room(int stored, int cap) {
        return Math.max(0, cap - Math.max(0, stored));
    }

    /** XP that drops as orbs when a store is blown up. */
    public static int explosionDrop(int stored, int keepPercent) {
        int percent = Math.max(0, Math.min(100, keepPercent));
        return (int) ((long) Math.max(0, stored) * percent / 100);
    }

    /**
     * Turns a fractional XP amount into whole XP the way vanilla furnaces do:
     * the whole part always, plus one more with a chance equal to the fraction.
     */
    public static int roundLikeVanilla(double amount, double random) {
        if (amount <= 0) {
            return 0;
        }
        int whole = (int) Math.floor(amount);
        double fraction = amount - whole;
        return fraction > 0 && random < fraction ? whole + 1 : whole;
    }

    /** Adds without overflowing. */
    public static int add(int a, int b) {
        long sum = (long) a + b;
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, sum));
    }
}
