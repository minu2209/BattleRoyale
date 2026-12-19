package weapons;

/**
 * A dagger, light and fast. Its constructor sets the default stats; the numbers
 * are placeholders for balancing.
 */
public class Dagger extends CuttingWeapon {
    // --- GLOBAL VARS ---
    public static final String WEAPON_NAME = "Dagger";
    // TODO balance: choose the default stats of this weapon
    public static final int DEFAULT_DAMAGE = 12;
    public static final int DEFAULT_ATTACK_SPEED = 9;

    // --- CONSTRUCTORS ---
    /**
     * Creates the weapon with its default damage and attack speed and no effect.
     */
    public Dagger() {
        super(WEAPON_NAME, DEFAULT_DAMAGE, DEFAULT_ATTACK_SPEED, WeaponEffect.NONE);
    }
}
