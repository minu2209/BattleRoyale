package helpers.ansi;

// --- LIBS ---
import java.util.Locale;
import helpers.enums.ColorMode;
import helpers.terminal.TerminalCapabilities;

public abstract class Color {
    // --- GLOBAL VARS ---
    // Real channel values of the six steps of the xterm 256-colour palette cube
    // (palette numbers 16 to 231). Level 0 is 0, and level n from 1 to 5 is 55 + 40
    // * n. Source: xterm's 256colors2.pl test script and
    // https://conemu.github.io/en/AnsiEscapeCodes.html.
    private static final int[] CUBE_LEVEL_VALUES = { 0, 95, 135, 175, 215, 255 };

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

    public static final int BACKGROUND_TARGET_CODE = 48;
    public static final int FOREGROUND_TARGET_CODE = 38;
    public static final int MIN_CHANNEL_RANGE = 0;
    public static final int MAX_CHANNEL_RANGE = 255;
    private final int targetCode; // Foreground or background
    private int red;
    private int green;
    private int blue;
    private String finalEscapeSequence;

    /**
     * Creates a colour from three channels. Values outside 0 to 255 are clamped to
     * the nearest limit. The target code says whether the colour is a foreground
     * (FOREGROUND_TARGET_CODE) or a background (BACKGROUND_TARGET_CODE).
     */
    protected Color(int targetCode, int red, int green, int blue) {
        this.targetCode = targetCode;
        setRgb(red, green, blue);
    }

