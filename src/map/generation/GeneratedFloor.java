package map.generation;

// --- LIBS ---
import java.util.List;
import map.Cell;

/**
 * A finished floor: the grid with everything drawn on it, and the rooms in the
 * order they were made, the first one first.
 */
public record GeneratedFloor(Cell[][] cellGrid, List<Room> rooms) {
}
