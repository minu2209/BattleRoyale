package weapons;

/**
 * Category of weapons that cut, like swords and daggers. Every weapon of this
 * category can be modified at the blacksmith, so the category implements
 * IModificable once and the weapons below it get it.
 */
public abstract class CuttingWeapon extends Weapon implements IModificable {
    // --- GLOBAL VARS ---
    private static final String CATEGORY_NAME = "Cutting";

    // --- CONSTRUCTORS ---
    /**
     * Creates a weapon of this category with all its values.
     */
    protected CuttingWeapon(String name, int damage, int attackSpeed, WeaponEffect effect) {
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

    /**
     * The effect must be a real one (not null, not NONE) and different from the
     * one the weapon has now.
     */
    @Override
    public boolean canBeModifiedWith(WeaponEffect newEffect) {
        if (newEffect == null) {
            return false;
        }
        if (newEffect == WeaponEffect.NONE) {
            return false;
        }
        return newEffect != getEffect();
    }

    /**
     * Gives the effect to the weapon.
     *
     * @throws IllegalStateException if the weapon cannot be modified with it
     */
    @Override
    public void modifyWith(WeaponEffect newEffect) {
        boolean canBeModified = canBeModifiedWith(newEffect);
        if (!canBeModified) {
            String reason = getName() + " cannot be modified with " + newEffect;
            throw WeaponProblemLog.logRefusedAction(CuttingWeapon.class, reason);
        }
        replaceEffect(newEffect);
    }
}
