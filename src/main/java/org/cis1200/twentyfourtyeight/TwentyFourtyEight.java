package org.cis1200.twentyfourtyeight;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Model for 2048.
 *
 * Core logic: every move is turned into four independent "lines" (rows or
 * columns, read in the direction of the move) and each line is handled by the
 * same function, slideLine. That keeps the merge rules in one place.
 */
public class TwentyFourtyEight {

    public static final int SIZE = 4;

    private int[][] board;
    private int score;
    private final Deque<GameState> history = new ArrayDeque<>();
    private final Random rng;

    private static final class GameState {
        private final int[][] board;
        private final int score;

        GameState(int[][] board, int score) {
            this.board = copyBoard(board);
            this.score = score;
        }
    }

    public TwentyFourtyEight() {
        this(new Random());
    }

    public TwentyFourtyEight(Random rng) {
        this.rng = rng;
        reset();
    }

    public TwentyFourtyEight(int[][] start, int score, Random rng) {
        String problem = validate(start, score);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
        this.rng = rng;
        this.board = copyBoard(start);
        this.score = score;
    }

    public void reset() {
        board = new int[SIZE][SIZE];
        score = 0;
        history.clear();
        addRandomTile();
        addRandomTile();
    }


    public boolean playTurn(Direction dir) {
        int[][] before = copyBoard(board);
        int gained = applyMove(board, dir);

        if (sameBoard(before, board)) {
            return false;
        }

        history.push(new GameState(before, score));
        score += gained;
        addRandomTile();
        return true;
    }

    /**
     * Slides every line of b in direction dir (mutating b).
     *
     * @return points earned from merges
     */
    private static int applyMove(int[][] b, Direction dir) {
        int gained = 0;
        for (int i = 0; i < SIZE; i++) {
            int[] line = getLine(b, dir, i);
            gained += slideLine(line);
            setLine(b, dir, i, line);
        }
        return gained;
    }

    static int slideLine(int[] line) {
        compress(line);
        int points = merge(line);
        compress(line);
        return points;
    }
    /**
     * Moves all tiles to the front of the line with no gaps,
     * e.g. [2, 0, 2, 4] becomes [4, 4, 0, 0].
     */
    private static void compress(int[] line) {
        int next = 0; // where the next tile should go
        for (int k = 0; k < line.length; k++) {
            if (line[k] != 0) {
                int value = line[k];
                line[k] = 0;
                line[next] = value;
                next++;
            }
        }
    }

    /**
     * Merges equal tiles that are next to each other, going from the front.
     *
     * @return points earned
     */
    private static int merge(int[] line) {
        int points = 0;
        for (int k = 0; k < line.length - 1; k++) {
            if (line[k] != 0 && line[k] == line[k + 1]) {
                line[k] = line[k] * 2;
                points += line[k];
                line[k + 1] = 0;
            }
        }
        return points;
    }

    /**
     * Copies row or column i into a 1D array in the order the tiles move
     * so index 0 is the side the tiles slide toward.
     */
    private static int[] getLine(int[][] b, Direction dir, int i) {
        int[] line = new int[SIZE];
        for (int k = 0; k < SIZE; k++) {
            if (dir == Direction.LEFT) {
                line[k] = b[i][k];
            } else if (dir == Direction.RIGHT) {
                line[k] = b[i][SIZE - 1 - k];
            } else if (dir == Direction.UP) {
                line[k] = b[k][i];
            } else { // DOWN
                line[k] = b[SIZE - 1 - k][i];
            }
        }
        return line;
    }

    /**
     * Writes a line back into row or column i, in the same order getLine
     * read it.
     */
    private static void setLine(int[][] b, Direction dir, int i, int[] line) {
        for (int k = 0; k < SIZE; k++) {
            if (dir == Direction.LEFT) {
                b[i][k] = line[k];
            } else if (dir == Direction.RIGHT) {
                b[i][SIZE - 1 - k] = line[k];
            } else if (dir == Direction.UP) {
                b[k][i] = line[k];
            } else { // DOWN
                b[SIZE - 1 - k][i] = line[k];
            }
        }
    }

