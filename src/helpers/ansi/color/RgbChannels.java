package helpers.ansi.color;

// --- LIBS ---
import java.util.Locale;

/**
 * The three channels of a colour, each always inside the range 0 to 255. It is
 * what every way of describing a colour (three numbers, a hex code) ends up as,
 * so the code that receives it does not need to know where it came from.
 */
public record RgbChannels(int red, int green, int blue) {
    // --- GLOBAL VARS ---
    public static final int MIN_CHANNEL_RANGE = 0;
    public static final int MAX_CHANNEL_RANGE = 255;

    // --- CONSTRUCTORS ---
    /**
     * Creates the channels. A value outside 0 to 255 is clamped to the nearest
     * limit, so a RgbChannels can never hold an invalid channel.
     */
    public RgbChannels {
        red = clampChannel(red);
        green = clampChannel(green);
        blue = clampChannel(blue);
    }

    // --- FUNCS ---
    /**
     * Returns the colour as a hex code in the form #RRGGBB, with capital letters.
     */
    public String convertToHexCode() {
        return String.format(Locale.ROOT, "#%02X%02X%02X", this.red, this.green, this.blue);
    }

    /**
     * Returns the colour written the way CSS writes colours, such as
     * rgb(255, 0, 7). Editors that draw colour squares understand this form.
     */
    public String convertToRgbText() {
        return String.format(Locale.ROOT, "rgb(%d, %d, %d)", this.red, this.green, this.blue);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the channel value limited to the range MIN_CHANNEL_RANGE to
     * MAX_CHANNEL_RANGE.
     */
    private static int clampChannel(int channelValue) {
        return Math.clamp(channelValue, MIN_CHANNEL_RANGE, MAX_CHANNEL_RANGE);
    }
}
