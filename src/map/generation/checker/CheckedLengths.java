package map.generation.checker;

// --- LIBS ---
import java.util.EnumMap;
import helpers.enums.Axis;

/**
 * Reads the answer of the free space checker. A positive value is a valid length
 * for that axis, and a negative value means the axis failed, its size being the
 * distance the checker found. The raw sign check lives only here. An axis that is
 * not in the answer has not failed.
 */
public final class CheckedLengths {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private CheckedLengths() {
    }

    // --- FUNCS ---
    /**
     * Returns true if the answer says that the axis failed.
     */
    public static boolean hasAxisFailed(EnumMap<Axis, Integer> checkedLengths, Axis axis) {
        Integer checkedLength = checkedLengths.get(axis);
        if (checkedLength == null) {
            return false;
        }
        return checkedLength < 0;
    }

    /**
     * Returns true if the answer says that X or Y failed.
     */
    public static boolean hasAnyAxisFailed(EnumMap<Axis, Integer> checkedLengths) {
        boolean hasXFailed = hasAxisFailed(checkedLengths, Axis.X);
        if (hasXFailed) {
            return true;
        }
        return hasAxisFailed(checkedLengths, Axis.Y);
    }

    /**
     * Returns the distance the checker found for a failed axis, as a positive
     * number.
     */
    public static int getFailureDistance(EnumMap<Axis, Integer> checkedLengths, Axis axis) {
        return -checkedLengths.get(axis);
    }
}
