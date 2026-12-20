package combat.turns;

// --- LIBS ---
import characters.Character;
import combat.abilities.CombatAbility;

/**
 * What a combatant decided to do on its turn: the ability to use and the
 * opponent it aims at. An area ability hits every opponent, so there the target
 * is only the one that was selected when the ability was chosen.
 */
public record TurnChoice(CombatAbility ability, Character target) {
}
