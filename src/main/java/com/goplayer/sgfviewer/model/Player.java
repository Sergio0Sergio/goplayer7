package com.goplayer.sgfviewer.model;

public enum Player {
    BLACK, WHITE;
    
    @Override
    public String toString() {
        return name();
    }
}