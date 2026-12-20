package characters;

import characters.attacks.AttackStrategy;
import weapons.Weapon;

// == Clase abstracta MeleeCharacter ===================================
// Representa un personaje de combate cuerpo a cuerpo.
public abstract class MeleeCharacter extends Character {

    // == Constructor ==================================================
    protected MeleeCharacter(String name, int maxHealth, int defense, int speed, Weapon weapon, AttackStrategy attackStrategy) {
        super(name, maxHealth, defense, speed, weapon, attackStrategy);
    }
}
