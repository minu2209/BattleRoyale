package screen;

// --- LIBS ---
import characters.Character;
import combat.abilities.CombatAbility;
import java.util.List;

/**
 * Builds the lines of the ability list: one line for each ability the player can
 * choose, and under them the passive ability of the class. The passive one is in
 * muted colour and has no cursor mark, because the player does not choose it: it
 * works by itself during the attacks.
 */
final class AbilityListBuilder {
    // --- GLOBAL VARS ---
    private static final String LINE_END = ScreenSettings.LINE_BREAK;
    private static final String PASSIVE_LABEL = "Passive";
    private final TextPainter textPainter;

    // --- CONSTRUCTORS ---
    /**
     * Creates a builder that paints the passive line with the painter.
     */
    AbilityListBuilder(TextPainter textPainter) {
        this.textPainter = textPainter;
    }

    // --- FUNCS ---
    /**
     * Returns one line for each ability: its name and what it does. The cursor can
     * only stand on these lines.
     */
    String buildAbilityLines(List<CombatAbility> abilities, int cursor) {
        StringBuilder lines = new StringBuilder();
        for (int index = 0; index < abilities.size(); index++) {
            CombatAbility ability = abilities.get(index);
            lines.append(CursorMark.findMark(index, cursor)).append(buildNameAndText(ability.name(),
                    ability.description())).append(LINE_END);
        }
        return lines.toString();
    }

    /**
     * Returns the line of the passive ability of the class, in muted colour.
     */
    String buildPassiveLine(Character actor) {
        String passiveText = buildNameAndText(PASSIVE_LABEL, actor.getSpecialAbilityDescription());

        return CursorMark.NO_MARK + this.textPainter.paint(passiveText, ColorPalette.MUTED_FOREGROUND) + LINE_END;
    }

    // --- HELPER FUNCS ---
    /**
     * Returns a name in a fixed column followed by its text, so the lines line up.
     */
    private String buildNameAndText(String name, String text) {
        return String.format("%-12s %s", name, text);
    }
}
