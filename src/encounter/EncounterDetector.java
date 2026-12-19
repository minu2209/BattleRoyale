package encounter;

// --- LIBS ---
import combat.CombatProblemLog;
import enemy.EnemyGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import map.GridPosition;

/**
 * Knows which enemy groups are still standing on the map and finds the one that
 * has the party inside its zone. It does not start the fight.
 */
public class EncounterDetector {
    // --- GLOBAL VARS ---
    private final List<EnemyGroup> standingGroups;

    // --- CONSTRUCTORS ---
    /**
     * Creates a detector for these groups. The list is copied.
     *
     * @throws IllegalArgumentException if the list is null
     */
    public EncounterDetector(List<EnemyGroup> enemyGroups) {
        if (enemyGroups == null) {
            throw CombatProblemLog.logRejectedArgument(EncounterDetector.class,
                    "No enemy groups were assigned to the encounter detector");
        }
        this.standingGroups = new ArrayList<>(enemyGroups);
    }

    // --- FUNCS ---
    /**
     * Returns the first standing group that has the position inside its zone, or
     * an empty answer when none has.
     */
    public Optional<EnemyGroup> findGroupReaching(GridPosition partyPosition) {
        for (EnemyGroup group : this.standingGroups) {
            if (group.isPositionInsideZone(partyPosition)) {
                return Optional.of(group);
            }
        }
        return Optional.empty();
    }

    /**
     * Stops counting a group as standing, for example after it was defeated.
     */
    public void removeGroup(EnemyGroup group) {
        this.standingGroups.remove(group);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns how many groups are still standing.
     */
    public int getStandingGroupCount() {
        return this.standingGroups.size();
    }
}
