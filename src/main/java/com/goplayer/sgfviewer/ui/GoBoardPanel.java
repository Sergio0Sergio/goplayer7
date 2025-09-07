package com.goplayer.sgfviewer.ui;

import com.goplayer.sgfviewer.controller.GameStateController;
import com.goplayer.sgfviewer.model.Player;

import javax.swing.*;
import java.awt.*;

/**
 * Go board UI component for visualizing the game state.
 * Displays a Go board with stones placed according to the current game state.
 */
public class GoBoardPanel extends JPanel {
    
    private GameStateController controller;
    private int boardSize;
    private static final int CELL_SIZE = 30;
    private static final int MARGIN = 30;
    
    /**
     * Creates a new GoBoardPanel with the specified controller.
     *
     * @param controller the game state controller
     */
    public GoBoardPanel(GameStateController controller) {
        this.controller = controller;
        this.boardSize = controller.getGame() != null ? controller.getGame().getBoardSize() : 19;
        setPreferredSize(new Dimension(
            2 * MARGIN + (boardSize - 1) * CELL_SIZE,
            2 * MARGIN + (boardSize - 1) * CELL_SIZE
        ));
        setBackground(new Color(220, 179, 92)); // Wood color
    }
    
    /**
     * Sets the game state controller for this board panel.
     *
     * @param controller the game state controller to use
     */
    public void setController(GameStateController controller) {
        this.controller = controller;
        if (controller != null && controller.getGame() != null) {
            this.boardSize = controller.getGame().getBoardSize();
            setPreferredSize(new Dimension(
                2 * MARGIN + (boardSize - 1) * CELL_SIZE,
                2 * MARGIN + (boardSize - 1) * CELL_SIZE
            ));
        }
        repaint();
    }

    /**
     * Refreshes the display from the controller.
     */
    public void refresh() {
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawBoard(g);
        drawStarPoints(g);
        drawStones(g);
    }
    
    /**
     * Draws the Go board grid lines.
     * 
     * @param g the graphics context
     */
    private void drawBoard(Graphics g) {
        g.setColor(Color.BLACK);
        
        // Draw horizontal lines
        for (int i = 0; i < boardSize; i++) {
            int y = getBoardY(i);
            g.drawLine(getBoardX(0), y, getBoardX(boardSize - 1), y);
        }
        
        // Draw vertical lines
        for (int i = 0; i < boardSize; i++) {
            int x = getBoardX(i);
            g.drawLine(x, getBoardY(0), x, getBoardY(boardSize - 1));
        }
    }
    
    /**
     * Draws the stones on the board based on the current game state.
     *
     * @param g the graphics context
     */
    private void drawStones(Graphics g) {
        try {
            Player[][] board = controller.getCurrentBoard();
            
            for (int x = 0; x < boardSize; x++) {
                for (int y = 0; y < boardSize; y++) {
                    Player stone = board[x][y];
                    if (stone != null) {
                        drawStone(g, x, y, stone);
                    }
                }
            }
        } catch (IllegalStateException e) {
            // No game loaded - draw empty board (no stones)
            // This is expected behavior when no SGF file is loaded
        }
    }
    
    /**
     * Draws a single stone at the specified position.
     * 
     * @param g the graphics context
     * @param x the x coordinate on the board
     * @param y the y coordinate on the board
     * @param player the player (BLACK or WHITE)
     */
    private void drawStone(Graphics g, int x, int y, Player player) {
        int stoneX = getStoneX(x);
        int stoneY = getStoneY(y);
        int stoneRadius = CELL_SIZE / 2 - 2;
        
        if (player == Player.BLACK) {
            g.setColor(Color.BLACK);
            g.fillOval(stoneX - stoneRadius, stoneY - stoneRadius, 
                       2 * stoneRadius, 2 * stoneRadius);
        } else {
            g.setColor(Color.WHITE);
            g.fillOval(stoneX - stoneRadius, stoneY - stoneRadius, 
                       2 * stoneRadius, 2 * stoneRadius);
            g.setColor(Color.BLACK);
            g.drawOval(stoneX - stoneRadius, stoneY - stoneRadius, 
                      2 * stoneRadius, 2 * stoneRadius);
        }
    }
    
    /**
     * Draws the star points (hoshi) on the board.
     * 
     * @param g the graphics context
     */
    private void drawStarPoints(Graphics g) {
        g.setColor(Color.BLACK);
        int starPointRadius = 3;
        
        if (boardSize == 19) {
            // Standard 19x19 star points
            int[] starPoints = {3, 9, 15};
            for (int x : starPoints) {
                for (int y : starPoints) {
                    int centerX = getBoardX(x);
                    int centerY = getBoardY(y);
                    g.fillOval(centerX - starPointRadius, centerY - starPointRadius,
                              2 * starPointRadius, 2 * starPointRadius);
                }
            }
        } else if (boardSize == 13) {
            // 13x13 star points
            int[] starPoints = {3, 6, 9};
            for (int x : starPoints) {
                for (int y : starPoints) {
                    int centerX = getBoardX(x);
                    int centerY = getBoardY(y);
                    g.fillOval(centerX - starPointRadius, centerY - starPointRadius,
                              2 * starPointRadius, 2 * starPointRadius);
                }
            }
        } else if (boardSize == 9) {
            // 9x9 star points
            int[] starPoints = {2, 4, 6};
            for (int x : starPoints) {
                for (int y : starPoints) {
                    int centerX = getBoardX(x);
                    int centerY = getBoardY(y);
                    g.fillOval(centerX - starPointRadius, centerY - starPointRadius,
                              2 * starPointRadius, 2 * starPointRadius);
                }
            }
        }
    }
    
    /**
     * Converts a board x coordinate to screen X coordinate.
     * 
     * @param x the board x coordinate (0 to boardSize-1)
     * @return the screen X coordinate
     */
    private int getBoardX(int x) {
        return MARGIN + x * CELL_SIZE;
    }
    
    /**
     * Converts a board y coordinate to screen Y coordinate.
     * 
     * @param y the board y coordinate (0 to boardSize-1)
     * @return the screen Y coordinate
     */
    private int getBoardY(int y) {
        return MARGIN + y * CELL_SIZE;
    }
    
    /**
     * Gets the stone center X coordinate for a given board x coordinate.
     * 
     * @param x the board x coordinate
     * @return the stone center X coordinate
     */
    private int getStoneX(int x) {
        return getBoardX(x);
    }
    
    /**
     * Gets the stone center Y coordinate for a given board y coordinate.
     * 
     * @param y the board y coordinate
     * @return the stone center Y coordinate
     */
    private int getStoneY(int y) {
        return getBoardY(y);
    }
}