package map;

// --- LIBS ---
import helpers.ansi.color.BackgroundColor;
import helpers.ansi.GlyphFormat;
import helpers.interfaces.IGetFormat;
import helpers.interfaces.IReactToPlayer;
import java.util.ArrayList;
import java.util.List;

/**
 * One position of the map. It has a background colour, a flag that says whether
 * the player can walk on it, the listeners to notify when the player steps on
 * it, and one slot for whatever stands on it (the player, an enemy, a chest).
 * Its own class answers how the terrain looks (getFormat): a wall, a floor or a
 * door. The terrain look is never replaced when something stands on the cell, so
 * it shows again when the slot is cleared.
 */
public abstract class Cell implements IGetFormat {
    // --- GLOBAL VARS ---
    private BackgroundColor backgroundColor;
    private final boolean walkable;
    private final List<IReactToPlayer> listeners = new ArrayList<>();
    private IGetFormat entity; // null while nothing stands on the cell

    // --- CONSTRUCTORS ---
    /**
     * Creates a cell with a background colour.
     * Listeners are added later with subscribe.
     *
     * @throws IllegalArgumentException if the background colour is null
     */
    protected Cell(BackgroundColor backgroundColor, boolean walkable) {
        if (backgroundColor == null) {
            throw MapProblemLog.logRejectedArgument(this.getClass(), "No background colour was assigned to the cell");
        }
        this.backgroundColor = backgroundColor;
        this.walkable = walkable;
    }

    /**
     * Creates a cell with no background colour, so it shows the terminal's default
     * colour. Listeners are added later with subscribe.
     */
    protected Cell(boolean walkable) {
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
     * which is the case of a wall.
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

    /**
     * Puts the owner of whatever stands on this cell in its slot. It replaces
     * whatever was in the slot, so the caller checks hasEntity first when that
     * matters, as the spawner does.
     *
     * @throws IllegalArgumentException if the entity is null, use clearEntity to
     *                                  empty the slot
     */
    public void setEntity(IGetFormat entity) {
        if (entity == null) {
            throw MapProblemLog.logRejectedArgument(this.getClass(),
                    "No entity was assigned to the cell, use clearEntity to empty it");
        }
        this.entity = entity;
    }

    /**
     * Empties the slot, so the cell shows its terrain look again.
     */
    public void clearEntity() {
        this.entity = null;
    }

    /**
     * Returns true if something stands on this cell.
     */
    public boolean hasEntity() {
        return this.entity != null;
    }

    /**
     * Returns the look the screen shows for this cell: the one of what stands on
     * it when there is something, otherwise the terrain look. The background
     * always comes from the cell, see getBackgroundColor.
     */
    public GlyphFormat getVisibleFormat() {
        if (this.entity == null) {
            return this.getFormat();
        }
        return this.entity.getFormat();
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the background colour, or null if the cell has none, so it shows the
     * terminal's default.
     */
    public BackgroundColor getBackgroundColor() {
        return this.backgroundColor;
    }

    /**
     * Returns true if the player can step on this cell.
     */
    public boolean isWalkable() {
        return this.walkable;
    }

    /**
     * Replaces the background colour of this cell, a null color can be used, to
     * remove it.
     */
    public void setBackgroundColor(BackgroundColor backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
