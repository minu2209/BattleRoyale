package map;

import helpers.ansi.BackgroundColor;
import helpers.ansi.ForegroundColor;
import helpers.ansi.GlyphFormat;

public class TestRoom {
    // --- GLOBAL VARS ---
    /**
     * Index 0 is the top row of the room. # is a wall, . is a floor and D is a
     * door.
     */
    private static final String[] ROOM_BLUEPRINT = { "#########", "#.......#", "#.......#", "#.......D",
            "#.......#",
            "#.......#", "####D####" };

    /**
     * Returns the cell for one blueprint character: a wall, a floor or a door.
     * Throws IllegalArgumentException for any other character.
     */
    private static Cell createCell(char bluePrintCell) {
        BackgroundColor cellColor;
        ForegroundColor glyphColor;
        GlyphFormat cellGlyph;
        boolean walkable;
        Cell createdCell;

        switch (bluePrintCell) {
            case '#':
                glyphColor = ForegroundColor.hex("330072");
                cellGlyph = new GlyphFormat("#", glyphColor);
                walkable = false;
                createdCell = new Cell(cellGlyph, walkable);
                break;

            case '.':
                cellColor = BackgroundColor.hex("EC5F0A");
                glyphColor = ForegroundColor.hex("F3B33E");
                cellGlyph = new GlyphFormat(".", glyphColor);
                walkable = true;
                createdCell = new Cell(cellColor, cellGlyph, walkable);
                break;

            case 'D':
                glyphColor = ForegroundColor.hex("8C0DCE");
                cellGlyph = new GlyphFormat("D", glyphColor);
                walkable = true;
                createdCell = new Cell(cellGlyph, walkable);
                break;

            default:
                throw new IllegalArgumentException("Invalid type of cell");
        }

        return createdCell;
    }

    /**
     * Builds the grid of cells of the test room from ROOM_BLUEPRINT. Row 0 is the
     * top of the room and column 0 is its left side.
     */
    public static Cell[][] buildRoomGrid() {
        final int roomHeight = ROOM_BLUEPRINT.length;
        final int roomWidth = ROOM_BLUEPRINT[0].length();
        char currentChar;
        Cell[][] roomGrid = new Cell[roomHeight][roomWidth];

        for (int row = 0; row < roomHeight; row++) {
            for (int column = 0; column < roomWidth; column++) {
                currentChar = ROOM_BLUEPRINT[row].charAt(column);
                roomGrid[row][column] = createCell(currentChar);

            }
        }

        return roomGrid;
    }
}
