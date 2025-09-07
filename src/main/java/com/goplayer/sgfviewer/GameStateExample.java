package com.goplayer.sgfviewer;

import com.goplayer.sgfviewer.controller.GameStateController;
import com.goplayer.sgfviewer.model.Game;
import com.goplayer.sgfviewer.model.Player;
import com.goplayer.sgfviewer.model.Move;
import com.goplayer.sgfviewer.parser.SgfParser;

import java.io.IOException;
import java.net.URL;

/**
 * Example demonstrating how to use the GameStateController with SGF files.
 * This class shows how to load an SGF file and navigate through the game moves.
 */
public class GameStateExample {
    
    public static void main(String[] args) {
        // Example 1: Load from file
        loadFromFileExample();
        
        // Example 2: Manual navigation
        manualNavigationExample();
    }
    
    /**
     * Example showing how to load an SGF file and navigate through moves.
     */
    private static void loadFromFileExample() {
        System.out.println("=== Loading from SGF file ===");
        
        try {
            // Load the example SGF file
            URL resourceUrl = GameStateExample.class.getClassLoader().getResource("example.sgf");
            if (resourceUrl == null) {
                System.out.println("Could not find example.sgf in resources");
                return;
            }
            
            // Create a temporary file from the resource
            java.io.File tempFile = java.io.File.createTempFile("example", ".sgf");
            tempFile.deleteOnExit();
            
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tempFile)) {
                byte[] content = GameStateExample.class.getClassLoader()
                    .getResourceAsStream("example.sgf").readAllBytes();
                fos.write(content);
            }
            
            Game game = SgfParser.parse(tempFile);
            
            GameStateController controller = new GameStateController(game);
            
            System.out.println("Game loaded: " + game.getPlayerBlack() + " vs " + game.getPlayerWhite());
            System.out.println("Board size: " + game.getBoardSize());
            System.out.println("Total moves: " + controller.getTotalMoves());
            
            // Navigate through the game
            System.out.println("\nNavigating through moves:");
            for (int i = 0; i <= controller.getTotalMoves(); i++) {
                controller.goToMove(i);
                System.out.printf("Move %d/%d - Current: %s%n",
                    controller.getCurrentMoveIndex(),
                    controller.getTotalMoves(),
                    controller.getCurrentMove() != null ?
                        controller.getCurrentMove().getPlayer() + " at " +
                        (char)('A' + controller.getCurrentMove().getX()) +
                        (controller.getCurrentMove().getY() + 1) :
                        "Start position");
            }
            
        } catch (IOException e) {
            System.err.println("Error loading SGF file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error parsing SGF: " + e.getMessage());
        }
    }
    
    /**
     * Example showing manual navigation through a simple game.
     */
    private static void manualNavigationExample() {
        System.out.println("\n=== Manual Navigation Example ===");
        
        // Create a simple game
        Game game = new Game(9, "Alice", "Bob", "5.5", "B+Resign");
        game.addMove(new Move(Player.BLACK, 3, 3));  // D4
        game.addMove(new Move(Player.WHITE, 4, 4));  // E5
        game.addMove(new Move(Player.BLACK, 2, 3));  // C4
        game.addMove(new Move(Player.WHITE, 5, 4));  // F5
        
        GameStateController controller = new GameStateController(game);
        
        System.out.println("Game: " + game.getPlayerBlack() + " vs " + game.getPlayerWhite());
        System.out.println("Board size: " + game.getBoardSize());
        System.out.println("Total moves: " + controller.getTotalMoves());
        
        // Demonstrate navigation
        System.out.println("\nNavigation demonstration:");
        
        // Start position
        printBoardState(controller, "Start position");
        
        // First move
        controller.nextMove();
        printBoardState(controller, "After first move");
        
        // Second move
        controller.nextMove();
        printBoardState(controller, "After second move");
        
        // Jump to end
        controller.goToEnd();
        printBoardState(controller, "Final position");
        
        // Go back to start
        controller.goToStart();
        printBoardState(controller, "Back to start");
        
        // Jump to specific move
        controller.goToMove(2);
        printBoardState(controller, "Jump to move 2");
    }
    
    /**
     * Helper method to print the current board state.
     */
    private static void printBoardState(GameStateController controller, String description) {
        System.out.println("\n" + description + " (Move " + controller.getCurrentMoveIndex() + "/" + controller.getTotalMoves() + ")");
        
        Player[][] board = controller.getCurrentBoard();
        int size = board.length;
        
        // Print column headers
        System.out.print("   ");
        for (int x = 0; x < size; x++) {
            System.out.print((char)('A' + x) + " ");
        }
        System.out.println();
        
        // Print board
        for (int y = size - 1; y >= 0; y--) {
            System.out.printf("%2d ", y + 1);
            for (int x = 0; x < size; x++) {
                Player player = board[x][y];
                char symbol = player == Player.BLACK ? '●' : 
                              player == Player.WHITE ? '○' : '.';
                System.out.print(symbol + " ");
            }
            System.out.println();
        }
        
        Move currentMove = controller.getCurrentMove();
        if (currentMove != null) {
            System.out.println("Last move: " + currentMove.getPlayer() + 
                " at " + (char)('A' + currentMove.getX()) + (currentMove.getY() + 1));
        }
    }
}