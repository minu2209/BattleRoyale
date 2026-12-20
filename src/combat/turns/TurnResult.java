package combat.turns;

// --- LIBS ---
import characters.Character;

/**
 * What happened in one turn: who acted, whether it attacked or lost the turn,
 * and the text that describes it. The screen reads it and decides how to show it,
 * the combat never prints anything.
 */
public record TurnResult(Character actor, TurnOutcome outcome, String description) {
}
