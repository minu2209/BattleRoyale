package combat;

// --- LIBS ---
import characters.Character;

/**
 * Works out the total attack speed of a combatant, which decides its place in the
 * turn queue. It is the one place that knows how the speed of the combatant and
 * the speed of its weapon are joined. It has no instances: every function is
 * static.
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
     * Returns the speed of the combatant plus the attack speed of its weapon. The
     * sum is a placeholder decision, the doc leaves how they combine open.
     *
     * @throws IllegalArgumentException if the combatant is null
     */
    public static int calculateTotalAttackSpeed(Character combatant) {
        if (combatant == null) {
            throw CombatProblemLog.logRejectedArgument(AttackSpeedCalculator.class,
                    "No combatant was assigned to the attack speed calculator");
        }

        // TODO: getAttackSpeed is the getter of the weapon in the sandbox, use the real name of the weapon of the repository.
        int weaponAttackSpeed = combatant.getWeapon().getAttackSpeed();

        return combatant.getSpeed() + weaponAttackSpeed;
    }
}
