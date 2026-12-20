package characters;

import characters.attacks.SingleAttack;
import util.RandomUtils;
import weapons.Bow;

// == Clase Elf ========================================================
// Ataque: a distancia, a un único objetivo.
// Habilidad especial: Precision Shot. 35% de hacer un golpe crítico (daño x2).
public class Elf extends RangedCharacter {

    // == Constantes ===================================================
    private static final int MAX_HEALTH = 100;
    private static final int DEFENSE = 8;
    private static final int SPEED = 14;
    private static final int CRITICAL_CHANCE = 35;

    // == Atributos ====================================================
    // Indica si el último ataque fue crítico.
    private boolean lastCritical;

    // == Constructor ==================================================
    public Elf(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new Bow(), new SingleAttack());
    }

    // == Precision Shot ===============================================
    @Override
    public int calculateAttackBonus() {
        lastCritical = RandomUtils.roll(CRITICAL_CHANCE);
        return lastCritical ? getWeapon().getBaseDamage() : 0;
    }

    @Override
    public String applySpecialEffect(Character target) {
        return lastCritical ? "[CRITICAL HIT!]" : "";
    }

    // == Descripción de la habilidad ==================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Precision Shot: " + CRITICAL_CHANCE + "% chance to land a critical hit (x2 damage).";
    }
}
