import characters.Character;
import java.util.ArrayList;
import java.util.List;

/** Shared helpers of the combat checks: the counters, the assertion and small builders. */
class CheckTools {
    // --- GLOBAL VARS ---
    /**
     * Enough confirm keys to play a whole fight to its end: the party always uses
     * the first ability on the first opponent, and for every other turn the key
     * only moves the screen on.
     */
    static final String KEYS_TO_PLAY_A_WHOLE_FIGHT = "e".repeat(400);
    static int passed = 0;
    static int failed = 0;

    // --- FUNCS ---
    /**
     * Prints how many checks passed and failed, and ends the program with exit
     * code 1 if any failed.
     */
    static void printTotalsAndExit() {
        System.out.println(passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    /**
     * Counts one check as passed or failed, and prints the name of the ones that fail.
     */
    static void check(String name, boolean isOk) {
        if (isOk) {
            passed++;
            return;
        }
        failed++;
        System.out.println("FAIL: " + name);
    }

    /**
     * Counts one check as passed if running the action throws an exception of the
     * given kind, and as failed if it throws another or nothing.
     */
    static void checkThrows(String name, Class<? extends RuntimeException> kind, Runnable action) {
        check(name, throwsKind(kind, action));
    }

    /**
     * Returns true if running the action throws an exception of the given kind.
     */
    static boolean throwsKind(Class<? extends RuntimeException> kind, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            return kind.isInstance(exception);
        }
        return false;
    }

    /**
     * Returns the names of the combatants, in the same order.
     */
    static List<String> names(List<Character> combatants) {
        List<String> names = new ArrayList<>();

        for (Character combatant : combatants) {
            names.add(combatant.getName());
        }
        return names;
    }

    /**
     * Creates a fighter with 100 HP, no defense and a weapon that hits for 10.
     */
    static TestFighter fighter(String name, int speed) {
        return new TestFighter(name, 100, 0, speed, 10);
    }
}
