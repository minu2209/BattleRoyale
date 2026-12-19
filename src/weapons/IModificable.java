package weapons;

/**
 * Something that can get a new effect at the blacksmith. Only the weapons that
 * can be modified implement it. The weapon only knows about its own rules; that
 * the party holds the matching gem is checked by the blacksmith, so the weapon
 * does not need to know about the party.
 */
public interface IModificable {
    /**
     * Says whether the effect could be given to this object now: it must be a real
     * effect (not NONE, not null) and the object must not already have it.
     */
    boolean canBeModifiedWith(WeaponEffect newEffect);

    /**
     * Gives the effect to this object.
     *
     * @throws IllegalStateException if canBeModifiedWith says the effect cannot be given
     */
    void modifyWith(WeaponEffect newEffect);
}
