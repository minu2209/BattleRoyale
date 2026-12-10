package map;

// --- LIBS ---
import helpers.interfaces.IReactToPlayer;
import java.util.List;
import java.util.ArrayList;

public class Cell {
    // --- GLOBAL VARS ---
    private Color backgroundColor; // implement the Color class
    private GlyphFormat glyph;
    private final boolean walkable;
    private List<IReactToPlayer> listeners = new ArrayList<>();

    // --- CONSTRUCTORS ---
    public Cell(Color backgroundColor, GlyphFormat glyph, boolean walkable) {
        this.backgroundColor = backgroundColor;
        this.glyph = glyph;
        this.walkable = walkable;
    }

    // --- FUNCS ---
    public void subscribe(IReactToPlayer listener) {
        listeners.add(listener);
    }

    public void unsubscribe(IReactToPlayer listener) {
        listeners.remove(listener);
    }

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
    public Color getBackgroundColor() {
        return this.backgroundColor;
    }

    public GlyphFormat getGlyph() {
        return this.glyph;
    }

    public boolean isWalkable() {
        return this.walkable;
    }

    public void setGlyph(GlyphFormat glyph) {
        this.glyph = glyph;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
