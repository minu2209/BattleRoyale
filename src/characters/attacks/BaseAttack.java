package characters.attacks;

import characters.Character;
import java.util.List;

// == Clase abstracta BaseAttack =======================================
// Lógica común de todos los ataques (patrón Template Method).
public abstract class BaseAttack implements AttackStrategy {

    // == Pasos que definen las subclases ==============================
    // Elige a quién golpea el ataque.
    protected abstract List<Character> selectTargets(List<Character> aliveTargets);

    // Texto inicial del ataque (puede ser vacío).
    protected abstract String describeAttack(Character attacker);

    // Texto de cada impacto.
    protected abstract String describeHit(Character attacker, Character target, int damage);

    // == Algoritmo común ==============================================
    @Override
    public final String executeAttack(Character attacker, List<Character> targets) {
        List<Character> aliveTargets = (targets == null) ? List.of() : targets.stream().filter(Character::isAlive).toList();

        if (aliveTargets.isEmpty()) {
            return attacker.getName() + " finds no target";
        }

        int totalDamage = attacker.getWeapon().calculateDamage() + attacker.calculateAttackBonus();
        StringBuilder log = new StringBuilder(describeAttack(attacker));

        for (Character target : selectTargets(aliveTargets)) {
            int effectiveDamage = target.receiveDamage(totalDamage);
            log.append(describeHit(attacker, target, effectiveDamage));

            // Efecto especial del atacante sobre el objetivo.
            appendIfPresent(log, attacker.applySpecialEffect(target));

            if (!target.isAlive()) {
                log.append(", ").append(target.getName()).append(" has been defeated!");
                continue;
            }

            // Reacción del objetivo al golpe (contraataque).
            appendIfPresent(log, target.onHitBy(attacker));

            // Si el contraataque ha matado al atacante, el ataque termina.
            if (!attacker.isAlive()) {
                break;
            }
        }
        return log.toString();
    }

    // == Utilidades ===================================================
    // Añade el texto de un efecto solo si ha ocurrido algo.
    private static void appendIfPresent(StringBuilder log, String effect) {
        if (!effect.isEmpty()) {
            log.append(' ').append(effect);
        }
    }
}
