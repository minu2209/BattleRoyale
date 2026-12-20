package map.generation;

// --- LIBS ---
import helpers.enums.Direction;

/**
 * One straight piece of a hallway: two parallel walls and the floor between them.
 * The heading is the way the walls are built, and towardSecondWall is the
 * direction that leads from the first wall to the second one.
 */
public record HallwaySegment(WallLine firstWallLine, WallLine secondWallLine, FloorArea floorArea, Direction heading,
        Direction towardSecondWall) {
}
