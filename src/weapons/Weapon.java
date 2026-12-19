package weapons;

// --- LIBS ---
import java.util.Objects;

/**
 * The top of the weapon hierarchy: base weapon, then categories (blunt, cutting,
 * magical, other), then the specific weapons. It holds what every weapon has:
 * a name, a damage, an attack speed and an effect. Each category says its own
 * name, so printing any weapon through this type shows the right category
 * (polymorphism). Weapons are compared by their stats, in a fixed order.
 */
public abstract class Weapon implements Comparable<Weapon> {
    // --- GLOBAL VARS ---
    public static final int MINIMUM_STAT_VALUE = 0;

    private final String name;
    private int damage;
    private int attackSpeed;
    private WeaponEffect effect;

    // --- CONSTRUCTORS ---
    /**
     * Creates a weapon after checking all its values.
     *
     * @throws IllegalArgumentException if the name is blank, a stat is below the
     *                                  minimum or the effect is null
     */
    protected Weapon(String name, int damage, int attackSpeed, WeaponEffect effect) {
        WeaponArgumentValidator.validateAllValues(name, damage, attackSpeed, effect);
        this.name = name;
        this.damage = damage;
        this.attackSpeed = attackSpeed;
        this.effect = effect;
    }

    // --- FUNCS ---
    /**
     * Gives the category name (Blunt, Cutting...); each category class answers it.
     */
    public abstract String getCategoryName();

    /**
     * Gives the damage of one attack, before the mastery of the character.
     */
    public int calculateDamage() {
        return getBaseDamage();
    }

    /**
     * Changes the effect. Only the categories can call it, because the effect
     * may only change through IModificable (at the blacksmith).
     */
    protected final void replaceEffect(WeaponEffect newEffect) {
        WeaponArgumentValidator.validateEffect(newEffect);
        this.effect = newEffect;
    }

    /**
     * Compares the weapons with WeaponStatOrder, so the order of the stats is
     * written in one place only. It gives 0 only for two weapons that equals
     * says are equal.
     */
    @Override
    public int compareTo(Weapon other) {
        return WeaponStatOrder.compareStats(this, other);
    }

    /**
     * Two weapons are equal when compareTo finds no difference.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        boolean isWeapon = other instanceof Weapon;
        if (!isWeapon) {
            return false;
        }
        return compareTo((Weapon) other) == 0;
    }

    /**
     * Uses the same values as equals, so equal weapons give the same code.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, damage, attackSpeed, effect);
    }

    /**
     * Writes the weapon on one line, with the category given by the subclass.
     */
    @Override
    public String toString() {
        return name + " (" + getCategoryName() + ") DMG: " + damage
                + " | SPD: " + attackSpeed + " | EFFECT: " + effect.getDisplayName();
    }

    // --- GETTERS ---
    /**
     * Gives the name of the weapon.
     */
    public String getName() {
        return name;
    }

    /**
     * Gives the damage stat of the weapon, before any bonus.
     */
    public int getBaseDamage() {
        return damage;
    }

    /**
     * Gives the attack speed stat.
     */
    public int getAttackSpeed() {
        return attackSpeed;
    }

    /**
     * Gives the effect of the weapon, NONE if it has none.
     */
    public WeaponEffect getEffect() {
        return effect;
    }

    // --- SETTERS ---
    /**
     * Changes the damage, for example when a weapon is found stronger or weaker.
     *
     * @throws IllegalArgumentException if the value is below the minimum
     */
    public void setDamage(int damage) {
        WeaponArgumentValidator.validateStat("damage", damage);
        this.damage = damage;
    }

    /**
     * Changes the attack speed.
     *
     * @throws IllegalArgumentException if the value is below the minimum
     */
    public void setAttackSpeed(int attackSpeed) {
        WeaponArgumentValidator.validateStat("attack speed", attackSpeed);
        this.attackSpeed = attackSpeed;
    }
}
