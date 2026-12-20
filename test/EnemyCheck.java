import characters.Character;
import encounter.EncounterDetector;
import enemy.EnemyGroup;
import enemy.EnemyGroupFactory;
import enemy.EnemyGroupPlacer;
import enemy.EnemySettings;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import map.Cell;
import map.GridPosition;
import map.generation.FloorGenerator;
import map.generation.GeneratedFloor;

/** Checks the enemy groups: their zone, their validation, their placing on the map and the detector. */
class EnemyCheck {
    // --- GLOBAL VARS ---
    private static final int FLOOR_COUNT_TO_CHECK = 150;

    // --- FUNCS ---
    /**
     * Runs all the checks of the enemy groups and the encounter detector.
     */
    static void run() {
        checkZone();
        checkDefeatedAndValidation();
        checkFactory();
        checkDetector();
        for (int attempt = 0; attempt < FLOOR_COUNT_TO_CHECK; attempt++) {
            checkPlacingOnOneFloor(attempt % 3);
        }
    }

    // --- HELPER FUNCS ---
    /**
     * Creates a group of one member that stands on the given position.
     */
    private static EnemyGroup createGroupAt(int positionX, int positionY) {
        return new EnemyGroup(new GridPosition(positionX, positionY), List.of(CheckTools.fighter("Member", 1)));
    }

    /**
     * Checks that the zone is a square around the group, with the radius of the settings.
     */
    private static void checkZone() {
        int radius = EnemySettings.ZONE_RADIUS_IN_CELLS;
        EnemyGroup group = createGroupAt(20, 20);

        CheckTools.check("zone: own cell", group.isPositionInsideZone(new GridPosition(20, 20)));
        CheckTools.check("zone: edge east", group.isPositionInsideZone(new GridPosition(20 + radius, 20)));
        CheckTools.check("zone: corner", group.isPositionInsideZone(new GridPosition(20 - radius, 20 + radius)));
        CheckTools.check("zone: just outside east", !group.isPositionInsideZone(new GridPosition(20 + radius + 1, 20)));
        CheckTools.check("zone: just outside north", !group.isPositionInsideZone(new GridPosition(20, 20 - radius - 1)));
    }

    /**
     * Checks when a group counts as defeated and that wrong arguments are refused.
     */
    private static void checkDefeatedAndValidation() {
        Character member = CheckTools.fighter("Member", 1);
        EnemyGroup group = new EnemyGroup(new GridPosition(1, 1), List.of(member));
        List<Character> membersWithNull = new ArrayList<>();
        membersWithNull.add(null);

        CheckTools.check("group alive at start", !group.isDefeated());
        member.receivePureDamage(1000);
        CheckTools.check("group defeated when all dead", group.isDefeated());
        CheckTools.checkThrows("null position", IllegalArgumentException.class,
                () -> new EnemyGroup(null, List.of(member)));
        CheckTools.checkThrows("null members", IllegalArgumentException.class,
                () -> new EnemyGroup(new GridPosition(1, 1), null));
        CheckTools.checkThrows("empty members", IllegalArgumentException.class,
                () -> new EnemyGroup(new GridPosition(1, 1), List.of()));
        CheckTools.checkThrows("null member", IllegalArgumentException.class,
                () -> new EnemyGroup(new GridPosition(1, 1), membersWithNull));
    }

    /**
     * Checks the size, names and position of the groups the factory makes.
     */
    private static void checkFactory() {
        EnemyGroup group = EnemyGroupFactory.createGroupAt(new GridPosition(3, 4), 3);

        CheckTools.check("factory size", group.getMembers().size() == 3);
        List<String> memberNames = CheckTools.names(group.getMembers());
        for (int index = 0; index < memberNames.size(); index++) {
            String name = memberNames.get(index);
            CheckTools.check("factory name has the number: " + name, name.endsWith(" " + (index + 1)));
        }
        for (Character member : group.getMembers()) {
            CheckTools.check("name starts with the class: " + member.getName(),
                    member.getName().startsWith(member.getCharacterType()));
        }
        CheckTools.check("factory position", group.getPosition().equals(new GridPosition(3, 4)));
        CheckTools.checkThrows("factory size zero", IllegalArgumentException.class,
                () -> EnemyGroupFactory.createGroupAt(new GridPosition(3, 4), 0));
    }

    /**
     * Checks that the detector finds the group that reaches the party, and forgets removed ones.
     */
    private static void checkDetector() {
        EnemyGroup near = createGroupAt(10, 10);
        EnemyGroup far = createGroupAt(40, 40);
        EncounterDetector detector = new EncounterDetector(List.of(near, far));
        Optional<EnemyGroup> found = detector.findGroupReaching(new GridPosition(12, 11));

        CheckTools.check("detector finds near group", found.orElse(null) == near);
        Optional<EnemyGroup> foundFarAway = detector.findGroupReaching(new GridPosition(25, 25));

        CheckTools.check("detector finds nothing far from all", foundFarAway.isEmpty());
        detector.removeGroup(near);
        CheckTools.check("detector forgets removed group", detector.findGroupReaching(new GridPosition(12, 11)).isEmpty());
        CheckTools.check("detector count", detector.getStandingGroupCount() == 1);
        CheckTools.checkThrows("detector null list", IllegalArgumentException.class,
                () -> new EncounterDetector(null));
    }

    /**
     * One group in every room except the first, on a floor cell, drawn on the map,
     * and none where the player starts.
     */
    private static void checkPlacingOnOneFloor(int floorIndex) {
        Optional<GeneratedFloor> generatedFloor = FloorGenerator.generateFloor(floorIndex);
        if (generatedFloor.isEmpty()) {
            return;
        }
        GeneratedFloor floor = generatedFloor.get();
        List<EnemyGroup> groups = EnemyGroupPlacer.placeOneGroupInEachRoomExceptFirst(floor.mapGrid(), floor.rooms());
        Set<GridPosition> usedPositions = new HashSet<>();
        boolean isEveryGroupDrawnOnAFloorCell = true;

        for (EnemyGroup group : groups) {
            Cell cell = floor.mapGrid()[group.getPosition().x()][group.getPosition().y()];
            boolean isCellWalkable = cell.isWalkable();
            boolean isGroupTheVisibleFormat = cell.getVisibleFormat() == group.getFormat();

            isEveryGroupDrawnOnAFloorCell &= isCellWalkable;
            isEveryGroupDrawnOnAFloorCell &= isGroupTheVisibleFormat;
            usedPositions.add(group.getPosition());
        }
        CheckTools.check("one group per room but the first", groups.size() == floor.rooms().size() - 1);
        CheckTools.check("every group drawn on a walkable cell", isEveryGroupDrawnOnAFloorCell);
        CheckTools.check("every group on its own cell", usedPositions.size() == groups.size());
    }
}
