package weapons;

/**
 * A warhammer, heavy and slow. Its constructor sets the default stats; the numbers
 * are placeholders for balancing.
 */
public class Warhammer extends BluntWeapon {
    // --- GLOBAL VARS ---
    public static final String WEAPON_NAME = "Warhammer";
    // TODO balance: choose the default stats of this weapon
    public static final int DEFAULT_DAMAGE = 30;
    public static final int DEFAULT_ATTACK_SPEED = 2;

    // --- CONSTRUCTORS ---
    /**
     * Creates the weapon with its default damage and attack speed and no effect.
     */
    public Warhammer() {
        super(WEAPON_NAME, DEFAULT_DAMAGE, DEFAULT_ATTACK_SPEED, WeaponEffect.NONE);
    }
}
