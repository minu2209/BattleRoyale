package map.generation.checker;

// --- LIBS ---
import helpers.enums.Axis;

/**
 * What shortening one axis would give: the distance from the far edge to the
 * free cell, and the new even length.
 */
record AxisFix(Axis axis, int distance, int shortenedLength) {
}
