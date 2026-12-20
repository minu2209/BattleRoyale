package map.generation;

// --- LIBS ---
import java.util.ArrayList;
import java.util.List;
import map.MapProblemLog;

/**
 * A hallway: one or more straight segments. It only holds finished segments, the
 * factory builds them after the space checker passed.
 */
public class Hallway {
    // --- GLOBAL VARS ---
    private final List<HallwaySegment> segments;

    // --- CONSTRUCTORS ---
    /**
     * @throws IllegalArgumentException if the list is null or empty
     */
    public Hallway(List<HallwaySegment> segments) {
        if (segments == null) {
            throw MapProblemLog.logRejectedArgument(Hallway.class, "No segments were assigned to the hallway");
        }
        if (segments.isEmpty()) {
            throw MapProblemLog.logRejectedArgument(Hallway.class, "A hallway needs at least one segment");
        }
        this.segments = List.copyOf(segments);
    }

    // --- GETTERS & SETTERS ---
    /**
     * Returns the segments in the order they were built.
     */
    public List<HallwaySegment> getSegments() {
        return this.segments;
    }

    /**
     * Returns the last segment, the one the next room is built at the end of.
     */
    public HallwaySegment getLastSegment() {
        return this.segments.get(this.segments.size() - 1);
    }

    /**
     * Returns every wall of every segment.
     */
    public List<WallLine> getWallLines() {
        List<WallLine> wallLines = new ArrayList<>();

        for (HallwaySegment currentSegment : this.segments) {
            wallLines.add(currentSegment.firstWallLine());
            wallLines.add(currentSegment.secondWallLine());
        }
        return wallLines;
    }

    /**
     * Returns the floor of every segment.
     */
    public List<FloorArea> getFloorAreas() {
        List<FloorArea> floorAreas = new ArrayList<>();

        for (HallwaySegment currentSegment : this.segments) {
            floorAreas.add(currentSegment.floorArea());
        }
        return floorAreas;
    }
}
