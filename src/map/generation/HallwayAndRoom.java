package map.generation;

/**
 * A hallway and the room at its end. They are made together and drawn together,
 * so none of them is drawn unless both fit.
 */
public record HallwayAndRoom(Hallway hallway, Room room) {
}
