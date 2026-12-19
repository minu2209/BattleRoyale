package weapons;

/**
 * Checks the values a weapon is given. Each wrong one is written to the weapons
 * log before the exception is thrown. It has no instances: every function is
 * static.
 */
final class WeaponArgumentValidator {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private WeaponArgumentValidator() {
    }

    // --- FUNCS ---
    /**
     * Checks all the values a weapon is created with, in the order of its
     * constructor.
     *
     * @throws IllegalArgumentException if the name is blank, a stat is below the
     *                                  minimum or the effect is null
     */
    static void validateAllValues(String name, int damage, int attackSpeed, WeaponEffect effect) {
        validateName(name);
        validateStat("damage", damage);
        validateStat("attack speed", attackSpeed);
        validateEffect(effect);
    }

    /**
     * @throws IllegalArgumentException if the name is null or has only blanks
     */
    static void validateName(String name) {
        if (name == null) {
            throw WeaponProblemLog.logRejectedArgument(Weapon.class, "A weapon was given no name");
        }
        if (name.isBlank()) {
            throw WeaponProblemLog.logRejectedArgument(Weapon.class, "A weapon was given a blank name");
        }
    }

    /**
     * @throws IllegalArgumentException if the value is lower than the minimum a
     *                                  stat can have; the stat name is used in the log
     */
    static void validateStat(String statName, int statValue) {
        boolean isBelowMinimum = statValue < Weapon.MINIMUM_STAT_VALUE;
        if (isBelowMinimum) {
            String reason = "A weapon was given " + statName + " " + statValue
                    + ", the lowest allowed is " + Weapon.MINIMUM_STAT_VALUE;
            throw WeaponProblemLog.logRejectedArgument(Weapon.class, reason);
        }
    }

    /**
     * @throws IllegalArgumentException if the effect is null
     */
    static void validateEffect(WeaponEffect effect) {
        if (effect == null) {
            throw WeaponProblemLog.logRejectedArgument(Weapon.class, "A weapon was given no effect, use NONE");
        }
    }
}
