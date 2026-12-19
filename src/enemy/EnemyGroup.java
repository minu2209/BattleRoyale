package enemy;

// --- LIBS ---
import characters.Character;
import combat.CombatProblemLog;
import helpers.ansi.GlyphFormat;
import helpers.interfaces.IGetFormat;
import java.util.List;
import map.GridPosition;

/**
 * One group of enemies that stands on one cell of the map. The map draws it like
 * any other thing that stands on a cell (it answers getFormat), and the party
 * fights it when it steps inside its zone. It knows its members and where it
 * stands, nothing about the fight itself.
 */
public class EnemyGroup implements IGetFormat {
    // --- GLOBAL VARS ---
    // TODO: pick the glyph and its colour for an enemy group, they are yours to choose.
    private static final String ENEMY_GROUP_GLYPH = "E"; // placeholder
    private final GlyphFormat format = new GlyphFormat(ENEMY_GROUP_GLYPH);
    private final GridPosition position;
    private final List<Character> members;

    // --- CONSTRUCTORS ---
    /**
     * Creates a group that stands on the given position. It does not put the group
     * on the map, the EnemyGroupPlacer does. The list is copied.
     *
     * @throws IllegalArgumentException if the position is null, or the members are
     *                                  null, empty or have a null
     */
    public EnemyGroup(GridPosition position, List<Character> members) {
        if (position == null) {
            throw CombatProblemLog.logRejectedArgument(EnemyGroup.class, "No position was assigned to the enemy group");
        }
        validateMembers(members);

        this.position = position;
        this.members = List.copyOf(members);
    }

    // --- FUNCS ---
    /**
     * Returns how the group looks on the map.
     */
    @Override
    public GlyphFormat getFormat() {
        return this.format;
    }

    /**
     * Returns true if the position is inside the square of cells around the group
     * that the group watches, the group's own cell included.
     */
    public boolean isPositionInsideZone(GridPosition otherPosition) {
        int distanceInX = Math.abs(otherPosition.x() - this.position.x());
        int distanceInY = Math.abs(otherPosition.y() - this.position.y());
        int farthestDistance = Math.max(distanceInX, distanceInY);

        return farthestDistance <= EnemySettings.ZONE_RADIUS_IN_CELLS;
    }

    /**
     * Returns true when no member of the group is alive.
     */
    public boolean isDefeated() {
        return this.members.stream().noneMatch(Character::isAlive);
    }

    // --- HELPER FUNCS ---
    /**
     * Refuses a list of members that is null, empty or holds a null.
     */
    private void validateMembers(List<Character> members) {
        if (members == null) {
            throw CombatProblemLog.logRejectedArgument(EnemyGroup.class, "No members were assigned to the enemy group");
        }
        if (members.isEmpty()) {
            throw CombatProblemLog.logRejectedArgument(EnemyGroup.class, "The enemy group has no members");
        }
        for (Character member : members) {
            if (member == null) {
                throw CombatProblemLog.logRejectedArgument(EnemyGroup.class, "The enemy group has a null member");
            }
        }
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the position where the group stands.
     */
    public GridPosition getPosition() {
        return this.position;
    }

    /**
     * Returns the members of the group, dead ones included. The list cannot be
     * changed.
     */
    public List<Character> getMembers() {
        return this.members;
    }
}
