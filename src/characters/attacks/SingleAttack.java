package characters.attacks;

import characters.Character;
import java.util.List;

// == Clase SingleAttack ===============================================
// Ataque a un único objetivo.
public class SingleAttack extends BaseAttack {

    // == Selección de objetivos =======================================
    @Override
    protected List<Character> selectTargets(List<Character> aliveTargets) {
        return List.of(aliveTargets.getFirst());
    }

    // == Mensajes del ataque ==========================================
    @Override
    protected String describeAttack(Character attacker) {
        return "";
    }

    @Override
    protected String describeHit(Character attacker, Character target, int damage) {
        return attacker.getName() + " attacks " + target.getName() + " dealing " + damage + " damage";
    }

    // == Tipo de ataque ===============================================
    @Override
    public boolean isAreaAttack() {
        return false;
    }
}
