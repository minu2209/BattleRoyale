package combat.turns;

// --- LIBS ---
import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import combat.CombatProblemLog;
import java.util.List;
import java.util.Random;

/**
 * Chooses at random: one of the abilities of the actor and one of the living
 * opponents. It is the way the enemies choose.
 */
public class RandomTurnChooser implements ITurnChooser {
    // --- GLOBAL VARS ---
    private final Random random = new Random();

    // --- FUNCS ---
    /**
     * Returns a random ability of the actor aimed at a random living opponent.
     *
     * @throws IllegalArgumentException if the actor or the list of opponents is null or empty
     */
    @Override
    public TurnChoice chooseFor(Character actor, List<Character> livingOpponents) {
        if (actor == null) {
            throw CombatProblemLog.logRejectedArgument(RandomTurnChooser.class, "No actor was assigned to the chooser");
        }
        if (livingOpponents == null) {
            throw CombatProblemLog.logRejectedArgument(RandomTurnChooser.class,
                    "No opponents were assigned to the turn chooser");
        }
        if (livingOpponents.isEmpty()) {
            throw CombatProblemLog.logRejectedArgument(RandomTurnChooser.class, "The turn chooser has no opponents");
        }
        List<CombatAbility> abilities = AbilityCatalog.getAbilitiesOf(actor);
        CombatAbility randomAbility = abilities.get(this.random.nextInt(abilities.size()));
        Character randomTarget = livingOpponents.get(this.random.nextInt(livingOpponents.size()));
        return new TurnChoice(randomAbility, randomTarget);
    }
}
