package encounter;

// --- LIBS ---
import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import combat.turns.ITurnChooser;
import combat.turns.TurnChoice;
import java.util.function.Function;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import screen.ChoiceScreenDrawer;

/**
 * Lets the player decide the turn of a party member, like in a text RPG. First
 * the player selects an opponent, seeing its health, and confirms or picks
 * another. Then the abilities appear, with the area ones marked. In the ability
 * page the player can cancel to go back and pick another opponent. When every
 * ability of the member hits everyone, there is no opponent to select, so the
 * opponent page is skipped.
 */
public class PlayerTurnChooser implements ITurnChooser {
    // --- GLOBAL VARS ---
    private final MenuReader menuReader;
    private final ChoiceScreenDrawer choiceScreenDrawer;
    private final Function<Character, List<CombatAbility>> abilitiesOf;

    // --- CONSTRUCTORS ---
    /**
     * Creates a chooser that reads the keys with the menu reader, builds its pages
     * with the choice screen drawer, and asks the given function which abilities a
     * member has (normally AbilityCatalog::getAbilitiesOf).
     */
    public PlayerTurnChooser(MenuReader menuReader, ChoiceScreenDrawer choiceScreenDrawer,
            Function<Character, List<CombatAbility>> abilitiesOf) {
        this.menuReader = menuReader;
        this.choiceScreenDrawer = choiceScreenDrawer;
        this.abilitiesOf = abilitiesOf;
    }

    // --- FUNCS ---
    /**
     * Asks for the opponent and then for the ability, as many times as the player
     * cancels the ability page, and returns the last choice.
     *
     * @throws combat.FightAbandonedException if the player quits in a menu
     */
    @Override
    public TurnChoice chooseFor(Character actor, List<Character> livingOpponents) {
        List<CombatAbility> abilities = this.abilitiesOf.apply(actor);
        boolean needsTargetSelection = AbilityCatalog.needsTargetSelection(abilities);
        while (true) {
            Character target = livingOpponents.get(0);
            if (needsTargetSelection) {
                target = chooseTarget(actor, livingOpponents);
            }
            Optional<CombatAbility> ability = chooseAbility(actor, target, livingOpponents, abilities);
            if (ability.isPresent()) {
                return new TurnChoice(ability.get(), target);
            }
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Shows the opponents until the player confirms one. There is nothing to go
     * back to from here, so cancel does nothing and the page is shown again.
     */
    private Character chooseTarget(Character actor, List<Character> opponents) {
        OptionalInt chosenIndex = OptionalInt.empty();
        while (chosenIndex.isEmpty()) {
            chosenIndex = this.menuReader.chooseIndex(opponents.size(),
                    cursor -> this.choiceScreenDrawer.buildTargetPage(actor, opponents, cursor));
        }
        return opponents.get(chosenIndex.getAsInt());
    }

    /**
     * Shows the abilities. Returns the one the player confirms, or an empty answer
     * if the player cancels to pick another opponent.
     */
    private Optional<CombatAbility> chooseAbility(Character actor, Character target, List<Character> opponents,
            List<CombatAbility> abilities) {
        OptionalInt chosenIndex = this.menuReader.chooseIndex(abilities.size(),
                cursor -> this.choiceScreenDrawer.buildAbilityPage(actor, target, opponents, abilities, cursor));
        if (chosenIndex.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(abilities.get(chosenIndex.getAsInt()));
    }
}
