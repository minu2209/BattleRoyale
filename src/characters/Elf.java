package characters;

import characters.attacks.SingleAttack;
import weapons.Bow;
import java.util.Random;

// == Clase Elfo ==========================================================
// Ataque: A distancia.
// Objetivo: Único.
// Habilidad especial: Precision Shot. Cada impacto tiene un 35% de probabilidad de hacer daño crítico.
public class Elf extends RangedCharacter {

    // == Constantes ====================================================
    private static final int MAX_HEALTH = 100;
    private static final int DEFENSE = 8;
    private static final int SPEED = 14;
    private static final int CRITICAL_CHANCE = 35;

    // == Atributos =====================================================
    private final Random random = new Random();
    // Guarda si el último ataque fue crítico, para poder mostrarlo en el log
    private boolean lastCritical = false;

    // == Constructor ===================================================
    public Elf(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new Bow(), new SingleAttack());
    }

    // == Precision Shot ================================================
    // Habilidad especial del elfo: 35% de sumar el daño base del arco otra vez.
    @Override
    public int getSpecialEffectBonus() {
        lastCritical = random.nextInt(100) < CRITICAL_CHANCE;
        return lastCritical ? getWeapon().getBaseDamage() : 0;
    }

    @Override
    public String applySpecialEffect(Character target) {return lastCritical ? "[CRITICAL HIT!]" : "";}

    // == Habilidad especial ============================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Precision Shot: " + CRITICAL_CHANCE + "% chance to land a critical hit (x2 damage)";
    }

    // == Tipo de personaje =============================================
    @Override
    public String getCharacterType() {return "Elf";}
}
