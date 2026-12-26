package com.elbowroom.game.board;

import java.util.ArrayList;

/** Four men each run round the cross and home. A six brings a man out and another throw. */
public final class Ludo extends Board {
    public static final int TRACK = 52, LANE = 51, HOME = 56;
    public final int n;
    /** Position of every man on the way of its player: -1 at the start, 51 to 55 the last lane, 56 home. */
    public final int[] at = new int[16];
    public int die;
    private boolean rolled;

    public Ludo(int players) {
        n = players;
        java.util.Arrays.fill(at, -1);
    }

    /** Corner of a player: two sit opposite each other. */
    public int corner(int who) {
        return n == 2 ? who * 2 : who;
    }

    /** Cell of the round track, or -1. */
    public int cell(int man) {
        int p = at[man];
        return p < 0 || p >= LANE ? -1 : (p + corner(man / 4) * 13) % TRACK;
    }

    /** On the first cells of the four players and the stars between them nobody is sent home. */
    public static boolean safe(int cell) {
        return cell % 13 == 0 || cell % 13 == 8;
    }

    @Override
    public int players() {
        return n;
    }

    @Override
    public Board copy() {
        Ludo c = new Ludo(n);
        System.arraycopy(at, 0, c.at, 0, 16);
        c.die = die;
        c.rolled = rolled;
        c.turn = turn;
        c.winner = winner;
        return c;
    }

    @Override
    public boolean mustRoll() {
        return !rolled && winner == RUNNING;
    }

    @Override
    public void roll(int a, int b) {
        die = a;
        rolled = true;
        if (moves().isEmpty()) next();
    }

    private void next() {
        rolled = false;
        if (die != 6) turn = (turn + 1) % n;
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        if (winner == RUNNING && rolled) for (int k = turn * 4; k < turn * 4 + 4; k++) if (at[k] < 0 ? die == 6 : at[k] + die <= HOME) out.add(new int[]{k});
        return out;
    }

    /** The man that would be sent home by a move, or -1. */
    public int prey(int man) {
        Ludo c = (Ludo) copy();
        c.at[man] = at[man] < 0 ? 0 : at[man] + die;
        int cell = c.cell(man);
        if (cell < 0 || safe(cell)) return -1;
        for (int k = 0; k < n * 4; k++) if (k / 4 != turn && cell(k) == cell) return k;
        return -1;
    }

    @Override
    public void play(int[] m) {
        int k = m[0];
        at[k] = at[k] < 0 ? 0 : at[k] + die;
        int cell = cell(k);
        if (cell >= 0 && !safe(cell)) for (int q = 0; q < n * 4; q++) if (q / 4 != turn && cell(q) == cell) at[q] = -1;
        boolean all = true;
        for (int q = turn * 4; q < turn * 4 + 4; q++) all &= at[q] == HOME;
        if (all) winner = turn;
        else next();
    }

    @Override
    public int stuck() {
        return RUNNING;
    }

    public int look(int who) {
        int v = 0;
        for (int k = 0; k < n * 4; k++) {
            int s = k / 4 == who ? n - 1 : -1, p = at[k], w = p < 0 ? 0 : 40 + p * 4 + (p == HOME ? 60 : p >= LANE ? 40 : 0);
            int c = cell(k);
            if (c >= 0 && !safe(c)) for (int q = 0; q < n * 4; q++) if (q / 4 != k / 4 && cell(q) >= 0) {
                int gap = (c - cell(q) + TRACK) % TRACK;
                if (gap > 0 && gap <= 6) w -= 12 + p / 3;
            }
            v += s * w;
        }
        return v;
    }

    @Override
    public int value() {
        return look(turn);
    }
}
