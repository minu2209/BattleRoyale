package helpers.ansi.color;

/**
 * Finds the entry of the xterm 256-colour palette nearest to an RGB colour. It
 * only does the maths and answers a palette index; building the escape
 * sequence from that index is the job of Color. It has no state and is never
 * created: every function is static.
 */
public final class ColorPalette256Matcher {
    // --- GLOBAL VARS ---
    // Real channel values of the six steps of the xterm 256-colour palette cube
    // (palette numbers 16 to 231). Level 0 is 0, and level n from 1 to 5 is 55 + 40
    // * n. Source: xterm's 256colors2.pl test script and
    // https://conemu.github.io/en/AnsiEscapeCodes.html.
    private static final int[] CUBE_LEVEL_VALUES = { 0, 95, 135, 175, 215, 255 };

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private ColorPalette256Matcher() {
    }

    // --- FUNCS ---
    /**
     * Returns the index (16 to 255) of the colour of the xterm 256-colour palette
     * nearest to the given one. It compares the nearest colour of the 6x6x6 cube
     * with the nearest grey of the grey ramp and keeps the closer of the two. On a
     * tie the cube wins.
     */
    public static int convertRgbTo256Index(int red, int green, int blue) {
        PaletteMatch cubeMatch = findNearestCubeMatch(red, green, blue);
        PaletteMatch greyMatch = findNearestGreyMatch(red, green, blue);

        if (greyMatch.distance() < cubeMatch.distance()) {
            return greyMatch.index();
        }
        return cubeMatch.index();
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the colour of the palette's 6x6x6 cube nearest to the given colour,
     * with its palette index and its squared distance from the given colour.
     * In the palette index, the red level counts 36 steps, the green level counts 6
     * and the blue level counts 1. These are the place values of a base-6 number,
     * with red in position 2, green in position 1 and blue in position 0, so blue
     * needs no multiplication.
     */
    private static PaletteMatch findNearestCubeMatch(int red, int green, int blue) {
        final int CUBE_START_INDEX = 16;

        final int redLevel = calculateChannelLevel(red);
        final int greenLevel = calculateChannelLevel(green);
        final int blueLevel = calculateChannelLevel(blue);

        final int cubeIndex = CUBE_START_INDEX + (36 * redLevel) + (6 * greenLevel) + blueLevel;

        final int cubeRedValue = CUBE_LEVEL_VALUES[redLevel];
        final int cubeGreenValue = CUBE_LEVEL_VALUES[greenLevel];
        final int cubeBlueValue = CUBE_LEVEL_VALUES[blueLevel];

        final int cubeDistance = ColorDistanceCalculator.calculateSquaredDistance(
                red, green, blue, cubeRedValue, cubeGreenValue, cubeBlueValue);

        return new PaletteMatch(cubeIndex, cubeDistance);
    }

    /**
     * Returns the grey of the palette's 24-step grey ramp nearest to the given
     * colour, with its palette index and its squared distance from the given
     * colour.
     */
    private static PaletteMatch findNearestGreyMatch(int red, int green, int blue) {
        final int MIN_GREY_SHADE = 0;
        final int MAX_GREY_SHADE = 23;
        final int GREY_START_INDEX = 232;
        final int GREY_BASE_VALUE = 8;
        final int GREY_STEP = 10;
        final int GREY_HALF_STEP = 5;

        final int averageChannelValue = (red + green + blue) / 3;

        int greyShade = (averageChannelValue - GREY_BASE_VALUE + GREY_HALF_STEP) / GREY_STEP;
        greyShade = Math.clamp(greyShade, MIN_GREY_SHADE, MAX_GREY_SHADE);

        final int greyShadeValue = GREY_BASE_VALUE + GREY_STEP * greyShade;
        final int greyIndex = GREY_START_INDEX + greyShade;

        // A grey has the same value in the three channels.
        final int greyDistance = ColorDistanceCalculator.calculateSquaredDistance(
                red, green, blue, greyShadeValue, greyShadeValue, greyShadeValue);

        return new PaletteMatch(greyIndex, greyDistance);
    }

    /**
     * Returns the level (0 to 5) of the palette cube whose real value is
     * nearest to the given channel value.
     * Each band from level 2 up is 40 wide and starts at 35 + 40 * level.
     * The first two bands are special because they aren't 40 wide. The 47
     * and 114 are the borders from the midpoints.
     */
    private static int calculateChannelLevel(int channelValue) {
        if (channelValue <= 47) {
            return 0;
        } else if (channelValue <= 114) {
            return 1;
        } else {
            return (channelValue - 35) / 40; // level 2 to 5
        }
    }
}