    /**
     * Puts a 2 (90%) or a 4 (10%) on a random empty cell.
     *
     * @return false if there was no empty cell
     */
    private void addRandomTile() {
        if (!hasEmptyCell()) {
            return;
        }

        boolean valid = false;
        int randomRow = 0;
        int randomCol = 0;
        while (!valid) {
            randomRow = rng.nextInt(board.length);
            randomCol = rng.nextInt(board.length);
            if (board[randomRow][randomCol] == 0) {
                valid = true;
            }
        }
        int randomVal = rng.nextInt(100);
        if (randomVal < 90) {
            board[randomRow][randomCol] = 2;
        } else {
            board[randomRow][randomCol] = 4;
        }
    }
    private boolean hasEmptyCell() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The game is over when no direction would change the board. */
    public boolean isGameOver() {
        for (Direction dir : Direction.values()) {
            int[][] copy = copyBoard(board);
            applyMove(copy, dir);
            if (!sameBoard(copy, board)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Restores the board and score from before the last successful move.
     *
     * @return false if there was nothing to undo
     */
    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }
        GameState prev = history.pop();
        board = copyBoard(prev.board);
        score = prev.score;
        return true;
    }

    public boolean canUndo() {
        return !history.isEmpty();
    }

    // File I/O

    public void saveGame(String path) throws IOException {
        Path p = Paths.get(path);
        if (p.getParent() != null) {
            Files.createDirectories(p.getParent());
        }
        try (BufferedWriter w = Files.newBufferedWriter(p)) {
            w.write(Integer.toString(score));
            w.newLine();
            for (int[] r : board) {
                StringBuilder sb = new StringBuilder();
                for (int c = 0; c < SIZE; c++) {
                    if (c > 0) {
                        sb.append(' ');
                    }
                    sb.append(r[c]);
                }
                w.write(sb.toString());
                w.newLine();
            }
        }
    }

    /**
     * Loads a game written by saveGame.
     *
     * @throws IOException if the file can't be read or is not a valid save
     */
    public void loadGame(String path) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(Paths.get(path))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.trim());
                }
            }
        }
        if (lines.size() != SIZE + 1) {
            throw new IOException("Save file should have " + (SIZE + 1)
                    + " lines but has " + lines.size());
        }

        int newScore;
        int[][] newBoard = new int[SIZE][SIZE];
        try {
            newScore = Integer.parseInt(lines.get(0));
            for (int rIdx = 0; rIdx < SIZE; rIdx++) {
                String[] parts = lines.get(rIdx + 1).split("\\s+");
                if (parts.length != SIZE) {
                    throw new IOException("Row " + (rIdx + 1) + " should have "
                            + SIZE + " numbers but has " + parts.length);
                }
                for (int c = 0; c < SIZE; c++) {
                    newBoard[rIdx][c] = Integer.parseInt(parts[c]);
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException("Save file contains something that is not a number", e);
        }

        String problem = validate(newBoard, newScore);
        if (problem != null) {
            throw new IOException("Invalid save file: " + problem);
        }

        board = newBoard;
        score = newScore;
        history.clear();
    }

    /** Returns a description of what is wrong, or null if the state is valid. */
    private static String validate(int[][] b, int score) {
        if (score < 0) {
            return "score is negative";
        }
        if (b == null || b.length != SIZE) {
            return "board must have " + SIZE + " rows";
        }
        boolean hasTile = false;
        for (int[] r : b) {
            if (r == null || r.length != SIZE) {
                return "every row must have " + SIZE + " cells";
            }
            for (int v : r) {
                boolean powerOfTwo = v >= 2 && (v & (v - 1)) == 0;
                if (v != 0 && !powerOfTwo) {
                    return "tile value " + v + " is not 0 or a power of two";
                }
                if (v != 0) {
                    hasTile = true;
                }
            }
        }
        if (!hasTile) {
            return "board has no tiles";
        }
        return null;
    }

    /** Returns true if every cell of a matches the same cell of b. */
    private static boolean sameBoard(int[][] a, int[][] b) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (a[r][c] != b[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }

    static int[][] copyBoard(int[][] b) {
        int[][] copy = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                copy[r][c] = b[r][c];
            }
        }
        return copy;
    }

    public int getScore() {
        return score;
    }

    public int getCell(int c, int r) {
        return board[r][c];
    }

    public int[][] getBoard() {
        return copyBoard(board);
    }
}
