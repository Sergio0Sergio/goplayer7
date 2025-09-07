package com.goplayer.sgfviewer.ui;

import com.goplayer.sgfviewer.controller.GameStateController;
import com.goplayer.sgfviewer.model.Game;
import com.goplayer.sgfviewer.model.Move;
import com.goplayer.sgfviewer.model.Player;

import javax.swing.*;
import java.util.Arrays;

/**
 * Example demonstrating the SGF viewer UI with a sample game.
 */
public class SgfViewerExample {
    
    public static void main(String[] args) {
        // Create a sample game
        Game game = createSampleGame();
        
        // Create controller with the game
        GameStateController controller = new GameStateController(game);
        
        // Create and show the UI
        SwingUtilities.invokeLater(() -> {
            SgfViewerFrame frame = new SgfViewerFrame();
            frame.setVisible(true);
            frame.setController(controller);
        });
    }
    
    /**
     * Creates a sample game with some moves for demonstration.
     * 
     * @return a sample game
     */
    private static Game createSampleGame() {
        Game game = new Game();
        game.setBoardSize(19);
        game.setPlayerBlack("AlphaGo");
        game.setPlayerWhite("Lee Sedol");
        game.setKomi("7.5");
        game.setResult("B+Resign");
        
        // Add some sample moves from a famous game
        game.setMoves(Arrays.asList(
            new Move(Player.BLACK, 3, 3),
            new Move(Player.WHITE, 16, 16),
            new Move(Player.BLACK, 3, 15),
            new Move(Player.WHITE, 15, 3),
            new Move(Player.BLACK, 10, 10),
            new Move(Player.WHITE, 4, 4),
            new Move(Player.BLACK, 15, 15),
            new Move(Player.WHITE, 5, 5),
            new Move(Player.BLACK, 14, 14),
            new Move(Player.WHITE, 6, 6)
        ));
        
        return game;
    }
}