    /**
     * Creates a colour from a hex code in the form #RRGGBB or #RGB. The # is
     * optional.
     *
     * @throws IllegalArgumentException if the code has a character that is not a
     *                                  hex
     *                                  digit, or its length is not 3 or 6 digits
     */
    protected Color(int targetCode, String hexCode) {
        this.targetCode = targetCode;
        convertHexToRgb(hexCode);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the channel value limited to the range MIN_CHANNEL_RANGE to
     * MAX_CHANNEL_RANGE.
     */
    private int clampChannel(int channelValue) {
        // TODO: log the clamped value to a custom log file, if there is time
        return Math.clamp(channelValue, MIN_CHANNEL_RANGE, MAX_CHANNEL_RANGE);
    }

    /**
     * Splits a hex code into its red, green and blue pairs and stores them
     * as numbers. The 3-digit form is expanded by doubling each digit.
     * Throws IllegalArgumentException if the code has a character that is
     * not a hex digit, or its length is not 3 or 6 digits.
     */
    private void convertHexToRgb(String hexCode) throws IllegalArgumentException {
        hexCode = formatHexCode(hexCode);

        boolean isValidHexCode = (hexCode.length() == 7 || hexCode.length() == 4);
        if (!isValidHexCode) {
            throw new IllegalArgumentException(
                    "Invalid hex code: " + hexCode + ", the length is too long or too short");
        }

        String rr, gg, bb;

        if (hexCode.length() == 4) {
            String redDigit = hexCode.substring(1, 2);
            String greenDigit = hexCode.substring(2, 3);
            String blueDigit = hexCode.substring(3, 4);

            rr = redDigit + redDigit;
            gg = greenDigit + greenDigit;
            bb = blueDigit + blueDigit;
        } else {
            rr = hexCode.substring(1, 3);
            gg = hexCode.substring(3, 5);
            bb = hexCode.substring(5, 7);
        }

        int red = Integer.parseInt(rr, 16);
        int green = Integer.parseInt(gg, 16);
        int blue = Integer.parseInt(bb, 16);

        setRgb(red, green, blue);
    }

    /**
     * Returns the hex code with a leading #, adding it when it is missing.
     * Does not check the length. Throws IllegalArgumentException if a
     * character after the # is not a hex digit.
     */
    private String formatHexCode(String hexCode) throws IllegalArgumentException {
        int startingIndex = 0;
        if (hexCode.startsWith("#")) {
            startingIndex++;
        }

        if (!isHexCode(hexCode, startingIndex)) {
            throw new IllegalArgumentException("Invalid hex code: " + hexCode + ", contains an invalid digit");
        }

        // Adds the missing #, to comply with the format, for later steps
        if (startingIndex == 0) {
            hexCode = "#" + hexCode;
        }

        return hexCode;
    }

    /**
     * Returns true if every character from the given index to the end of the text
     * is
     * a hex digit (0-9, a-f or A-F). It checks one character and calls itself for
     * the
     * next one.
     */
    private boolean isHexCode(String hexCode, int currentIndex) {
        if (currentIndex >= hexCode.length()) {
            return true;
        }

        char currentChar = (hexCode.charAt(currentIndex));

        boolean isHexDecimalDigit = (currentChar >= '0' && currentChar <= '9');
        boolean isUpperCaseHexLetter = (currentChar >= 'A' && currentChar <= 'F');
        boolean isLowerCaseHexLetter = (currentChar >= 'a' && currentChar <= 'f');

        boolean isHexDigit = (isHexDecimalDigit || isUpperCaseHexLetter || isLowerCaseHexLetter);
        if (!isHexDigit) {
            return false;
        }

        return isHexCode(hexCode, ++currentIndex);
    }

    /**
     * Chooses the converter that matches the terminal's colour mode and stores the
     * resulting escape sequence.
     */
    private void buildFinalEscapeSequence(int red, int green, int blue) {
        ColorMode colorMode = TerminalCapabilities.getColorMode();
        String colorModeEscapeSequence;

        switch (colorMode) {
            case TRUE_COLOR:
                colorModeEscapeSequence = convertRgbToTrueColor(red, green, blue, targetCode);
                break;
            case COLORS_256:
                colorModeEscapeSequence = convertRgbTo256Color(red, green, blue, targetCode);
                break;
            case COLORS_16:
                colorModeEscapeSequence = convertRgbTo16Color(red, green, blue, targetCode);
                break;

            default:
                throw new IllegalStateException("This color mode: " + colorMode + " is unsupported");
        }

        this.finalEscapeSequence = ANSI_Control.CSI + colorModeEscapeSequence + "m";
    }

    /**
     * Returns the part of a true-colour sequence between the CSI prefix and the
     * closing m, in the form targetCode;2;red;green;blue. The caller adds
     * only the prefix and the m.
     */
    private static String convertRgbToTrueColor(int red, int green, int blue, int targetCode) {
        final int SELECTOR = 2;
        return String.format(Locale.ROOT, "%d;%d;%d;%d;%d", targetCode, SELECTOR, red, green, blue);
    }

    /**
     * Returns the part of a 256-colour sequence between the CSI prefix and the
     * closing m, in the form targetCode;5;index, where index is the palette
     * colour nearest to the given one. The target code says whether the colour is
     * a foreground (38) or a background (48).
     */
    private static String convertRgbTo256Color(int red, int green, int blue, int targetCode) {
        final int SELECTOR = 5;

        PaletteMatch cubeMatch = findNearestCubeMatch(red, green, blue);
        PaletteMatch greyMatch = findNearestGreyMatch(red, green, blue);

        int paletteIndex;
        if (greyMatch.distance() < cubeMatch.distance()) {
            paletteIndex = greyMatch.index();
        } else {
            paletteIndex = cubeMatch.index();
        }

        return String.format(Locale.ROOT, "%d;%d;%d", targetCode, SELECTOR, paletteIndex);
    }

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

        final int squaredDifferenceRed = calculateSquaredDifference(red, cubeRedValue);
        final int squaredDifferenceGreen = calculateSquaredDifference(green, cubeGreenValue);
        final int squaredDifferenceBlue = calculateSquaredDifference(blue, cubeBlueValue);

        final int cubeDistance = squaredDifferenceRed + squaredDifferenceGreen + squaredDifferenceBlue;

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

        final int squaredDifferenceRed = calculateSquaredDifference(red, greyShadeValue);
        final int squaredDifferenceGreen = calculateSquaredDifference(green, greyShadeValue);
        final int squaredDifferenceBlue = calculateSquaredDifference(blue, greyShadeValue);

        final int greyDistance = squaredDifferenceRed
                + squaredDifferenceGreen + squaredDifferenceBlue;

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

    /**
     * Returns the squared difference between one channel of the original
     * colour and the same channel of the palette colour chosen for it. The
     * result is the square of the difference, so it is never negative.
     */
    private static int calculateSquaredDifference(int channelValue, int paletteChannelValue) {
        int channelDifference = (channelValue - paletteChannelValue);
        return channelDifference * channelDifference;
    }

    /**
     * Returns the part of a 16-colour sequence between the CSI prefix and the
     * closing m: the single code of the basic colour nearest to the given one.
     * Unlike the other modes it has no 38 or 48 prefix, because the code itself
     * says whether the colour is a foreground or a background.
     */
    private static String convertRgbTo16Color(int red, int green, int blue, int targetCode) {
        final int NORMAL_FOREGROUND_BASE = 30;
        final int BRIGHT_FOREGROUND_BASE = 90;
        final int FIRST_BRIGHT_INDEX = 8;
        final int BACKGROUND_OFFSET = 10;

        PaletteMatch nearestMatch = findNearestBasicMatch(red, green, blue);
        int paletteIndex = nearestMatch.index();

        // Normal colours use the original codes 30 to 37, and the bright ones were
        // added later as 90 to 97
        int colorCode;
        if (paletteIndex < FIRST_BRIGHT_INDEX) {
            colorCode = NORMAL_FOREGROUND_BASE + paletteIndex;
        } else {
            colorCode = BRIGHT_FOREGROUND_BASE + (paletteIndex - FIRST_BRIGHT_INDEX);
        }

        // A background code is the foreground code plus 10.
        if (targetCode == BACKGROUND_TARGET_CODE) {
            colorCode += BACKGROUND_OFFSET;
        }
        return Integer.toString(colorCode);
    }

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

            final int squaredDifferenceRed = calculateSquaredDifference(red, referenceColor.red());
            final int squaredDifferenceGreen = calculateSquaredDifference(green, referenceColor.green());
            final int squaredDifferenceBlue = calculateSquaredDifference(blue, referenceColor.blue());

            final int referenceDistance = squaredDifferenceRed + squaredDifferenceGreen + squaredDifferenceBlue;

            if (referenceDistance < nearestDistance) {
                nearestIndex = currentIndex;
                nearestDistance = referenceDistance;
            }
        }

