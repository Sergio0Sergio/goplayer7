package com.goplayer.sgfviewer.model;

public class Move {
    private Player player;
    private int x;
    private int y;

    public Move(Player player, int x, int y) {
        this.player = player;
        this.x = x;
        this.y = y;
    }

    public Player getPlayer() {
        return player;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return "Move{" +
                "player=" + player +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}