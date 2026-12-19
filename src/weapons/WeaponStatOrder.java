package weapons;

/**
 * Holds the order in which the stats of two weapons are compared: damage, attack
 * speed, effect and last the name. It is the single place that knows this order,
 * and Weapon.compareTo uses it. It has no instances: every function is static.
 */
final class WeaponStatOrder {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private WeaponStatOrder() {
    }

    // --- FUNCS ---
    /**
     * Gives a negative number if the first weapon is lower, a positive one if it
     * is higher and 0 if no stat differs. The first stat that differs decides.
     */
    static int compareStats(Weapon first, Weapon second) {
        int damageOrder = Integer.compare(first.getBaseDamage(), second.getBaseDamage());
        if (damageOrder != 0) {
            return damageOrder;
        }
        int attackSpeedOrder = Integer.compare(first.getAttackSpeed(), second.getAttackSpeed());
        if (attackSpeedOrder != 0) {
            return attackSpeedOrder;
        }
        int effectOrder = first.getEffect().compareTo(second.getEffect());
        if (effectOrder != 0) {
            return effectOrder;
        }
        return first.getName().compareTo(second.getName());
    }
}
