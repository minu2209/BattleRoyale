import characters.Character;
import characters.attacks.AttackStrategy;
import java.util.List;

/** An attack for the checks that kills the first target and the attacker at the same time. */
class MutualKillAttack implements AttackStrategy {
    // --- FUNCS ---
    /**
     * Kills the first target and the attacker at the same time.
     */
    @Override
    public String executeAttack(Character attacker, List<Character> targets) {
        targets.get(0).receivePureDamage(999);
        attacker.receivePureDamage(999);
        return "mutualKillAttack";
    }

    /**
     * Hits one target, not everyone.
     */
    @Override
    public boolean isAreaAttack() {
        return false;
    }
}
