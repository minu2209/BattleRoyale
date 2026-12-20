package characters.attacks;

import characters.Character;
import java.util.List;

// == Interfaz AttackStrategy ==========================================
// Define cómo ataca un personaje (patrón Strategy).
public interface AttackStrategy {

    // == Ejecución del ataque =========================================
    // Ejecuta el ataque y devuelve el texto que lo describe.
    String executeAttack(Character attacker, List<Character> targets);

    // == Tipo de ataque ===============================================
    // Indica si el ataque golpea a todos los enemigos.
    boolean isAreaAttack();
}
