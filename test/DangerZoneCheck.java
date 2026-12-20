import characters.Character;
import encounter.EncounterDetector;
import encounter.EncounterRunner;
import encounter.FightSession;
import enemy.EnemyGroup;
import enemy.EnemySettings;
import input.KeyReader;
import java.io.ByteArrayInputStream;
import java.util.List;
import map.Cell;
import map.Floor;
import map.GridPosition;
import map.Wall;
import screen.ColorPalette;
import screen.FightScreenDrawer;
import screen.FrameDrawer;
import screen.IDangerZoneChecker;
import screen.TerminalScreen;
import screen.TextPainter;

/** Checks that the zone of the enemies is painted on the map, only where the party can walk, and only with colours. */
class DangerZoneCheck {
    // --- GLOBAL VARS ---
    private static final int GRID_SIZE = 10;
    private static final GridPosition WALL_POSITION = new GridPosition(3, 3);

    // --- FUNCS ---
    /**
     * Runs all the checks of the painted zone.
     */
    static void run() {
        checkOnlyWalkableCellsInsideTheZoneArePainted();
        checkPlainModeHasNoColours();
        checkRunnerSaysWhichPositionsAreInTheZone();
    }

    // --- HELPER FUNCS ---
    /**
     * Creates a map of floor with one wall inside the zone that the checks use.
     */
    private static Cell[][] createFloorWithOneWall() {
        Cell[][] mapGrid = new Cell[GRID_SIZE][GRID_SIZE];
        for (int columnIndex = 0; columnIndex < GRID_SIZE; columnIndex++) {
            for (int rowIndex = 0; rowIndex < GRID_SIZE; rowIndex++) {
                mapGrid[columnIndex][rowIndex] = new Floor();
            }
        }
        mapGrid[WALL_POSITION.x()][WALL_POSITION.y()] = new Wall();
        return mapGrid;
    }

    /**
     * Says that the 3 by 3 square from (2, 2) to (4, 4) is a danger zone.
     */
    private static boolean isInsideSquareOfThree(GridPosition position) {
        if (Math.abs(position.x() - 3) > 1) {
            return false;
        }
        return Math.abs(position.y() - 3) <= 1;
    }

    /**
     * Counts how many times the part appears in the text.
     */
    private static int countOccurrences(String text, String part) {
        return text.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    /**
     * Checks that the 9 cells of the square are painted but the wall is not, so 8.
     */
    private static void checkOnlyWalkableCellsInsideTheZoneArePainted() {
        IDangerZoneChecker square = DangerZoneCheck::isInsideSquareOfThree;
        FrameDrawer drawer = new FrameDrawer(createFloorWithOneWall(), true, square);
        String frame = drawer.buildFrame(new GridPosition(5, 5));
        String dangerSequence = ColorPalette.DANGER_ZONE_BACKGROUND.getEscapeSequence();

        CheckTools.check("8 floor cells of the square are painted", countOccurrences(frame, dangerSequence) == 8);
        FrameDrawer drawerWithoutZone = new FrameDrawer(createFloorWithOneWall(), true, position -> false);
        String frameWithoutZone = drawerWithoutZone.buildFrame(new GridPosition(5, 5));
        CheckTools.check("no zone, nothing painted", countOccurrences(frameWithoutZone, dangerSequence) == 0);
    }

    /**
     * Checks that with no ANSI codes (consoles that do not understand them) no escape code is written.
     */
    private static void checkPlainModeHasNoColours() {
        IDangerZoneChecker square = DangerZoneCheck::isInsideSquareOfThree;
        String plainFrame = new FrameDrawer(createFloorWithOneWall(), false, square).buildFrame(new GridPosition(5, 5));

        CheckTools.check("plain frame has no escape code", !plainFrame.contains("\u001b"));
    }

    /**
     * Checks that the runner paints the zone of a group, and stops painting it when the group is gone.
     */
    private static void checkRunnerSaysWhichPositionsAreInTheZone() {
        Character enemy = CheckTools.fighter("Enemy", 1);
        EnemyGroup enemyGroup = new EnemyGroup(new GridPosition(5, 5), List.of(enemy));
        EncounterDetector detector = new EncounterDetector(List.of(enemyGroup));
        KeyReader keyReader = new KeyReader(new ByteArrayInputStream(new byte[0]));
        FightSession fightSession = new FightSession(List.of(CheckTools.fighter("Hero", 1)), keyReader,
                new FightScreenDrawer(new TextPainter(false)), new TerminalScreen(false));
        EncounterRunner runner = new EncounterRunner(createFloorWithOneWall(), detector, fightSession);
        int radius = EnemySettings.ZONE_RADIUS_IN_CELLS;

        CheckTools.check("centre is in the zone", runner.isInsideDangerZone(new GridPosition(5, 5)));
        CheckTools.check("edge is in the zone", runner.isInsideDangerZone(new GridPosition(5 + radius, 5)));
        CheckTools.check("one past the edge is out", !runner.isInsideDangerZone(new GridPosition(5 + radius + 1, 5)));
        detector.removeGroup(enemyGroup);
        CheckTools.check("zone gone with the group", !runner.isInsideDangerZone(new GridPosition(5, 5)));
    }
}
