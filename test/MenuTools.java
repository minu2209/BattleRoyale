import characters.attacks.AreaAttack;
import characters.attacks.SingleAttack;
import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.abilities.CombatAbility;
import combat.FightAbandonedException;
import combat.turns.TurnChoice;
import encounter.MenuReader;
import encounter.PlayerTurnChooser;
import input.KeyReader;
import java.io.ByteArrayInputStream;
import java.util.function.Function;
import java.util.List;
import screen.ChoiceScreenDrawer;
import screen.TerminalScreen;
import screen.TextPainter;

/** Helpers of the menu checks: three goblins, three kinds of hero, and a keyboard that types given keys. */
class MenuTools {
    // --- GLOBAL VARS ---
    static final CombatAbility SINGLE_ABILITY = new CombatAbility("Attack", "Hits the chosen enemy.", false,
            new SingleAttack());
    static final CombatAbility AREA_ABILITY = new CombatAbility("Area attack", "AREA: hits every enemy.", true,
            new AreaAttack());

    // --- CONSTRUCTORS ---
    /**
     * Blocks creating objects, because the class only holds static functions.
     */
    private MenuTools() {
    }

    // --- NESTED CLASSES ---
    /** Who decides, against whom, and which abilities the hero has. */
    record Setup(Character hero, List<Character> opponents, Function<Character, List<CombatAbility>> abilitiesOf) {
    }

    /** What the chooser did with the typed keys: its choice, or whether the player left, and what it printed. */
    record MenuRun(TurnChoice choice, boolean hasLeft, String printed) {
    }

    // --- FUNCS ---
    /**
     * Creates three enemies with different health, so the pages show different numbers.
     */
    static List<Character> createGoblins() {
        Character first = new TestFighter("Goblin A", 100, 0, 1, 1);
        Character second = new TestFighter("Goblin B", 80, 0, 1, 1);
        Character third = new TestFighter("Goblin C", 60, 0, 1, 1);
        second.receivePureDamage(10);
        return List.of(first, second, third);
    }

    /**
     * A hero that has a single ability and an area ability, to try the cursor and cancel.
     */
    static Setup createHeroWithTwoAbilities() {
        return new Setup(CheckTools.fighter("Hero", 1), createGoblins(), hero -> List.of(SINGLE_ABILITY, AREA_ABILITY));
    }

    /**
     * A hero whose class has an area attack, with the abilities given by the real catalog.
     */
    static Setup createAreaHeroWithTheRealCatalog() {
        Character areaHero = new TestFighter("Area hero", 100, 0, 1, 10, new AreaAttack());
        return new Setup(areaHero, createGoblins(), AbilityCatalog::getAbilitiesOf);
    }

    /**
     * Lets the chooser decide a turn of the setup with the typed keys.
     */
    static MenuRun typeKeys(String typedKeys, boolean lineBreakConfirms, Setup setup) {
        KeyReader keyReader = new KeyReader(new ByteArrayInputStream(typedKeys.getBytes()));
        keyReader.setLineBreakConfirms(lineBreakConfirms);
        PlayerTurnChooser chooser = new PlayerTurnChooser(new MenuReader(keyReader, new TerminalScreen(false)),
                new ChoiceScreenDrawer(new TextPainter(false)), setup.abilitiesOf());
        TurnChoice[] choice = new TurnChoice[1];
        boolean[] hasLeft = new boolean[1];
        String printed = OutputCapture.captureOutputOf(() -> {
            try {
                choice[0] = chooser.chooseFor(setup.hero(), setup.opponents());
            } catch (FightAbandonedException playerLeft) {
                hasLeft[0] = true;
            }
        });
        return new MenuRun(choice[0], hasLeft[0], printed);
    }

    /**
     * Types the keys with Enter off, for a hero with two abilities.
     */
    static MenuRun typeKeysForTwoAbilities(String typedKeys) {
        return typeKeys(typedKeys, false, createHeroWithTwoAbilities());
    }

    /**
     * Checks that the choice has the expected ability and the opponent at the index.
     */
    static boolean isChoice(MenuRun menuRun, CombatAbility expectedAbility, int opponentIndex, Setup setup) {
        if (menuRun.choice() == null) {
            return false;
        }
        if (menuRun.choice().ability() != expectedAbility) {
            return false;
        }
        return menuRun.choice().target() == setup.opponents().get(opponentIndex);
    }
}
