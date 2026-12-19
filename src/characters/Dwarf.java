package characters;

import characters.attacks.AreaAttack;
import weapons.Axe;

// == Clase Enano ========================================================
// Ataque: Cuerpo a cuerpo.
// Objetivo: En área.
// Habilidad especial: Berserker. Gana +3 de daño por cada 25% de vida perdida.
public class Dwarf extends MeleeCharacter {

    // == Constantes =====================================================
    private static final int MAX_HEALTH = 130;
    private static final int DEFENSE = 11;
    private static final int SPEED = 8;
    private static final int BERSERKER_BONUS_PER_STAGE = 3;
    // Con 4 tramos de 25%, perder el 4º significa estar muerto: vivo, como máximo ha perdido 3
    private static final int MAX_STAGES = 3;

    // == Constructor ====================================================
    public Dwarf(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new Axe(), new AreaAttack());
    }

    // == Berserker ======================================================
    // Habilidad especial del enano: +3 de daño por cada 25% de vida perdida.
    // Se calcula con enteros para evitar errores de redondeo de los double.
    @Override
    public int getSpecialEffectBonus() {
        int healthLost = getMaxHealth() - getCurrentHealth();
        int stagesLost = Math.min(MAX_STAGES, healthLost * 4 / getMaxHealth());
        return stagesLost * BERSERKER_BONUS_PER_STAGE;
    }

    @Override
    public String applySpecialEffect(Character target) {
        int bonus = getSpecialEffectBonus();
        return bonus > 0 ? "[BERSERKER!] dmg: +" + bonus : "";
    }

    // == Habilidad especial =============================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Berserker: gains +" + BERSERKER_BONUS_PER_STAGE + " ATK for every 25% health lost (max +"
                + (BERSERKER_BONUS_PER_STAGE * MAX_STAGES) + ")";
    }

    // == Tipo de personaje ==============================================
    @Override
    public String getCharacterType() {return "Dwarf";}
}
