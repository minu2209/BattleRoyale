package screen;

// --- LIBS ---
import characters.Character;

/**
 * Builds the line that shows one combatant in every fight screen, so the
 * screens that list combatants all write them in the same way. It has no
 * instances: every function is static.
 */
final class MemberLineBuilder {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private MemberLineBuilder() {
    }

    // --- FUNCS ---
    /**
     * Returns the name, health and state of one combatant, in fixed columns.
     */
    static String buildMemberLine(Character member) {
        return String.format("%-12s HP %3d/%3d  [%s]", member.getName(), member.getCurrentHealth(),
                member.getMaxHealth(), member.getState().getLabel());
    }
}
