package helpers.ansi;

// --- LIBS ---
import helpers.ansi.color.ForegroundColor;

/**
 * A glyph (the text drawn in one place of the map) with its text styles and
 * foreground colour. It builds only the escape sequence that turns them on.
 * Whoever
 * prints it must end with ANSI_Control.RESET, or the styles and colour carry
 * over
 * to whatever is printed next.
 */
public final class GlyphFormat {
    // --- GLOBAL VARS ---
    private String glyph;
    private ForegroundColor foregroundColor;
    private boolean isBold, isItalic, isUnderlined;

    // --- CONSTRUCTORS ---
    /**
     * Creates a glyph with a foreground colour and no styles.
     * A null glyph becomes a blank.
     * 
     * @throws IllegalArgumentException if the colour is null
     */
    public GlyphFormat(String glyph, ForegroundColor foregroundColor) {
        if (foregroundColor == null) {
            throw new IllegalArgumentException("No foreground colour was assigned to the glyph");
        }
        setGlyph(glyph);
        this.foregroundColor = foregroundColor;
    }

    /**
     * Creates a glyph with no foreground colour and no styles, so it shows in the
     * terminal's default colour. A null glyph becomes a blank.
     */
    public GlyphFormat(String glyph) {
        setGlyph(glyph);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the sequences that turn on the active styles, one after another,
     * followed by the foreground colour's sequence when there is one. The result is
     * empty when there are no styles and no colour.
     */
    private String buildFinalEscapeSequence() {
        final int BOLD = 1;
        final int ITALIC = 3;
        final int UNDERLINED = 4;

        String escapeSequence = "";
        if (isBold) {
            escapeSequence += ANSI_Control.CSI + BOLD + "m";
        }
        if (isItalic) {
            escapeSequence += ANSI_Control.CSI + ITALIC + "m";
        }
        if (isUnderlined) {
            escapeSequence += ANSI_Control.CSI + UNDERLINED + "m";
        }
        if (this.foregroundColor == null) {
            return escapeSequence;
        }
        escapeSequence += this.foregroundColor.getEscapeSequence();
        return escapeSequence;
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the glyph. It is never null.
     */
    public String getGlyph() {
        return this.glyph;
    }

    /**
     * Returns the foreground colour, or null if the glyph has none.
     */
    public ForegroundColor getForegroundColor() {
        return this.foregroundColor;
    }

    /**
     * Returns the escape sequence that turns on the styles and the colour of this
     * glyph. It does not include the glyph itself or the reset.
     */
    public String getEscapeSequence() {
        return buildFinalEscapeSequence();
    }

    /**
     * Turns bold on or off for this glyph.
     */
    public void setBold(boolean isBold) {
        this.isBold = isBold;
    }

    /**
     * Turns italic on or off for this glyph.
     */
    public void setItalic(boolean isItalic) {
        this.isItalic = isItalic;
    }

    /**
     * Turns underline on or off for this glyph.
     */
    public void setUnderlined(boolean isUnderlined) {
        this.isUnderlined = isUnderlined;
    }

    /**
     * Sets the glyph. A null glyph becomes a single space, so the glyph keeps a
     * width
     * of one column and only shows its background.
     */
    public void setGlyph(String glyph) {
        if (glyph == null) {
            this.glyph = " ";
            return;
        }
        this.glyph = glyph;
    }

    /**
     * Sets the foreground colour. A null colour removes it, so the glyph shows in
     * the
     * terminal's default colour.
     */
    public void setForegroundColor(ForegroundColor foregroundColor) {
        this.foregroundColor = foregroundColor;
    }
}
