package helpers.interfaces;

// --- LIBS ---
import helpers.ansi.GlyphFormat;

/**
 * Anything that can say how it looks on screen: the glyph, its colour and its
 * styles. A cell asks it for the look to print, and does not need to know
 * whether the owner is a wall, a door, an enemy or a chest.
 */
public interface IGetFormat {
    /**
     * Returns how the owner looks right now. The returned format must only be
     * read: it can be shared by every owner in the same state.
     */
    GlyphFormat getFormat();
}
