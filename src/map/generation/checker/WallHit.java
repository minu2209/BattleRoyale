package map.generation.checker;

// --- LIBS ---
import map.GridPosition;

/**
 * The first cell that was not free, and the wall that found it. The wall number
 * counts from 1.
 */
record WallHit(GridPosition cell, int wallNumber, PlannedWall wall) {
}
