package map.generation.checker;

// --- LIBS ---
import java.util.EnumMap;
import java.util.List;
import helpers.enums.Axis;
import map.GridPosition;

/**
 * Works out how to shorten an axis after a hit, and applies the best fix.
 */
class AxisFixer {
    // --- GLOBAL VARS ---
    private final FreeCellReader freeCellReader;

    // --- CONSTRUCTORS ---
    /**
     * Creates a fixer that reads the free cells through the given reader.
     */
    AxisFixer(FreeCellReader freeCellReader) {
        this.freeCellReader = freeCellReader;
    }

    // --- FUNCS ---
    /**
     * Measures what shortening one axis would give. It moves the hit one cell at a
     * time along the axis, toward the origin, until it reaches a free cell. The
     * distance is counted from the far edge of the outline on that axis to that
     * cell, and not from the hit, so a neighbour wall two cells thick does not
     * leave a cell inside the new outline. The new length is the old one minus the
     * distance, rounded down to even. When no free cell is found, the whole axis
     * would have to go, and the distance is the whole axis length.
     */
    AxisFix measureAxisFix(GridPosition hitCell, Axis axis, int originCoordinate, int farCoordinate,
            int axisLength) {
        int stepTowardOrigin = Integer.compare(originCoordinate, farCoordinate);
        int mostStepsToTry = Math.abs(farCoordinate - originCoordinate);

        for (int stepCount = 1; stepCount <= mostStepsToTry; stepCount++) {
            GridPosition probedCell = hitCell.movedAlong(axis, stepTowardOrigin * stepCount);
            if (this.freeCellReader.isCellFree(probedCell)) {
                int distance = Math.abs(farCoordinate - probedCell.coordinateOn(axis));
                return new AxisFix(axis, distance, makeEven(axisLength - distance));
            }
        }

        return new AxisFix(axis, axisLength, makeEven(0));
    }

    /**
     * Applies the fix that keeps the most length, among those that are not below
     * their axis's min. A tie goes to the first one, which is the axis of the wall
     * that found the hit. When no fix is long enough, every axis that was measured
     * is reported as failed, each with its distance.
     */
    EnumMap<Axis, Integer> applyBestFix(List<AxisFix> axisFixes, EnumMap<Axis, Integer> lengths,
            EnumMap<Axis, Integer> minimumLengths) {
        AxisFix bestFix = findBestFix(axisFixes, minimumLengths);

        EnumMap<Axis, Integer> lengthsAfterFix = new EnumMap<>(lengths);
        if (bestFix != null) {
            lengthsAfterFix.put(bestFix.axis(), bestFix.shortenedLength());
            return lengthsAfterFix;
        }

        for (AxisFix axisFix : axisFixes) {
            lengthsAfterFix.put(axisFix.axis(), -axisFix.distance());
        }
        return lengthsAfterFix;
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the fix with the longest result among those that are not below their
     * axis's min, or null when none is long enough.
     */
    private AxisFix findBestFix(List<AxisFix> axisFixes, EnumMap<Axis, Integer> minimumLengths) {
        AxisFix bestFix = null;

        for (AxisFix axisFix : axisFixes) {
            int minimumLength = minimumLengths.get(axisFix.axis());
            if (axisFix.shortenedLength() < minimumLength) {
                continue;
            }
            if (bestFix == null) {
                bestFix = axisFix;
            } else if (axisFix.shortenedLength() > bestFix.shortenedLength()) {
                bestFix = axisFix;
            }
        }

        return bestFix;
    }

    /**
     * Rounds a number down to even.
     */
    private int makeEven(int number) {
        return number - (number % 2);
    }
}
