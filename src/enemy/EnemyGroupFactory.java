package enemy;

// --- LIBS ---
import characters.Character;
import characters.CharacterType;
import java.util.ArrayList;
import java.util.List;
import map.GridPosition;

/**
 * Creates enemy groups. Every member is one of the classes of the characters,
 * chosen at random with the CharacterType of the characters package, as the design
 * doc says: the enemies use the same classes as the players. It has no instances:
 * every function is static.
 */
public final class EnemyGroupFactory {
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
            CharacterType randomType = CharacterType.random();
            members.add(randomType.create(findLabelOf(randomType) + " " + memberNumber));
        }
        return new EnemyGroup(position, members);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the type written the way a name starts: "Elf", not "ELF".
     */
    private static String findLabelOf(CharacterType characterType) {
        String upperCaseName = characterType.name();

        return upperCaseName.charAt(0) + upperCaseName.substring(1).toLowerCase();
    }
}
