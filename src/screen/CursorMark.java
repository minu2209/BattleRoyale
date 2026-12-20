package screen;

/**
 * The mark that goes at the start of the lines of a list the player moves a
 * cursor through. It has no instances: every function is static.
 */
final class CursorMark {
    // --- GLOBAL VARS ---
    static final String NO_MARK = "  ";
    private static final String MARK = "> ";

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private CursorMark() {
    }

    // --- FUNCS ---
    /**
     * Returns the mark for the line of the index: the cursor mark when the cursor
     * is on it, and blanks of the same width when not.
     */
    static String findMark(int index, int cursor) {
        if (index == cursor) {
            return MARK;
        }
        return NO_MARK;
    }
}
