package combat;

/**
 * Thrown by a turn chooser when the player leaves the fight while the combat is
 * waiting for a decision, for example by pressing Q in a menu. It is the way to
 * get out of the menus, which are deep inside the turn, back to the fight session.
 */
public class FightAbandonedException extends RuntimeException {
    // --- GLOBAL VARS ---
    private static final long serialVersionUID = 1L;
    private static final String ABANDONED_MESSAGE = "The player left the fight";

    // --- CONSTRUCTORS ---
    /**
     * Creates the exception with the fixed message.
     */
    public FightAbandonedException() {
        super(ABANDONED_MESSAGE);
    }
}
