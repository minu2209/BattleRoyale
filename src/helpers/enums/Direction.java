package helpers.enums;

/** The order of the constants matters: they form a cycle read from top to bottom, and the free-space checker relies on it. */
public enum Direction {
    SOUTH(Axis.Y, 0, -1), // draws the left wall; down on screen
    EAST(Axis.X, 1, 0), // draws the bottom wall; right on screen
    NORTH(Axis.Y, 0, 1), // draws the right wall; up on screen
    WEST(Axis.X, -1, 0); // draws the top wall; left on screen

    // --- GLOBAL VARS ---
    private static final int POSITIONS_TO_THE_OPPOSITE_DIRECTION = 2;
    private final Axis axis;
    private final int movementInX;
    private final int movementInY;

    // --- CONSTRUCTORS ---
    Direction(Axis axis, int movementInX, int movementInY) {
        this.axis = axis;
        this.movementInX = movementInX;
        this.movementInY = movementInY;
    }

    // --- GETTERS & SETTERS ---
    public Axis getAxis() {
        return this.axis;
    }

    public int getMovementInX() {
        return this.movementInX;
    }

    public int getMovementInY() {
        return this.movementInY;
    }

    // --- FUNCS ---
    /**
     * Returns the direction that many positions ahead of this one in the cycle
     * SOUTH, EAST, NORTH, WEST, going back to SOUTH after WEST. It relies on the
     * order of the constants, as the comment on the enum says.
     */
    public Direction getDirectionAheadInCycle(int positionsAhead) {
        Direction[] cycle = values();
        int positionInCycle = (this.ordinal() + positionsAhead) % cycle.length;

        return cycle[positionInCycle];
    }

    /**
     * Returns the direction that points the other way: SOUTH for NORTH, WEST for
     * EAST, and so on. It is two positions ahead in the cycle.
     */
    public Direction getOppositeDirection() {
        return getDirectionAheadInCycle(POSITIONS_TO_THE_OPPOSITE_DIRECTION);
    }
}
