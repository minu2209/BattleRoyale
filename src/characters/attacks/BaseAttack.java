package characters.attacks;

import characters.Character;
import java.util.List;

// == Clase abstracta BaseAttack ========================================
// Contiene la lógica común a todos los ataques (patrón Template Method).
public abstract class BaseAttack implements AttackStrategy {

    // Cada ataque decide a quién golpea (recibe solo objetivos vivos)
    protected abstract List<Character> selectTargets(List<Character> targets);

    // Cada ataque decide cómo se anuncia
    protected abstract String getAttackMessage(Character attacker);

    @Override
    public String executeAttack(Character attacker, List<Character> targets) {
        // Descarta objetivos nulos o ya muertos
        List<Character> aliveTargets = (targets == null) ? List.of()
                : targets.stream().filter(Character::isAlive).toList();

        if (aliveTargets.isEmpty()) {
            return attacker.getName() + " finds no target";
        }

        StringBuilder log = new StringBuilder(getAttackMessage(attacker));

        // El daño se calcula una vez por ataque
        int totalDamage = attacker.getWeapon().calculateDamage() + attacker.getSpecialEffectBonus();

        for (Character target : selectTargets(aliveTargets)) {
            int effectiveDamage = target.receiveDamage(totalDamage);

            log.append("\n\t- ").append(target.getName())
                    .append(" takes ").append(effectiveDamage).append(" damage");

            // Efecto especial del atacante sobre el objetivo (p. ej. aturdir)
            appendEffect(log, attacker.applySpecialEffect(target));

            if (!target.isAlive()) {
                log.append(", ").append(target.getName()).append(" has been defeated!");
            }

            // Reacción del objetivo al golpe (p. ej. contraataque)
            appendEffect(log, target.onHitBy(attacker));
        }
        return log.toString();
    }

    // Añade el texto de un efecto al log solo si ha ocurrido algo
    private void appendEffect(StringBuilder log, String effect) {
        if (!effect.isEmpty()) {
            log.append(" ").append(effect);
        }
    }
}
