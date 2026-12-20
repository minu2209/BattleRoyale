package combat.turns;

// --- LIBS ---
import characters.Character;
import combat.CombatArgumentValidator;
import combat.CombatProblemLog;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * The list of whose turn it is, with both sides in it. It starts ordered by total
 * attack speed, the fastest first, and the member of the starting side with the
 * highest speed goes first of all. Whoever takes a turn goes back to the end of
 * the list, so the order of the first round repeats round after round. A
 * combatant that died is dropped when its turn comes. It knows nothing about
 * attacks or damage, only about who is next.
 */
public class TurnQueue {
    // --- GLOBAL VARS ---
    private final Deque<Character> waitingCombatants = new ArrayDeque<>();

    // --- CONSTRUCTORS ---
    /**
     * Builds the first order. When two combatants have the same total attack speed,
     * the one of the starting side goes first.
     *
     * @throws IllegalArgumentException if a list is null, or the list of the
     *                                  starting side is empty or has a null
     */
    public TurnQueue(List<Character> startingSideMembers, List<Character> otherSideMembers) {
        CombatArgumentValidator.validateTurnQueueArguments(startingSideMembers, otherSideMembers);

        List<Character> orderedCombatants = new ArrayList<>(startingSideMembers);
        orderedCombatants.addAll(otherSideMembers);

        // The sort is stable: combatants with the same speed keep the order they were added in, the starting side first.
        Comparator<Character> slowestFirst = Comparator.comparingInt(AttackSpeedCalculator::calculateTotalAttackSpeed);
        orderedCombatants.sort(slowestFirst.reversed());

        moveFastestMemberOfSideToFront(orderedCombatants, startingSideMembers);
        this.waitingCombatants.addAll(orderedCombatants);
    }

    // --- FUNCS ---
    /**
     * Takes the combatant whose turn it is and removes it from the front of the
     * list. The ones found dead on the way are dropped. The caller puts the
     * combatant back with sendToBack when its turn is over.
     *
     * @throws IllegalStateException if no living combatant is left
     */
    public Character takeNextLivingActor() {
        while (!this.waitingCombatants.isEmpty()) {
            Character combatant = this.waitingCombatants.pollFirst();

            if (combatant.isAlive()) {
                return combatant;
            }
        }
        throw CombatProblemLog.logRefusedAction(TurnQueue.class, "No living combatant is left in the turn queue");
    }

    /**
     * Puts a combatant at the end of the list, so it acts again after everyone
     * else. A combatant that died is not put back.
     *
     * @throws IllegalArgumentException if the combatant is null
     */
    public void sendToBack(Character combatant) {
        if (combatant == null) {
            throw CombatProblemLog.logRejectedArgument(TurnQueue.class, "No combatant was assigned to send to the back");
        }
        if (!combatant.isAlive()) {
            return;
        }
        this.waitingCombatants.addLast(combatant);
    }

    // --- HELPER FUNCS ---
    /**
     * Moves the first member of the given side that appears in the list to the
     * front. Because the list is ordered by speed, that member is the fastest of
     * its side.
     */
    private void moveFastestMemberOfSideToFront(List<Character> orderedCombatants, List<Character> sideMembers) {
        for (Character combatant : orderedCombatants) {
            boolean isMemberOfSide = sideMembers.contains(combatant);

            if (isMemberOfSide) {
                orderedCombatants.remove(combatant);
                orderedCombatants.add(0, combatant);
                return;
            }
        }
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the combatants that are still alive in the order they will act, the
     * one whose turn is next first. The list is a copy, so it can be shown on
     * screen without changing the queue.
     */
    public List<Character> getUpcomingLivingCombatants() {
        List<Character> upcomingCombatants = new ArrayList<>();

        for (Character combatant : this.waitingCombatants) {
            if (combatant.isAlive()) {
                upcomingCombatants.add(combatant);
            }
        }
        return upcomingCombatants;
    }
}
