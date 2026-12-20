package helpers.ansi.color;

// --- LIBS ---
import helpers.ansi.ANSI_Control;
import helpers.enums.ColorMode;
import helpers.terminal.TerminalCapabilities;
import java.util.Locale;

public abstract class Color {
    // --- GLOBAL VARS ---
    public static final int BACKGROUND_TARGET_CODE = 48;
    public static final int FOREGROUND_TARGET_CODE = 38;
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
        setHex(hexCode);
    }

    // --- HELPER FUNCS ---
    /**
     * Stores the channels and rebuilds the escape sequence.
     */
    private void applyChannels(RgbChannels channels) {
        this.red = channels.red();
        this.green = channels.green();
        this.blue = channels.blue();

        buildFinalEscapeSequence(this.red, this.green, this.blue);
    }

    /**
     * Writes to the colour problem log when the request had to be clamped, which
     * means it had a channel outside 0 to 255.
     */
    private void logIfClamped(RequestedRgb request, RgbChannels channels) {
        if (request.isOutsideRange()) {
            ColorProblemLog.logClampedColor(this.getClass(), request, channels);
        }
    }

    /**
     * Returns the channels of a hex code. If the code is rejected, the problem is
     * written to the colour problem log first and then thrown again, so the code
     * that asked for the colour still sees it. Nothing is stored, so the colour
     * keeps its old value.
     *
     * @throws IllegalArgumentException if the code is not a valid hex colour
     */
    private RgbChannels convertHexToChannelsAndLogRejection(String hexCode) {
        try {
            return HexColorParser.convertHexToRgbChannels(hexCode);
        } catch (IllegalArgumentException exception) {
            ColorProblemLog.logRejectedHexColor(this.getClass(), hexCode, exception.getMessage());
            throw exception;
        }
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

        int paletteIndex = ColorPalette256Matcher.convertRgbTo256Index(red, green, blue);

        return String.format(Locale.ROOT, "%d;%d;%d", targetCode, SELECTOR, paletteIndex);
    }

    /**
     * Returns the part of a 16-colour sequence between the CSI prefix and the
     * closing m: the single code of the basic colour nearest to the given one.
     * Unlike the other modes it has no 38 or 48 prefix, because the code itself
     * says whether the colour is a foreground or a background.
     */
    private static String convertRgbTo16Color(int red, int green, int blue, int targetCode) {
        // The target code says whether this colour is a foreground or a background.
        boolean isBackground = (targetCode == BACKGROUND_TARGET_CODE);

        int colorCode = ColorPalette16Matcher.convertRgbTo16Code(red, green, blue, isBackground);

        return Integer.toString(colorCode);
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
        RequestedRgb request = new RequestedRgb(red, green, blue);
        RgbChannels channels = request.convertToClampedChannels();

        logIfClamped(request, channels);
        applyChannels(channels);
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
        RgbChannels channels = convertHexToChannelsAndLogRejection(hexCode);

        applyChannels(channels);
    }
}
