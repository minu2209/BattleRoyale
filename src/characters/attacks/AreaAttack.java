package characters.attacks;

import characters.Character;
import java.util.List;

// == Clase AreaAttack ==================================================
// Implementa una estrategia de ataque en área.
public class AreaAttack extends BaseAttack {

    // == Selección de objetivos ========================================
    // Golpea a todos los objetivos de la lista
    @Override
    protected List<Character> selectTargets(List<Character> targets) {
        return targets;
    }

    // == Mensaje del ataque ============================================
    @Override
    protected String getAttackMessage(Character attacker) {
        return attacker.getName() + " performs area attack!";
    }
}
