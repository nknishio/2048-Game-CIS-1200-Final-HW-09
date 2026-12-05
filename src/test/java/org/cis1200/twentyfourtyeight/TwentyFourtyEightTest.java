package org.cis1200.twentyfourtyeight;

import org.junit.jupiter.api.Test;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class TwentyFourtyEightTest {

    // ---------------- helpers ----------------

    private static final int[][] START = {
            { 2, 2, 0, 0 },
            { 0, 0, 0, 0 },
            { 0, 0, 0, 0 },
            { 2, 0, 0, 0 },
    };

    private static TwentyFourtyEight gameWith(int[][] board) {
        return new TwentyFourtyEight(board, 0, new Random(0));
    }

    private static int countTiles(int[][] b) {
        int n = 0;
        for (int[] r : b) {
            for (int v : r) {
                if (v != 0) {
                    n++;
                }
            }
        }
        return n;
    }

    // ---------------- slideLine (merging one line) ----------------

    @Test
    public void slideLineMergesTwoPairs() {
        int[] line = { 2, 2, 2, 2 };
        TwentyFourtyEight.slideLine(line);
        assertArrayEquals(new int[] { 4, 4, 0, 0 }, line);
    }

    @Test
    public void slideLineMergedTileDoesNotMergeAgain() {
        int[] line = { 4, 2, 2, 0 };
        TwentyFourtyEight.slideLine(line);
        assertArrayEquals(new int[] { 4, 4, 0, 0 }, line);
    }

    @Test
    public void slideLineReturnsPoints() {
        int[] line = { 2, 2, 4, 4 };
        assertEquals(12, TwentyFourtyEight.slideLine(line));
        assertArrayEquals(new int[] { 4, 8, 0, 0 }, line);
    }

    // ---------------- moves in other directions ----------------

    @Test
    public void moveRightMergesAtRightEdge() {
        TwentyFourtyEight g = gameWith(START);
        assertTrue(g.playTurn(Direction.RIGHT));
        assertEquals(4, g.getCell(3, 0));
        assertEquals(2, g.getCell(3, 3));
        assertEquals(4, g.getScore());
    }

    @Test
    public void moveUpMergesAtTop() {
        TwentyFourtyEight g = gameWith(START);
        assertTrue(g.playTurn(Direction.UP));
        assertEquals(4, g.getCell(0, 0));
        assertEquals(2, g.getCell(1, 0));
    }

    @Test
    public void moveDownMergesFromTheBottom() {
        // column (top to bottom) 0,2,2,2 moved down should be 0,0,2,4
        int[][] b = {
                { 0, 0, 0, 0 },
                { 2, 0, 0, 0 },
                { 2, 0, 0, 0 },
                { 2, 0, 0, 0 },
        };
        TwentyFourtyEight g = gameWith(b);
        assertTrue(g.playTurn(Direction.DOWN));
        assertEquals(4, g.getCell(0, 3));
        assertEquals(2, g.getCell(0, 2));
    }

    // ---------------- valid / invalid moves ----------------

    @Test
    public void mergeOnlyMoveOnFullBoardIsValid() {
        int[][] b = {
                { 2, 2, 4, 8 },
                { 4, 8, 16, 32 },
                { 8, 16, 32, 64 },
                { 16, 32, 64, 128 },
        };
        TwentyFourtyEight g = gameWith(b);
        assertTrue(g.playTurn(Direction.LEFT));
        assertEquals(4, g.getCell(0, 0));
    }

    @Test
    public void invalidMoveChangesNothing() {
        int[][] b = {
                { 2, 4, 0, 0 },
                { 0, 0, 0, 0 },
                { 0, 0, 0, 0 },
                { 0, 0, 0, 0 },
        };
        TwentyFourtyEight g = gameWith(b);
        assertFalse(g.playTurn(Direction.LEFT));
        assertArrayEquals(b, g.getBoard());
        assertEquals(0, g.getScore());
        assertFalse(g.canUndo());
    }

    @Test
    public void validMoveAddsExactlyOneTile() {
        int[][] b = {
                { 0, 0, 0, 2 },
                { 0, 0, 0, 0 },
                { 0, 0, 0, 0 },
                { 0, 0, 0, 0 },
        };
        TwentyFourtyEight g = gameWith(b);
        assertTrue(g.playTurn(Direction.LEFT));
        assertEquals(2, countTiles(g.getBoard()));
    }

    // ---------------- game over ----------------

    @Test
    public void fullBoardWithNoPairsIsGameOver() {
        int[][] b = {
                { 2, 4, 2, 4 },
                { 4, 2, 4, 2 },
                { 2, 4, 2, 4 },
                { 4, 2, 4, 2 },
        };
        assertTrue(gameWith(b).isGameOver());
    }

    @Test
    public void fullBoardWithVerticalPairIsNotOver() {
        int[][] b = {
                { 2, 4, 2, 4 },
                { 4, 2, 4, 2 },
                { 2, 4, 2, 4 },
                { 2, 8, 16, 32 },
        };
        assertFalse(gameWith(b).isGameOver());
    }

    // ---------------- undo ----------------

    @Test
    public void undoGoesBackOneMoveAtATimeThenStops() {
        TwentyFourtyEight g = gameWith(START);
        g.playTurn(Direction.LEFT);
        int[][] afterFirst = g.getBoard();
        int scoreAfterFirst = g.getScore();
        g.playTurn(Direction.DOWN);

        assertTrue(g.undo());
        assertArrayEquals(afterFirst, g.getBoard());
        assertEquals(scoreAfterFirst, g.getScore());

        assertTrue(g.undo());
        assertArrayEquals(START, g.getBoard());
        assertEquals(0, g.getScore());

        assertFalse(g.undo()); // nothing left to undo
        assertArrayEquals(START, g.getBoard());
    }

    // ---------------- file I/O ----------------

    @Test
    public void saveThenLoadRestoresGame() throws IOException {
        Path file = Files.createTempDirectory("t2048").resolve("save.txt");
        TwentyFourtyEight g = gameWith(START);
        g.playTurn(Direction.LEFT);
        g.saveGame(file.toString());

        TwentyFourtyEight other = new TwentyFourtyEight(new Random(1));
        other.loadGame(file.toString());
        assertArrayEquals(g.getBoard(), other.getBoard());
        assertEquals(g.getScore(), other.getScore());
    }

    @Test
    public void loadBadFileThrowsAndKeepsGame() throws IOException {
        Path file = Files.createTempDirectory("t2048").resolve("bad.txt");
        try (BufferedWriter w = Files.newBufferedWriter(file)) {
            w.write("10\n2 0 0 0\n0 x 0 0\n0 0 0 0\n0 0 0 0\n");
        }
        TwentyFourtyEight g = gameWith(START);
        assertThrows(IOException.class, () -> g.loadGame(file.toString()));
        assertArrayEquals(START, g.getBoard());
        assertEquals(0, g.getScore());
    }
}
