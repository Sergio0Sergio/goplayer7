package com.goplayer.sgfviewer.parser;

import com.goplayer.sgfviewer.model.Game;
import com.goplayer.sgfviewer.model.Move;
import com.goplayer.sgfviewer.model.Player;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SGF (Smart Game Format) parser for Go games.
 * This parser extracts game information and moves from SGF files.
 */
public class SgfParser {

    /**
     * Parses an SGF file and returns a Game object with extracted data.
     *
     * @param sgfFile the SGF file to parse
     * @return Game object containing parsed game data
     * @throws IOException if the file cannot be read or parsed
     */
    public static Game parse(File sgfFile) throws IOException {
        if (sgfFile == null) {
            throw new IllegalArgumentException("SGF file cannot be null");
        }

        if (!sgfFile.exists()) {
            throw new IOException("SGF file not found: " + sgfFile.getAbsolutePath());
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(sgfFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }

        return parseSgfContent(content.toString());
    }

    /**
     * Parses SGF content string and creates a Game object.
     *
     * @param sgfContent the SGF content to parse
     * @return Game object with parsed data
     * @throws IOException if parsing fails
     */
    private static Game parseSgfContent(String sgfContent) throws IOException {
        Game game = new Game();

        // Extract game properties
        extractGameProperties(game, sgfContent);
        
        // Parse moves
        parseMoves(game, sgfContent);

        return game;
    }

    /**
     * Extracts game properties from SGF content.
     *
     * @param game the Game object to populate
     * @param content the SGF content
     */
    private static void extractGameProperties(Game game, String content) {
        // Extract board size (SZ)
        String boardSize = extractProperty(content, "SZ");
        if (boardSize != null && !boardSize.isEmpty()) {
            try {
                game.setBoardSize(Integer.parseInt(boardSize));
            } catch (NumberFormatException e) {
                game.setBoardSize(19); // Default board size
            }
        } else {
            game.setBoardSize(19); // Default board size
        }

        // Extract player names
        game.setPlayerBlack(extractProperty(content, "PB"));
        game.setPlayerWhite(extractProperty(content, "PW"));

        // Extract komi
        game.setKomi(extractProperty(content, "KM"));

        // Extract result
        game.setResult(extractProperty(content, "RE"));
    }

    /**
     * Extracts a property value from SGF content.
     *
     * @param content the SGF content
     * @param propertyName the property name to extract
     * @return the property value, or empty string if not found
     */
    private static String extractProperty(String content, String propertyName) {
        Pattern pattern = Pattern.compile(propertyName + "\\[([^\\]]*)\\]");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }

    /**
     * Parses moves from SGF content and adds them to the game.
     *
     * @param game the Game object to populate
     * @param content the SGF content
     */
    private static void parseMoves(Game game, String content) {
        // Pattern to match moves: ;B[xy] or ;W[xy]
        Pattern movePattern = Pattern.compile(";([BW])\\[([a-z]{0,2})\\]");
        Matcher matcher = movePattern.matcher(content);

        while (matcher.find()) {
            String playerStr = matcher.group(1);
            String coordinates = matcher.group(2);

            Player player = "B".equals(playerStr) ? Player.BLACK : Player.WHITE;
            
            if (coordinates != null && !coordinates.isEmpty()) {
                // Use the coordinate conversion method with proper board size
                int[] coords = convertSgfCoordinate(coordinates, game.getBoardSize());
                int x = coords[0];
                int y = coords[1];
                
                // Validate coordinates
                if (x >= 0 && x < game.getBoardSize() && y >= 0 && y < game.getBoardSize()) {
                    Move move = new Move(player, x, y);
                    game.addMove(move);
                }
            } else if (coordinates != null && coordinates.isEmpty()) {
                // Pass move (empty brackets)
                Move move = new Move(player, -1, -1);
                game.addMove(move);
            }
        }
    }

    /**
     * Converts SGF coordinate string to board coordinates.
     *
     * @param sgfCoord the SGF coordinate (e.g., "pd")
     * @return int array with [x, y] coordinates
     */
    public static int[] convertSgfCoordinate(String sgfCoord) {
        return convertSgfCoordinate(sgfCoord, 19); // Default to 19x19 board
    }

    /**
     * Converts SGF coordinate string to board coordinates with specified board size.
     *
     * @param sgfCoord the SGF coordinate (e.g., "pd")
     * @param boardSize the size of the Go board
     * @return int array with [x, y] coordinates
     */
    public static int[] convertSgfCoordinate(String sgfCoord, int boardSize) {
        if (sgfCoord == null || sgfCoord.isEmpty()) {
            return new int[]{-1, -1}; // Pass move
        }

        sgfCoord = sgfCoord.toLowerCase();
        
        // Handle edge cases
        if (sgfCoord.length() < 2) {
            return new int[]{-1, -1}; // Invalid coordinate
        }
        
        int x = sgfCoord.charAt(0) - 'a';
        int y = sgfCoord.charAt(1) - 'a';
        
        // Flip y-coordinate to match standard Go board orientation
        // SGF has 'a' at bottom, but most Go boards have 'a' at top
        y = (boardSize - 1) - y;

        return new int[]{x, y};
    }
}