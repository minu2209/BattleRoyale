package combat.sides;

// --- LIBS ---
import characters.Character;
import java.util.ArrayList;
import java.util.List;

/**
 * Knows who is on each side of a fight and who is still alive. It answers
 * questions about the sides (who is the opponent, who is left, who won) and
 * never plays a turn.
 */
public class SideRoster {
    // --- GLOBAL VARS ---
    private final List<Character> party;
    private final List<Character> enemies;

    // --- CONSTRUCTORS ---
    /**
     * Keeps a copy of both lists, so the caller changing its own lists later does
     * not change the roster. The arguments are checked by the combat.
     */
    public SideRoster(List<Character> party, List<Character> enemies) {
        this.party = List.copyOf(party);
        this.enemies = List.copyOf(enemies);
    }

    // --- FUNCS ---
    /**
     * Returns the side that won, or null while both sides still have someone alive.
     * The party is checked first, so a party with no one left loses even if the
     * last enemy fell in the same turn.
     */
    public Side findWinningSide() {
        boolean isPartyDefeated = findLivingMembersOf(Side.PARTY).isEmpty();

        if (isPartyDefeated) {
            return Side.ENEMIES;
        }

        boolean areEnemiesDefeated = findLivingMembersOf(Side.ENEMIES).isEmpty();

        if (areEnemiesDefeated) {
            return Side.PARTY;
        }
        return null;
    }

    /**
     * Returns the side the combatant fights for.
     */
    public Side findSideOf(Character combatant) {
        boolean isInParty = this.party.contains(combatant);

        if (isInParty) {
            return Side.PARTY;
        }
        return Side.ENEMIES;
    }

    /**
     * Returns the members of the side that are still alive, in the order of the
     * side. The list is a copy.
     */
    public List<Character> findLivingMembersOf(Side side) {
        List<Character> livingMembers = new ArrayList<>();

        for (Character member : getMembersOf(side)) {
            if (member.isAlive()) {
                livingMembers.add(member);
            }
        }
        return livingMembers;
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the members of the side, dead ones included. The list cannot be
     * changed.
     */
    public List<Character> getMembersOf(Side side) {
        return switch (side) {
            case PARTY -> this.party;
            case ENEMIES -> this.enemies;
        };
    }
}
