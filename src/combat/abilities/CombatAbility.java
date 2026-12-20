package combat.abilities;

// --- LIBS ---
import characters.attacks.AttackStrategy;

/**
 * One thing a combatant can do on its turn. It has the name and the text shown in
 * the menu, whether it hits every opponent (an area ability) or only the chosen
 * one, and the attack strategy that does the damage. It only describes the
 * ability: the combat is the one that uses it.
 */
public record CombatAbility(String name, String description, boolean targetsEveryone, AttackStrategy attackStrategy) {
}
