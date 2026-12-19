package characters;

import characters.attacks.SingleAttack;
import weapons.Sword;
import java.util.Random;

// == Clase Humano ========================================================
// Ataque: Cuerpo a cuerpo.
// Objetivo: Único.
// Habilidad especial: Shield Bash. Cada impacto recibido tiene un 20% de probabilidad de devolver daño.
public class Human extends MeleeCharacter {

    // == Constantes =====================================================
    private static final int MAX_HEALTH = 120;
    private static final int DEFENSE = 13;
    private static final int SPEED = 10;
    private static final int SHIELD_BASH_CHANCE = 25;
    private static final int SHIELD_BASH_DAMAGE = 6;

    // == Atributos =======================================================
    private final Random random = new Random();
    private Character lastAttacker = null;

    // == Constructor =====================================================
    public Human(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new Sword());
        setAttackStrategy(new SingleAttack());
    }

    // == Último atacante ================================================
    // Guarda quien es el último atacante para devolverle el daño de la habilidad especial.
    public void onAttackedBy(Character attacker) {this.lastAttacker = attacker;}

    // == Shield Bash ====================================================
    public String applySpecialEffect(Character attacker) {
        if (lastAttacker != null && lastAttacker.isAlive()) {
            if (random.nextInt(100) < SHIELD_BASH_CHANCE) {
                lastAttacker.receivePureDamage(SHIELD_BASH_DAMAGE);
                return "[SHIELD BASH!] " + getName() + " counter-attacks " + attacker.getName() + " for " + SHIELD_BASH_DAMAGE + " damage!";
            }
        }
        return "";
    }

    // == Habilidad especial =============================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Shield Bash: " + SHIELD_BASH_CHANCE + "% chance to counter-attack for " + SHIELD_BASH_DAMAGE + " damage when hit.";
    }

    // == Tipo de personaje ==============================================
    @Override
    public String getCharacterType() {return "Human";}

    // == Representación textual =========================================
    @Override
    public String toString() {return super.toString() + "\nAbility: " + getSpecialAbilityDescription();}
}
