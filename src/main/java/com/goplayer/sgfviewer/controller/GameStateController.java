package com.goplayer.sgfviewer.controller;

import com.goplayer.sgfviewer.model.Game;
import com.goplayer.sgfviewer.model.Move;
import com.goplayer.sgfviewer.model.Player;
import com.goplayer.sgfviewer.logic.GoLogic;

/**
 * GameStateController manages the game state and provides navigation through game moves.
 * It coordinates between the parsed game data and the game logic engine.
 */
public class GameStateController {
    private Game game;
    private GoLogic goLogic;
    private int currentMoveIndex;

    /**
     * Constructor for GameStateController.
     * Initializes the controller with a game and sets up the game logic engine.
     * 
     * @param game The parsed game data to manage
     */
    public GameStateController(Game game) {
        this.game = game;
        this.currentMoveIndex = 0;
        initializeGoLogic();
    }

    /**
     * Initialize the GoLogic engine with the appropriate board size.
     */
    private void initializeGoLogic() {
        if (game != null && game.getBoardSize() > 0) {
            this.goLogic = new GoLogic(game.getBoardSize());
        } else {
            // Default to 19x19 board if no game or invalid board size
            this.goLogic = new GoLogic(19);
        }
    }

    /**
     * Load a new game into the controller.
     * Resets the current state and prepares for the new game.
     * 
     * @param game The new game to load
     */
    public void loadGame(Game game) {
        this.game = game;
        this.currentMoveIndex = 0;
        initializeGoLogic();
    }

    /**
     * Jump to a specific move in the game.
     * 
     * @param moveIndex The index of the move to jump to (0-based)
     * @throws IllegalArgumentException if moveIndex is out of bounds
     */
    public void goToMove(int moveIndex) {
        if (game == null) {
            throw new IllegalStateException("No game loaded");
        }
        
        if (moveIndex < 0 || moveIndex > game.getMoves().size()) {
            throw new IllegalArgumentException(
                "Move index must be between 0 and " + game.getMoves().size());
        }
        
        this.currentMoveIndex = moveIndex;
        applyMovesUpTo(moveIndex);
    }

    /**
     * Go to the next move in the game.
     * If already at the end, does nothing.
     */
    public void nextMove() {
        if (game == null) {
            return;
        }
        
        if (currentMoveIndex < game.getMoves().size()) {
            currentMoveIndex++;
            applyMovesUpTo(currentMoveIndex);
        }
    }

    /**
     * Go to the previous move in the game.
     * If already at the beginning, does nothing.
     */
    public void previousMove() {
        if (currentMoveIndex > 0) {
            currentMoveIndex--;
            applyMovesUpTo(currentMoveIndex);
        }
    }

    /**
     * Go to the beginning of the game (before any moves).
     */
    public void goToStart() {
        currentMoveIndex = 0;
        applyMovesUpTo(0);
    }

    /**
     * Go to the end of the game (after all moves).
     */
    public void goToEnd() {
        if (game != null) {
            currentMoveIndex = game.getMoves().size();
            applyMovesUpTo(currentMoveIndex);
        }
    }

    /**
     * Get the current board state.
     * 
     * @return A 2D array representing the current board state
     * @throws IllegalStateException if no game is loaded
     */
    public Player[][] getCurrentBoard() {
        if (game == null) {
            throw new IllegalStateException("No game loaded");
        }
        return goLogic.getBoard();
    }

    /**
     * Get the current move.
     * 
     * @return The current move, or null if at the beginning or no game loaded
     */
    public Move getCurrentMove() {
        if (game == null || currentMoveIndex == 0 || currentMoveIndex > game.getMoves().size()) {
            return null;
        }
        return game.getMoves().get(currentMoveIndex - 1);
    }

    /**
     * Get the current move index.
     * 
     * @return The current move index (0 means before first move)
     */
    public int getCurrentMoveIndex() {
        return currentMoveIndex;
    }

    /**
     * Get the total number of moves in the game.
     * 
     * @return The total number of moves, or 0 if no game loaded
     */
    public int getTotalMoves() {
        return game != null ? game.getMoves().size() : 0;
    }

    /**
     * Get the game data.
     * 
     * @return The current game data
     */
    public Game getGame() {
        return game;
    }

    /**
     * Apply moves up to the given index.
     * This method resets the board and applies all moves from the beginning
     * up to (but not including) the specified index.
     * 
     * @param moveIndex The index up to which moves should be applied
     */
    private void applyMovesUpTo(int moveIndex) {
        if (game == null) {
            return;
        }
        
        // Reset the board to initial state
        goLogic.reset();
        
        // Apply all moves up to the specified index
        for (int i = 0; i < moveIndex; i++) {
            Move move = game.getMoves().get(i);
            try {
                goLogic.makeMove(move.getX(), move.getY(), move.getPlayer());
            } catch (IllegalArgumentException e) {
                // Log the error but continue with next moves
                System.err.println("Invalid move at index " + i + ": " + e.getMessage());
            }
        }
    }
}