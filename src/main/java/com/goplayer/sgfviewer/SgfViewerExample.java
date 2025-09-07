package com.goplayer.sgfviewer;

import com.goplayer.sgfviewer.model.Game;
import com.goplayer.sgfviewer.model.Move;
import com.goplayer.sgfviewer.parser.SgfParser;

import java.io.File;
import java.io.IOException;

/**
 * Example usage of the SGF parser and viewer.
 */
public class SgfViewerExample {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java SgfViewerExample <sgf-file-path>");
            System.out.println("Example: java SgfViewerExample src/main/resources/example.sgf");
            return;
        }

        String sgfFilePath = args[0];
        File sgfFile = new File(sgfFilePath);

        try {
            // Parse the SGF file
            Game game = SgfParser.parse(sgfFile);
            
            // Display game information
            displayGameInfo(game);
            
            // Display moves
            displayMoves(game);
            
        } catch (IOException e) {
            System.err.println("Error parsing SGF file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Displays basic game information.
     */
    private static void displayGameInfo(Game game) {
        System.out.println("=== Game Information ===");
        System.out.println("Board Size: " + game.getBoardSize() + "x" + game.getBoardSize());
        System.out.println("Black Player: " + game.getPlayerBlack());
        System.out.println("White Player: " + game.getPlayerWhite());
        System.out.println("Komi: " + game.getKomi());
        System.out.println("Result: " + game.getResult());
        System.out.println("Total Moves: " + game.getMoves().size());
        System.out.println();
    }

    /**
     * Displays the moves in the game.
     */
    private static void displayMoves(Game game) {
        System.out.println("=== Game Moves ===");
        
        for (int i = 0; i < game.getMoves().size(); i++) {
            Move move = game.getMoves().get(i);
            String moveNumber = String.format("%3d", i + 1);
            
            if (move.getX() == -1 && move.getY() == -1) {
                System.out.println(moveNumber + ": " + move.getPlayer() + " - PASS");
            } else {
                // Convert coordinates to SGF format (a-s)
                char xChar = (char) ('a' + move.getX());
                char yChar = (char) ('a' + move.getY());
                String sgfCoord = "" + xChar + yChar;
                
                System.out.println(moveNumber + ": " + move.getPlayer() + " - " + sgfCoord + 
                                 " (" + move.getX() + "," + move.getY() + ")");
            }
        }
    }
}