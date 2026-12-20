package combat.turns;

// --- LIBS ---
import characters.Character;
import java.util.List;

/**
 * Decides what a combatant does on its turn. The combat does not know whether the
 * answer comes from the player choosing on screen or from an enemy choosing at
 * random.
 */
public interface ITurnChooser {
    /**
     * Returns the ability to use and the target.
     *
     * @param actor           who is acting
     * @param livingOpponents the opponents that are still alive, never empty; the
     *                        target must be one of them
     * @throws FightAbandonedException if the one who decides leaves the fight
     */
    TurnChoice chooseFor(Character actor, List<Character> livingOpponents);
}
