import characters.Character;
import characters.Dwarf;
import characters.Elf;
import characters.Human;
import characters.Wizard;
import combat.abilities.AbilityCatalog;
import combat.Combat;
import combat.sides.Side;
import combat.turns.AttackSpeedCalculator;
import combat.turns.RandomTurnChooser;
import java.util.ArrayList;
import java.util.List;

/** Checks the combat with the four real classes: their weapons, their abilities, and whole fights. */
class RealClassesCheck {
    // --- GLOBAL VARS ---
    private static final int FIGHTS_TO_PLAY = 200;
    private static final int TURN_LIMIT_PER_FIGHT = 1000;
    private static final List<Class<? extends Character>> AREA_ATTACKER_CLASSES = List.of(Dwarf.class, Wizard.class);

    // --- FUNCS ---
    /**
     * Runs all the checks of the real classes.
     */
    static void run() {
        checkEachClassHasItsWeaponAndAbility();
        checkWholeFightsEndWithOneSideDead();
    }

    // --- HELPER FUNCS ---
    /**
     * Checks that every class has a weapon, and that the catalog gives it the ability of its strategy.
     */
    private static void checkEachClassHasItsWeaponAndAbility() {
        List<Character> classes = createOneOfEachClass();

        for (Character combatant : classes) {
            boolean hasWeapon = combatant.getWeapon() != null;
            boolean isAreaAttacker = AbilityCatalog.getAbilitiesOf(combatant).get(0).targetsEveryone();

            CheckTools.check(combatant.getName() + " has a weapon", hasWeapon);
            CheckTools.check(combatant.getName() + " has damage", combatant.getWeapon().getBaseDamage() > 0);
            boolean hasAttackSpeed = AttackSpeedCalculator.calculateTotalAttackSpeed(combatant) > 0;
            CheckTools.check(combatant.getName() + " attack speed counts", hasAttackSpeed);
            boolean shouldBeArea = AREA_ATTACKER_CLASSES.contains(combatant.getClass());
            CheckTools.check(combatant.getName() + " area only for Dwarf and Wizard", isAreaAttacker == shouldBeArea);
        }
    }

    /**
     * Plays fights of mixed teams to the end, with the random chooser on both sides.
     */
    private static void checkWholeFightsEndWithOneSideDead() {
        int unfinishedFightCount = 0;
        int fightsWithoutWinnerCount = 0;

        for (int fight = 0; fight < FIGHTS_TO_PLAY; fight++) {
            Combat combat = new Combat(createOneOfEachClass(), createOneOfEachClass(), Side.PARTY,
                    new RandomTurnChooser(), new RandomTurnChooser());
            playUntilOverOrTurnLimit(combat);
            if (!combat.isOver()) {
                unfinishedFightCount++;
                continue;
            }
            if (combat.getWinningSide().isEmpty()) {
                fightsWithoutWinnerCount++;
            }
        }
        CheckTools.check("every real fight ends", unfinishedFightCount == 0);
        CheckTools.check("every real fight has a winner", fightsWithoutWinnerCount == 0);
    }

    /**
     * Plays turns until the fight is over, or until the turn limit is reached.
     */
    private static void playUntilOverOrTurnLimit(Combat combat) {
        for (int turnCount = 0; turnCount < TURN_LIMIT_PER_FIGHT; turnCount++) {
            if (combat.isOver()) {
                return;
            }
            combat.playNextTurn();
        }
    }

    /**
     * Creates one Human, one Elf, one Dwarf and one Wizard.
     */
    private static List<Character> createOneOfEachClass() {
        List<Character> classes = new ArrayList<>();
        classes.add(new Human("Human"));
        classes.add(new Elf("Elf"));
        classes.add(new Dwarf("Dwarf"));
        classes.add(new Wizard("Wizard"));
        return classes;
    }
}
