package map;

// --- LIBS ---
import helpers.interfaces.IReactToPlayer;
import java.util.List;
import java.util.ArrayList;
import helpers.ansi.BackgroundColor;
import helpers.ansi.GlyphFormat;

/**
 * One position of the map: its background colour, the glyph drawn over it,
 * whether
 * the player can walk on it, and the listeners to notify when the player steps
 * on it.
 */
public class Cell {
    // --- GLOBAL VARS ---
    private BackgroundColor backgroundColor;
    private GlyphFormat glyph;
    private final boolean walkable;
    private final List<IReactToPlayer> listeners = new ArrayList<>();

    // --- CONSTRUCTORS ---
    /**
     * Creates a cell with no listeners. The glyph is drawn over the background
     * colour.
     */
    public Cell(BackgroundColor backgroundColor, GlyphFormat glyph, boolean walkable) {
        this.backgroundColor = backgroundColor;
        this.glyph = glyph;
        this.walkable = walkable;
    }

    // --- FUNCS ---
    /**
     * Adds a listener that will be notified when the player steps on this cell.
     */
    public void subscribe(IReactToPlayer listener) {
        listeners.add(listener);
    }

    /**
     * Removes a listener. Calling it while notifyListeners is looping throws a
     * ConcurrentModificationException, which is still to be handled.
     */
    public void unsubscribe(IReactToPlayer listener) {
        listeners.remove(listener);
    }

    /**
     * Calls reactToPlayer on every listener. Returns at once when there are none,
     * which
     * is the case of a wall.
     */
    public void notifyListeners() {
        if (listeners.isEmpty()) { // Guard clause for the wall case
            return;
        }

        for (IReactToPlayer listener : listeners) {
            listener.reactToPlayer(); // TODO: Possibly it will get passed a type player, will see when we get to that
            // part of the code, so might have to change its type later on
        }
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the background colour of this cell.
     */
    public BackgroundColor getBackgroundColor() {
        return this.backgroundColor;
    }

    /**
     * Returns the glyph drawn over the background.
     */
    public GlyphFormat getGlyph() {
        return this.glyph;
    }

    /**
     * Returns true if the player can step on this cell.
     */
    public boolean isWalkable() {
        return this.walkable;
    }

    /**
     * Replaces the glyph drawn over the background.
     */
    public void setGlyph(GlyphFormat glyph) {
        this.glyph = glyph;
    }

    /**
     * Replaces the background colour of this cell.
     */
    public void setBackgroundColor(BackgroundColor backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
