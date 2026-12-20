import characters.attacks.AttackStrategy;
import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import combat.Combat;
import combat.sides.Side;
import combat.turns.ITurnChooser;
import combat.turns.RandomTurnChooser;
import combat.turns.TurnChoice;
import combat.turns.TurnOutcome;
import combat.turns.TurnResult;
import java.util.ArrayList;
import java.util.List;

/** Checks whole turns: attacking, stuns, who wins, and who the turn chooser is shown. */
class CombatFlowCheck {
    // --- FUNCS ---
    /**
     * Runs all the checks of whole turns.
     */
    static void run() {
        checkPartyWins();
        checkEnemiesWin();
        checkStun();
        checkBothDie();
        checkChooserSeesLivingOpponents();
    }

    // --- HELPER FUNCS ---
    /**
     * Checks attacking, rotation, the party winning, and that no turn is allowed after the fight ends.
     */
    private static void checkPartyWins() {
        TestFighter hero = new TestFighter("Hero", 100, 0, 10, 60);
        TestFighter rat = new TestFighter("Rat", 100, 0, 1, 5);
        Combat combat = new Combat(List.of(hero), List.of(rat), Side.PARTY,
                new RandomTurnChooser(), new RandomTurnChooser());

        CheckTools.check("not over at start", !combat.isOver());
        CheckTools.check("no winner at start", combat.getWinningSide().isEmpty());
        TurnResult first = combat.playNextTurn();

        CheckTools.check("first turn is the hero", first.actor() == hero);
        CheckTools.check("first turn is an attack", first.outcome() == TurnOutcome.ATTACKED);
        CheckTools.check("fight goes on after the first turn", !combat.isOver());
        CheckTools.check("second turn rat", combat.playNextTurn().actor() == rat);
        TurnResult third = combat.playNextTurn();
        CheckTools.check("third turn is the hero", third.actor() == hero);
        CheckTools.check("fight is over", combat.isOver());
        CheckTools.check("party won", combat.getWinningSide().get() == Side.PARTY);
        CheckTools.check("rat is dead", !rat.isAlive());
        CheckTools.checkThrows("turn after over refused", IllegalStateException.class,
                combat::playNextTurn);
    }

    /**
     * Checks that the enemies win when the whole party falls.
     */
    private static void checkEnemiesWin() {
        TestFighter weak = new TestFighter("Weak", 10, 0, 1, 1);
        TestFighter brute = new TestFighter("Brute", 100, 0, 9, 50);
        Combat combat = new Combat(List.of(weak), List.of(brute), Side.ENEMIES,
                new RandomTurnChooser(), new RandomTurnChooser());

        combat.playNextTurn();
        CheckTools.check("fight is over", combat.isOver());
        CheckTools.check("enemies win", combat.getWinningSide().get() == Side.ENEMIES);
    }

    /**
     * Checks that a stunned fighter loses the turn once and then acts again.
     */
    private static void checkStun() {
        TestFighter stunned = new TestFighter("StunnedFighter", 100, 0, 10, 1);
        TestFighter other = new TestFighter("OtherFighter", 100, 0, 5, 1);
        Combat combat = new Combat(List.of(stunned), List.of(other), Side.PARTY,
                new RandomTurnChooser(), new RandomTurnChooser());

        stunned.stun();
        TurnResult lostTurn = combat.playNextTurn();
        CheckTools.check("stunned is the one that acts", lostTurn.actor() == stunned);
        CheckTools.check("stunned loses turn", lostTurn.outcome() == TurnOutcome.LOST_TURN);
        CheckTools.check("nobody was hurt", other.getCurrentHealth() == 100);
        CheckTools.check("stun consumed", stunned.canAct());
        combat.playNextTurn();
        TurnResult actsAgain = combat.playNextTurn();
        CheckTools.check("stunned acts again", actsAgain.actor() == stunned);
        CheckTools.check("and attacks", actsAgain.outcome() == TurnOutcome.ATTACKED);
        CheckTools.check("the other one is hurt", other.getCurrentHealth() < 100);
    }

    /**
     * Checks that the party loses when both sides die in the same turn.
     */
    private static void checkBothDie() {
        AttackStrategy mutualKillAttack = new MutualKillAttack();
        TestFighter bomber = new TestFighter("Bomber", 5, 0, 10, 1);
        TestFighter victim = new TestFighter("Victim", 5, 0, 1, 1);
        CombatAbility mutualKillAbility = new CombatAbility("Mutual kill", "test", false, mutualKillAttack);
        ITurnChooser mutualKillChooser = (actor, opponents) -> new TurnChoice(mutualKillAbility, opponents.get(0));
        Combat combat = new Combat(List.of(bomber), List.of(victim), Side.PARTY, mutualKillChooser, mutualKillChooser);

        combat.playNextTurn();
        CheckTools.check("both dead: fight is over", combat.isOver());
        CheckTools.check("both dead: enemies win", combat.getWinningSide().get() == Side.ENEMIES);
    }

    /**
     * Checks that the turn chooser is only shown the living opponents of the actor.
     */
    private static void checkChooserSeesLivingOpponents() {
        List<List<String>> opponentNamesSeenByPicker = new ArrayList<>();
        ITurnChooser recordingChooser = (actor, opponents) -> {
            opponentNamesSeenByPicker.add(CheckTools.names(opponents));
            return new TurnChoice(AbilityCatalog.getAbilitiesOf(actor).get(0), opponents.get(0));
        };
        Character partyFirst = CheckTools.fighter("PartyFirst", 30);
        Character partySecond = CheckTools.fighter("PartySecond", 20);
        Character enemyAlive = CheckTools.fighter("EnemyAlive", 10);
        Character enemyDead = CheckTools.fighter("EnemyDead", 5);
        enemyDead.receivePureDamage(1000);
        List<Character> party = List.of(partyFirst, partySecond);
        List<Character> enemies = List.of(enemyAlive, enemyDead);
        Combat combat = new Combat(party, enemies, Side.PARTY, recordingChooser, recordingChooser);

        combat.playNextTurn();
        combat.playNextTurn();
        List<String> firstSeen = opponentNamesSeenByPicker.get(0);
        List<String> secondSeen = opponentNamesSeenByPicker.get(1);

        CheckTools.check("chooser sees living opponents", firstSeen.equals(List.of("EnemyAlive")));
        CheckTools.check("chooser sees living opponents again", secondSeen.equals(List.of("EnemyAlive")));
        combat.playNextTurn();
        List<String> seenByEnemy = opponentNamesSeenByPicker.get(2);

        CheckTools.check("enemy actor sees party", seenByEnemy.equals(List.of("PartyFirst", "PartySecond")));
    }
}
