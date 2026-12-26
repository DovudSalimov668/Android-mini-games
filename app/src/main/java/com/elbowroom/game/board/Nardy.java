package com.elbowroom.game.board;

import java.util.ArrayList;

/**
 * Long backgammon: fifteen men travel once round the board, nobody is ever hit. Points are counted
 * along the way of the first player; the second one starts half a round later.
 */
public final class Nardy extends Board {
    public static final int OFF = 24;
    /** Men on a point: above zero of the first player, below of the second. */
    public final int[] at = new int[24];
    public final int[] off = new int[2];
    /** Throws that are still to be used. */
    public int[] dice = new int[0];
    private boolean rolled;
    /** Men that have left the head in this turn, and how many may. */
    private int left, may = 1;
    private final int[] turns = new int[2];

    public Nardy() {
        at[0] = 15;
        at[12] = -15;
    }

    @Override
    public Board copy() {
        Nardy c = new Nardy();
        System.arraycopy(at, 0, c.at, 0, 24);
        c.off[0] = off[0];
        c.off[1] = off[1];
        c.dice = dice.clone();
        c.rolled = rolled;
        c.left = left;
        c.may = may;
        c.turns[0] = turns[0];
        c.turns[1] = turns[1];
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
        dice = a == b ? new int[]{a, a, a, a} : new int[]{Math.max(a, b), Math.min(a, b)};
        rolled = true;
        left = 0;
        // the first throw of 3-3, 4-4 or 6-6 cannot be played with one man from the head
        may = turns[turn] == 0 && a == b && (a == 3 || a == 4 || a == 6) ? 2 : 1;
        if (moves().isEmpty()) next();
    }

    private void next() {
        turns[turn]++;
        turn = 1 - turn;
        rolled = false;
        dice = new int[0];
    }

    /** Step of a player's way that a point is. */
    public static int way(int point, int who) {
        return who == 0 ? point : (point + 12) % 24;
    }

    private int mine(int step, int who) {
        int v = at[(step + who * 12) % 24];
        return who == 0 ? Math.max(0, v) : Math.max(0, -v);
    }

    private boolean home(int who) {
        for (int k = 0; k < 18; k++) if (mine(k, who) > 0) return false;
        return true;
    }

    /** Six points in a row may only be closed when a man of the other side is already past them. */
    private boolean wall(int who) {
        int run = 0, foe = 1 - who;
        for (int k = 0; k < 30; k++) {
            run = mine(k % 24, who) > 0 ? run + 1 : 0;
            if (run < 6) continue;
            int front = way((k % 24 + who * 12) % 24, foe);
            boolean past = off[foe] > 0;
            for (int q = front + 1; q < 24; q++) past |= mine(q, foe) > 0;
            if (!past) return true;
        }
        return false;
    }

    /** One man with one die: the step it reaches, 24 when it leaves the board, or -1. */
    private int go(int step, int die) {
        if (mine(step, turn) == 0 || step == 0 && left >= may) return -1;
        int to = step + die;
        if (to >= 24) {
            if (!home(turn)) return -1;
            // a throw that is too high is for the man furthest behind
            if (to > 24) for (int k = 18; k < step; k++) if (mine(k, turn) > 0) return -1;
            return 24;
        }
        if (mine((to + 12) % 24, 1 - turn) > 0) return -1;
        Nardy c = (Nardy) copy();
        c.shift(step, to);
        return c.wall(turn) ? -1 : to;
    }

    private void shift(int step, int to) {
        int s = turn == 0 ? 1 : -1;
        at[(step + turn * 12) % 24] -= s;
        if (to < 24) at[(to + turn * 12) % 24] += s;
        else off[turn]++;
        if (step == 0) left++;
    }

    private void use(int die) {
        int[] d = new int[dice.length - 1];
        int n = 0;
        boolean gone = false;
        for (int v : dice) {
            if (v == die && !gone) gone = true;
            else d[n++] = v;
        }
        dice = d;
    }

    /** Pairs of step and die that can be played right now. */
    private ArrayList<int[]> single() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        for (int q = 0; q < dice.length; q++) {
            if (q > 0 && dice[q] == dice[q - 1]) continue;
            for (int k = 0; k < 24; k++) if (go(k, dice[q]) >= 0) out.add(new int[]{k, dice[q]});
        }
        return out;
    }

    /** How many dice can be used from here on, not more than `most`. */
    private int depth(int most) {
        if (most == 0) return 0;
        int best = 0;
        for (int[] p : single()) {
            Nardy c = (Nardy) copy();
            c.shift(p[0], Math.min(24, p[0] + p[1]));
            c.use(p[1]);
            best = Math.max(best, 1 + c.depth(most - 1));
            if (best == most) break;
        }
        return best;
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        if (winner != RUNNING || !rolled) return out;
        ArrayList<int[]> all = single();
        int most = depth(dice.length), high = 0;
        for (int[] p : all) high = Math.max(high, p[1]);
        for (int[] p : all) {
            // both dice have to be used if there is a way; if only one can be, then the higher one
            if (most == 1) {
                if (dice.length == 2 && p[1] != high) continue;
            } else {
                Nardy c = (Nardy) copy();
                c.shift(p[0], Math.min(24, p[0] + p[1]));
                c.use(p[1]);
                if (1 + c.depth(most - 1) < most) continue;
            }
            int from = (p[0] + turn * 12) % 24, to = p[0] + p[1] >= 24 ? OFF : (p[0] + p[1] + turn * 12) % 24;
            boolean twin = false;
            for (int[] m : out) twin |= m[0] == from && m[1] == to;
            if (!twin) out.add(new int[]{from, to});
        }
        return out;
    }

    @Override
    public void play(int[] m) {
        int step = way(m[0], turn), die = 0;
        if (m[1] == OFF) {
            // the smallest die that is enough
            for (int v : dice) if (step + v >= 24 && (die == 0 || v < die)) die = v;
        } else die = (way(m[1], turn) - step + 24) % 24;
        shift(step, m[1] == OFF ? 24 : step + die);
        use(die);
        if (off[turn] == 15) {
            winner = turn;
            return;
        }
        if (dice.length == 0 || moves().isEmpty()) next();
    }

    @Override
    public int stuck() {
        return RUNNING;
    }

    /** Weights: a step, a man at home, an open landing, a man left on the head, a point held, a pile. */
    public static int[] weight = {10, 60, 5, 24, 10, 4};

    /** From the point of view of a player: how the last move left the men. */
    public int look(int who) {
        int v = 0;
        for (int side = 0; side < 2; side++) {
            int sum = off[side] * 24 * weight[0] + off[side] * weight[1] * 2;
            for (int k = 0; k < 24; k++) {
                int n = mine(k, side);
                if (n == 0) continue;
                sum += n * k * weight[0] - (n > 2 ? (n - 2) * weight[5] : 0);
                if (k == 0) sum -= n * weight[3];
                if (k < 18) sum += weight[4];
                // throws that this man can use: walls of the other side cost most
                for (int d = 1; d <= 6; d++) if (k + d > 23 || mine((k + d + 12) % 24, 1 - side) == 0) sum += weight[2] * Math.min(n, 3);
            }
            v += side == who ? sum : -sum;
        }
        return v;
    }

    @Override
    public int value() {
        return look(turn);
    }
}
