import characters.attacks.AreaAttack;
import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import combat.Combat;
import combat.sides.Side;
import combat.turns.ITurnChooser;
import combat.turns.RandomTurnChooser;
import combat.turns.TurnChoice;
import java.util.ArrayList;
import java.util.List;

/** Helpers of the ability checks: looking an ability up and playing the first turn of a hero against three enemies. */
class AbilityTools {
    // --- GLOBAL VARS ---
    static final int HIT_DAMAGE = 10;
    static final int STARTING_HEALTH = 100;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private AbilityTools() {
    }

    // --- FUNCS ---
    /**
     * Returns the ability the catalog gives to a fighter with an area attack, or to one
     * with a single attack.
     */
    static CombatAbility findAbility(boolean targetsEveryone) {
        Character combatant = CheckTools.fighter("Anyone", 1);
        if (targetsEveryone) {
            combatant = new TestFighter("Anyone", 100, 0, 1, 10, new AreaAttack());
        }
        return AbilityCatalog.getAbilitiesOf(combatant).get(0);
    }

    /**
     * Creates a fight of one hero against three enemies in which the hero chooses the given
     * ability and the opponent at the given index. The hero is the fastest, so it acts first.
     */
    static List<Character> playOneHeroTurn(CombatAbility ability, int targetIndex) {
        Character hero = new TestFighter("Hero", STARTING_HEALTH, 0, 50, HIT_DAMAGE);
        List<Character> enemies = new ArrayList<>();
        for (String enemyName : List.of("Enemy A", "Enemy B", "Enemy C")) {
            enemies.add(new TestFighter(enemyName, STARTING_HEALTH, 0, 1, HIT_DAMAGE));
        }
        ITurnChooser heroChooser = (actor, opponents) -> new TurnChoice(ability, opponents.get(targetIndex));
        Combat combat = new Combat(List.of(hero), enemies, Side.PARTY, heroChooser, new RandomTurnChooser());

        combat.playNextTurn();
        return enemies;
    }
}
