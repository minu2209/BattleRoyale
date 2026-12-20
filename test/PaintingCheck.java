import characters.Character;
import characters.CharacterType;
import combat.abilities.AbilityCatalog;
import java.util.List;
import screen.ChoiceScreenDrawer;
import screen.ColorPalette;
import screen.TextPainter;

/** Checks the colours of the fight pages: plain mode stays plain, and health and the passive line get their colour. */
class PaintingCheck {
    // --- GLOBAL VARS ---
    private static final String COLOUR_CODES = "\u001B\\[[0-9;]*m";

    // --- FUNCS ---
    /**
     * Runs all the checks of the colours.
     */
    static void run() {
        checkPlainPainterChangesNothing();
        checkPaintedPageIsThePlainPageWithColours();
        checkHealthColourFollowsHowMuchIsLeft();
        checkPassiveLineIsMutedAndLabelled();
    }

    // --- HELPER FUNCS ---
    /**
     * Builds the ability page of the elf against one opponent, with the painter given.
     */
    private static String buildElfPage(TextPainter painter, Character elf, Character opponent) {
        ChoiceScreenDrawer drawer = new ChoiceScreenDrawer(painter);

        return drawer.buildAbilityPage(elf, opponent, List.of(opponent), AbilityCatalog.getAbilitiesOf(elf), 0);
    }

    /**
     * Checks that with the ANSI codes off no escape character is printed.
     */
    private static void checkPlainPainterChangesNothing() {
        Character elf = CharacterType.ELF.create("Bruno");
        String plainPage = buildElfPage(new TextPainter(false), elf, CheckTools.fighter("Goblin", 5));

        CheckTools.check("plain mode has no escape character", !plainPage.contains("\u001B"));
        String paintedText = new TextPainter(false).paint("x", ColorPalette.MUTED_FOREGROUND);
        CheckTools.check("plain painter returns the text", paintedText.equals("x"));
    }

    /**
     * Checks that taking the colour codes out of the painted page gives the plain page, so
     * the columns line up in both modes.
     */
    private static void checkPaintedPageIsThePlainPageWithColours() {
        Character elf = CharacterType.ELF.create("Bruno");
        Character opponent = CheckTools.fighter("Goblin", 5);
        String plainPage = buildElfPage(new TextPainter(false), elf, opponent);
        String paintedPage = buildElfPage(new TextPainter(true), elf, opponent);

        CheckTools.check("painted page has colours", paintedPage.contains("\u001B["));
        CheckTools.check("same text without the colours", paintedPage.replaceAll(COLOUR_CODES, "").equals(plainPage));
    }

    /**
     * Checks green at full health, yellow when hurt, red when close to dying and muted when dead.
     */
    private static void checkHealthColourFollowsHowMuchIsLeft() {
        Character opponent = CheckTools.fighter("Goblin", 5);
        Character elf = CharacterType.ELF.create("Bruno");
        TextPainter painter = new TextPainter(true);

        CheckTools.check("full health is green", buildElfPage(painter, elf, opponent)
                .contains(ColorPalette.HEALTH_HIGH_FOREGROUND.getEscapeSequence() + "HP 100/100"));
        elf.receivePureDamage(50);
        CheckTools.check("half health is yellow", buildElfPage(painter, elf, opponent)
                .contains(ColorPalette.HEALTH_MEDIUM_FOREGROUND.getEscapeSequence() + "HP  50/100"));
        elf.receivePureDamage(40);
        CheckTools.check("almost dead is red", buildElfPage(painter, elf, opponent)
                .contains(ColorPalette.HEALTH_LOW_FOREGROUND.getEscapeSequence() + "HP  10/100"));
        elf.receivePureDamage(10);
        CheckTools.check("dead is muted", buildElfPage(painter, elf, opponent)
                .contains(ColorPalette.MUTED_FOREGROUND.getEscapeSequence() + "HP   0/100"));
    }

    /**
     * Checks that the passive ability has its own muted line, named Passive, and no cursor mark.
     */
    private static void checkPassiveLineIsMutedAndLabelled() {
        Character elf = CharacterType.ELF.create("Bruno");
        String paintedPage = buildElfPage(new TextPainter(true), elf, CheckTools.fighter("Goblin", 5));
        String mutedStart = "  " + ColorPalette.MUTED_FOREGROUND.getEscapeSequence() + "Passive";

        CheckTools.check("passive line is muted, labelled and not marked", paintedPage.contains(mutedStart));
        CheckTools.check("passive line has the ability text", paintedPage.contains("Precision Shot"));
    }
}
