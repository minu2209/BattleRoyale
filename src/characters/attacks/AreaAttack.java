package characters.attacks;

import characters.Character;
import java.util.List;

// == Clase AreaAttack =================================================
// Ataque en área: golpea a todos los objetivos.
public class AreaAttack extends BaseAttack {

    // == Selección de objetivos =======================================
    @Override
    protected List<Character> selectTargets(List<Character> aliveTargets) {
        return aliveTargets;
    }

    // == Mensajes del ataque ==========================================
    @Override
    protected String describeAttack(Character attacker) {
        return attacker.getName() + " performs area attack!";
    }

    @Override
    protected String describeHit(Character attacker, Character target, int damage) {
        return "\n\t- " + target.getName() + " takes " + damage + " damage";
    }

    // == Tipo de ataque ===============================================
    @Override
    public boolean isAreaAttack() {
        return true;
    }
}
