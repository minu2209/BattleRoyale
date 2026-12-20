package characters;

import characters.attacks.SingleAttack;
import util.RandomUtils;
import weapons.Sword;

// == Clase Human ======================================================
// Ataque: cuerpo a cuerpo, a un único objetivo.
// Habilidad especial: Shield Bash. 25% de devolver daño al ser golpeado.
public class Human extends MeleeCharacter {

    // == Constantes ===================================================
    private static final int MAX_HEALTH = 120;
    private static final int DEFENSE = 13;
    private static final int SPEED = 10;
    private static final int SHIELD_BASH_CHANCE = 25;
    private static final int SHIELD_BASH_DAMAGE = 6;

    // == Constructor ==================================================
    public Human(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new Sword(), new SingleAttack());
    }

    // == Shield Bash ==================================================
    @Override
    public String onHitBy(Character attacker) {
        if (!RandomUtils.roll(SHIELD_BASH_CHANCE)) {
            return "";
        }

        attacker.receivePureDamage(SHIELD_BASH_DAMAGE);
        String result = "[SHIELD BASH!] " + getName() + " counter-attacks " + attacker.getName() + " for " + SHIELD_BASH_DAMAGE + " damage!";

        return attacker.isAlive() ? result : result + ", " + attacker.getName() + " has been defeated!";
    }

    // == Descripción de la habilidad ==================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Shield Bash: " + SHIELD_BASH_CHANCE + "% chance to counter-attack for " + SHIELD_BASH_DAMAGE + " damage when hit.";
    }
}
