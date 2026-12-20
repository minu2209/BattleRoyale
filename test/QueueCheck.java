import characters.Character;
import combat.sides.Side;
import combat.sides.StartingSidePicker;
import combat.turns.AttackSpeedCalculator;
import combat.turns.TurnQueue;
import java.util.List;

/** Checks the speed sum, the coin and the order and rotation of the turn queue. */
class QueueCheck {
    // --- GLOBAL VARS ---
    private static final int COIN_FLIPS_TO_CHECK = 200;

    // --- FUNCS ---
    /**
     * Runs all the checks of the speed sum, the coin and the turn queue.
     */
    static void run() {
        checkSpeedAndCoin();
        checkFirstOrder();
        checkStartingSideGoesFirst();
        checkRotationAndDeaths();
    }

    // --- HELPER FUNCS ---
    /** Two fighters of each side and the queue that orders them, the party starting. */
    private record FourFighterQueue(Character partyFast, Character partySlow, Character enemyFast,
            Character enemySlow, TurnQueue queue) {
    }

    /**
     * Creates the four fighters, with total speeds 20, 10, 15 and 5, and their queue.
     */
    private static FourFighterQueue createFourFighterQueue() {
        Character partyFast = CheckTools.fighter("PartyFast", 15);
        Character partySlow = CheckTools.fighter("PartySlow", 5);
        Character enemyFast = CheckTools.fighter("EnemyFast", 10);
        Character enemySlow = CheckTools.fighter("EnemySlow", 2);
        TurnQueue queue = new TurnQueue(List.of(partyFast, partySlow), List.of(enemyFast, enemySlow));

        return new FourFighterQueue(partyFast, partySlow, enemyFast, enemySlow, queue);
    }

    /**
     * Returns the names of the living combatants of the queue in the order they will act.
     */
    private static List<String> findUpcomingNames(TurnQueue queue) {
        return CheckTools.names(queue.getUpcomingLivingCombatants());
    }

    /**
     * Checks the speed of the combatant, the opposing side and that the coin gives both sides.
     */
    private static void checkSpeedAndCoin() {
        int totalSpeed = AttackSpeedCalculator.calculateTotalAttackSpeed(CheckTools.fighter("Sum", 10));
        boolean sawParty = false;
        boolean sawEnemies = false;

        for (int flip = 0; flip < COIN_FLIPS_TO_CHECK; flip++) {
            Side side = StartingSidePicker.pickByCoinFlip();

            sawParty |= side == Side.PARTY;
            sawEnemies |= side == Side.ENEMIES;
        }
        CheckTools.check("speed is the speed of the combatant", totalSpeed == 10);
        CheckTools.checkThrows("calculator refuses null", IllegalArgumentException.class,
                () -> AttackSpeedCalculator.calculateTotalAttackSpeed(null));
        CheckTools.check("party faces enemies", Side.PARTY.getOpposingSide() == Side.ENEMIES);
        CheckTools.check("enemies face party", Side.ENEMIES.getOpposingSide() == Side.PARTY);
        CheckTools.check("coin gives the party", sawParty);
        CheckTools.check("coin gives the enemies", sawEnemies);
    }

    /**
     * Checks the first order of the queue by speed, the ties and the wrong arguments.
     */
    private static void checkFirstOrder() {
        FourFighterQueue fighters = createFourFighterQueue();
        Character tiedParty = CheckTools.fighter("TiedParty", 10);
        Character tiedEnemy = CheckTools.fighter("TiedEnemy", 10);
        List<String> partyFirstInTie = findUpcomingNames(new TurnQueue(List.of(tiedParty), List.of(tiedEnemy)));
        List<String> enemyFirstInTie = findUpcomingNames(new TurnQueue(List.of(tiedEnemy), List.of(tiedParty)));

        CheckTools.check("order by speed", findUpcomingNames(fighters.queue())
                .equals(List.of("PartyFast", "EnemyFast", "PartySlow", "EnemySlow")));
        CheckTools.check("tie: party first", partyFirstInTie.equals(List.of("TiedParty", "TiedEnemy")));
        CheckTools.check("tie: enemies first", enemyFirstInTie.equals(List.of("TiedEnemy", "TiedParty")));
        CheckTools.checkThrows("queue refuses null lists", IllegalArgumentException.class,
                () -> new TurnQueue(null, List.of(tiedParty)));
        CheckTools.checkThrows("queue refuses empty starting side", IllegalArgumentException.class,
                () -> new TurnQueue(List.of(), List.of(tiedParty)));
        CheckTools.checkThrows("queue refuses null other side", IllegalArgumentException.class,
                () -> new TurnQueue(List.of(tiedParty), null));
    }

    /**
     * Checks that the fastest of the starting side goes first, even when the other
     * side has the fastest of all.
     */
    private static void checkStartingSideGoesFirst() {
        Character partyMiddle = CheckTools.fighter("PartyMiddle", 10);
        Character partySlowest = CheckTools.fighter("PartySlowest", 2);
        Character enemyFastest = CheckTools.fighter("EnemyFastest", 30);
        Character enemyMiddle = CheckTools.fighter("EnemyMiddle", 5);
        List<Character> party = List.of(partyMiddle, partySlowest);
        List<Character> enemies = List.of(enemyFastest, enemyMiddle);
        List<String> partyStarts = findUpcomingNames(new TurnQueue(party, enemies));
        List<String> enemiesStart = findUpcomingNames(new TurnQueue(enemies, party));

        CheckTools.check("party starts: its fastest goes first",
                partyStarts.equals(List.of("PartyMiddle", "EnemyFastest", "EnemyMiddle", "PartySlowest")));
        CheckTools.check("enemies start: their fastest goes first",
                enemiesStart.equals(List.of("EnemyFastest", "PartyMiddle", "EnemyMiddle", "PartySlowest")));
    }

    /**
     * Checks that who acts goes to the back, that the dead are dropped and that an
     * empty queue refuses.
     */
    private static void checkRotationAndDeaths() {
        FourFighterQueue fighters = createFourFighterQueue();
        TurnQueue queue = fighters.queue();

        Character first = queue.takeNextLivingActor();
        queue.sendToBack(first);
        CheckTools.check("took the fastest", first == fighters.partyFast());
        CheckTools.check("rotates to the back", findUpcomingNames(queue)
                .equals(List.of("EnemyFast", "PartySlow", "EnemySlow", "PartyFast")));

        fighters.enemyFast().receivePureDamage(1000);
        CheckTools.check("dead hidden", findUpcomingNames(queue).equals(List.of("PartySlow", "EnemySlow", "PartyFast")));
        CheckTools.check("dead skipped", queue.takeNextLivingActor() == fighters.partySlow());

        Character slowest = queue.takeNextLivingActor();
        slowest.receivePureDamage(1000);
        queue.sendToBack(slowest);
        CheckTools.check("dead not sent back", findUpcomingNames(queue).equals(List.of("PartyFast")));

        Character last = queue.takeNextLivingActor();
        last.receivePureDamage(1000);
        CheckTools.checkThrows("all dead refuses", IllegalStateException.class,
                queue::takeNextLivingActor);
        CheckTools.checkThrows("send null refused", IllegalArgumentException.class,
                () -> queue.sendToBack(null));
    }
}
