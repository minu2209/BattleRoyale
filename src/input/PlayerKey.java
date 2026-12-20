package input;

/**
 * What a pressed key means to the game, whatever key it was: W, K and the up
 * arrow all mean UP. CONFIRM and CANCEL are used in the menus. OTHER is any key the game does not use.
 */
public enum PlayerKey {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    CONFIRM,
    CANCEL,
    QUIT,
    OTHER
}
