import enemy.EnemyGroup;
import helpers.enums.Direction;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import map.Cell;
import map.GridPosition;

/**
 * Finds the keys that walk the player to the zone of one enemy group, without
 * going inside the zone of any other group first. A breadth-first search over
 * the walkable cells with nothing standing on them.
 */
class PathToZoneFinder {
    // --- GLOBAL VARS ---
    private static final Map<Direction, Character> KEY_OF_DIRECTION = Map.of(
            Direction.NORTH, 'w', Direction.SOUTH, 's', Direction.WEST, 'a', Direction.EAST, 'd');
    private final Cell[][] mapGrid;

    // --- CONSTRUCTORS ---
    /**
     * Creates a finder for the map in the grid.
     */
    PathToZoneFinder(Cell[][] mapGrid) {
        this.mapGrid = mapGrid;
    }

    // --- FUNCS ---
    /**
     * Returns the keys as text ("wwaas"), or null when the zone cannot be reached
     * without crossing another zone.
     */
    String findKeysToZoneOf(GridPosition start, EnemyGroup target, List<EnemyGroup> otherGroups) {
        Map<GridPosition, String> keysToReach = new HashMap<>();
        Queue<GridPosition> waiting = new ArrayDeque<>();

        keysToReach.put(start, "");
        waiting.add(start);
        while (!waiting.isEmpty()) {
            GridPosition current = waiting.poll();

            if (target.isPositionInsideZone(current)) {
                return keysToReach.get(current);
            }
            queueWalkableNeighbours(current, otherGroups, keysToReach, waiting);
        }
        return null;
    }

    // --- HELPER FUNCS ---
    /**
     * Puts every neighbour of the position that can be walked to in the waiting line,
     * with the keys that lead to it.
     */
    private void queueWalkableNeighbours(GridPosition current, List<EnemyGroup> otherGroups,
            Map<GridPosition, String> keysToReach, Queue<GridPosition> waiting) {
        for (Direction direction : KEY_OF_DIRECTION.keySet()) {
            GridPosition next = current.movedBy(direction, 1);

            if (canWalkTo(next, otherGroups, keysToReach)) {
                keysToReach.put(next, keysToReach.get(current) + KEY_OF_DIRECTION.get(direction));
                waiting.add(next);
            }
        }
    }

    /**
     * Returns true if the position is not visited yet, is a walkable cell, has nothing on it and is
     * outside every other zone.
     */
    private boolean canWalkTo(GridPosition position, List<EnemyGroup> otherGroups, Map<GridPosition, String> visited) {
        if (visited.containsKey(position)) {
            return false;
        }
        Cell cell = this.mapGrid[position.x()][position.y()];

        if (cell == null) {
            return false;
        }
        if (!cell.isWalkable()) {
            return false;
        }
        if (cell.hasEntity()) {
            return false;
        }
        return otherGroups.stream().noneMatch(group -> group.isPositionInsideZone(position));
    }
}
