package screen;

// --- LIBS ---
import helpers.ansi.color.BackgroundColor;
import helpers.ansi.color.ForegroundColor;

/**
 * Every colour of the game, in one place, so the look of the game is changed by
 * editing this file only. It is made for a dark terminal. The glyph colours have a
 * contrast of at least 4.5 to 1 against the background they are drawn on (the
 * WCAG limit for readable text), measured with the WCAG relative luminance
 * formula. The wall glyph is meant to be a quiet texture, so it has less.
 * <p>
 * Terminals with less than 24-bit colour get the nearest colour of their palette
 * (see ColorPalette16Matcher). These values were chosen so that, after that match,
 * the floor, the wall and the danger zone are still three different colours in
 * the 16 and the 256 colour modes. It has no instances: it only holds constants.
 */
public final class ColorPalette {
    // --- GLOBAL VARS ---
    // Backgrounds: the floor (and the doors, which are floor with a glyph) is the darkest, the wall is lighter, and
    // the zone an enemy group watches is red.
    public static final BackgroundColor FLOOR_BACKGROUND = BackgroundColor.hex("#181b25");
    public static final BackgroundColor WALL_BACKGROUND = BackgroundColor.hex("#4b5266");
    public static final BackgroundColor DANGER_ZONE_BACKGROUND = BackgroundColor.hex("#781e28");

    // Glyphs: the party is cyan, the doors yellow and the enemy groups white on the red of their zone, so no two
    // of them look alike.
    public static final ForegroundColor WALL_FOREGROUND = ForegroundColor.hex("#394055");
    public static final ForegroundColor CLOSED_DOOR_FOREGROUND = ForegroundColor.hex("#ffe63c");
    public static final ForegroundColor OPEN_DOOR_FOREGROUND = ForegroundColor.hex("#cfc9a8");
    public static final ForegroundColor PLAYER_FOREGROUND = ForegroundColor.hex("#3ce6e6");
    public static final ForegroundColor ENEMY_GROUP_FOREGROUND = ForegroundColor.hex("#fff0f0");

    // Text of the fight screens: the health goes from green to red, and what is not active (the dead, the passive
    // abilities) is muted grey. Each has a contrast of at least 5 to 1 against black and against the floor colour,
    // and in the 16 colour mode they are four different colours.
    public static final ForegroundColor HEALTH_HIGH_FOREGROUND = ForegroundColor.hex("#3cff5a");
    public static final ForegroundColor HEALTH_MEDIUM_FOREGROUND = ForegroundColor.hex("#f5d442");
    public static final ForegroundColor HEALTH_LOW_FOREGROUND = ForegroundColor.hex("#ff5a5a");
    public static final ForegroundColor MUTED_FOREGROUND = ForegroundColor.hex("#8a90a0");

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds constants.
     */
    private ColorPalette() {
    }
}
