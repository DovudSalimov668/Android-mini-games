package com.elbowroom.game.board;

import java.util.ArrayList;

/** Nine men's morris: three in a line take a man of the other side. */
public final class Mill extends Board {
    /** Places on a grid of 7 x 7. */
    public static final int[][] SPOT = {{0, 0}, {3, 0}, {6, 0}, {1, 1}, {3, 1}, {5, 1}, {2, 2}, {3, 2}, {4, 2}, {0, 3}, {1, 3}, {2, 3}, {4, 3}, {5, 3}, {6, 3}, {2, 4}, {3, 4}, {4, 4}, {1, 5}, {3, 5}, {5, 5}, {0, 6}, {3, 6}, {6, 6}};
    public static final int[][] LINE = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {9, 10, 11}, {12, 13, 14}, {15, 16, 17}, {18, 19, 20}, {21, 22, 23}, {0, 9, 21}, {3, 10, 18}, {6, 11, 15}, {1, 4, 7}, {16, 19, 22}, {8, 12, 17}, {5, 13, 20}, {2, 14, 23}};
    public final int[] at = new int[24];
    /** Men that have not been placed yet. */
    public final int[] hand = {9, 9};
    int quiet;

    @Override
    public Board copy() {
        Mill c = new Mill();
        System.arraycopy(at, 0, c.at, 0, 24);
        c.hand[0] = hand[0];
        c.hand[1] = hand[1];
        c.quiet = quiet;
        c.turn = turn;
        c.winner = winner;
        return c;
    }

    public int count(int who) {
        int n = 0;
        for (int v : at) if (v == who + 1) n++;
        return n;
    }

    public boolean closed(int spot, int who) {
        for (int[] l : LINE) if ((l[0] == spot || l[1] == spot || l[2] == spot) && at[l[0]] == who && at[l[1]] == who && at[l[2]] == who) return true;
        return false;
    }

    static boolean near(int a, int b) {
        for (int[] l : LINE) if (l[1] == a && (l[0] == b || l[2] == b) || l[1] == b && (l[0] == a || l[2] == a)) return true;
        return false;
    }

    private void add(ArrayList<int[]> out, int from, int to) {
        int me = turn + 1, foe = 2 - turn;
        if (from >= 0) at[from] = 0;
        at[to] = me;
        if (!closed(to, me)) out.add(from < 0 ? new int[]{to} : new int[]{from, to});
        else {
            // men in a mill are safe as long as there are others
            boolean loose = false;
            for (int k = 0; k < 24; k++) loose |= at[k] == foe && !closed(k, foe);
            boolean any = false;
            for (int k = 0; k < 24; k++) if (at[k] == foe && (!loose || !closed(k, foe))) {
                out.add(from < 0 ? new int[]{to, k} : new int[]{from, to, k});
                any = true;
            }
            if (!any) out.add(from < 0 ? new int[]{to} : new int[]{from, to});
        }
        at[to] = 0;
        if (from >= 0) at[from] = me;
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        if (winner != RUNNING) return out;
        if (hand[turn] > 0) {
            for (int k = 0; k < 24; k++) if (at[k] == 0) add(out, -1, k);
            return out;
        }
        boolean fly = count(turn) == 3;
        for (int a = 0; a < 24; a++) if (at[a] == turn + 1) for (int b = 0; b < 24; b++) if (at[b] == 0 && (fly || near(a, b))) add(out, a, b);
        return out;
    }

    @Override
    public void play(int[] m) {
        boolean put = hand[turn] > 0;
        int to = put ? m[0] : m[1], take = m.length > (put ? 1 : 2) ? m[m.length - 1] : -1;
        if (put) hand[turn]--;
        else at[m[0]] = 0;
        at[to] = turn + 1;
        if (take >= 0) at[take] = 0;
        quiet = put || take >= 0 ? 0 : quiet + 1;
        turn = 1 - turn;
        if (hand[turn] + count(turn) < 3) winner = 1 - turn;
        else if (quiet >= 60) winner = DRAW;
    }

    @Override
    public int stuck() {
        return 1 - turn;
    }

    @Override
    public int value() {
        int sum = 0;
        for (int who = 0; who < 2; who++) {
            int me = who + 1, s = who == turn ? 1 : -1, v = (hand[who] + count(who)) * 100, free = 0;
            for (int[] l : LINE) {
                int a = 0, e = 0;
                for (int k : l) if (at[k] == me) a++;
                else if (at[k] == 0) e++;
                if (a == 3) v += 28;
                else if (a == 2 && e == 1) v += 18;
            }
            if (hand[who] == 0 && count(who) > 3) {
                for (int a = 0; a < 24; a++) if (at[a] == me) for (int b = 0; b < 24; b++) if (at[b] == 0 && near(a, b)) free++;
                v += free * 6;
            }
            sum += s * v;
        }
        return sum;
    }

    @Override
    public boolean loud(int[] m) {
        return m.length > (hand[turn] > 0 ? 1 : 2);
    }

    @Override
    public String key() {
        StringBuilder b = new StringBuilder();
        for (int v : at) b.append(v);
        return b.append(turn).append(hand[0]).append(hand[1]).toString();
    }
}
