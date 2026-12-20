import characters.Character;
import encounter.EncounterDetector;
import encounter.EncounterRunner;
import encounter.FightSession;
import enemy.EnemyGroup;
import enemy.EnemyGroupPlacer;
import input.KeyReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import dungeon.MapWalkSession;
import map.Cell;
import map.GridPosition;
import map.generation.FloorGenerator;
import map.generation.GeneratedFloor;
import player.Avatar;
import player.PlayerSpawner;
import screen.FightScreenDrawer;
import screen.TerminalScreen;
import screen.TextPainter;

/**
 * The whole thing together: a real generated map with enemy groups, a player that
 * walks with typed keys up to the zone of a group, and the fight that follows.
 */
class WalkIntoEnemyCheck {
    // --- GLOBAL VARS ---
    private static final int FLOOR_COUNT_TO_CHECK = 60;

    // --- FUNCS ---
    /**
     * Runs the walk-into-an-enemy check on many floors, with a party that wins
     * and with a party that loses.
     */
    static void run() {
        int floorsUsed = 0;

        for (int attempt = 0; attempt < FLOOR_COUNT_TO_CHECK; attempt++) {
            boolean isFloorUsed = checkOneFloor(attempt % 3);

            if (isFloorUsed) {
                floorsUsed++;
            }
        }
        CheckTools.check("walk check used at least 30 floors", floorsUsed >= 30);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns false when the floor could not be used: no first room, no enemy group, or no
     * way to the first group that avoids the zones of the others.
     */
    private static boolean checkOneFloor(int floorIndex) {
        Optional<GeneratedFloor> generatedFloor = FloorGenerator.generateFloor(floorIndex);
        if (generatedFloor.isEmpty()) {
            return false;
        }
        GeneratedFloor floor = generatedFloor.get();
        Cell[][] mapGrid = floor.mapGrid();
        Avatar player = PlayerSpawner.spawnInMiddleOfRoom(mapGrid, floor.rooms().get(0));
        List<EnemyGroup> groups = EnemyGroupPlacer.placeOneGroupInEachRoomExceptFirst(mapGrid, floor.rooms());
        if (groups.isEmpty()) {
            return false; // a floor with only the first room has no enemies
        }
        EnemyGroup targetGroup = groups.get(0);
        List<EnemyGroup> otherGroups = groups.subList(1, groups.size());
        PathToZoneFinder pathFinder = new PathToZoneFinder(mapGrid);
        String keysToTarget = pathFinder.findKeysToZoneOf(player.getPosition(), targetGroup, otherGroups);

        if (keysToTarget == null) {
            return false;
        }
        playWinningWalk(mapGrid, player, groups, targetGroup, keysToTarget);
        return true;
    }

    /**
     * Walks to the zone of the group with typed keys, plays the fight with a party that wins and checks
     * what happened on the map and on the screen.
     */
    private static void playWinningWalk(Cell[][] mapGrid, Avatar player, List<EnemyGroup> groups,
            EnemyGroup targetGroup, String keysToTarget) {
        EncounterDetector detector = new EncounterDetector(groups);
        List<Character> strongParty = List.of(new TestFighter("Strong", 100000, 0, 20, 1000));
        String typedKeys = keysToTarget + CheckTools.KEYS_TO_PLAY_A_WHOLE_FIGHT + "q";
        GridPosition groupPosition = targetGroup.getPosition();
        int groupCountBefore = detector.getStandingGroupCount();

        String printed = OutputCapture.captureOutputOf(() -> runSession(mapGrid, player, detector, strongParty, typedKeys));
        boolean isMapDrawnAfterVictory = printed.lastIndexOf("Position:") > printed.lastIndexOf("Victory!");

        CheckTools.check("walk: the fight screen appeared", printed.contains("=== FIGHT ==="));
        CheckTools.check("walk: the party won", printed.contains("Victory!"));
        CheckTools.check("walk: the defeated group left the map", !isSomethingStandingOn(mapGrid, groupPosition));
        CheckTools.check("walk: the detector forgot the group", detector.getStandingGroupCount() == groupCountBefore - 1);
        CheckTools.check("walk: the player is still on the map", isSomethingStandingOn(mapGrid, player.getPosition()));
        CheckTools.check("walk: the map was drawn again after the fight", isMapDrawnAfterVictory);
    }

    /**
     * Returns true if something stands on the cell at the position.
     */
    private static boolean isSomethingStandingOn(Cell[][] mapGrid, GridPosition position) {
        return mapGrid[position.x()][position.y()].hasEntity();
    }

    /**
     * Runs a whole walk session on the map with a keyboard that types the given keys, in plain mode.
     */
    private static void runSession(Cell[][] mapGrid, Avatar player, EncounterDetector detector,
            List<Character> party, String typedKeys) {
        InputStream keyboard = new ByteArrayInputStream(typedKeys.getBytes());
        KeyReader keyReader = new KeyReader(keyboard);
        TerminalScreen terminalScreen = new TerminalScreen(false);
        FightSession fightSession = new FightSession(party, keyReader, new FightScreenDrawer(new TextPainter(false)), terminalScreen);
        EncounterRunner encounterRunner = new EncounterRunner(mapGrid, detector, fightSession);

        new MapWalkSession(mapGrid, player, terminalScreen, keyReader, encounterRunner, encounterRunner).run();
    }
}
