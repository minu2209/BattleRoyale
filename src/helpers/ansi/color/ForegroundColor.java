package helpers.ansi.color;

/**
 * A colour for text. The escape sequence it builds sets the foreground colour
 * (code 38).
 */
public final class ForegroundColor extends Color {
    // --- CONSTRUCTORS ---
    /**
     * Creates a foreground colour from three channels. Values outside 0 to 255 are
     * clamped to the nearest limit.
     */
    private ForegroundColor(int red, int green, int blue) {
        super(FOREGROUND_TARGET_CODE, red, green, blue);
    }

    /**
     * Creates a foreground colour from a hex code in the form #RRGGBB or #RGB. The
     * # is optional.
     */
    private ForegroundColor(String hexCode) {
        super(FOREGROUND_TARGET_CODE, hexCode);
    }

    // --- FUNCS ---
    /**
     * Returns a foreground colour from three channels. Values outside 0 to 255 are
     * clamped to the nearest limit.
     */
    public static ForegroundColor rgb(int red, int green, int blue) {
        return new ForegroundColor(red, green, blue);
    }

    /**
     * Returns a foreground colour from a hex code in the form #RRGGBB or #RGB. The
     * # is optional.
     * 
     * @throws IllegalArgumentException if the code has a character that is not a
     *                                  hex digit, or its length is not 3 or 6
     *                                  digits
     */
    public static ForegroundColor hex(String hexCode) {
        return new ForegroundColor(hexCode);
    }
}
