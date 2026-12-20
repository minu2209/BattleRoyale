import characters.Character;
import combat.Combat;
import combat.sides.Side;
import combat.turns.ITurnChooser;
import combat.turns.RandomTurnChooser;
import java.util.ArrayList;
import java.util.List;

/** Checks that the combat refuses wrong arguments and that it copies the lists it receives. */
class ValidationCheck {
    // --- FUNCS ---
    /**
     * Runs all the checks of wrong arguments and of the copied lists.
     */
    static void run() {
        ITurnChooser chooser = new RandomTurnChooser();
        Character livingFighter = CheckTools.fighter("A", 1);
        Character otherLivingFighter = CheckTools.fighter("B", 1);
        List<Character> listWithNullMember = new ArrayList<>();
        listWithNullMember.add(null);
        Character deadFighter = CheckTools.fighter("Dead", 1);
        deadFighter.receivePureDamage(1000);

        checkCombatRefusesWrongArguments(chooser, livingFighter, otherLivingFighter, listWithNullMember, deadFighter);
        checkRandomChooserRefusesWrongArguments(livingFighter, otherLivingFighter);
        checkListsAreCopied(chooser);
    }

    // --- HELPER FUNCS ---
    /**
     * Checks every wrong argument of the constructor of the combat.
     */
    private static void checkCombatRefusesWrongArguments(ITurnChooser chooser, Character livingFighter,
            Character otherLivingFighter, List<Character> listWithNullMember, Character deadFighter) {
        Class<IllegalArgumentException> refusal = IllegalArgumentException.class;
        List<Character> livingParty = List.of(livingFighter);
        List<Character> livingEnemies = List.of(otherLivingFighter);

        CheckTools.checkThrows("null party", refusal, () -> new Combat(null, livingEnemies, Side.PARTY, chooser, chooser));
        CheckTools.checkThrows("empty enemies", refusal,
                () -> new Combat(livingParty, List.of(), Side.PARTY, chooser, chooser));
        CheckTools.checkThrows("null member", refusal,
                () -> new Combat(listWithNullMember, livingEnemies, Side.PARTY, chooser, chooser));
        CheckTools.checkThrows("no living member", refusal,
                () -> new Combat(List.of(deadFighter), livingEnemies, Side.PARTY, chooser, chooser));
        CheckTools.checkThrows("null side", refusal, () -> new Combat(livingParty, livingEnemies, null, chooser, chooser));
        CheckTools.checkThrows("null party chooser", refusal,
                () -> new Combat(livingParty, livingEnemies, Side.PARTY, null, chooser));
        CheckTools.checkThrows("null enemy chooser", refusal,
                () -> new Combat(livingParty, livingEnemies, Side.PARTY, chooser, null));
    }

    /**
     * Checks the random chooser refuses a missing actor or a missing or empty list of opponents.
     */
    private static void checkRandomChooserRefusesWrongArguments(Character livingFighter, Character otherLivingFighter) {
        Class<IllegalArgumentException> refusal = IllegalArgumentException.class;
        ITurnChooser randomChooser = new RandomTurnChooser();

        CheckTools.checkThrows("random chooser null opponents", refusal,
                () -> randomChooser.chooseFor(livingFighter, null));
        CheckTools.checkThrows("random chooser empty opponents", refusal,
                () -> randomChooser.chooseFor(livingFighter, List.of()));
        CheckTools.checkThrows("random chooser null actor", refusal,
                () -> randomChooser.chooseFor(null, List.of(otherLivingFighter)));
    }

    /**
     * Checks that the combat keeps its own copy of the lists it was given.
     */
    private static void checkListsAreCopied(ITurnChooser chooser) {
        List<Character> mutableParty = new ArrayList<>(List.of(CheckTools.fighter("Z1", 5)));
        Combat combat = new Combat(mutableParty, List.of(CheckTools.fighter("Z2", 4)), Side.PARTY, chooser, chooser);

        mutableParty.clear();
        CheckTools.check("lists copied", combat.getParty().size() == 1);
    }
}
