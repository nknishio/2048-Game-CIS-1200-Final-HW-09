package org.cis1200.twentyfourtyeight;

import javax.swing.*;
import java.awt.*;

/**
 * Sets up the window: buttons on top, the board in the middle, the status
 * line at the bottom. GameBoard handles everything else.
 */
public class Run2048 implements Runnable {

    private static final String INSTRUCTIONS = "How to play 2048\n\n"
            + "Use the arrow keys to slide every tile on the board.\n"
            + "Two tiles with the same number merge into one when they touch,\n"
            + "and their sum is added to your score.\n"
            + "After every move a new 2 (or sometimes a 4) appears.\n\n"
            + "Try to make a 2048 tile. The game ends when no move is possible.\n\n"
            + "Undo: take back moves, one at a time.\n"
            + "Save / Load: keep a game to finish later.";

    public void run() {
        final JFrame frame = new JFrame("2048");
        frame.setLocation(300, 300);

        // Status panel
        final JPanel statusPanel = new JPanel();
        frame.add(statusPanel, BorderLayout.SOUTH);
        final JLabel status = new JLabel("Setting up...");
        statusPanel.add(status);

        // Game board
        final GameBoard board = new GameBoard(status);
        frame.add(board, BorderLayout.CENTER);

        // Buttons
        final JPanel controlPanel = new JPanel();
        frame.add(controlPanel, BorderLayout.NORTH);

        controlPanel.add(button("Reset", board::reset));
        controlPanel.add(button("Undo", board::undo));
        controlPanel.add(button("Save", board::save));
        controlPanel.add(button("Load", board::load));
        controlPanel.add(button("How to play", () -> {
            JOptionPane.showMessageDialog(frame, INSTRUCTIONS);
            board.requestFocusInWindow();
        }));

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        board.reset();
        JOptionPane.showMessageDialog(frame, INSTRUCTIONS);
        board.requestFocusInWindow();
    }

    private static JButton button(String label, Runnable action) {
        JButton b = new JButton(label);
        b.addActionListener(e -> action.run());
        b.setFocusable(false); // keeps keyboard focus on the board
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Run2048());
    }
}
