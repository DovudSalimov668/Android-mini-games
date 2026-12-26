package com.elbowroom.game.board;

import java.util.ArrayList;
import java.util.Random;

/** Thinks ahead for any of the boards. Runs on a thread of its own, so it only touches copies. */
public final class Robot {
    public static final int EASY = 0, MEDIUM = 1, HARD = 2;
    private static final int WIN = 1000000;
    private final long until;
    private int budget;

    private Robot(long ms, int nodes) {
        until = System.nanoTime() + ms * 1000000L;
        budget = nodes;
    }

    /** The move that a robot of this level would make. */
    public static int[] think(Board b, int level, Random r) {
        return think(b, level, r, level == EASY ? 300 : level == MEDIUM ? 700 : 2200, level == EASY ? 3000 : level == MEDIUM ? 40000 : 1500000);
    }

    public static int[] think(Board b, int level, Random r, long ms, int nodes) {
        ArrayList<int[]> all = b.ideas();
        if (all.isEmpty()) return null;
        if (all.size() == 1) return all.get(0);
        if (b instanceof Nardy || b instanceof Ludo) return dice(b, all, level, r);
        if (level == EASY && r.nextInt(100) < 22) {
            all = b.moves();
            return all.get(r.nextInt(all.size()));
        }
        Robot t = new Robot(ms, nodes);
        int[] best = all.get(0);
        int deep = level == EASY ? 1 : level == MEDIUM ? 3 : 24;
        int[] score = new int[all.size()];
        for (int d = 1; d <= deep; d++) {
            int alpha = -WIN * 2;
            int[] now = new int[score.length];
            int at = -1;
            for (int k = 0; k < all.size(); k++) {
                Board c = b.copy();
                c.play(all.get(k));
                int v = c.turn == b.turn && c.winner == Board.RUNNING ? t.search(c, d - 1, alpha - 1, WIN * 2, 1) : -t.search(c, d - 1, -WIN * 2, -alpha + 1, 1);
                if (t.over()) break;
                now[k] = v;
                if (v > alpha) {
                    alpha = v;
                    at = k;
                }
            }
            if (t.over() && at < 0) break;
            if (at >= 0) best = all.get(at);
            if (t.over()) break;
            // the best first: the next round cuts more
            for (int k = 1; k < now.length; k++) for (int z = k; z > 0 && now[z] > now[z - 1]; z--) {
                int v = now[z];
                now[z] = now[z - 1];
                now[z - 1] = v;
                int[] m = all.get(z);
                all.set(z, all.get(z - 1));
                all.set(z - 1, m);
            }
            score = now;
            if (alpha > WIN - 100 || alpha < -WIN + 100) break;
        }
        // among equals it is a matter of taste, so that no two games are the same
        if (score[0] != 0 || score[score.length - 1] != 0) {
            int same = 1, slack = level == HARD ? 4 : 12;
            while (same < score.length && Math.abs(score[0]) < WIN - 1000 && score[0] - score[same] <= slack && all.get(0) == best) same++;
            if (same > 1 && !t.over()) best = all.get(r.nextInt(same));
        }
        return best;
    }

    private static int[] dice(Board b, ArrayList<int[]> all, int level, Random r) {
        if (level == EASY && r.nextInt(100) < 55) return all.get(r.nextInt(all.size()));
        int me = b.turn, top = Integer.MIN_VALUE;
        int[] best = all.get(0);
        for (int[] m : all) {
            Board c = b.copy();
            c.play(m);
            int v = follow(c, me, level == HARD ? 3 : 0) * 8 + r.nextInt(8);
            if (v > top) {
                top = v;
                best = m;
            }
        }
        return best;
    }

    /** The best that can still be made of this throw. */
    private static int follow(Board b, int me, int deep) {
        if (b.winner == me) return WIN / 10;
        if (deep == 0 || b.turn != me || b.mustRoll()) return b instanceof Nardy ? ((Nardy) b).look(me) : ((Ludo) b).look(me);
        int top = Integer.MIN_VALUE;
        for (int[] m : b.moves()) {
            Board c = b.copy();
            c.play(m);
            top = Math.max(top, follow(c, me, deep - 1));
        }
        return top;
    }

    private boolean over() {
        return budget <= 0;
    }

    private int search(Board b, int deep, int alpha, int beta, int ply) {
        if (--budget <= 0) return 0;
        if ((budget & 255) == 0 && System.nanoTime() > until) budget = 0;
        if (b.winner == Board.DRAW) return 0;
        if (b.winner >= 0) return b.winner == b.turn ? WIN - ply : ply - WIN;
        ArrayList<int[]> all = b.ideas();
        if (all.isEmpty()) {
            int w = b.stuck();
            return w == Board.DRAW ? 0 : w == b.turn ? WIN - ply : ply - WIN;
        }
        boolean calm = deep <= 0;
        if (calm) {
            // quiet positions are judged; an exchange is followed to its end
            int v = b.value();
            boolean forced = b instanceof Checkers && b.loud(all.get(0));
            if (ply > 14 && !forced || ply > 24) return v;
            if (!forced) {
                if (v >= beta) return v;
                alpha = Math.max(alpha, v);
            }
        }
        int best = calm ? alpha : -WIN * 2;
        boolean any = false;
        for (int[] m : all) {
            if (calm && !b.loud(m)) continue;
            any = true;
            Board c = b.copy();
            c.play(m);
            int v = c.turn == b.turn && c.winner == Board.RUNNING ? search(c, deep - 1, alpha, beta, ply + 1) : -search(c, deep - 1, -beta, -alpha, ply + 1);
            if (budget <= 0) return 0;
            if (v > best) best = v;
            if (best > alpha) alpha = best;
            if (alpha >= beta) break;
        }
        return calm && !any ? Math.max(alpha, b.value()) : best;
    }
}
