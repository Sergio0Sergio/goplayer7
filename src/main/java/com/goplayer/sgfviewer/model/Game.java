package com.goplayer.sgfviewer.model;

import java.util.List;
import java.util.ArrayList;

public class Game {
    private int boardSize;
    private String playerBlack;
    private String playerWhite;
    private String komi;
    private String result;
    private List<Move> moves;

    public Game() {
        this.moves = new ArrayList<>();
    }

    public Game(int boardSize, String playerBlack, String playerWhite, String komi, String result) {
        this.boardSize = boardSize;
        this.playerBlack = playerBlack;
        this.playerWhite = playerWhite;
        this.komi = komi;
        this.result = result;
        this.moves = new ArrayList<>();
    }

    public int getBoardSize() {
        return boardSize;
    }

    public void setBoardSize(int boardSize) {
        this.boardSize = boardSize;
    }

    public String getPlayerBlack() {
        return playerBlack;
    }

    public void setPlayerBlack(String playerBlack) {
        this.playerBlack = playerBlack;
    }

    public String getPlayerWhite() {
        return playerWhite;
    }

    public void setPlayerWhite(String playerWhite) {
        this.playerWhite = playerWhite;
    }

    public String getKomi() {
        return komi;
    }

    public void setKomi(String komi) {
        this.komi = komi;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public void setMoves(List<Move> moves) {
        this.moves = moves;
    }

    public void addMove(Move move) {
        this.moves.add(move);
    }

    @Override
    public String toString() {
        return "Game{" +
                "boardSize=" + boardSize +
                ", playerBlack='" + playerBlack + '\'' +
                ", playerWhite='" + playerWhite + '\'' +
                ", komi='" + komi + '\'' +
                ", result='" + result + '\'' +
                ", moves=" + moves +
                '}';
    }
}