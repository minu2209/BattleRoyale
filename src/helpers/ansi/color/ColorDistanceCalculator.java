package helpers.ansi.color;

/**
 * Measures how far apart two colours are. It has no state and is never created:
 * every function is static.
 */
public final class ColorDistanceCalculator {
    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private ColorDistanceCalculator() {
    }

    // --- FUNCS ---
    /**
     * Returns how far two colours are from each other: the sum of the squared
     * differences of their red, green and blue channels. It is never negative and
     * it is 0 only for equal colours. The root is not taken because it is only
     * used to find which candidate is smaller, and the order is the same.
     */
    public static int calculateSquaredDistance(int red, int green, int blue,
            int otherRed, int otherGreen, int otherBlue) {
        final int squaredDifferenceRed = calculateSquaredDifference(red, otherRed);
        final int squaredDifferenceGreen = calculateSquaredDifference(green, otherGreen);
        final int squaredDifferenceBlue = calculateSquaredDifference(blue, otherBlue);

        return squaredDifferenceRed + squaredDifferenceGreen + squaredDifferenceBlue;
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the squared difference between one channel of the original
     * colour and the same channel of the palette colour chosen for it. The
     * result is the square of the difference, so it is never negative.
     */
    private static int calculateSquaredDifference(int channelValue, int paletteChannelValue) {
        int channelDifference = (channelValue - paletteChannelValue);
        return channelDifference * channelDifference;
    }
}
