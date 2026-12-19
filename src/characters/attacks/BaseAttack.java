package characters.attacks;

import characters.Character;
import java.util.List;

// == Clase abstracta BaseAttack ========================================
// Contiene la lógica común a todos los ataques.
public abstract class BaseAttack implements AttackStrategy {

    // Cada ataque decide a quién golpea
    protected abstract List<Character> selectTargets(List<Character> targets);

    // Cada ataque decide cómo se anuncia
    protected abstract String getAttackMessage(Character attacker);

    @Override
    public String executeAttack(Character attacker, List<Character> targets) {
        if (targets == null || targets.isEmpty()) {
            return attacker.getName() + " finds no target";
        }

        StringBuilder log = new StringBuilder(getAttackMessage(attacker));

        // El daño se calcula una vez por ataque
        int totalDamage = attacker.getWeapon().calculateDamage() + attacker.getSpecialEffectBonus();

        for (Character target : selectTargets(targets)) {
            target.onAttackedBy(attacker);
            int effectiveDamage = target.receiveDamage(totalDamage);

            log.append("\n\t- ").append(target.getName())
                    .append(" takes ").append(effectiveDamage).append(" damage");

            String specialEffect = attacker.applySpecialEffect(target);
            if (!specialEffect.isEmpty()) {
                log.append(" ").append(specialEffect);
            }

            if (!target.isAlive()) {
                log.append(", ").append(target.getName()).append(" has been defeated!");
            }
        }
        return log.toString();
    }
}