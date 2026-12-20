package combat;

// --- LIBS ---
import characters.Character;
import combat.abilities.AbilityUser;
import combat.sides.Side;
import combat.sides.SideRoster;
import combat.turns.ITurnChooser;
import combat.turns.TurnChoice;
import combat.turns.TurnOutcome;
import combat.turns.TurnQueue;
import combat.turns.TurnResult;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One fight: the party against one enemy group. The side that opens is given
 * from outside (see StartingSidePicker), and the turn queue orders everybody by
 * attack speed. Each call of playNextTurn plays one turn: the next combatant
 * uses the ability its side's turn chooser picks, or loses its turn if it cannot
 * act. There is no fleeing: the fight ends when one side has no living member,
 * and when both sides end up with none at the same moment the party loses. The
 * combat never prints, it returns a TurnResult for the screen to show.
 */
public class Combat {
    // --- GLOBAL VARS ---
    private final SideRoster sideRoster;
    private final TurnQueue turnQueue;
    private final Map<Side, ITurnChooser> turnChooserOfSide = new EnumMap<>(Side.class);
    private Side winningSide; // null while the fight goes on

    // --- CONSTRUCTORS ---
    /**
     * Creates the fight and orders the first turns. The lists are copied, so the
     * caller changing its own lists later does not change the fight.
     *
     * @throws IllegalArgumentException if a side has no members, a null member or
     *                                  no living member, or the starting side or
     *                                  a turn chooser is null
     */
    public Combat(List<Character> party, List<Character> enemies, Side startingSide, ITurnChooser partyChooser,
            ITurnChooser enemyChooser) {
        CombatArgumentValidator.validateCombatArguments(party, enemies, startingSide, partyChooser, enemyChooser);

        this.sideRoster = new SideRoster(party, enemies);
        this.turnChooserOfSide.put(Side.PARTY, partyChooser);
        this.turnChooserOfSide.put(Side.ENEMIES, enemyChooser);
        this.turnQueue = new TurnQueue(this.sideRoster.getMembersOf(startingSide),
                this.sideRoster.getMembersOf(startingSide.getOpposingSide()));
    }

    // --- FUNCS ---
    /**
     * Plays the turn of the next combatant, then checks whether the fight is over.
     *
     * @throws IllegalStateException if the fight is already over
     */
    public TurnResult playNextTurn() {
        if (isOver()) {
            throw CombatProblemLog.logRefusedAction(Combat.class, "A turn was asked after the fight was over");
        }

        Character actor = this.turnQueue.takeNextLivingActor();
        TurnResult turnResult = playTurnOf(actor);

        this.turnQueue.sendToBack(actor);
        this.winningSide = this.sideRoster.findWinningSide();
        return turnResult;
    }

    /**
     * Returns true once one side has no living member.
     */
    public boolean isOver() {
        return this.winningSide != null;
    }

    // --- HELPER FUNCS ---
    /**
     * Plays the turn of one combatant: a stunned one loses it, and any other uses the
     * ability that the chooser of its side picks against the living opponents.
     */
    private TurnResult playTurnOf(Character actor) {
        boolean canAct = actor.canAct();

        if (!canAct) {
            actor.loseTurn(); // losing the turn is what ends the stun, so the next turn it acts again
            return new TurnResult(actor, TurnOutcome.LOST_TURN, actor.getName() + " is stunned and loses the turn");
        }

        Side actorSide = this.sideRoster.findSideOf(actor);
        List<Character> livingOpponents = this.sideRoster.findLivingMembersOf(actorSide.getOpposingSide());
        TurnChoice choice = this.turnChooserOfSide.get(actorSide).chooseFor(actor, livingOpponents);
        CombatArgumentValidator.validateTurnChoice(choice, livingOpponents);
        String attackDescription = AbilityUser.useAbility(actor, choice, livingOpponents);

        return new TurnResult(actor, TurnOutcome.ATTACKED, attackDescription);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the side that won, or an empty answer while the fight goes on.
     */
    public Optional<Side> getWinningSide() {
        return Optional.ofNullable(this.winningSide);
    }

    /**
     * Returns the living combatants of both sides in the order they will act, the
     * one whose turn is next first.
     */
    public List<Character> getUpcomingActors() {
        return this.turnQueue.getUpcomingLivingCombatants();
    }

    /**
     * Returns the members of the party, dead ones included. The list cannot be
     * changed.
     */
    public List<Character> getParty() {
        return this.sideRoster.getMembersOf(Side.PARTY);
    }

    /**
     * Returns the members of the enemy group, dead ones included. The list cannot
     * be changed.
     */
    public List<Character> getEnemies() {
        return this.sideRoster.getMembersOf(Side.ENEMIES);
    }
}
