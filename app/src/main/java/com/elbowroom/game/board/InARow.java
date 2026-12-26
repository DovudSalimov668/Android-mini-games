package com.elbowroom.game.board;

import java.util.ArrayList;

/** Four in a row with falling discs, or five in a row on a bigger board. */
public final class InARow extends Board {
    public final int w, h, need;
    public final boolean falls;
    public final int[] at;
    public int count, last = -1;
    /** The winning line. */
    public int[] line;

    public InARow(boolean falls) {
        this.falls = falls;
        w = falls ? 7 : 13;
        h = falls ? 6 : 13;
        need = falls ? 4 : 5;
        at = new int[w * h];
    }

    @Override
    public Board copy() {
        InARow c = new InARow(falls);
        System.arraycopy(at, 0, c.at, 0, at.length);
        c.count = count;
        c.last = last;
        c.turn = turn;
        c.winner = winner;
        return c;
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        if (winner != RUNNING) return out;
        for (int k = 0; k < at.length; k++) if (at[k] == 0 && (!falls || k + w >= at.length || at[k + w] != 0)) out.add(new int[]{k});
        return out;
    }

    private int run(int cell, int dx, int dy, int who) {
        int x = cell % w + dx, y = cell / w + dy, n = 0;
        while (x >= 0 && x < w && y >= 0 && y < h && at[y * w + x] == who) {
            x += dx;
            y += dy;
            n++;
        }
        return n;
    }

    private static final int[][] DIR = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

    @Override
    public void play(int[] m) {
        int me = turn + 1;
        at[last = m[0]] = me;
        count++;
        for (int[] d : DIR) {
            int a = run(m[0], -d[0], -d[1], me), b = run(m[0], d[0], d[1], me);
            if (a + b + 1 < need) continue;
            winner = turn;
            line = new int[a + b + 1];
            for (int k = 0; k <= a + b; k++) line[k] = m[0] + (k - a) * (d[1] * w + d[0]);
        }
        if (winner == RUNNING && count == at.length) winner = DRAW;
        turn = 1 - turn;
    }

    @Override
    public int stuck() {
        return DRAW;
    }

    private static final int[] FOUR = {0, 1, 8, 40, 9000}, FIVE = {0, 1, 9, 60, 420, 9000};

    /** Every window of the needed length that belongs to one side only. */
    @Override
    public int value() {
        int sum = 0, me = turn + 1;
        int[] worth = falls ? FOUR : FIVE;
        for (int[] d : DIR) for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int ex = x + d[0] * (need - 1), ey = y + d[1] * (need - 1);
            if (ex >= w || ey < 0 || ey >= h) continue;
            int a = 0, b = 0;
            for (int k = 0, c = y * w + x; k < need; k++, c += d[1] * w + d[0]) {
                if (at[c] == me) a++;
                else if (at[c] != 0) b++;
            }
            // the one to move is a step ahead
            if (b == 0) sum += a == need - 1 ? 5000 : a == need - 2 && !falls ? worth[a] * 3 : worth[a];
            else if (a == 0) sum -= worth[b];
        }
        if (falls) for (int y = 0; y < h; y++) sum += at[y * w + 3] == 0 ? 0 : at[y * w + 3] == me ? 4 : -4;
        return sum;
    }

    /** How much a stone here would do for both sides. */
    private int local(int cell) {
        int s = 0;
        for (int who = 1; who <= 2; who++) for (int[] d : DIR) for (int o = 0; o < need; o++) {
            int n = 0;
            boolean ok = true;
            for (int k = 0; k < need && ok; k++) {
                int x = cell % w + (k - o) * d[0], y = cell / w + (k - o) * d[1];
                ok = x >= 0 && x < w && y >= 0 && y < h && (at[y * w + x] == 0 || at[y * w + x] == who);
                if (ok && at[y * w + x] == who) n++;
            }
            if (ok) s += (who == turn + 1 ? 3 : 2) * (n == 0 ? 1 : n == 1 ? 6 : n == 2 ? 40 : n == 3 ? 400 : 6000);
        }
        return s;
    }

    @Override
    public ArrayList<int[]> ideas() {
        ArrayList<int[]> all = moves(), out = new ArrayList<int[]>();
        if (all.isEmpty()) return out;
        if (falls) {
            java.util.Collections.sort(all, new java.util.Comparator<int[]>() {
                @Override
                public int compare(int[] p, int[] q) {
                    return Math.abs(p[0] % w - 3) - Math.abs(q[0] % w - 3);
                }
            });
            return all;
        }
        if (count == 0) {
            out.add(new int[]{at.length / 2});
            return out;
        }
        // only cells near a stone, the ten that matter most
        long[] rank = new long[all.size()];
        int n = 0;
        for (int[] m : all) {
            boolean near = false;
            for (int dy = -2; dy <= 2 && !near; dy++) for (int dx = -2; dx <= 2; dx++) {
                int x = m[0] % w + dx, y = m[0] / w + dy;
                near |= x >= 0 && x < w && y >= 0 && y < h && at[y * w + x] != 0;
            }
            if (near) rank[n++] = -((long) local(m[0]) << 10 | m[0]);
        }
        java.util.Arrays.sort(rank, 0, n);
        for (int k = 0; k < Math.min(10, n); k++) out.add(new int[]{(int) (-rank[k] & 1023)});
        return out;
    }
}
