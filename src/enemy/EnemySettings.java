package enemy;

/**
 * The numbers that shape the enemies on the map. They are plain constants, so
 * they can be changed in one place. It has no instances.
 */
public final class EnemySettings {
    // --- GLOBAL VARS ---
    /** How many cells away, in each direction, an enemy group notices the party. My pick, still to be decided. */
    public static final int ZONE_RADIUS_IN_CELLS = 3;
    /** How many enemies stand together in one group. A placeholder, still to be decided. */
    public static final int MEMBERS_PER_GROUP = 2;

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds constants.
     */
    private EnemySettings() {
    }
}
