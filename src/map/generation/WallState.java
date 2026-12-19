package map.generation;

/**
 * What a wall of a room is used for, which decides whether an exit can be made
 * from it.
 */
public enum WallState {
    NONE, // free: an exit can still be made from this wall
    HAS_DOORS, // already has doors, the entry wall of the room included
    FAILED // a hallway from this wall could not be built, so it is not tried again
}
