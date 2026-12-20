package combat;

// --- LIBS ---
import characters.Character;
import combat.sides.Side;
import combat.turns.ITurnChooser;
import combat.turns.TurnChoice;
import combat.turns.TurnQueue;
import java.util.List;

/**
 * Checks the arguments of the combat classes. Each wrong one is written to the
 * combat log before the exception is thrown. It has no instances: every function
 * is static.
 */
public final class CombatArgumentValidator {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private CombatArgumentValidator() {
    }

    // --- FUNCS ---
    /**
     * @throws IllegalArgumentException if a side has no members, a null member or
     *                                  no living member, or the starting side or
     *                                  a turn chooser is null
     */
    public static void validateCombatArguments(List<Character> party, List<Character> enemies, Side startingSide,
            ITurnChooser partyChooser, ITurnChooser enemyChooser) {
        validateSideMembers(party, "party");
        validateSideMembers(enemies, "enemies");
        if (startingSide == null) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "No starting side was assigned to the combat");
        }
        if (partyChooser == null) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "No turn chooser was assigned to the party");
        }
        if (enemyChooser == null) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "No turn chooser was assigned to the enemies");
        }
    }

    /**
     * @throws IllegalArgumentException if the choice, its ability or its target is
     *                                  null, or the target is not one of the living opponents
     */
    public static void validateTurnChoice(TurnChoice choice, List<Character> livingOpponents) {
        if (choice == null) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "A turn chooser gave no choice");
        }
        if (choice.ability() == null) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "A turn chooser gave no ability");
        }
        if (!livingOpponents.contains(choice.target())) {
            throw CombatProblemLog.logRejectedArgument(Combat.class,
                    "A turn chooser aimed at someone who is not a living opponent");
        }
    }

    /**
     * @throws IllegalArgumentException if a list is null or the list of the
     *                                  starting side is empty or has a null
     */
    public static void validateTurnQueueArguments(List<Character> startingSideMembers, List<Character> otherSideMembers) {
        validateSideMembers(startingSideMembers, "starting side");
        if (otherSideMembers == null) {
            throw CombatProblemLog.logRejectedArgument(TurnQueue.class,
                    "No members of the other side were assigned to the turn queue");
        }
    }

    // --- HELPER FUNCS ---
    /**
     * A side needs at least one member, none of them null, and at least one alive.
     */
    private static void validateSideMembers(List<Character> members, String sideName) {
        if (members == null) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "No members were assigned to the " + sideName);
        }
        if (members.isEmpty()) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "The " + sideName + " has no members");
        }

        boolean hasLivingMember = false;
        for (Character member : members) {
            if (member == null) {
                throw CombatProblemLog.logRejectedArgument(Combat.class, "The " + sideName + " has a null member");
            }
            if (member.isAlive()) {
                hasLivingMember = true;
            }
        }
        if (!hasLivingMember) {
            throw CombatProblemLog.logRejectedArgument(Combat.class, "The " + sideName + " has no living member");
        }
    }
}
