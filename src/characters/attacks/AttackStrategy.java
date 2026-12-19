package characters.attacks;

import characters.Character;
import java.util.List;

// == Interfaz AttackStrategy ===========================================
// Define el comportamiento de las distintas estrategias de ataque.
public interface AttackStrategy {

    // == Ejecución del ataque ==========================================
    String executeAttack(characters.Character attacker, List<Character> targets);
}
