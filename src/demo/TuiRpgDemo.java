package demo;

// --- LIBS ---
import helpers.terminal.*;
import map.Cell;
import map.TestRoom;
import helpers.ansi.*;
import java.io.IOException;

public class TuiRpgDemo {
    public static void main(String[] args) throws IOException {
        TerminalRestoreHook.registerShutdownHook();
        TerminalCapabilitiesDetector.detectCapabilities();

        System.out.println(TerminalCapabilities.isEscapeSequencesSupported());
        System.out.println(TerminalCapabilities.getColorMode());

        if (!TerminalCapabilities.isEscapeSequencesSupported()) {
            System.out.println("Your terminal doesn't support escape sequences, so this demo can't run");
            return;
        }

        Cell[][] roomGrid = TestRoom.buildRoomGrid();

        System.out.print(ANSI_Screen.ENTER_ALT_SCREEN + ANSI_Screen.HIDE_CURSOR + buildFrame(roomGrid));
        System.out.flush();

        RawConsoleInput.read(true);
    }

    // --- HELPER FUNCS ---
    /**
     * Returns the text that draws one cell: its background sequence when it has
     * one, the glyph's sequence, the glyph and the reset.
     */
    private static String buildCellText(Cell currentCell) {
        String cellText = "";

        if (currentCell.getBackgroundColor() != null) {
            cellText = currentCell.getBackgroundColor().getEscapeSequence();
        }
        cellText += currentCell.getGlyph().getEscapeSequence();
        cellText += currentCell.getGlyph().getGlyph();
        cellText += ANSI_Control.RESET;

        return cellText;
    }

    /**
     * Returns the text that draws the whole grid: the cursor goes to the top-left
     * corner, then every cell is drawn row by row.
     */
    private static String buildFrame(Cell[][] roomGrid) {
        StringBuilder roomText = new StringBuilder();
        roomText.append(ANSI_Screen.CURSOR_HOME);
        int numRows = roomGrid.length;
        int numColumns = roomGrid[0].length;

        for (int row = 0; row < numRows; row++) {
            for (int column = 0; column < numColumns; column++) {
                roomText.append(buildCellText(roomGrid[row][column]));
            }
            roomText.append(ANSI_Screen.NEXT_LINE);
        }

        return roomText.toString();
    }
}
