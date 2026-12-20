/** Checks what the menus print: health, the area text, skipping the opponent page, and how Enter works. */
class MenuPagesCheck {
    // --- FUNCS ---
    /**
     * Runs all the checks of what the menus print.
     */
    static void run() {
        checkOpponentPageShowsTheSelectedHealth();
        checkAbilityPageShowsWhoWillBeHit();
        checkAreaOnlyHeroSkipsTheOpponentPage();
        checkEnterConfirmsOnlyInRawMode();
    }

    // --- HELPER FUNCS ---
    /**
     * Checks that the page asks about the opponent under the cursor and says its health.
     */
    private static void checkOpponentPageShowsTheSelectedHealth() {
        String printedWithDown = MenuTools.typeKeysForTwoAbilities("see").printed();

        CheckTools.check("asks about the first opponent", printedWithDown.contains("Attack Goblin A?"));
        CheckTools.check("asks about the second opponent", printedWithDown.contains("Attack Goblin B?"));
        CheckTools.check("says the health of the second", printedWithDown.contains("Goblin B has 70 of 80 HP left."));
        CheckTools.check("marks the cursor", printedWithDown.contains("> Goblin B"));
        CheckTools.check("lists every opponent", printedWithDown.contains("Goblin C"));
    }

    /**
     * Checks that the ability page tells apart the single ability and the area one.
     */
    private static void checkAbilityPageShowsWhoWillBeHit() {
        String printedWithSingle = MenuTools.typeKeysForTwoAbilities("see").printed();
        String printedWithArea = MenuTools.typeKeysForTwoAbilities("ese").printed();
        boolean isSingleTextShown = printedWithSingle.contains("Will hit: Goblin B has 70 of 80 HP left.");

        CheckTools.check("single: hits the chosen one", isSingleTextShown);
        CheckTools.check("area: hits every enemy", printedWithArea.contains("Will hit every enemy:"));
        CheckTools.check("area lists the third enemy", printedWithArea.contains("Goblin C"));
        CheckTools.check("area is marked in the list", printedWithArea.contains("AREA"));
        CheckTools.check("cancel is explained", printedWithArea.contains("B: cancel"));
    }

    /**
     * Checks that a hero with only an area ability goes straight to the ability page, where
     * cancel is not offered, because there is no opponent page to go back to.
     */
    private static void checkAreaOnlyHeroSkipsTheOpponentPage() {
        MenuTools.Setup setup = MenuTools.createAreaHeroWithTheRealCatalog();
        MenuTools.MenuRun menuRun = MenuTools.typeKeys("e", false, setup);

        CheckTools.check("one key is enough", menuRun.choice() != null);
        CheckTools.check("the choice is the area attack of the class", menuRun.choice().ability().targetsEveryone());
        CheckTools.check("no opponent page", !menuRun.printed().contains("Choose who to attack"));
        CheckTools.check("area text is shown", menuRun.printed().contains("Will hit every enemy:"));
        CheckTools.check("cancel is not offered", !menuRun.printed().contains("B: cancel"));
        CheckTools.check("q still leaves", MenuTools.typeKeys("q", false, setup).hasLeft());
    }

    /**
     * Checks that Enter confirms when the reader was told so, and is only the end of the line otherwise.
     */
    private static void checkEnterConfirmsOnlyInRawMode() {
        MenuTools.Setup setup = MenuTools.createHeroWithTwoAbilities();
        MenuTools.MenuRun rawRun = MenuTools.typeKeys("\n\n", true, setup);
        MenuTools.MenuRun lineRun = MenuTools.typeKeys("e\ne\n", false, setup);

        CheckTools.check("enter confirms in raw mode", MenuTools.isChoice(rawRun, MenuTools.SINGLE_ABILITY, 0, setup));
        CheckTools.check("letter then enter is one confirm in line mode",
                MenuTools.isChoice(lineRun, MenuTools.SINGLE_ABILITY, 0, setup));
    }
}
