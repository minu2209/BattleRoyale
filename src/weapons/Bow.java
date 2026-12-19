package weapons;

/**
 * A bow. Its constructor sets the default stats; the numbers
 * are placeholders for balancing.
 */
public class Bow extends OtherWeapon {
    // --- GLOBAL VARS ---
    public static final String WEAPON_NAME = "Bow";
    // TODO balance: choose the default stats of this weapon
    public static final int DEFAULT_DAMAGE = 16;
    public static final int DEFAULT_ATTACK_SPEED = 6;

    // --- CONSTRUCTORS ---
    /**
     * Creates the weapon with its default damage and attack speed and no effect.
     */
    public Bow() {
        super(WEAPON_NAME, DEFAULT_DAMAGE, DEFAULT_ATTACK_SPEED, WeaponEffect.NONE);
    }
}
