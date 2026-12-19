package characters;

import weapons.Weapon;

// == Clase abstracta RangedCharacter ===================================
// Representa un personaje de combate a distancia
public abstract class RangedCharacter extends Character {

    // == Constructor ====================================================
    public RangedCharacter(String name, int maxHealth, int defense, int speed, Weapon weapon) {
        super(name, maxHealth, defense, speed, weapon);
    }
}
/// #H1 Hola