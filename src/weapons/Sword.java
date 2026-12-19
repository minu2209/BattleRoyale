package weapons;

/**
 * A sword. Its constructor sets the default stats; the numbers
 * are placeholders for balancing.
 */
public class Sword extends CuttingWeapon {
    // --- GLOBAL VARS ---
    public static final String WEAPON_NAME = "Sword";
    // TODO balance: choose the default stats of this weapon
    public static final int DEFAULT_DAMAGE = 20;
    public static final int DEFAULT_ATTACK_SPEED = 5;

    // --- CONSTRUCTORS ---
    /**
     * Creates the weapon with its default damage and attack speed and no effect.
     */
    public Sword() {
        super(WEAPON_NAME, DEFAULT_DAMAGE, DEFAULT_ATTACK_SPEED, WeaponEffect.NONE);
    }
}
