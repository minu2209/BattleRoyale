import characters.Character;
import encounter.EncounterResult;
import encounter.FightSession;
import enemy.EnemyGroup;
import input.KeyReader;
import java.io.ByteArrayInputStream;
import java.util.List;
import map.GridPosition;
import screen.FightScreenDrawer;
import screen.TerminalScreen;
import screen.TextPainter;

/** Checks the fight on the screen with a made-up keyboard: who wins, what it prints and what Q does. */
class FightSessionCheck {
    // --- FUNCS ---
    /**
     * Runs all the checks of the fight session.
     */
    static void run() {
        checkStrongPartyWins();
        checkWeakPartyLoses();
        checkQuitAtTheStart();
        checkKeyboardEndingInTheMiddle();
        checkPartyKeepsItsHealthBetweenFights();
    }

    // --- HELPER FUNCS ---
    /**
     * Creates a group of two enemies that stands on the position (5, 5).
     */
    private static EnemyGroup createEnemyGroup() {
        return new EnemyGroup(new GridPosition(5, 5), List.of(CheckTools.fighter("Enemy A", 5),
                CheckTools.fighter("Enemy B", 4)));
    }

    /**
     * Creates a fight session whose keyboard types the given keys, in plain mode.
     */
    private static FightSession createSession(List<Character> party, String typedKeys) {
        KeyReader keyReader = new KeyReader(new ByteArrayInputStream(typedKeys.getBytes()));

        FightScreenDrawer plainDrawer = new FightScreenDrawer(new TextPainter(false));

        return new FightSession(party, keyReader, plainDrawer, new TerminalScreen(false));
    }

    /** A party that kills anything in one hit and can not be killed. */
    private static List<Character> createStrongParty() {
        Character fasterMember = new TestFighter("Strong 1", 100000, 0, 20, 1000);
        Character slowerMember = new TestFighter("Strong 2", 100000, 0, 19, 1000);

        return List.of(fasterMember, slowerMember);
    }

    /** A party that dies in one hit and can not hurt anyone. */
    private static List<Character> createWeakParty() {
        return List.of(new TestFighter("Weak 1", 1, 0, 20, 0), new TestFighter("Weak 2", 1, 0, 19, 0));
    }

    /** What a played fight gave back: how it ended and everything it printed. */
    private record PlayedFight(EncounterResult result, String printed) {
    }

    /**
     * Plays a whole fight of the party against the group with the typed keys, and
     * gives back how it ended and what it printed.
     */
    private static PlayedFight playFight(List<Character> party, EnemyGroup enemyGroup, String typedKeys) {
        FightSession session = createSession(party, typedKeys);
        EncounterResult[] result = new EncounterResult[1];
        String printed = OutputCapture.captureOutputOf(() -> result[0] = session.fightAgainst(enemyGroup));

        return new PlayedFight(result[0], printed);
    }

    /**
     * Checks that a party that kills in one hit wins, and what the screens print.
     */
    private static void checkStrongPartyWins() {
        EnemyGroup enemyGroup = createEnemyGroup();
        PlayedFight fight = playFight(createStrongParty(), enemyGroup, CheckTools.KEYS_TO_PLAY_A_WHOLE_FIGHT);

        CheckTools.check("strong party wins", fight.result() == EncounterResult.PARTY_WON);
        CheckTools.check("whole enemy group fell", enemyGroup.isDefeated());
        CheckTools.check("fight screen printed", fight.printed().contains("=== FIGHT ==="));
        CheckTools.check("coin line printed", fight.printed().contains("The coin says:"));
        CheckTools.check("victory printed", fight.printed().contains("Victory!"));
        CheckTools.check("health table has the names", fight.printed().contains("Strong 1"));
        CheckTools.check("health table has the health", fight.printed().contains("HP"));
    }

    /**
     * Checks that a party that dies in one hit loses and the defeat is printed.
     */
    private static void checkWeakPartyLoses() {
        PlayedFight fight = playFight(createWeakParty(), createEnemyGroup(), CheckTools.KEYS_TO_PLAY_A_WHOLE_FIGHT);

        CheckTools.check("weak party loses", fight.result() == EncounterResult.PARTY_LOST);
        CheckTools.check("defeat printed", fight.printed().contains("Defeat..."));
    }

    /**
     * Checks that pressing Q in a fight quits the game.
     */
    private static void checkQuitAtTheStart() {
        PlayedFight fight = playFight(createStrongParty(), createEnemyGroup(), "q");

        CheckTools.check("q quits the fight", fight.result() == EncounterResult.QUIT_REQUESTED);
    }

    /**
     * Checks that a keyboard that runs out of keys quits the game, as it does with Q.
     */
    private static void checkKeyboardEndingInTheMiddle() {
        PlayedFight fight = playFight(createWeakParty(), createEnemyGroup(), "x");

        CheckTools.check("end of keyboard quits", fight.result() == EncounterResult.QUIT_REQUESTED);
    }

    /**
     * A few keys are not enough to finish a fight against an enemy that survives,
     * and the damage the party took stays on it for the next fight.
     */
    private static void checkPartyKeepsItsHealthBetweenFights() {
        Character tankyMember = new TestFighter("Tank", 1000, 0, 20, 1);
        FightSession session = createSession(List.of(tankyMember), "e".repeat(12));
        EnemyGroup firstGroup = new EnemyGroup(new GridPosition(5, 5), List.of(
                new TestFighter("Hitter", 100000, 0, 5, 50)));

        OutputCapture.captureOutputOf(() -> session.fightAgainst(firstGroup));
        CheckTools.check("damage stays on the party member", tankyMember.getCurrentHealth() < 1000);
    }
}
