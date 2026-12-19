package map.generation;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;
import helpers.enums.Direction;
import map.GridPosition;

/**
 * Everything the factory needs to build a hallway and the room at its end, once
 * the space checker passed both.
 */
record HallwayRoomPlan(int hallwayLength, GridPosition roomOrigin, EnumMap<Axis, Integer> roomLengths,
        GridPosition firstEntryDoorCell, Direction roomFirstDirection) {
}
