package helpers.enums;

public enum Direction {
    SOUTH(Axis.Y, 0, -1), // draws the left wall; down on screen
    EAST(Axis.X, 1, 0), // draws the bottom wall; right on screen
    NORTH(Axis.Y, 0, 1), // draws the right wall; up on screen
    WEST(Axis.X, -1, 0); // draws the top wall; left on screen

    // --- GLOBAL VARS ---
    private final Axis axis;
    private final int movementInX;
    private final int movementInY;

    // --- CONSTRUCT ---
    Direction(Axis axis, int movementInX, int movementInY) {
        this.axis = axis;
        this.movementInX = movementInX;
        this.movementInY = movementInY;
    }

    // --- FUNCS ---

    // --- GETERS & SETERS ---
    Axis getAxis() {
        return this.axis;
    }

    int getMovementInX() {
        return this.movementInX;
    }

    int getMovementInY() {
        return this.movementInY;
    }

}
