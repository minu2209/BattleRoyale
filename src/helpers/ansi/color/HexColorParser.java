package helpers.ansi.color;

/**
 * Turns a hex colour code into its red, green and blue channels. It knows
 * nothing about what is done with the channels afterwards. It has no state and
 * is never created: every function is static.
 */
public final class HexColorParser {
    // --- GLOBAL VARS ---
    // Lengths of a formatted hex code, counting the leading #: #RRGGBB and #RGB.
    private static final int LONG_FORM_LENGTH = 7;
    private static final int SHORT_FORM_LENGTH = 4;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private HexColorParser() {
    }

    // --- FUNCS ---
    /**
     * Splits a hex code in the form #RRGGBB or #RGB into its three channels. The #
     * is optional and the 3-digit form is expanded by doubling each digit.
     *
     * @throws IllegalArgumentException if the code has a character that is not a
     *                                  hex digit, or its length is not 3 or 6
     *                                  digits
     */
    public static RgbChannels convertHexToRgbChannels(String hexCode) throws IllegalArgumentException {
        final int RED_POSITION = 0;
        final int GREEN_POSITION = 1;
        final int BLUE_POSITION = 2;

        hexCode = formatHexCode(hexCode);

        boolean isValidHexCode = (hexCode.length() == LONG_FORM_LENGTH || hexCode.length() == SHORT_FORM_LENGTH);
        if (!isValidHexCode) {
            throw new IllegalArgumentException(
                    "Invalid hex code: " + hexCode + ", the length is too long or too short");
        }

        String sixDigitHex = buildSixDigitHex(hexCode);

        int red = convertChannelDigitsToNumber(sixDigitHex, RED_POSITION);
        int green = convertChannelDigitsToNumber(sixDigitHex, GREEN_POSITION);
        int blue = convertChannelDigitsToNumber(sixDigitHex, BLUE_POSITION);

        return new RgbChannels(red, green, blue);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the hex code with a leading #, adding it when it is missing.
     * Does not check the length. Throws IllegalArgumentException if a
     * character after the # is not a hex digit.
     */
    private static String formatHexCode(String hexCode) throws IllegalArgumentException {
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
    private static boolean isHexCode(String hexCode, int currentIndex) {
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
     * Returns the six hex digits of a code that already has its #, without the #.
     * The 3-digit form is expanded by doubling each digit, so #F80 becomes
     * FF8800.
     */
    private static String buildSixDigitHex(String formattedHexCode) {
        if (formattedHexCode.length() == LONG_FORM_LENGTH) {
            return formattedHexCode.substring(1);
        }

        String redDigit = formattedHexCode.substring(1, 2);
        String greenDigit = formattedHexCode.substring(2, 3);
        String blueDigit = formattedHexCode.substring(3, 4);

        String redPair = redDigit + redDigit;
        String greenPair = greenDigit + greenDigit;
        String bluePair = blueDigit + blueDigit;

        return redPair + greenPair + bluePair;
    }

    /**
     * Returns the value (0 to 255) of one channel of a six-digit hex code. The
     * position says which pair of digits to read: 0 for red, 1 for green and 2
     * for blue.
     */
    private static int convertChannelDigitsToNumber(String sixDigitHex, int channelPosition) {
        final int DIGITS_PER_CHANNEL = 2;
        final int HEX_BASE = 16;

        int startIndex = channelPosition * DIGITS_PER_CHANNEL;
        String channelDigits = sixDigitHex.substring(startIndex, startIndex + DIGITS_PER_CHANNEL);

        return Integer.parseInt(channelDigits, HEX_BASE);
    }
}
