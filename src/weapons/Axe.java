package weapons;

/**
 * An axe. Its constructor sets the default stats; the numbers
 * are placeholders for balancing.
 */
public class Axe extends CuttingWeapon {
    // --- GLOBAL VARS ---
    public static final String WEAPON_NAME = "Axe";
    // TODO balance: choose the default stats of this weapon
    public static final int DEFAULT_DAMAGE = 24;
    public static final int DEFAULT_ATTACK_SPEED = 4;

    // --- CONSTRUCTORS ---
    /**
     * Creates the weapon with its default damage and attack speed and no effect.
     */
    public Axe() {
        super(WEAPON_NAME, DEFAULT_DAMAGE, DEFAULT_ATTACK_SPEED, WeaponEffect.NONE);
    }
}
