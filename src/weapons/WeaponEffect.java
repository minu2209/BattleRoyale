package weapons;

/**
 * The altered effects a weapon can carry. NONE is the value of a weapon that
 * has no effect, so a weapon never holds null. Only a weapon that is modifiable
 * can change its effect (see IModificable).
 */
public enum WeaponEffect {
    // --- VALUES ---
    NONE("None"),
    VENOM("Venom"),
    FREEZE("Freeze"),
    FIRE("Fire"),
    BLEEDING("Bleeding");

    // --- GLOBAL VARS ---
    private final String displayName;

    // --- CONSTRUCTORS ---
    /**
     * Creates the effect with the text that is shown to the player.
     */
    WeaponEffect(String displayName) {
        this.displayName = displayName;
    }

    // --- FUNCS ---
    /**
     * Gives the text that is shown to the player for this effect.
     */
    public String getDisplayName() {
        return displayName;
    }
}
