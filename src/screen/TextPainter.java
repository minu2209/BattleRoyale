package screen;

// --- LIBS ---
import helpers.ansi.ANSI_Control;
import helpers.ansi.color.ForegroundColor;

/**
 * Paints pieces of text for the fight screens. With ANSI codes on, the text is
 * wrapped in the colour and a reset; with them off (consoles like the one of
 * Eclipse) the text comes back as it is, so the same pages work in both.
 */
public class TextPainter {
    // --- GLOBAL VARS ---
    private final boolean useAnsiCodes;

    // --- CONSTRUCTORS ---
    /**
     * Creates a painter that colours the text, or leaves it plain when the codes are off.
     */
    public TextPainter(boolean useAnsiCodes) {
        this.useAnsiCodes = useAnsiCodes;
    }

    // --- FUNCS ---
    /**
     * Returns the text in the colour, ended with a reset so the colour does not
     * carry over. Without ANSI codes it returns the text unchanged.
     */
    public String paint(String text, ForegroundColor color) {
        if (!this.useAnsiCodes) {
            return text;
        }
        return color.getEscapeSequence() + text + ANSI_Control.RESET;
    }
}
