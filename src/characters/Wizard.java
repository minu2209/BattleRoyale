package characters;

import characters.attacks.AreaAttack;
import weapons.MagicStaff;
import java.util.Random;

// == Clase Mago =======================================================
// Ataque: A distancia.
// Objetivo: En área.
// Habilidad especial: Arcane Storm. Cada impacto del hechizo tiene un 30% de aturdir al objetivo.
public class Wizard extends RangedCharacter {

    // == Constantes =====================================================
    private static final int MAX_HEALTH = 95;
    private static final int DEFENSE = 7;
    private static final int SPEED = 11;
    private static final int STUN_CHANCE = 30;

    // == Atributos ======================================================
    private final Random random = new Random();

    // == Constructor ====================================================
    public Wizard(String name) {
        super(name, MAX_HEALTH, DEFENSE, SPEED, new MagicStaff(), new AreaAttack());
    }

    // == Arcane Storm ===================================================
    // Habilidad especial del mago: 30% de aturdir a cada objetivo golpeado.
    // No se aplica a objetivos que han muerto con el golpe.
    @Override
    public String applySpecialEffect(Character target) {
        if (!target.isAlive() || random.nextInt(100) >= STUN_CHANCE) {
            return "";
        }

        target.stun();
        return "[STUNNED!] " + target.getName() + " loses its next turn!";
    }

    // == Habilidad especial ============================================
    @Override
    public String getSpecialAbilityDescription() {
        return "Arcane Storm: " + STUN_CHANCE + "% chance to stun each target hit";
    }

    // == Tipo de personaje =============================================
    @Override
    public String getCharacterType() {return "Wizard";}
}
