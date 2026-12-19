package weapons;

/**
 * A magic staff. Its constructor sets the default stats; the numbers
 * are placeholders for balancing.
 */
public class MagicStaff extends MagicalWeapon {
    // --- GLOBAL VARS ---
    public static final String WEAPON_NAME = "Magic staff";
    // TODO balance: choose the default stats of this weapon
    public static final int DEFAULT_DAMAGE = 18;
    public static final int DEFAULT_ATTACK_SPEED = 4;

    // --- CONSTRUCTORS ---
    /**
     * Creates the weapon with its default damage and attack speed and no effect.
     */
    public MagicStaff() {
        super(WEAPON_NAME, DEFAULT_DAMAGE, DEFAULT_ATTACK_SPEED, WeaponEffect.NONE);
    }
}
