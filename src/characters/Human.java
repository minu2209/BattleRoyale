package characters;

import characters.attacks.SingleAttack;
import weapons.Sword;
import java.util.Random;

// == Clase Humano ========================================================
// Ataque: Cuerpo a cuerpo.
// Objetivo: Único.
// Habilidad especial: Shield Bash. Cada impacto recibido tiene un 25% de probabilidad de devolver daño.
public class Human extends MeleeCharacter {

    // == Constantes =====================================================
    private static final int MAX_HEALTH = 120;
    private static final int DEFENSE = 13;
    private static final int SPEED = 10;
    private static final int SHIELD_BASH_CHANCE = 25;
    private static final int SHIELD_BASH_DAMAGE = 6;

    // == Atributos =======================================================
    private final Random random = new Random();

    // == Constructor =====================================================
    public Human(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new Sword(), new SingleAttack());
    }

    // == Shield Bash ====================================================
    // Habilidad especial del humano: al ser golpeado, 25% de devolver daño puro al atacante.
    @Override
    public String onHitBy(Character attacker) {
        if (!isAlive() || !attacker.isAlive() || random.nextInt(100) >= SHIELD_BASH_CHANCE) {
            return "";
        }

        attacker.receivePureDamage(SHIELD_BASH_DAMAGE);
        String result = "[SHIELD BASH!] " + getName() + " counter-attacks " + attacker.getName()
                + " for " + SHIELD_BASH_DAMAGE + " damage!";

        return attacker.isAlive() ? result : result + " " + attacker.getName() + " has been defeated!";
    }

    // == Habilidad especial =============================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Shield Bash: " + SHIELD_BASH_CHANCE + "% chance to counter-attack for " + SHIELD_BASH_DAMAGE + " damage when hit.";
    }

    // == Tipo de personaje ==============================================
    @Override
    public String getCharacterType() {return "Human";}
}
