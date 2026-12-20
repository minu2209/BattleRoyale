package helpers.ansi.color;

/**
 * A candidate palette entry: its index in the palette it was found in and how
 * far its real colour is from the requested one.
 */
public record PaletteMatch(int index, int distance) {
}
