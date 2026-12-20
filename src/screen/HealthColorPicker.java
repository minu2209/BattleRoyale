package screen;

// --- LIBS ---
import characters.Character;
import helpers.ansi.color.ForegroundColor;

/**
 * Says which colour the health of a combatant is shown in: green while it is
 * healthy, yellow when it is hurt, red when it is close to dying, and muted grey
 * when it is dead. It has no instances: every function is static.
 */
final class HealthColorPicker {
    // --- GLOBAL VARS ---
    private static final int FULL_PERCENT = 100;
    private static final int HEALTHY_ABOVE_PERCENT = 60;
    private static final int HURT_ABOVE_PERCENT = 30;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private HealthColorPicker() {
    }

    // --- FUNCS ---
    /**
     * Returns the colour for the health the combatant has left.
     */
    static ForegroundColor findColorOf(Character member) {
        if (!member.isAlive()) {
            return ColorPalette.MUTED_FOREGROUND;
        }
        int healthPercent = member.getCurrentHealth() * FULL_PERCENT / member.getMaxHealth();

        if (healthPercent > HEALTHY_ABOVE_PERCENT) {
            return ColorPalette.HEALTH_HIGH_FOREGROUND;
        }
        if (healthPercent > HURT_ABOVE_PERCENT) {
            return ColorPalette.HEALTH_MEDIUM_FOREGROUND;
        }
        return ColorPalette.HEALTH_LOW_FOREGROUND;
    }
}
