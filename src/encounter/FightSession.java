package encounter;

// --- LIBS ---
import characters.Character;
import combat.abilities.AbilityCatalog;
import combat.Combat;
import combat.FightAbandonedException;
import combat.sides.Side;
import combat.sides.StartingSidePicker;
import combat.turns.RandomTurnChooser;
import combat.turns.TurnResult;
import enemy.EnemyGroup;
import input.KeyReader;
import input.PlayerKey;
import java.util.List;
import java.util.Optional;
import screen.ChoiceScreenDrawer;
import screen.FightScreenDrawer;
import screen.TerminalScreen;
import screen.TextPainter;

/**
 * Plays one fight on the screen: it flips the coin and shows the fight screen.
 * On each turn of a party member the player chooses the opponent and the ability
 * in menus (see PlayerTurnChooser); the enemies choose at random. After every
 * turn the screen shows what happened and waits for a key. It ends when one side
 * has fallen and the player has pressed a key to go on, or when the player quits.
 */
public class FightSession {
    // --- GLOBAL VARS ---
    private final List<Character> party;
    private final KeyReader keyReader;
    private final FightScreenDrawer fightScreenDrawer;
    private final TerminalScreen terminalScreen;
    private final PlayerTurnChooser playerTurnChooser;

    // --- CONSTRUCTORS ---
    /**
     * Creates a session for the party. The party keeps its health from fight to
     * fight, there is no healing yet.
     */
    public FightSession(List<Character> party, KeyReader keyReader, FightScreenDrawer fightScreenDrawer,
            TerminalScreen terminalScreen) {
        this.party = List.copyOf(party);
        this.keyReader = keyReader;
        this.fightScreenDrawer = fightScreenDrawer;
        this.terminalScreen = terminalScreen;
        TextPainter textPainter = new TextPainter(terminalScreen.usesAnsiCodes());
        this.playerTurnChooser = new PlayerTurnChooser(new MenuReader(keyReader, terminalScreen),
                new ChoiceScreenDrawer(textPainter), AbilityCatalog::getAbilitiesOf);
    }

    // --- FUNCS ---
    /**
     * Plays the whole fight of the party against the group and returns how it
     * ended: PARTY_WON, PARTY_LOST, or QUIT_REQUESTED if the player pressed Q.
     */
    public EncounterResult fightAgainst(EnemyGroup enemyGroup) {
        Side startingSide = StartingSidePicker.pickByCoinFlip();
        Combat combat = new Combat(this.party, enemyGroup.getMembers(), startingSide, this.playerTurnChooser,
                new RandomTurnChooser());
        showPage(this.fightScreenDrawer.buildOpeningScreen(combat, startingSide));
        if (hasPlayerPressedQuit()) {
            return EncounterResult.QUIT_REQUESTED;
        }
        return playTurnsUntilOver(combat);
    }

    // --- HELPER FUNCS ---
    /**
     * Plays turn after turn: each one is played, shown, and followed by a key.
     * Ends when the fight is over, or when the player quits at any point.
     */
    private EncounterResult playTurnsUntilOver(Combat combat) {
        int turnNumber = 1;
        while (!combat.isOver()) {
            Optional<TurnResult> turnResult = tryPlayNextTurn(combat);
            if (turnResult.isEmpty()) {
                return EncounterResult.QUIT_REQUESTED;
            }
            showPage(this.fightScreenDrawer.buildTurnScreen(combat, turnNumber, turnResult.get()));
            if (hasPlayerPressedQuit()) {
                return EncounterResult.QUIT_REQUESTED;
            }
            turnNumber++;
        }
        return findResultOf(combat);
    }

    /**
     * Plays the next turn. The answer is empty if the player left in a menu.
     */
    private Optional<TurnResult> tryPlayNextTurn(Combat combat) {
        try {
            return Optional.of(combat.playNextTurn());
        } catch (FightAbandonedException playerLeft) {
            return Optional.empty();
        }
    }

    /**
     * Gives the result of a fight that is over, from the side that won.
     */
    private EncounterResult findResultOf(Combat combat) {
        Side winningSide = combat.getWinningSide().orElseThrow();
        if (winningSide == Side.PARTY) {
            return EncounterResult.PARTY_WON;
        }
        return EncounterResult.PARTY_LOST;
    }

    /**
     * Wipes the terminal, so no line of the map stays, and shows the fight page.
     */
    private void showPage(String pageText) {
        this.terminalScreen.wipe();
        this.terminalScreen.showFromTop(pageText);
    }

    /**
     * Waits for one key. Returns true if it was Q, or the keyboard has no more keys.
     */
    private boolean hasPlayerPressedQuit() {
        PlayerKey pressedKey = this.keyReader.readNextKey();
        return pressedKey == PlayerKey.QUIT;
    }
}
