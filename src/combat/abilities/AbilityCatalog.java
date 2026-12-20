package combat.abilities;

// --- LIBS ---
import characters.attacks.AreaAttack;
import characters.attacks.AttackStrategy;
import characters.Character;
import combat.CombatProblemLog;
import java.util.List;

/**
 * Says which abilities a combatant can choose from. It is the one place that
 * knows the list, so the real abilities of each class (6 per class in the design
 * doc) only have to be changed here. For now every combatant has one ability:
 * the attack strategy its class was created with. A class with an area attack
 * (the Dwarf, the Wizard) hits every opponent, and any other hits the chosen
 * one. It has no instances: every function is static.
 */
public final class AbilityCatalog {
    // --- GLOBAL VARS ---
    // TODO: the names and texts are placeholders, choose them yourself.
    private static final String SINGLE_ATTACK_NAME = "Attack";
    private static final String SINGLE_ATTACK_TEXT = "Hits the chosen enemy.";
    private static final String AREA_ATTACK_NAME = "Area attack";
    private static final String AREA_ATTACK_TEXT = "AREA: hits every enemy.";

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private AbilityCatalog() {
    }

    // --- FUNCS ---
    /**
     * Returns the abilities the combatant can choose from, in the order of the menu.
     *
     * @throws IllegalArgumentException if the combatant is null or has no attack strategy
     */
    public static List<CombatAbility> getAbilitiesOf(Character combatant) {
        if (combatant == null) {
            throw CombatProblemLog.logRejectedArgument(AbilityCatalog.class, "No combatant was assigned to the catalog");
        }
        AttackStrategy ownAttack = combatant.getAttackStrategy();
        if (ownAttack == null) {
            throw CombatProblemLog.logRejectedArgument(AbilityCatalog.class,
                    combatant.getName() + " has no attack strategy");
        }
        if (ownAttack instanceof AreaAttack) {
            return List.of(new CombatAbility(AREA_ATTACK_NAME, AREA_ATTACK_TEXT, true, ownAttack));
        }
        return List.of(new CombatAbility(SINGLE_ATTACK_NAME, SINGLE_ATTACK_TEXT, false, ownAttack));
    }

    /**
     * Says whether the player has to select an opponent before using one of the
     * abilities: only when at least one of them hits a single opponent. If all hit
     * everyone, the opponent would change nothing.
     */
    public static boolean needsTargetSelection(List<CombatAbility> abilities) {
        return abilities.stream().anyMatch(ability -> !ability.targetsEveryone());
    }
}
