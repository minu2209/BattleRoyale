package combat.abilities;

// --- LIBS ---
import characters.Character;
import combat.turns.TurnChoice;
import java.util.List;

/**
 * Makes a combatant use the ability it chose: an area ability hits every living
 * opponent and any other hits only the chosen target. It has no instances: every
 * function is static.
 */
public final class AbilityUser {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private AbilityUser() {
    }

    // --- FUNCS ---
    /**
     * Uses the chosen ability and returns the text that tells what happened.
     */
    public static String useAbility(Character actor, TurnChoice choice, List<Character> livingOpponents) {
        List<Character> targets = List.of(choice.target());
        if (choice.ability().targetsEveryone()) {
            targets = livingOpponents;
        }
        return choice.ability().attackStrategy().executeAttack(actor, targets);
    }
}
