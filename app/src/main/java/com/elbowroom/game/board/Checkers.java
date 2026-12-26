package com.elbowroom.game.board;

import java.util.ArrayList;

/** Russian checkers, and the same with the aim turned round: whoever loses all men wins. */
public final class Checkers extends Board {
    /** 1 a man and 2 a king of the first player, -1 and -2 of the second. */
    public final int[] at = new int[64];
    public final boolean giveaway;
    /** Half moves in which only kings went and nothing was taken. */
    int quiet;

    public Checkers(boolean giveaway) {
        this.giveaway = giveaway;
        for (int k = 0; k < 64; k++) if ((k % 8 + k / 8) % 2 == 1) at[k] = k < 24 ? -1 : k > 39 ? 1 : 0;
    }

    @Override
    public Board copy() {
        Checkers c = new Checkers(giveaway);
        System.arraycopy(at, 0, c.at, 0, 64);
        c.quiet = quiet;
        c.turn = turn;
        c.winner = winner;
        return c;
    }

    private static int step(int cell, int d) {
        int x = (cell & 7) + (d % 2 == 0 ? -1 : 1), y = (cell >> 3) + (d < 2 ? -1 : 1);
        return x < 0 || x > 7 || y < 0 || y > 7 ? -1 : y * 8 + x;
    }

    private boolean last(int cell) {
        return turn == 0 ? cell < 8 : cell > 55;
    }

    /** Landing cells behind a man that can be taken in direction d. The taken ones stay on the board, marked, until the move is over. */
    private int[] lands(int cell, int d, boolean king, boolean[] taken) {
        int s = turn == 0 ? 1 : -1, c = step(cell, d);
        if (king) while (c >= 0 && at[c] == 0) c = step(c, d);
        if (c < 0 || at[c] * s >= 0 || taken[c]) return new int[0];
        int[] out = new int[7];
        int n = 0;
        for (int l = step(c, d); l >= 0 && at[l] == 0; l = step(l, d)) {
            out[n++] = l;
            if (!king) break;
        }
        return n == 0 ? new int[0] : java.util.Arrays.copyOf(out, n);
    }

    private boolean more(int cell, boolean king, boolean[] taken) {
        for (int d = 0; d < 4; d++) if (lands(cell, d, king, taken).length > 0) return true;
        return false;
    }

    private void jump(ArrayList<int[]> out, int[] path, int n, boolean king, boolean[] taken) {
        int cell = path[n - 1];
        boolean any = false;
        for (int d = 0; d < 4; d++) {
            int[] l = lands(cell, d, king, taken);
            if (l.length == 0) continue;
            any = true;
            int prey = step(cell, d);
            while (at[prey] == 0) prey = step(prey, d);
            taken[prey] = true;
            // a king has to land where it can go on taking, if there is such a place
            boolean on = false;
            for (int c : l) on |= more(c, king || last(c), taken);
            for (int c : l) {
                boolean k = king || last(c);
                if (on && !more(c, k, taken)) continue;
                path[n] = c;
                jump(out, path, n + 1, k, taken);
            }
            taken[prey] = false;
        }
        if (!any && n > 1) out.add(java.util.Arrays.copyOf(path, n));
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        if (winner != RUNNING) return out;
        int s = turn == 0 ? 1 : -1;
        int[] path = new int[16];
        for (int c = 0; c < 64; c++) if (at[c] * s > 0) {
            int man = at[c];
            at[c] = 0;
            path[0] = c;
            jump(out, path, 1, man * s == 2, new boolean[64]);
            at[c] = man;
        }
        if (!out.isEmpty()) return out;
        for (int c = 0; c < 64; c++) if (at[c] * s > 0) for (int d = 0; d < 4; d++) {
            boolean king = at[c] * s == 2;
            if (!king && (d < 2) != (turn == 0)) continue;
            for (int l = step(c, d); l >= 0 && at[l] == 0; l = step(l, d)) {
                out.add(new int[]{c, l});
                if (!king) break;
            }
        }
        return out;
    }

    /** Cells of the men that a move takes. */
    public ArrayList<Integer> prey(int[] m) {
        ArrayList<Integer> out = new ArrayList<Integer>();
        for (int k = 1; k < m.length; k++) {
            int d = (m[k] >> 3 < m[k - 1] >> 3 ? 0 : 2) + ((m[k] & 7) < (m[k - 1] & 7) ? 0 : 1);
            for (int c = step(m[k - 1], d); c >= 0 && c != m[k]; c = step(c, d)) if (at[c] != 0 && c != m[0] && !out.contains(c)) out.add(c);
        }
        return out;
    }

    @Override
    public void play(int[] m) {
        int man = at[m[0]], s = turn == 0 ? 1 : -1;
        ArrayList<Integer> prey = prey(m);
        quiet = prey.isEmpty() && man * s == 2 ? quiet + 1 : 0;
        for (int c : prey) at[c] = 0;
        at[m[0]] = 0;
        for (int k = 1; k < m.length; k++) if (last(m[k])) man = 2 * s;
        at[m[m.length - 1]] = man;
        turn = 1 - turn;
        if (quiet >= 30) winner = DRAW;
    }

    @Override
    public int stuck() {
        return giveaway ? turn : 1 - turn;
    }

    @Override
    public int value() {
        int sum = 0;
        for (int k = 0; k < 64; k++) {
            int v = at[k];
            if (v == 0) continue;
            int s = v > 0 ? 1 : -1, y = v > 0 ? 7 - (k >> 3) : k >> 3, x = k & 7;
            sum += s * (Math.abs(v) == 2 ? 330 + ((k & 7) == 7 - (k >> 3) ? 20 : 0) : 100 + y * 4 + (y == 0 ? 9 : 0) + (x > 1 && x < 6 && y > 2 ? 5 : 0));
        }
        if (giveaway) sum = -sum;
        return turn == 0 ? sum : -sum;
    }

    @Override
    public boolean loud(int[] m) {
        return m.length > 2 || !prey(m).isEmpty();
    }

    @Override
    public String key() {
        StringBuilder b = new StringBuilder();
        for (int v : at) b.append((char) ('c' + v));
        return b.append(turn).toString();
    }
}
