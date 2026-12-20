package helpers.ansi;

public final class ANSI_Control {
    // --- GLOBAL VARS ---
    public static final String ESC = "\033";
    public static final String CSI = ESC + "[";
    // Resets every colour and style set before it (SGR 0). The terminal keeps its
    // last colour and styles until told otherwise, so every printed glyph must end
    // with this.
    public static final String RESET = CSI + "0m";

    // --- CONSTRUCTORS ---
    private ANSI_Control() {
    }
}
