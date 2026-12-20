/** Checks the menus of the turn of a party member: choosing, moving the cursor, cancelling and leaving. */
class MenuCheck {
    // --- FUNCS ---
    /**
     * Runs all the checks of the menus.
     */
    static void run() {
        checkConfirmingEverythingGivesTheFirstOfEach();
        checkCursorMovesAndWraps();
        checkCancellingTheAbilityGoesBackToTheOpponent();
        checkCancelDoesNothingInTheOpponentPage();
        checkLeavingTheMenus();
        MenuPagesCheck.run();
    }

    // --- HELPER FUNCS ---
    /**
     * Confirms the opponent and then the ability with no other key.
     */
    private static void checkConfirmingEverythingGivesTheFirstOfEach() {
        MenuTools.Setup setup = MenuTools.createHeroWithTwoAbilities();
        MenuTools.MenuRun menuRun = MenuTools.typeKeys("ee", false, setup);

        CheckTools.check("e e: first ability on first opponent",
                MenuTools.isChoice(menuRun, MenuTools.SINGLE_ABILITY, 0, setup));
        CheckTools.check("the player did not leave", !menuRun.hasLeft());
    }

    /**
     * Moves the cursor of the opponents and of the abilities, also past both ends.
     */
    private static void checkCursorMovesAndWraps() {
        MenuTools.Setup setup = MenuTools.createHeroWithTwoAbilities();

        CheckTools.check("s moves to the second opponent", MenuTools.isChoice(
                MenuTools.typeKeys("see", false, setup), MenuTools.SINGLE_ABILITY, 1, setup));
        CheckTools.check("w on the first goes to the last", MenuTools.isChoice(
                MenuTools.typeKeys("wee", false, setup), MenuTools.SINGLE_ABILITY, 2, setup));
        CheckTools.check("three s wrap to the first", MenuTools.isChoice(
                MenuTools.typeKeys("sssee", false, setup), MenuTools.SINGLE_ABILITY, 0, setup));
        CheckTools.check("down in the abilities picks the area one", MenuTools.isChoice(
                MenuTools.typeKeys("ese", false, setup), MenuTools.AREA_ABILITY, 0, setup));
        CheckTools.check("up wraps in the abilities", MenuTools.isChoice(
                MenuTools.typeKeys("ewe", false, setup), MenuTools.AREA_ABILITY, 0, setup));
        CheckTools.check("arrow keys move too", MenuTools.isChoice(
                MenuTools.typeKeys("\u001b[Bee", false, setup), MenuTools.SINGLE_ABILITY, 1, setup));
    }

    /**
     * Confirms an opponent, moves to the area ability, cancels, and picks another opponent.
     */
    private static void checkCancellingTheAbilityGoesBackToTheOpponent() {
        MenuTools.Setup setup = MenuTools.createHeroWithTwoAbilities();
        MenuTools.MenuRun menuRun = MenuTools.typeKeys("esbsese", false, setup);

        CheckTools.check("cancel, then another opponent, then the area ability",
                MenuTools.isChoice(menuRun, MenuTools.AREA_ABILITY, 1, setup));
        int opponentPageCount = countOccurrences(menuRun.printed(), "Choose who to attack");
        // shown at the start, shown again after cancelling, and redrawn when the cursor moved
        CheckTools.check("the opponent page was shown again", opponentPageCount == 3);
    }

    /**
     * Cancel has nowhere to go back to in the opponent page, so it is ignored.
     */
    private static void checkCancelDoesNothingInTheOpponentPage() {
        MenuTools.Setup setup = MenuTools.createHeroWithTwoAbilities();
        MenuTools.MenuRun menuRun = MenuTools.typeKeys("bee", false, setup);

        CheckTools.check("b in the opponent page changes nothing",
                MenuTools.isChoice(menuRun, MenuTools.SINGLE_ABILITY, 0, setup));
    }

    /**
     * Checks that Q, or a keyboard with no more keys, leaves the fight from either page.
     */
    private static void checkLeavingTheMenus() {
        CheckTools.check("q in the opponent page leaves", MenuTools.typeKeysForTwoAbilities("q").hasLeft());
        CheckTools.check("q in the ability page leaves", MenuTools.typeKeysForTwoAbilities("eq").hasLeft());
        CheckTools.check("no keys leaves", MenuTools.typeKeysForTwoAbilities("").hasLeft());
        CheckTools.check("keys ending in the ability page leave", MenuTools.typeKeysForTwoAbilities("es").hasLeft());
        CheckTools.check("a leaving player gives no choice", MenuTools.typeKeysForTwoAbilities("q").choice() == null);
    }

    /**
     * Counts how many times the part appears in the text.
     */
    private static int countOccurrences(String text, String part) {
        return text.split(part, -1).length - 1;
    }
}
