package characters;

import characters.attacks.AttackStrategy;
import weapons.Weapon;

// == Clase abstracta RangedCharacter ==================================
// Representa un personaje de combate a distancia.
public abstract class RangedCharacter extends Character {

    // == Constructor ==================================================
    protected RangedCharacter(String name, int maxHealth, int defense, int speed, Weapon weapon, AttackStrategy attackStrategy) {
        super(name, maxHealth, defense, speed, weapon, attackStrategy);
    }
}
