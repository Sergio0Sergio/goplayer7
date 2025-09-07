package com.goplayer.sgfviewer.ui;

import com.goplayer.sgfviewer.controller.GameStateController;
import com.goplayer.sgfviewer.model.Game;
import com.goplayer.sgfviewer.model.Move;
import com.goplayer.sgfviewer.model.Player;

import javax.swing.*;

/**
 * Example demonstrating the ControlPanel component.
 * This example shows how to use the ControlPanel with a GameStateController.
 */
public class ControlPanelExample {
    
    /**
     * Creates and shows the ControlPanel example.
     */
    public static void createAndShowGUI() {
        // Create a sample game
        Game game = new Game(19, "AlphaGo", "Lee Sedol", "7.5", "B+Resign");
        
        // Add some sample moves
        game.addMove(new Move(Player.BLACK, 4, 4));   // D4
        game.addMove(new Move(Player.WHITE, 16, 16)); // Q16
        game.addMove(new Move(Player.BLACK, 16, 4));  // Q4
        game.addMove(new Move(Player.WHITE, 4, 16));  // D16
        game.addMove(new Move(Player.BLACK, 10, 10)); // K10
        
        // Create controller
        GameStateController controller = new GameStateController(game);
        
        // Create frame
        JFrame frame = new JFrame("Control Panel Example");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Create control panel
        ControlPanel controlPanel = new ControlPanel(controller);
        
        // Add to frame
        frame.add(controlPanel);
        
        // Size and display
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    
    /**
     * Main method to launch the example.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ControlPanelExample::createAndShowGUI);
    }
}