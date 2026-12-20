/** Runs the checks of the enemies on the map and of the fights, and prints the totals. */
public class EncounterCheck {
    // --- FUNCS ---
    /**
     * Runs every check of the enemies on the map and of the fights, and prints the totals.
     */
    public static void main(String[] arguments) {
        EnemyCheck.run();
        KeyReaderCheck.run();
        MenuCheck.run();
        DangerZoneCheck.run();
        FightSessionCheck.run();
        WalkIntoEnemyCheck.run();
        PaintingCheck.run();
        CheckTools.printTotalsAndExit();
    }
}
