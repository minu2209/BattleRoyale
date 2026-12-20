package helpers.ansi.color;

// --- LIBS ---
import java.util.Locale;

/**
 * The three numbers somebody asked for a colour, exactly as they were given, even
 * when they are outside 0 to 255. It exists so the request can be kept next to
 * the valid colour made from it, for example to write both in a log. It is the
 * only one of the two that can hold an invalid value.
 */
public record RequestedRgb(int red, int green, int blue) {
    // --- FUNCS ---
    /**
     * Returns true when at least one channel is outside the range 0 to 255, which
     * means turning this request into valid channels changes the colour.
     */
    public boolean isOutsideRange() {
        boolean isRedOutsideRange = isChannelOutsideRange(this.red);
        boolean isGreenOutsideRange = isChannelOutsideRange(this.green);
        boolean isBlueOutsideRange = isChannelOutsideRange(this.blue);

        return (isRedOutsideRange || isGreenOutsideRange || isBlueOutsideRange);
    }

    /**
     * Returns the valid channels for this request. Every channel outside 0 to 255
     * is moved to the nearest limit.
     */
    public RgbChannels convertToClampedChannels() {
        return new RgbChannels(this.red, this.green, this.blue);
    }

    /**
     * Returns the request written the way CSS writes colours, such as
     * rgb(300, -5, 7), with the numbers exactly as they were asked for.
     */
    public String convertToRgbText() {
        return String.format(Locale.ROOT, "rgb(%d, %d, %d)", this.red, this.green, this.blue);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns true when the channel value is below the minimum or above the
     * maximum of a valid channel.
     */
    private static boolean isChannelOutsideRange(int channelValue) {
        boolean isBelowMinimum = (channelValue < RgbChannels.MIN_CHANNEL_RANGE);
        boolean isAboveMaximum = (channelValue > RgbChannels.MAX_CHANNEL_RANGE);

        return (isBelowMinimum || isAboveMaximum);
    }
}
