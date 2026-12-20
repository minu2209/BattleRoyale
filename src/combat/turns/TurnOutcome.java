package combat.turns;

/**
 * What a combatant did when its turn came.
 */
public enum TurnOutcome {
    ATTACKED, // it used its attack on its targets
    LOST_TURN // it could not act (it was stunned), so nothing happened
}
