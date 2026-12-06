package org.cis1200.twentyfourtyeight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;

/**
 * GameBoard is the view and controller for 2048. It stores the model
 * (TwentyFourtyEight), listens for arrow keys, and draws the board.
 */
@SuppressWarnings("serial")
public class GameBoard extends JPanel {

    private TwentyFourtyEight game; // model for the game
    private JLabel status; // current status text

    // Game constants
    public static final int TILE_SIZE = 100;
    public static final int BOARD_WIDTH = 400;
    public static final int BOARD_HEIGHT = 400;
    public static final String SAVE_FILE = "files/save.txt";

    /**
     * Initializes the game board.
     */
    public GameBoard(JLabel statusInit) {
        setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // Needed so this panel gets the key presses
        setFocusable(true);

        game = new TwentyFourtyEight();
        status = statusInit;

        // Arrow keys move the tiles
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    game.playTurn(Direction.LEFT);
                } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    game.playTurn(Direction.RIGHT);
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    game.playTurn(Direction.UP);
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    game.playTurn(Direction.DOWN);
                }
                updateStatus();
                repaint();
            }
        });
    }

    public void reset() {
        game.reset();
        updateStatus();
        repaint();
        // Clicking a button takes focus away, so give it back to the board
        requestFocusInWindow();
    }

    public void undo() {
        game.undo();
        updateStatus();
        repaint();
        requestFocusInWindow();
    }

    public void save() {
        try {
            game.saveGame(SAVE_FILE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save the game: " + e.getMessage());
        }
        requestFocusInWindow();
    }

    public void load() {
        try {
            game.loadGame(SAVE_FILE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load the game: " + e.getMessage());
        }
        updateStatus();
        repaint();
        requestFocusInWindow();
    }

    private void updateStatus() {
        if (game.isGameOver()) {
            status.setText("Game over! Final score: " + game.getScore());
        } else {
            status.setText("Score: " + game.getScore());
        }
    }

    private Color getTileColor(int value) {
        if (value == 0) {
            return Color.LIGHT_GRAY;
        } else if (value <= 4) {
            return new Color(238, 228, 218); // beige
        } else if (value <= 64) {
            return new Color(245, 149, 99); // orange
        } else {
            return new Color(237, 204, 97); // yellow
        }
    }

    /**
     * Draws the game board.
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(new Font("SansSerif", Font.BOLD, 32));

        for (int r = 0; r < TwentyFourtyEight.SIZE; r++) {
            for (int c = 0; c < TwentyFourtyEight.SIZE; c++) {
                int value = game.getCell(c, r);
                int x = c * TILE_SIZE;
                int y = r * TILE_SIZE;

                // tile background and outline
                g.setColor(getTileColor(value));
                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, TILE_SIZE, TILE_SIZE);

                // number in the middle of the tile
                if (value != 0) {
                    String text = Integer.toString(value);
                    int textWidth = g.getFontMetrics().stringWidth(text);
                    g.setColor(Color.BLACK);
                    g.drawString(text, x + (TILE_SIZE - textWidth) / 2, y + 62);
                }
            }
        }

        // End state: write GAME OVER across the board
        if (game.isGameOver()) {
            g.setColor(Color.RED);
            g.setFont(new Font("SansSerif", Font.BOLD, 48));
            int textWidth = g.getFontMetrics().stringWidth("GAME OVER");
            g.drawString("GAME OVER", (BOARD_WIDTH - textWidth) / 2, BOARD_HEIGHT / 2 + 16);
        }
    }

    /**
     * Returns the size of the game board.
     */
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(BOARD_WIDTH, BOARD_HEIGHT);
    }
}
