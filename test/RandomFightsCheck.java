import characters.Character;
import combat.Combat;
import combat.sides.Side;
import combat.turns.AttackSpeedCalculator;
import combat.turns.RandomTurnChooser;
import combat.turns.TurnResult;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

/** Plays 500 random fights (random sizes, stats, starting side and stuns) and checks the rules on each. */
class RandomFightsCheck {
    // --- GLOBAL VARS ---
    private static final int FIGHT_COUNT = 500;
    private static final int TURN_LIMIT = 100000;
    private static int totalTurns = 0;
    private static int longestFight = 0;

    // --- FUNCS ---
    /**
     * Plays every random fight and prints how many turns they took.
     */
    static void run() {
        Random random = new Random(7);

        for (int fight = 0; fight < FIGHT_COUNT; fight++) {
            playAndCheckOneFight(fight, random);
        }
        System.out.println("random fights: " + totalTurns + " turns, longest " + longestFight);
    }

    // --- HELPER FUNCS ---
    /**
     * Plays one random fight to the end and checks the rules on it.
     */
    private static void playAndCheckOneFight(int fight, Random random) {
        List<Character> party = createRandomSide("P", random);
        List<Character> enemies = createRandomSide("E", random);
        Side startingSide = random.nextBoolean() ? Side.PARTY : Side.ENEMIES;
        Combat combat = new Combat(party, enemies, startingSide, new RandomTurnChooser(), new RandomTurnChooser());

        for (Character member : party) {
            if (random.nextInt(4) == 0) {
                member.stun();
            }
        }

        List<Character> actors = new ArrayList<>();
        boolean wasEveryActorTheExpectedOne = true;
        while (!combat.isOver()) {
            if (actors.size() >= TURN_LIMIT) {
                break;
            }
            Character expected = combat.getUpcomingActors().get(0);
            TurnResult turnResult = combat.playNextTurn();

            wasEveryActorTheExpectedOne &= turnResult.actor() == expected;
            actors.add(turnResult.actor());
        }

        String label = "fight " + fight;
        CheckTools.check(label + " ends", combat.isOver());
        CheckTools.check(label + " winner ok", isWinnerCorrect(combat, party, enemies));
        CheckTools.check(label + " expected actors", wasEveryActorTheExpectedOne);
        CheckTools.check(label + " first round sorted", isFirstRoundSortedBySpeed(actors));
        CheckTools.check(label + " round robin", isRoundRobin(actors));
        totalTurns += actors.size();
        longestFight = Math.max(longestFight, actors.size());
    }

    /**
     * Creates one to five fighters with random stats, named with the prefix and a number.
     */
    private static List<Character> createRandomSide(String prefix, Random random) {
        List<Character> members = new ArrayList<>();
        int size = 1 + random.nextInt(5);

        for (int index = 0; index < size; index++) {
            members.add(new TestFighter(prefix + index, 40 + random.nextInt(100), random.nextInt(6),
                    1 + random.nextInt(15), 10 + random.nextInt(20)));
        }
        return members;
    }

    /**
     * Returns true if the winner matches who is left alive, the party losing first.
     */
    private static boolean isWinnerCorrect(Combat combat, List<Character> party, List<Character> enemies) {
        Side winner = combat.getWinningSide().get();
        boolean isPartyDead = party.stream().noneMatch(Character::isAlive);

        if (isPartyDead) {
            return winner == Side.ENEMIES;
        }
        boolean areEnemiesDead = enemies.stream().noneMatch(Character::isAlive);

        if (!areEnemiesDead) {
            return false;
        }
        return winner == Side.PARTY;
    }

    /**
     * Returns the index where the first round ends, which is where a combatant repeats, or the
     * size of the list when nobody repeats.
     */
    private static int findFirstRoundEnd(List<Character> actors) {
        for (int index = 0; index < actors.size(); index++) {
            boolean hasActedBefore = actors.subList(0, index).contains(actors.get(index));
            if (hasActedBefore) {
                return index;
            }
        }
        return actors.size();
    }

    /** The first round ends where a combatant repeats. After the opening actor, speed never goes up. */
    private static boolean isFirstRoundSortedBySpeed(List<Character> actors) {
        int firstRoundEnd = findFirstRoundEnd(actors);
        for (int index = 2; index < firstRoundEnd; index++) {
            int speed = AttackSpeedCalculator.calculateTotalAttackSpeed(actors.get(index));
            int previousSpeed = AttackSpeedCalculator.calculateTotalAttackSpeed(actors.get(index - 1));

            if (speed > previousSpeed) {
                return false;
            }
        }
        return true;
    }

    /** Between two turns of the same combatant, nobody else acts twice. */
    private static boolean isRoundRobin(List<Character> actors) {
        for (int index = 0; index < actors.size(); index++) {
            int turnsUntilItActsAgain = actors.subList(index + 1, actors.size()).indexOf(actors.get(index));

            if (turnsUntilItActsAgain < 0) {
                continue; // it died or the fight ended: it never acts again
            }

            List<Character> actedBetween = actors.subList(index + 1, index + turnsUntilItActsAgain + 1);
            boolean hasRepeatedActor = new HashSet<>(actedBetween).size() < actedBetween.size();

            if (hasRepeatedActor) {
                return false;
            }
        }
        return true;
    }
}
