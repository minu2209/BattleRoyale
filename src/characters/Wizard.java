package characters;

import characters.attacks.AreaAttack;
import util.RandomUtils;
import weapons.MagicStaff;

// == Clase Wizard =====================================================
// Ataque: a distancia, en área.
// Habilidad especial: Arcane Storm. 30% de aturdir a cada objetivo golpeado.
public class Wizard extends RangedCharacter {

    // == Constantes ===================================================
    private static final int MAX_HEALTH = 95;
    private static final int DEFENSE = 7;
    private static final int SPEED = 11;
    private static final int STUN_CHANCE = 30;

    // == Constructor ==================================================
    public Wizard(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new MagicStaff(), new AreaAttack());
    }

    // == Arcane Storm =================================================
    // No se aplica a los objetivos que han muerto con el golpe.
    @Override
    public String applySpecialEffect(Character target) {
        if (!target.isAlive() || !RandomUtils.roll(STUN_CHANCE)) {
            return "";
        }

        target.stun();
        return "[STUNNED!] " + target.getName() + " loses its next turn!";
    }

    // == Descripción de la habilidad ==================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Arcane Storm: " + STUN_CHANCE + "% chance to stun each target hit.";
    }
}
