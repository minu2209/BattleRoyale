package helpers.ansi.color;

/**
 * Finds the basic ANSI colour nearest to an RGB colour and answers the code
 * that turns it on. Unlike the 256-colour mode the answer is a finished code,
 * because the code itself says whether the colour is a foreground or a
 * background. It has no state and is never created: every function is static.
 */
public final class ColorPalette16Matcher {
    // --- GLOBAL VARS ---
    // Real RGB values of the 16 xterm colours, in palette index order: 0 to 7
    // normal, 8 to
    // 15 bright.
    // Terminals let the user's theme change these, so they are an assumption.
    // Source: ncurses' xterm-16color.dat and xterm's XTerm-col.ad.
    private static final ReferenceColor[] BASIC_REFERENCE_COLORS = {
            new ReferenceColor(0, 0, 0), // 0: black
            new ReferenceColor(205, 0, 0), // 1: red3
            new ReferenceColor(0, 205, 0), // 2: green3
            new ReferenceColor(205, 205, 0), // 3: yellow3
            new ReferenceColor(0, 0, 238), // 4: blue2
            new ReferenceColor(205, 0, 205), // 5: magenta3
            new ReferenceColor(0, 205, 205), // 6: cyan3
            new ReferenceColor(229, 229, 229), // 7: gray90
            new ReferenceColor(127, 127, 127), // 8: gray50
            new ReferenceColor(255, 0, 0), // 9: red
            new ReferenceColor(0, 255, 0), // 10: green
            new ReferenceColor(255, 255, 0), // 11: yellow
            new ReferenceColor(92, 92, 255), // 12: custom blue
            new ReferenceColor(255, 0, 255), // 13: magenta
            new ReferenceColor(0, 255, 255), // 14: cyan
            new ReferenceColor(255, 255, 255) // 15: white
    };

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private ColorPalette16Matcher() {
    }

    // --- FUNCS ---
    /**
     * Returns the code of the basic colour nearest to the given one: 30 to 37 or
     * 90 to 97 for a foreground, and the same plus 10 for a background. On a tie
     * the lower palette index wins.
     */
    public static int convertRgbTo16Code(int red, int green, int blue, boolean isBackground) {
        final int NORMAL_FOREGROUND_BASE = 30;
        final int BRIGHT_FOREGROUND_BASE = 90;
        final int FIRST_BRIGHT_INDEX = 8;
        final int BACKGROUND_OFFSET = 10;

        int paletteIndex = findNearestBasicMatch(red, green, blue).index();

        // Normal colours use the original codes 30 to 37, and the bright ones were
        // added later as 90 to 97
        int colorCode;
        if (paletteIndex < FIRST_BRIGHT_INDEX) {
            colorCode = NORMAL_FOREGROUND_BASE + paletteIndex;
        } else {
            colorCode = BRIGHT_FOREGROUND_BASE + (paletteIndex - FIRST_BRIGHT_INDEX);
        }

        // A background code is the foreground code plus 10.
        if (isBackground) {
            colorCode += BACKGROUND_OFFSET;
        }
        return colorCode;
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the basic reference colour nearest to the given colour, with its
     * palette
     * index and its squared distance from the given colour. On a tie the lower
     * index wins.
     */
    private static PaletteMatch findNearestBasicMatch(int red, int green, int blue) {
        int nearestIndex = 0;
        int nearestDistance = Integer.MAX_VALUE;

        for (int currentIndex = 0; currentIndex < BASIC_REFERENCE_COLORS.length; currentIndex++) {
            final ReferenceColor referenceColor = BASIC_REFERENCE_COLORS[currentIndex];

            final int referenceDistance = ColorDistanceCalculator.calculateSquaredDistance(
                    red, green, blue, referenceColor.red(), referenceColor.green(), referenceColor.blue());

            if (referenceDistance < nearestDistance) {
                nearestIndex = currentIndex;
                nearestDistance = referenceDistance;
            }
        }

        return new PaletteMatch(nearestIndex, nearestDistance);
    }

    // --- NESTED CLASSES ---
    /**
     * Holds the real RGB values assumed for one of the 16 basic colours of a
     * terminal.
     */
    private record ReferenceColor(int red, int green, int blue) {
    }
}
