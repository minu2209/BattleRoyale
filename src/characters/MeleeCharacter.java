package characters;

import weapons.Weapon;

// == Clase abstracta MeleeCharacter ====================================
// Representa un personaje de combate cuerpo a cuerpo
public abstract class MeleeCharacter extends Character {

    // == Constructor ====================================================
    public MeleeCharacter(String name, int maxHealth, int defense, int speed, Weapon weapon) {
        super(name, maxHealth, defense, speed, weapon);
    }
}
