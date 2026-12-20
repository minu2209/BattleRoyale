package screen;

// --- LIBS ---
import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import java.util.List;

/**
 * Builds the two pages of the turn of a party member: the page where the player
 * selects an opponent, and the page where the player selects an ability. It
 * only builds text, it does not read keys or print.
 */
public class ChoiceScreenDrawer {
    // --- GLOBAL VARS ---
    private static final String LINE_END = ScreenSettings.LINE_BREAK;
    private static final String TARGET_KEYS = "W / S or arrows: pick another   E or Enter: attack this one   Q: quit";
    private static final String ABILITY_KEYS = "W / S or arrows: change   E or Enter: use it   "
            + "B: cancel, pick another enemy   Q: quit";
    private static final String ABILITY_KEYS_WITHOUT_CANCEL = "W / S or arrows: change   E or Enter: use it   Q: quit";
    private final TextPainter textPainter;
    private final AbilityListBuilder abilityListBuilder;

    // --- CONSTRUCTORS ---
    /**
     * Creates a drawer whose pages are painted with the painter.
     */
    public ChoiceScreenDrawer(TextPainter textPainter) {
        this.textPainter = textPainter;
        this.abilityListBuilder = new AbilityListBuilder(textPainter);
    }

    // --- FUNCS ---
    /**
     * Returns the page where the player selects the opponent. It shows every
     * living opponent with its health, marks the selected one and asks for
     * confirmation.
     */
    public String buildTargetPage(Character actor, List<Character> opponents, int cursor) {
        Character selectedOpponent = opponents.get(cursor);
        StringBuilder page = new StringBuilder(buildHeader(actor));
        page.append("Choose who to attack:").append(LINE_END).append(LINE_END);
        page.append(buildOpponentLines(opponents, cursor)).append(LINE_END);
        page.append(buildHealthSentence(selectedOpponent)).append(LINE_END);
        page.append("Attack ").append(selectedOpponent.getName()).append("?").append(LINE_END).append(LINE_END);
        return page.append(TARGET_KEYS).append(LINE_END).toString();
    }

    /**
     * Returns the page where the player selects the ability. It shows the list of
     * abilities, the passive ability of the class under them, and who will be
     * hit by the ability under the cursor.
     */
    public String buildAbilityPage(Character actor, Character target, List<Character> opponents,
            List<CombatAbility> abilities, int cursor) {
        CombatAbility selectedAbility = abilities.get(cursor);
        StringBuilder page = new StringBuilder(buildHeader(actor));
        page.append("Choose what ").append(actor.getName()).append(" does:").append(LINE_END).append(LINE_END);
        page.append(this.abilityListBuilder.buildAbilityLines(abilities, cursor));
        page.append(this.abilityListBuilder.buildPassiveLine(actor)).append(LINE_END);
        page.append(buildAffectedText(selectedAbility, target, opponents)).append(LINE_END).append(LINE_END);
        return page.append(findAbilityKeysText(abilities)).append(LINE_END).toString();
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the title with the actor and its own health.
     */
    private String buildHeader(Character actor) {
        String actorLine = MemberLineBuilder.buildMemberLine(actor, this.textPainter);

        return "=== YOUR TURN ===   " + actorLine + LINE_END + LINE_END;
    }

    /**
     * Returns one line for each opponent, with the cursor mark on the selected one.
     */
    private String buildOpponentLines(List<Character> opponents, int cursor) {
        StringBuilder lines = new StringBuilder();
        for (int index = 0; index < opponents.size(); index++) {
            String opponentLine = MemberLineBuilder.buildMemberLine(opponents.get(index), this.textPainter);
            lines.append(CursorMark.findMark(index, cursor)).append(opponentLine).append(LINE_END);
        }
        return lines.toString();
    }

    /**
     * Says how much health the selected opponent has left, with the numbers painted
     * by how much is left.
     */
    private String buildHealthSentence(Character opponent) {
        String healthText = opponent.getCurrentHealth() + " of " + opponent.getMaxHealth();
        String paintedHealthText = this.textPainter.paint(healthText, HealthColorPicker.findColorOf(opponent));

        return opponent.getName() + " has " + paintedHealthText + " HP left.";
    }

    /**
     * Says who the ability under the cursor will hit: every opponent, or the one
     * that was selected.
     */
    private String buildAffectedText(CombatAbility ability, Character target, List<Character> opponents) {
        if (!ability.targetsEveryone()) {
            return "Will hit: " + buildHealthSentence(target);
        }
        StringBuilder affectedText = new StringBuilder("Will hit every enemy:");
        for (Character opponent : opponents) {
            String opponentLine = MemberLineBuilder.buildMemberLine(opponent, this.textPainter);
            affectedText.append(LINE_END).append(CursorMark.NO_MARK).append(opponentLine);
        }
        return affectedText.toString();
    }

    /**
     * Cancel goes back to the opponent page, which is skipped when no ability needs
     * an opponent, so then cancel is not offered.
     */
    private String findAbilityKeysText(List<CombatAbility> abilities) {
        if (AbilityCatalog.needsTargetSelection(abilities)) {
            return ABILITY_KEYS;
        }
        return ABILITY_KEYS_WITHOUT_CANCEL;
    }
}
