package combat.turns;

// --- LIBS ---
import characters.Character;
import combat.CombatProblemLog;

/**
 * Works out the attack speed of a combatant, which decides its place in the turn
 * queue. It is the one place that knows where the number comes from: today only
 * the speed of the combatant counts, because a weapon has no speed of its own. It
 * has no instances: every function is static.
 */
public final class AttackSpeedCalculator {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private AttackSpeedCalculator() {
    }

    // --- FUNCS ---
    /**
     * Returns the speed of the combatant, the same number the console match uses
     * to order its turns.
     *
     * @throws IllegalArgumentException if the combatant is null
     */
    public static int calculateTotalAttackSpeed(Character combatant) {
        if (combatant == null) {
            throw CombatProblemLog.logRejectedArgument(AttackSpeedCalculator.class,
                    "No combatant was assigned to the attack speed calculator");
        }

        return combatant.getSpeed();
    }
}
