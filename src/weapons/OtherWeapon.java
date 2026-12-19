package weapons;

/**
 * Category of weapons that fit no other category, like bows. It adds the name of the
 * category to every weapon below it, and nothing else.
 */
public abstract class OtherWeapon extends Weapon {
    // --- GLOBAL VARS ---
    private static final String CATEGORY_NAME = "Other";

    // --- CONSTRUCTORS ---
    /**
     * Creates a weapon of this category with all its values.
     */
    protected OtherWeapon(String name, int damage, int attackSpeed, WeaponEffect effect) {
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