        return new PaletteMatch(nearestIndex, nearestDistance);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the escape sequence that sets this colour, already built for the
     * terminal's colour mode.
     */
    public String getEscapeSequence() {
        return this.finalEscapeSequence;
    }

    /**
     * Stores the three channels, each clamped to 0 to 255, and rebuilds the escape
     * sequence.
     */
    public final void setRgb(int red, int green, int blue) {
        this.red = clampChannel(red);
        this.green = clampChannel(green);
        this.blue = clampChannel(blue);

        buildFinalEscapeSequence(this.red, this.green, this.blue);
    }

    /**
     * Sets the colour from a hex code in the form #RRGGBB or #RGB and rebuilds the
     * escape sequence. The # is optional.
     * 
     * @throws IllegalArgumentException if the code has a character that is not a
     *                                  hex
     *                                  digit, or its length is not 3 or 6 digits.
     *                                  The colour keeps its old value.
     */
    public final void setHex(String hexCode) {
        convertHexToRgb(hexCode);
    }

    // --- NESTED CLASSES ---
    /**
     * A candidate palette entry: its index in the palette it was found in and how
     * far its real colour is from the requested one.
     */
    private record PaletteMatch(int index, int distance) {
    }

    /**
     * Holds the real RGB values assumed for one of the 16 basic colours of a
     * terminal.
     */
    private record ReferenceColor(int red, int green, int blue) {
    }
}
