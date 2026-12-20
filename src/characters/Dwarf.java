package characters;

import characters.attacks.AreaAttack;
import weapons.Axe;

// == Clase Dwarf ======================================================
// Ataque: cuerpo a cuerpo, en área.
// Habilidad especial: Berserker. Gana +3 de daño por cada 25% de vida perdida.
public class Dwarf extends MeleeCharacter {

    // == Constantes ===================================================
    private static final int MAX_HEALTH = 130;
    private static final int DEFENSE = 11;
    private static final int SPEED = 8;
    private static final int BERSERKER_BONUS_PER_STAGE = 3;
    private static final int STAGES = 4;
    // Vivo, como máximo puede haber perdido 3 de los 4 tramos.
    private static final int MAX_STAGES_LOST = STAGES - 1;

    // == Atributos ====================================================
    // Bonus del último ataque.
    private int lastBonus;

    // == Constructor ==================================================
    public Dwarf(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new Axe(), new AreaAttack());
    }

    // == Berserker ====================================================
    @Override
    public int calculateAttackBonus() {
        int healthLost = getMaxHealth() - getCurrentHealth();
        int stagesLost = Math.min(MAX_STAGES_LOST, healthLost * STAGES / getMaxHealth());
        lastBonus = stagesLost * BERSERKER_BONUS_PER_STAGE;
        return lastBonus;
    }

    @Override
    public String applySpecialEffect(Character target) {
        return lastBonus > 0 ? "[BERSERKER!] dmg: +" + lastBonus : "";
    }

    // == Descripción de la habilidad ==================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Berserker: gains +" + BERSERKER_BONUS_PER_STAGE + " ATK for every 25% health lost (max +" + (BERSERKER_BONUS_PER_STAGE * MAX_STAGES_LOST) + ").";
    }
}
