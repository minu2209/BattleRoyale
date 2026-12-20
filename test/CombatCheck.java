/** Runs every combat check and prints the totals. Exit code 1 if any check failed. */
public class CombatCheck {
    // --- FUNCS ---
    /**
     * Runs every check of the combat and prints the totals.
     */
    public static void main(String[] arguments) {
        QueueCheck.run();
        CombatFlowCheck.run();
        ValidationCheck.run();
        AbilityCheck.run();
        RealClassesCheck.run();
        MatchCheck.run();
        RandomFightsCheck.run();
        CheckTools.printTotalsAndExit();
    }
}
