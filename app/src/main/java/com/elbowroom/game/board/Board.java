package com.elbowroom.game.board;

import java.util.ArrayList;

/**
 * A board game as pure rules: a position, the legal moves, and an opinion about who stands better.
 * A move is a list of cells to touch, one after the other. Knows nothing about pictures.
 */
public abstract class Board {
    public static final int RUNNING = -1, DRAW = -2;
    /** Whose turn it is. */
    public int turn;
    public int winner = RUNNING;

    /** All legal moves of the player whose turn it is. */
    public abstract ArrayList<int[]> moves();

    /** Makes a legal move and gives the turn away if it is over. */
    public abstract void play(int[] m);

    public abstract Board copy();

    /** How good the position is for the player whose turn it is; a man of the game is worth about 100. */
    public abstract int value();

    /** Result when the player whose turn it is cannot move. */
    public abstract int stuck();

    /** Moves worth thinking about, the most promising first. */
    public ArrayList<int[]> ideas() {
        return moves();
    }

    /** Does the position change a lot with this move? Such lines are looked at to their end. */
    public boolean loud(int[] m) {
        return false;
    }

    public int players() {
        return 2;
    }

    /** Games with dice wait for a throw. */
    public boolean mustRoll() {
        return false;
    }

    public void roll(int a, int b) {}

    /** Two positions with the same key are the same. */
    public String key() {
        return "";
    }

    /** Looks whether the game is over. */
    public final void settle() {
        if (winner == RUNNING && !mustRoll() && moves().isEmpty()) winner = stuck();
    }
}
