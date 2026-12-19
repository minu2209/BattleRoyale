package enemy;

// --- LIBS ---
import characters.Character;
import characters.Dwarf;
import characters.Elf;
import characters.Human;
import characters.Wizard;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import map.GridPosition;

/**
 * Creates enemy groups. Every member is one of the classes of the characters,
 * chosen at random, as the design doc says: the enemies use the same classes as
 * the players. It has no instances: every function is static.
 */
public final class EnemyGroupFactory {
    // --- GLOBAL VARS ---
    private static final List<EnemyKind> ENEMY_KINDS = List.of(
            new EnemyKind("Human", Human::new),
            new EnemyKind("Elf", Elf::new),
            new EnemyKind("Dwarf", Dwarf::new),
            new EnemyKind("Wizard", Wizard::new));

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private EnemyGroupFactory() {
    }

    // --- FUNCS ---
    /**
     * Creates a group of the given size that stands on the given position. Each
     * member is a random class, named with the class and a number: "Elf 1",
     * "Dwarf 2".
     *
     * @throws IllegalArgumentException if the position is null or the size is not
     *                                  above 0
     */
    public static EnemyGroup createGroupAt(GridPosition position, int memberCount) {
        List<Character> members = new ArrayList<>();
        for (int memberNumber = 1; memberNumber <= memberCount; memberNumber++) {
            EnemyKind randomKind = ENEMY_KINDS.get(ThreadLocalRandom.current().nextInt(ENEMY_KINDS.size()));
            members.add(randomKind.creator().apply(randomKind.label() + " " + memberNumber));
        }
        return new EnemyGroup(position, members);
    }

    // --- NESTED CLASSES ---
    /**
     * One class an enemy can be: the word that starts its name and how to create it.
     */
    private record EnemyKind(String label, Function<String, Character> creator) {
    }
}
