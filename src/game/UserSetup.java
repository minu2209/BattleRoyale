package game;

import characters.CharacterType;

// == Record UserSetup =================================================
// Nombre y tipo de personaje elegidos por un usuario.
public record UserSetup(String name, CharacterType characterType) {}
