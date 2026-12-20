import characters.Character;
import characters.Dwarf;
import characters.Elf;
import characters.Human;
import characters.Wizard;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import combat.Combat;
import combat.sides.Side;
import combat.turns.ITurnChooser;
import combat.turns.TurnChoice;
import java.util.ArrayList;
import java.util.List;

/** Checks the abilities: the catalog, single and area hits, and who chooses for each side. */
class AbilityCheck {
    // --- GLOBAL VARS ---
    private static final int HEALTH_AFTER_ONE_HIT = AbilityTools.STARTING_HEALTH - AbilityTools.HIT_DAMAGE;

    // --- FUNCS ---
    /**
     * Runs all the checks of the abilities.
     */
    static void run() {
        checkCatalogGivesTheAttackOfEachClass();
        checkTargetSelectionAndRefusals();
        checkSingleAbilityHitsOnlyTheChosenOne();
        checkAreaAbilityHitsEveryLivingOpponent();
        checkEachSideUsesItsOwnChooser();
        AbilityChoiceCheck.run();
    }

    // --- HELPER FUNCS ---
    /**
     * Checks the catalog: one ability per class, built from the attack strategy of the
     * class, with the area one for the Dwarf and the Wizard.
     */
    private static void checkCatalogGivesTheAttackOfEachClass() {
        List<Character> singleAttackers = List.of(new Human("Human"), new Elf("Elf"));
        List<Character> areaAttackers = List.of(new Dwarf("Dwarf"), new Wizard("Wizard"));

        for (Character combatant : singleAttackers) {
            List<CombatAbility> abilities = AbilityCatalog.getAbilitiesOf(combatant);
            CheckTools.check(combatant.getName() + " has one ability", abilities.size() == 1);
            CheckTools.check(combatant.getName() + " hits one opponent", !abilities.get(0).targetsEveryone());
            CheckTools.check(combatant.getName() + " uses its own attack",
                    abilities.get(0).attackStrategy() == combatant.getAttackStrategy());
            CheckTools.check(combatant.getName() + " has a text", !abilities.get(0).description().isBlank());
        }
        for (Character combatant : areaAttackers) {
            List<CombatAbility> abilities = AbilityCatalog.getAbilitiesOf(combatant);
            CheckTools.check(combatant.getName() + " has one area ability", abilities.get(0).targetsEveryone());
            CheckTools.check(combatant.getName() + " uses its own area attack",
                    abilities.get(0).attackStrategy() == combatant.getAttackStrategy());
        }
    }

    /**
     * Checks when the player has to select an opponent, and that the catalog refuses what it cannot answer.
     */
    private static void checkTargetSelectionAndRefusals() {
        CombatAbility single = AbilityTools.findAbility(false);
        CombatAbility area = AbilityTools.findAbility(true);
        Character withoutAttack = new TestFighter("Without attack", 100, 0, 1, 10, null);

        CheckTools.check("single needs an opponent", AbilityCatalog.needsTargetSelection(List.of(single)));
        CheckTools.check("area does not", !AbilityCatalog.needsTargetSelection(List.of(area)));
        CheckTools.check("one single among area needs one", AbilityCatalog.needsTargetSelection(List.of(area, single)));
        CheckTools.checkThrows("catalog refuses null", IllegalArgumentException.class,
                () -> AbilityCatalog.getAbilitiesOf(null));
        CheckTools.checkThrows("catalog refuses no attack", IllegalArgumentException.class,
                () -> AbilityCatalog.getAbilitiesOf(withoutAttack));
    }

    /**
     * Checks that a single ability hurts only the opponent that was chosen.
     */
    private static void checkSingleAbilityHitsOnlyTheChosenOne() {
        List<Character> enemies = AbilityTools.playOneHeroTurn(AbilityTools.findAbility(false), 1);

        CheckTools.check("first enemy untouched", enemies.get(0).getCurrentHealth() == AbilityTools.STARTING_HEALTH);
        CheckTools.check("chosen enemy hurt", enemies.get(1).getCurrentHealth() == HEALTH_AFTER_ONE_HIT);
        CheckTools.check("third enemy untouched", enemies.get(2).getCurrentHealth() == AbilityTools.STARTING_HEALTH);
    }

    /**
     * Checks that an area ability hurts every living opponent and skips the dead ones.
     */
    private static void checkAreaAbilityHitsEveryLivingOpponent() {
        List<Character> enemies = AbilityTools.playOneHeroTurn(AbilityTools.findAbility(true), 2);
        for (Character enemy : enemies) {
            CheckTools.check(enemy.getName() + " hurt by area", enemy.getCurrentHealth() == HEALTH_AFTER_ONE_HIT);
        }

        Character hero = new TestFighter("Hero", AbilityTools.STARTING_HEALTH, 0, 50, AbilityTools.HIT_DAMAGE);
        Character deadEnemy = new TestFighter("Dead", 1, 0, 1, AbilityTools.HIT_DAMAGE);
        Character livingEnemy = new TestFighter("Living", AbilityTools.STARTING_HEALTH, 0, 1, AbilityTools.HIT_DAMAGE);
        deadEnemy.receivePureDamage(1000);
        ITurnChooser areaChooser = (actor, opponents) -> new TurnChoice(AbilityTools.findAbility(true), opponents.get(0));
        new Combat(List.of(hero), List.of(deadEnemy, livingEnemy), Side.PARTY, areaChooser, areaChooser).playNextTurn();

        CheckTools.check("living enemy hurt", livingEnemy.getCurrentHealth() == HEALTH_AFTER_ONE_HIT);
        CheckTools.check("dead enemy not hit again", deadEnemy.getCurrentHealth() == 0);
    }

    /**
     * Checks the party chooser is asked for the party members and the enemy chooser for the enemies.
     */
    private static void checkEachSideUsesItsOwnChooser() {
        List<String> askedByPartyChooser = new ArrayList<>();
        List<String> askedByEnemyChooser = new ArrayList<>();
        Character hero = new TestFighter("Hero", AbilityTools.STARTING_HEALTH, 0, 50, 1);
        Character enemy = new TestFighter("Enemy", AbilityTools.STARTING_HEALTH, 0, 1, 1);
        ITurnChooser partyChooser = (actor, opponents) -> {
            askedByPartyChooser.add(actor.getName());
            return new TurnChoice(AbilityTools.findAbility(false), opponents.get(0));
        };
        ITurnChooser enemyChooser = (actor, opponents) -> {
            askedByEnemyChooser.add(actor.getName());
            return new TurnChoice(AbilityTools.findAbility(false), opponents.get(0));
        };
        Combat combat = new Combat(List.of(hero), List.of(enemy), Side.PARTY, partyChooser, enemyChooser);

        combat.playNextTurn();
        combat.playNextTurn();
        CheckTools.check("party chooser asked for the hero", askedByPartyChooser.equals(List.of("Hero")));
        CheckTools.check("enemy chooser asked for the enemy", askedByEnemyChooser.equals(List.of("Enemy")));
    }

}
