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
    private static final String CURSOR_MARK = "> ";
    private static final String NO_CURSOR_MARK = "  ";
    private static final String TARGET_KEYS = "W / S or arrows: pick another   E or Enter: attack this one   Q: quit";
    private static final String ABILITY_KEYS = "W / S or arrows: change   E or Enter: use it   "
            + "B: cancel, pick another enemy   Q: quit";
    private static final String ABILITY_KEYS_WITHOUT_CANCEL = "W / S or arrows: change   E or Enter: use it   Q: quit";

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
     * Returns the page where the player selects the ability. It shows who will be
     * hit by the ability under the cursor, and the list of abilities with the
     * area ones marked.
     */
    public String buildAbilityPage(Character actor, Character target, List<Character> opponents,
            List<CombatAbility> abilities, int cursor) {
        CombatAbility selectedAbility = abilities.get(cursor);
        StringBuilder page = new StringBuilder(buildHeader(actor));
        page.append("Choose what ").append(actor.getName()).append(" does:").append(LINE_END).append(LINE_END);
        page.append(buildAbilityLines(abilities, cursor)).append(LINE_END);
        page.append(buildAffectedText(selectedAbility, target, opponents)).append(LINE_END).append(LINE_END);
        return page.append(findAbilityKeysText(abilities)).append(LINE_END).toString();
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the title with the actor and its own health.
     */
    private String buildHeader(Character actor) {
        return "=== YOUR TURN ===   " + MemberLineBuilder.buildMemberLine(actor) + LINE_END + LINE_END;
    }

    /**
     * Returns one line for each opponent, with the cursor mark on the selected one.
     */
    private String buildOpponentLines(List<Character> opponents, int cursor) {
        StringBuilder lines = new StringBuilder();
        for (int index = 0; index < opponents.size(); index++) {
            lines.append(findMark(index, cursor)).append(MemberLineBuilder.buildMemberLine(opponents.get(index)));
            lines.append(LINE_END);
        }
        return lines.toString();
    }

    /**
     * Returns one line for each ability: its name and what it does.
     */
    private String buildAbilityLines(List<CombatAbility> abilities, int cursor) {
        StringBuilder lines = new StringBuilder();
        for (int index = 0; index < abilities.size(); index++) {
            CombatAbility ability = abilities.get(index);
            lines.append(findMark(index, cursor)).append(String.format("%-12s %s", ability.name(),
                    ability.description())).append(LINE_END);
        }
        return lines.toString();
    }

    /**
     * Says how much health the selected opponent has left.
     */
    private String buildHealthSentence(Character opponent) {
        return opponent.getName() + " has " + opponent.getCurrentHealth() + " of " + opponent.getMaxHealth()
                + " HP left.";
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
            affectedText.append(LINE_END).append("  ").append(MemberLineBuilder.buildMemberLine(opponent));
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

    /**
     * Returns the cursor mark for the line of the index.
     */
    private String findMark(int index, int cursor) {
        if (index == cursor) {
            return CURSOR_MARK;
        }
        return NO_CURSOR_MARK;
    }
}
