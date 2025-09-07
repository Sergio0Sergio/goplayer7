package com.goplayer.sgfviewer.logic;

import com.goplayer.sgfviewer.model.Player;
import com.goplayer.sgfviewer.model.Move;

import java.util.ArrayList;
import java.util.List;

public class GoLogic {
    private int boardSize;
    private Player[][] board;
    private List<Move> moveHistory;
    private List<Move> capturedStones;

    public GoLogic(int boardSize) {
        if (boardSize < 1 || boardSize > 25) {
            throw new IllegalArgumentException("Board size must be between 1 and 25");
        }
        this.boardSize = boardSize;
        this.board = new Player[boardSize][boardSize];
        this.moveHistory = new ArrayList<>();
        this.capturedStones = new ArrayList<>();
        reset();
    }

    public boolean isValidMove(int x, int y, Player player) {
        if (player == null) {
            return false;
        }
        
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return false;
        }
        
        if (board[x][y] != null) {
            return false;
        }
        
        // Create a temporary board to test the move
        Player[][] tempBoard = copyBoard();
        tempBoard[x][y] = player;
        
        // Check for suicide move (move that would result in no liberties for the placed stone's group)
        boolean[][] visited = new boolean[boardSize][boardSize];
        if (!hasLiberties(x, y, tempBoard, visited)) {
            // Check if this move captures any opponent stones
            Player opponent = (player == Player.BLACK) ? Player.WHITE : Player.BLACK;
            boolean capturesOpponent = false;
            
            // Check all adjacent positions for opponent stones
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] dir : directions) {
                int nx = x + dir[0];
                int ny = y + dir[1];
                
                if (nx >= 0 && nx < boardSize && ny >= 0 && ny < boardSize && 
                    tempBoard[nx][ny] == opponent) {
                    
                    boolean[][] oppVisited = new boolean[boardSize][boardSize];
                    if (!hasLiberties(nx, ny, tempBoard, oppVisited)) {
                        capturesOpponent = true;
                        break;
                    }
                }
            }
            
            // If no opponent stones are captured, this is a suicide move
            if (!capturesOpponent) {
                return false;
            }
        }
        
        return true;
    }

    public void makeMove(int x, int y, Player player) {
        if (!isValidMove(x, y, player)) {
            throw new IllegalArgumentException("Invalid move");
        }
        
        // Place the stone
        board[x][y] = player;
        
        // Add to move history
        moveHistory.add(new Move(player, x, y));
        
        // Clear previous captured stones
        capturedStones.clear();
        
        // Find and remove captured stones
        List<int[]> captured = findCapturedStones(x, y, player);
        
        // Remove captured stones from board
        for (int[] stone : captured) {
            Player capturedPlayer = board[stone[0]][stone[1]];
            board[stone[0]][stone[1]] = null;
            capturedStones.add(new Move(capturedPlayer, stone[0], stone[1]));
        }
    }

    private List<int[]> findCapturedStones(int x, int y, Player player) {
        List<int[]> captured = new ArrayList<>();
        Player opponent = (player == Player.BLACK) ? Player.WHITE : Player.BLACK;
        
        // Check adjacent positions for opponent stones that might be captured
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        boolean[][] checked = new boolean[boardSize][boardSize];
        
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            
            if (nx >= 0 && nx < boardSize && ny >= 0 && ny < boardSize &&
                board[nx][ny] == opponent && !checked[nx][ny]) {
                
                // Check if this opponent group has no liberties
                boolean[][] visited = new boolean[boardSize][boardSize];
                if (!hasLiberties(nx, ny, board, visited)) {
                    // Find all stones in this captured group
                    List<int[]> group = new ArrayList<>();
                    boolean[][] findVisited = new boolean[boardSize][boardSize];
                    findGroup(nx, ny, opponent, findVisited, group);
                    captured.addAll(group);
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

    public void reset() {
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                board[i][j] = null;
            }
        }
        moveHistory.clear();
        capturedStones.clear();
    }

    public Player getStone(int x, int y) {
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return null;
        }
        return board[x][y];
    }

    public Player[][] getBoard() {
        return copyBoard();
    }

    public int getBoardSize() {
        return boardSize;
    }

    public List<Move> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    public List<Move> getCapturedStones() {
        return new ArrayList<>(capturedStones);
    }
}