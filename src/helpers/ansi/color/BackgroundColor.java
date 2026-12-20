package helpers.ansi.color;

/**
 * A colour for the area behind text (the cell). The escape sequence it builds
 * sets the background
 * colour
 * (code 48).
 */
public final class BackgroundColor extends Color {
    // --- CONSTRUCTORS ---
    /**
     * Creates a background colour from three channels. Values outside 0 to 255
     * are
     * clamped to the nearest limit.
     */
    private BackgroundColor(int red, int green, int blue) {
        super(BACKGROUND_TARGET_CODE, red, green, blue);
    }

    /**
     * Creates a background colour from a hex code in the form #RRGGBB or #RGB.
     * The
     * # is optional.
     */
    private BackgroundColor(String hexCode) {
        super(BACKGROUND_TARGET_CODE, hexCode);
    }

    // --- FUNCS ---
    /**
     * Returns a background colour from three channels. Values outside 0 to 255
     * are
     * clamped to the nearest limit.
     */
    public static BackgroundColor rgb(int red, int green, int blue) {
        return new BackgroundColor(red, green, blue);
    }

    /**
     * Returns a background colour from a hex code in the form #RRGGBB or #RGB.
     * The
     * # is optional.
     * 
     * @throws IllegalArgumentException if the code has a character that is not a
     *                                  hex digit, or its length is not 3 or 6
     *                                  digits
     */
    public static BackgroundColor hex(String hexCode) {
        return new BackgroundColor(hexCode);
    }
}
