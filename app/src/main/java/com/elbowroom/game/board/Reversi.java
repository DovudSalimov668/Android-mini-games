package com.elbowroom.game.board;

import java.util.ArrayList;

/** Reversi on 8 x 8. Whoever cannot move passes by themselves. */
public final class Reversi extends Board {
    public final int[] at = new int[64];

    public Reversi() {
        at[27] = at[36] = 2;
        at[28] = at[35] = 1;
    }

    @Override
    public Board copy() {
        Reversi c = new Reversi();
        System.arraycopy(at, 0, c.at, 0, 64);
        c.turn = turn;
        c.winner = winner;
        return c;
    }

    /** Turns the discs that a move encloses; only counts them when `real` is false. */
    private int flip(int cell, int who, boolean real) {
        if (at[cell] != 0) return 0;
        int me = who + 1, all = 0;
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (dx == 0 && dy == 0) continue;
            int x = (cell & 7) + dx, y = (cell >> 3) + dy, n = 0;
            while (x >= 0 && x < 8 && y >= 0 && y < 8 && at[y * 8 + x] == 3 - me) {
                x += dx;
                y += dy;
                n++;
            }
            if (n == 0 || x < 0 || x > 7 || y < 0 || y > 7 || at[y * 8 + x] != me) continue;
            all += n;
            if (real) for (int k = 1; k <= n; k++) at[(y - dy * k) * 8 + x - dx * k] = me;
        }
        return all;
    }

    private boolean can(int who) {
        for (int k = 0; k < 64; k++) if (flip(k, who, false) > 0) return true;
        return false;
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        if (winner == RUNNING) for (int k = 0; k < 64; k++) if (flip(k, turn, false) > 0) out.add(new int[]{k});
        return out;
    }

    public int count(int who) {
        int n = 0;
        for (int v : at) if (v == who + 1) n++;
        return n;
    }

    @Override
    public void play(int[] m) {
        flip(m[0], turn, true);
        at[m[0]] = turn + 1;
        if (can(1 - turn)) turn = 1 - turn;
        else if (!can(turn)) winner = stuck();
    }

    @Override
    public int stuck() {
        int a = count(0), b = count(1);
        return a == b ? DRAW : a > b ? 0 : 1;
    }

    private static final int[] SPOT = {120, -30, 12, 6, -30, -60, -4, -4, 12, -4, 4, 2, 6, -4, 2, 2};

    private static int spot(int cell) {
        int x = Math.min(cell & 7, 7 - (cell & 7)), y = Math.min(cell >> 3, 7 - (cell >> 3));
        return SPOT[y * 4 + x];
    }

    @Override
    public int value() {
        int sum = 0, mine = turn + 1, free = 0, discs = 0;
        for (int k = 0; k < 64; k++) {
            if (at[k] == 0) free++;
            else {
                int s = at[k] == mine ? 1 : -1;
                sum += s * spot(k);
                discs += s;
            }
        }
        if (free < 9) return discs * 40 + sum / 3;
        int a = 0;
        for (int k = 0; k < 64; k++) if (at[k] == 0) {
            if (flip(k, turn, false) > 0) a++;
            if (flip(k, 1 - turn, false) > 0) a--;
        }
        return sum + a * 9;
    }

    @Override
    public ArrayList<int[]> ideas() {
        ArrayList<int[]> all = moves();
        java.util.Collections.sort(all, new java.util.Comparator<int[]>() {
            @Override
            public int compare(int[] p, int[] q) {
                return spot(q[0]) - spot(p[0]);
            }
        });
        return all;
    }
}
