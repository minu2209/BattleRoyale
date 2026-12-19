package weapons;

/**
 * Category of weapons that channel magic, like staffs. It adds the name of the
 * category to every weapon below it, and nothing else.
 */
public abstract class MagicalWeapon extends Weapon {
    // --- GLOBAL VARS ---
    private static final String CATEGORY_NAME = "Magical";

    // --- CONSTRUCTORS ---
    /**
     * Creates a weapon of this category with all its values.
     */
    protected MagicalWeapon(String name, int damage, int attackSpeed, WeaponEffect effect) {
        super(name, damage, attackSpeed, effect);
    }

    // --- FUNCS ---
    /**
     * Gives the name of this category.
     */
    @Override
    public String getCategoryName() {
        return CATEGORY_NAME;
    }
}
