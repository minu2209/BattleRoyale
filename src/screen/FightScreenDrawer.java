package screen;

// --- LIBS ---
import characters.Character;
import combat.Combat;
import combat.sides.Side;
import combat.turns.TurnResult;
import java.util.List;

/**
 * Builds the text of the fight screens: the health and state of everyone, whose
 * turn is next, what just happened and what key does what. It only reads the
 * combat, it never changes it, and it builds text without printing it.
 */
public class FightScreenDrawer {
    // --- GLOBAL VARS ---
    private static final String LINE_END = ScreenSettings.LINE_BREAK;
    private static final String TURN_PROMPT = "Any key: go on.   Q: quit the game.";
    private static final String LEAVE_PROMPT = "Any key: continue.   Q: quit the game.";
    private static final String VICTORY_TEXT = "Victory! The whole enemy group has fallen.";
    private static final String DEFEAT_TEXT = "Defeat... the whole party has fallen. The game is lost.";
    private static final String ORDER_SEPARATOR = " > ";
    private final TextPainter textPainter;

    // --- CONSTRUCTORS ---
    /**
     * Creates a drawer whose screens are painted with the painter.
     */
    public FightScreenDrawer(TextPainter textPainter) {
        this.textPainter = textPainter;
    }

    // --- FUNCS ---
    /**
     * Returns the screen shown when the fight starts, with the result of the coin
     * flip and before any turn is played.
     */
    public String buildOpeningScreen(Combat combat, Side startingSide) {
        String headline = "Enemies in sight! The coin says: " + startingSide + " go first.";

        return buildScreen(headline, combat, "The fight begins.", TURN_PROMPT);
    }

    /**
     * Returns the screen shown after a turn: what the actor did, and when the
     * fight is over, who won.
     */
    public String buildTurnScreen(Combat combat, int turnNumber, TurnResult turnResult) {
        String headline = "Turn " + turnNumber;
        String actorName = turnResult.actor().getName();
        String eventText = actorName + ": " + turnResult.description();

        if (!combat.isOver()) {
            return buildScreen(headline, combat, eventText, TURN_PROMPT);
        }
        return buildScreen(headline, combat, eventText + LINE_END + findVerdictText(combat), LEAVE_PROMPT);
    }

    // --- HELPER FUNCS ---
    /**
     * Joins the headline, both sides, the next actor, what happened and the prompt into one screen.
     */
    private String buildScreen(String headline, Combat combat, String eventText, String promptText) {
        StringBuilder screen = new StringBuilder();

        screen.append("=== FIGHT ===   ").append(headline).append(LINE_END).append(LINE_END);
        screen.append(buildSideBlock("Party:", combat.getParty()));
        screen.append(buildSideBlock("Enemies:", combat.getEnemies()));
        screen.append(buildNextActorLine(combat)).append(LINE_END).append(LINE_END);
        screen.append(eventText).append(LINE_END).append(LINE_END);
        screen.append(promptText).append(LINE_END);
        return screen.toString();
    }

    /**
     * Returns the title of a side and one line for each of its members, dead ones included.
     */
    private String buildSideBlock(String title, List<Character> members) {
        StringBuilder block = new StringBuilder(title).append(LINE_END);

        for (Character member : members) {
            block.append("  ").append(MemberLineBuilder.buildMemberLine(member, this.textPainter)).append(LINE_END);
        }
        return block.append(LINE_END).toString();
    }

    /**
     * Shows who acts next and the order of the ones after, or nothing to wait for
     * when the fight is over.
     */
    private String buildNextActorLine(Combat combat) {
        if (combat.isOver()) {
            return "The fight is over.";
        }

        StringBuilder orderText = new StringBuilder();
        for (Character combatant : combat.getUpcomingActors()) {
            orderText.append(combatant.getName()).append(ORDER_SEPARATOR);
        }
        orderText.setLength(orderText.length() - ORDER_SEPARATOR.length());
        String nextActorName = combat.getUpcomingActors().get(0).getName();

        return "Next to act: " + nextActorName + "   (order: " + orderText + ")";
    }

    /**
     * Returns the victory or defeat text. Only valid once the fight is over.
     */
    private String findVerdictText(Combat combat) {
        Side winningSide = combat.getWinningSide().orElseThrow();

        if (winningSide == Side.PARTY) {
            return VICTORY_TEXT;
        }
        return DEFEAT_TEXT;
    }
}
