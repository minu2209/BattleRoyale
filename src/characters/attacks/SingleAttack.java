package characters.attacks;

import characters.Character;
import java.util.List;

// == Clase SingleAttack ================================================
// Implementa una estrategia de ataque a objetivo único.
public class SingleAttack extends BaseAttack {

    // == Selección de objetivos ========================================
    // Solo golpea al primer objetivo de la lista
    @Override
    protected List<Character> selectTargets(List<Character> targets) {
        return List.of(targets.getFirst());
    }

    // == Mensaje del ataque ============================================
    @Override
    protected String getAttackMessage(Character attacker) {
        return attacker.getName() + " attacks!";
    }
}
