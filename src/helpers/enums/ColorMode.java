package helpers.enums;

/**
 * It's the terminal's colour depth.
 * The order goes from richest to poorest
 */
public enum ColorMode {
    TRUE_COLOR, // 24-bit, set directly with RGB values
    COLORS_256, // 8-bit, an index into a fixed 256-colour palette
    COLORS_16 // 4-bit, the basic ANSI colours
}
