package com.elbowroom.game.board;

import java.util.ArrayList;

/** Corners: nine men each move or hop into the corner of the other side. */
public final class Corners extends Board {
    static final int LIMIT = 240;
    /** 0 empty, 1 and 2 the players. */
    public final int[] at = new int[64];
    int count;

    public Corners() {
        for (int k = 0; k < 64; k++) at[k] = home(k, 0) ? 1 : home(k, 1) ? 2 : 0;
    }

    /** The corner in which a player starts: the first at the lower left, the second at the upper right. */
    public static boolean home(int cell, int who) {
        int x = cell & 7, y = cell >> 3;
        return who == 0 ? x < 3 && y > 4 : x > 4 && y < 3;
    }

    @Override
    public Board copy() {
        Corners c = new Corners();
        System.arraycopy(at, 0, c.at, 0, 64);
        c.count = count;
        c.turn = turn;
        c.winner = winner;
        return c;
    }

    private static int step(int cell, int d, int n) {
        int x = (cell & 7) + (d == 0 ? n : d == 1 ? -n : 0), y = (cell >> 3) + (d == 2 ? n : d == 3 ? -n : 0);
        return x < 0 || x > 7 || y < 0 || y > 7 ? -1 : y * 8 + x;
    }

    /** Where a man can go, each cell with the cell before it on the way. */
    private int[] reach(int c) {
        int[] from = new int[64];
        java.util.Arrays.fill(from, -1);
        int[] line = new int[64];
        int n = 0;
        line[n++] = c;
        from[c] = c;
        for (int k = 0; k < n; k++) for (int d = 0; d < 4; d++) {
            int over = step(line[k], d, 1), to = step(line[k], d, 2);
            if (to >= 0 && at[over] != 0 && over != c && at[to] == 0 && from[to] < 0) {
                from[to] = line[k];
                line[n++] = to;
            }
        }
        for (int d = 0; d < 4; d++) {
            int to = step(c, d, 1);
            if (to >= 0 && at[to] == 0) from[to] = c;
        }
        from[c] = -1;
        return from;
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        if (winner != RUNNING) return out;
        for (int c = 0; c < 64; c++) if (at[c] == turn + 1) {
            int[] f = reach(c);
            for (int t = 0; t < 64; t++) if (f[t] >= 0) out.add(new int[]{c, t});
        }
        return out;
    }

    /** The hops of a move, for the eye. */
    public int[] way(int[] m) {
        int[] f = reach(m[0]), r = new int[64];
        int n = 0;
        for (int c = m[1]; c != m[0]; c = f[c]) r[n++] = c;
        r[n++] = m[0];
        int[] out = new int[n];
        for (int k = 0; k < n; k++) out[k] = r[n - 1 - k];
        return out;
    }

    /** Men of a player who have arrived. */
    public int arrived(int who) {
        int n = 0;
        for (int c = 0; c < 64; c++) if (at[c] == who + 1 && home(c, 1 - who)) n++;
        return n;
    }

    /** The corner is full and one of the men in it is yours: nobody can lock you out by staying at home. */
    private boolean won(int who) {
        for (int c = 0; c < 64; c++) if (home(c, 1 - who) && at[c] == 0) return false;
        return arrived(who) > 0 && (arrived(who) == 9 || count > 40);
    }

    @Override
    public void play(int[] m) {
        at[m[1]] = at[m[0]];
        at[m[0]] = 0;
        count++;
        if (won(turn)) winner = turn;
        else if (won(1 - turn)) winner = 1 - turn;
        else if (count >= LIMIT) winner = arrived(0) == arrived(1) ? DRAW : arrived(0) > arrived(1) ? 0 : 1;
        turn = 1 - turn;
    }

    @Override
    public int stuck() {
        return 1 - turn;
    }

    @Override
    public int value() {
        int sum = 0;
        for (int c = 0; c < 64; c++) if (at[c] != 0) {
            int x = c & 7, y = c >> 3, far = at[c] == 1 ? 7 - x + y : x + 7 - y, side = Math.abs(x + y - 7);
            // the last ones count double, so that nobody is forgotten
            int v = -far * far * 3 - far * 12 - side * 4;
            sum += at[c] == 1 ? v : -v;
        }
        sum += (arrived(0) - arrived(1)) * 30;
        return turn == 0 ? sum : -sum;
    }

    @Override
    public ArrayList<int[]> ideas() {
        // forwards first
        final int s = turn == 0 ? 1 : -1;
        ArrayList<int[]> all = moves();
        java.util.Collections.sort(all, new java.util.Comparator<int[]>() {
            @Override
            public int compare(int[] p, int[] q) {
                return s * (gain(q) - gain(p));
            }
        });
        return all;
    }

    private static int gain(int[] m) {
        return (m[1] & 7) - (m[0] & 7) - (m[1] >> 3) + (m[0] >> 3);
    }
}
