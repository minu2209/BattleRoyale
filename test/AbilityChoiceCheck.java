import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import combat.Combat;
import combat.sides.Side;
import combat.turns.ITurnChooser;
import combat.turns.RandomTurnChooser;
import combat.turns.TurnChoice;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Checks the choosers: the random one of the enemies, and what the combat does with a wrong choice. */
class AbilityChoiceCheck {
    // --- FUNCS ---
    /**
     * Runs all the checks of the choosers.
     */
    static void run() {
        checkRandomChooserGivesCatalogAbilitiesAndLivingTargets();
        checkWrongChoicesAreRefused();
    }

    // --- HELPER FUNCS ---
    /**
     * Checks that the random chooser gives the ability of the actor, and any of the living targets.
     */
    private static void checkRandomChooserGivesCatalogAbilitiesAndLivingTargets() {
        Character actor = CheckTools.fighter("Actor", 1);
        List<Character> opponents = List.of(CheckTools.fighter("One", 1), CheckTools.fighter("Two", 1));
        List<CombatAbility> catalogAbilities = AbilityCatalog.getAbilitiesOf(actor);
        ITurnChooser randomChooser = new RandomTurnChooser();
        Set<Character> usedTargets = new HashSet<>();
        int invalidChoiceCount = 0;

        for (int attempt = 0; attempt < 300; attempt++) {
            TurnChoice choice = randomChooser.chooseFor(actor, opponents);
            usedTargets.add(choice.target());
            if (!catalogAbilities.contains(choice.ability())) {
                invalidChoiceCount++;
            }
            if (!opponents.contains(choice.target())) {
                invalidChoiceCount++;
            }
        }
        CheckTools.check("random choices are valid", invalidChoiceCount == 0);
        CheckTools.check("random chooser reaches every opponent", usedTargets.size() == opponents.size());
    }

    /**
     * Checks that the combat refuses a chooser that gives nothing, no ability, or someone who is not an opponent.
     */
    private static void checkWrongChoicesAreRefused() {
        Character hero = new TestFighter("Hero", AbilityTools.STARTING_HEALTH, 0, 50, 1);
        Character enemy = new TestFighter("Enemy", AbilityTools.STARTING_HEALTH, 0, 1, 1);
        Character stranger = new TestFighter("Stranger", AbilityTools.STARTING_HEALTH, 0, 1, 1);
        CombatAbility singleAbility = AbilityTools.findAbility(false);

        checkChoiceIsRefused("no choice", hero, enemy, (actor, opponents) -> null);
        checkChoiceIsRefused("no ability", hero, enemy, (actor, opponents) -> new TurnChoice(null, enemy));
        checkChoiceIsRefused("target is an ally", hero, enemy, (actor, opponents) -> new TurnChoice(singleAbility, hero));
        checkChoiceIsRefused("target is a stranger", hero, enemy,
                (actor, opponents) -> new TurnChoice(singleAbility, stranger));
    }

    /**
     * Checks that playing a turn with this chooser throws IllegalArgumentException.
     */
    private static void checkChoiceIsRefused(String checkName, Character hero, Character enemy, ITurnChooser chooser) {
        Combat combat = new Combat(List.of(hero), List.of(enemy), Side.PARTY, chooser, chooser);

        CheckTools.checkThrows("refused: " + checkName, IllegalArgumentException.class, combat::playNextTurn);
    }
}
