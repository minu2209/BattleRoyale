package screen;

// --- LIBS ---
import characters.Character;

/**
 * Builds the line that shows one combatant in every fight screen, so the
 * screens that list combatants all write them in the same way. It has no
 * instances: every function is static.
 */
final class MemberLineBuilder {
    // --- GLOBAL VARS ---
    private static final String DEAD_LABEL = "DEAD";
    private static final String STUNNED_LABEL = "STUNNED";
    private static final String READY_LABEL = "ready";

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private MemberLineBuilder() {
    }

    // --- FUNCS ---
    /**
     * Returns the name, health and state of one combatant, in fixed columns. The
     * health is painted by how much is left. The paint has no width, so the
     * columns line up.
     */
    static String buildMemberLine(Character member, TextPainter textPainter) {
        String healthText = String.format("HP %3d/%3d", member.getCurrentHealth(), member.getMaxHealth());
        String paintedHealthText = textPainter.paint(healthText, HealthColorPicker.findColorOf(member));

        return String.format("%-12s %s  [%s]", member.getName(), paintedHealthText, findStateLabel(member));
    }

    // --- HELPER FUNCS ---
    /**
     * The character only answers whether it is alive and whether it can act, so
     * the label is found from those two answers.
     */
    private static String findStateLabel(Character member) {
        if (!member.isAlive()) {
            return DEAD_LABEL;
        }
        if (!member.canAct()) {
            return STUNNED_LABEL;
        }
        return READY_LABEL;
    }
}
