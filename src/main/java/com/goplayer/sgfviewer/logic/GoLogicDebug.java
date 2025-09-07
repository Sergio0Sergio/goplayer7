package com.goplayer.sgfviewer.logic;

import com.goplayer.sgfviewer.model.Move;
import com.goplayer.sgfviewer.model.Player;

import java.util.*;

public class GoLogicDebug {
    private final int boardSize;
    private Player[][] board;
    private List<Move> moveHistory;
    private List<Move> capturedStones;

    public GoLogicDebug(int boardSize) {
        if (boardSize <= 0 || boardSize > 25) {
            throw new IllegalArgumentException("Board size must be between 1 and 25");
        }
        this.boardSize = boardSize;
        this.board = new Player[boardSize][boardSize];
        this.moveHistory = new ArrayList<>();
        this.capturedStones = new ArrayList<>();
    }

    public boolean isValidMove(int x, int y, Player player) {
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return false;
        }
        if (board[x][y] != null) {
            return false;
        }
        if (player == null) {
            return false;
        }

        // Check for suicide
        Player[][] tempBoard = copyBoard();
        tempBoard[x][y] = player;
        
        // Check if this move would result in suicide
        boolean[][] visited = new boolean[boardSize][boardSize];
        if (!hasLiberties(x, y, tempBoard, visited)) {
            // Check if this move captures any opponent stones
            Player opponent = (player == Player.BLACK) ? Player.WHITE : Player.BLACK;
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            
            for (int[] dir : directions) {
                int nx = x + dir[0];
                int ny = y + dir[1];
                
                if (nx >= 0 && nx < boardSize && ny >= 0 && ny < boardSize &&
                    tempBoard[nx][ny] == opponent) {
                    boolean[][] oppVisited = new boolean[boardSize][boardSize];
                    if (!hasLiberties(nx, ny, tempBoard, oppVisited)) {
                        return true; // Suicide is allowed if it captures opponent stones
                    }
                }
            }
            return false; // Pure suicide
        }
        
        return true;
    }

    public void makeMove(int x, int y, Player player) {
        if (!isValidMove(x, y, player)) {
            throw new IllegalArgumentException("Invalid move at (" + x + "," + y + ")");
        }

        board[x][y] = player;
        moveHistory.add(new Move(player, x, y));

        System.out.println("=== DEBUG: Making move at (" + x + "," + y + ") for " + player + " ===");
        printBoard();
        
        // Find and remove captured stones
        List<int[]> captured = findCapturedStones(x, y);
        
        System.out.println("Found " + captured.size() + " stones to capture");
        
        // Remove captured stones from board
        for (int[] stone : captured) {
            Player capturedPlayer = board[stone[0]][stone[1]];
            board[stone[0]][stone[1]] = null;
            capturedStones.add(new Move(capturedPlayer, stone[0], stone[1]));
            System.out.println("Captured " + capturedPlayer + " stone at (" + stone[0] + "," + stone[1] + ")");
        }
        
        if (!captured.isEmpty()) {
            System.out.println("Board after capture:");
            printBoard();
        }
    }

    public Player[][] getBoard() {
        return copyBoard();
    }

    public List<Move> getCapturedStones() {
        return new ArrayList<>(capturedStones);
    }

    public void reset() {
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                board[i][j] = null;
            }
        }
        moveHistory.clear();
        capturedStones.clear();
    }

    public int getBoardSize() {
        return boardSize;
    }

    public List<Move> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    private List<int[]> findCapturedStones(int x, int y) {
        List<int[]> captured = new ArrayList<>();
        Player player = board[x][y];
        Player opponent = (player == Player.BLACK) ? Player.WHITE : Player.BLACK;
        
        System.out.println("Checking for captures after " + player + " move at (" + x + "," + y + ")");
        
        // Check adjacent positions for opponent stones that might be captured
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        boolean[][] checked = new boolean[boardSize][boardSize];
        
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            
            System.out.println("Checking direction: (" + dir[0] + "," + dir[1] + ") -> (" + nx + "," + ny + ")");
            
            if (nx >= 0 && nx < boardSize && ny >= 0 && ny < boardSize &&
                board[nx][ny] == opponent && !checked[nx][ny]) {
                
                System.out.println("Found opponent stone at (" + nx + "," + ny + ")");
                
                // Check if this opponent group has no liberties
                boolean[][] visited = new boolean[boardSize][boardSize];
                if (!hasLiberties(nx, ny, board, visited)) {
                    System.out.println("Group starting at (" + nx + "," + ny + ") has no liberties - will be captured");
                    
                    // Find all stones in this captured group
                    List<int[]> group = new ArrayList<>();
                    boolean[][] findVisited = new boolean[boardSize][boardSize];
                    findGroup(nx, ny, opponent, findVisited, group);
                    captured.addAll(group);
                    System.out.println("Found group of " + group.size() + " stones to capture");
                } else {
                    System.out.println("Group starting at (" + nx + "," + ny + ") has liberties - not captured");
                }
                
                // Mark this entire group as checked
                markGroup(nx, ny, opponent, checked);
            }
        }
        
        return captured;
    }

    private void markGroup(int x, int y, Player player, boolean[][] visited) {
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return;
        }
        
        if (visited[x][y] || board[x][y] != player) {
            return;
        }
        
        visited[x][y] = true;
        
        // Mark all connected stones in the group
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] dir : directions) {
            markGroup(x + dir[0], y + dir[1], player, visited);
        }
    }

    private boolean hasLiberties(int x, int y, Player[][] boardState, boolean[][] visited) {
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return false;
        }
        
        if (visited[x][y]) {
            return false;
        }
        
        visited[x][y] = true;
        
        Player stone = boardState[x][y];
        
        // Check all four directions
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            
            if (nx >= 0 && nx < boardSize && ny >= 0 && ny < boardSize) {
                if (boardState[nx][ny] == null) {
                    System.out.println("  Found liberty at (" + nx + "," + ny + ")");
                    return true; // Found a liberty
                }
                if (boardState[nx][ny] == stone && !visited[nx][ny]) {
                    if (hasLiberties(nx, ny, boardState, visited)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }

    private void findGroup(int x, int y, Player player, boolean[][] visited, List<int[]> group) {
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return;
        }
        
        if (visited[x][y] || board[x][y] != player) {
            return;
        }
        
        visited[x][y] = true;
        group.add(new int[]{x, y});
        
        // Check all four directions
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] dir : directions) {
            findGroup(x + dir[0], y + dir[1], player, visited, group);
        }
    }

    private Player[][] copyBoard() {
        Player[][] copy = new Player[boardSize][boardSize];
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                copy[i][j] = board[i][j];
            }
        }
        return copy;
    }
    
    private void printBoard() {
        System.out.println("Current board:");
        for (int y = 0; y < boardSize; y++) {
            for (int x = 0; x < boardSize; x++) {
                Player p = board[x][y];
                if (p == null) {
                    System.out.print(". ");
                } else if (p == Player.BLACK) {
                    System.out.print("B ");
                } else {
                    System.out.print("W ");
                }
            }
            System.out.println();
        }
        System.out.println();
    }
}