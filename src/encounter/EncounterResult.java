package encounter;

/**
 * What happened when the party stepped somewhere on the map.
 */
public enum EncounterResult {
    NO_ENCOUNTER,   // no enemy group was close, nothing happened
    PARTY_WON,      // the party fought a group and the whole group fell
    PARTY_LOST,     // the whole party fell, the game is lost
    QUIT_REQUESTED  // the player pressed Q in the middle of the fight
}
