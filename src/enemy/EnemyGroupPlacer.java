package enemy;

// --- LIBS ---
import combat.CombatProblemLog;
import java.util.ArrayList;
import java.util.List;
import map.Cell;
import map.GridPosition;
import map.generation.Room;

/**
 * Puts the enemy groups on a finished map. It has no instances: every function
 * is static.
 */
public final class EnemyGroupPlacer {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private EnemyGroupPlacer() {
    }

    // --- FUNCS ---
    /**
     * Puts one group on the floor cell at the middle of every room except the
     * first one, where the party starts. Returns the groups it placed, in the
     * order of the rooms.
     *
     * @throws IllegalArgumentException if the grid or the rooms are null
     */
    public static List<EnemyGroup> placeOneGroupInEachRoomExceptFirst(Cell[][] cellGrid, List<Room> rooms) {
        if (cellGrid == null) {
            throw CombatProblemLog.logRejectedArgument(EnemyGroupPlacer.class, "No grid was assigned to the enemy placer");
        }
        if (rooms == null) {
            throw CombatProblemLog.logRejectedArgument(EnemyGroupPlacer.class, "No rooms were assigned to the enemy placer");
        }

        List<EnemyGroup> placedGroups = new ArrayList<>();
        for (int roomIndex = 1; roomIndex < rooms.size(); roomIndex++) {
            placedGroups.add(placeGroupInMiddleOfRoom(cellGrid, rooms.get(roomIndex)));
        }
        return placedGroups;
    }

    // --- HELPER FUNCS ---
    /**
     * The middle of the floor of a room is always floor, because the floor area
     * is a full rectangle.
     */
    private static EnemyGroup placeGroupInMiddleOfRoom(Cell[][] cellGrid, Room room) {
        GridPosition middlePosition = room.getFloorArea().findMiddlePosition();
        EnemyGroup group = EnemyGroupFactory.createGroupAt(middlePosition, EnemySettings.MEMBERS_PER_GROUP);

        cellGrid[middlePosition.x()][middlePosition.y()].setEntity(group);
        return group;
    }
}
