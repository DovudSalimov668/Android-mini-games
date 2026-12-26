package com.elbowroom.game.board;

import java.util.ArrayList;

/** Chess with all its rules. Cell 0 is a8, 63 is h1. */
public final class Chess extends Board {
    public static final int P = 1, N = 2, B = 3, R = 4, Q = 5, K = 6;
    /** Third cell of a promotion: 100 + piece. */
    public static final int CROWN = 100;
    /** White above zero, black below. */
    public final byte[] at = new byte[64];
    /** Rights to castle: white short and long, black short and long. */
    int castle = 15;
    /** Cell behind a pawn that has just made two steps, or -1. */
    int passant = -1;
    /** Half moves since the last capture or pawn move. */
    int quiet;

    public Chess() {
        byte[] row = {R, N, B, Q, K, B, N, R};
        for (int k = 0; k < 8; k++) {
            at[k] = (byte) -row[k];
            at[8 + k] = -P;
            at[48 + k] = P;
            at[56 + k] = row[k];
        }
    }

    /** From the usual notation. */
    public static Chess of(String fen) {
        Chess c = new Chess();
        String[] p = fen.split(" ");
        java.util.Arrays.fill(c.at, (byte) 0);
        int k = 0;
        for (char ch : p[0].toCharArray()) {
            if (ch == '/') continue;
            if (ch <= '9') k += ch - '0';
            else {
                int v = "PNBRQK".indexOf(Character.toUpperCase(ch)) + 1;
                c.at[k++] = (byte) (ch < 'a' ? v : -v);
            }
        }
        c.turn = p[1].equals("w") ? 0 : 1;
        c.castle = (p[2].contains("K") ? 1 : 0) | (p[2].contains("Q") ? 2 : 0) | (p[2].contains("k") ? 4 : 0) | (p[2].contains("q") ? 8 : 0);
        c.passant = p[3].equals("-") ? -1 : p[3].charAt(0) - 'a' + (8 - (p[3].charAt(1) - '0')) * 8;
        return c;
    }

    @Override
    public Board copy() {
        Chess c = new Chess();
        System.arraycopy(at, 0, c.at, 0, 64);
        c.castle = castle;
        c.passant = passant;
        c.quiet = quiet;
        c.turn = turn;
        c.winner = winner;
        return c;
    }

    private static final int[][] KNIGHT = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}}, RAY = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    /** Is the cell under attack by that side? */
    boolean hit(int cell, int by) {
        int x = cell & 7, y = cell >> 3, s = by == 0 ? 1 : -1;
        for (int e = -1; e <= 1; e += 2) if (x + e >= 0 && x + e < 8 && y + s >= 0 && y + s < 8 && at[(y + s) * 8 + x + e] == P * s) return true;
        for (int[] d : KNIGHT) if (x + d[0] >= 0 && x + d[0] < 8 && y + d[1] >= 0 && y + d[1] < 8 && at[(y + d[1]) * 8 + x + d[0]] == N * s) return true;
        for (int k = 0; k < 8; k++) {
            int a = x, b = y;
            for (int step = 1; ; step++) {
                a += RAY[k][0];
                b += RAY[k][1];
                if (a < 0 || a > 7 || b < 0 || b > 7) break;
                int v = at[b * 8 + a] * s;
                if (v == 0) continue;
                if (v == Q || v == (k < 4 ? R : B) || step == 1 && v == K) return true;
                break;
            }
        }
        return false;
    }

    int king(int who) {
        int v = who == 0 ? K : -K;
        for (int k = 0; k < 64; k++) if (at[k] == v) return k;
        return -1;
    }

    public boolean check() {
        int k = king(turn);
        return k >= 0 && hit(k, 1 - turn);
    }

    /** Moves by the way the men go, not caring about the own king. */
    private ArrayList<int[]> rough() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        int s = turn == 0 ? 1 : -1;
        for (int c = 0; c < 64; c++) {
            int v = at[c] * s, x = c & 7, y = c >> 3;
            if (v <= 0) continue;
            if (v == P) {
                int f = c - 8 * s;
                boolean last = f < 8 || f > 55;
                if (at[f] == 0) {
                    pawn(out, c, f, last);
                    if (y == (turn == 0 ? 6 : 1) && at[f - 8 * s] == 0) out.add(new int[]{c, f - 8 * s});
                }
                for (int e = -1; e <= 1; e += 2) if (x + e >= 0 && x + e < 8 && (at[f + e] * s < 0 || f + e == passant)) pawn(out, c, f + e, last);
            } else if (v == N) {
                for (int[] d : KNIGHT) if (x + d[0] >= 0 && x + d[0] < 8 && y + d[1] >= 0 && y + d[1] < 8 && at[(y + d[1]) * 8 + x + d[0]] * s <= 0) out.add(new int[]{c, (y + d[1]) * 8 + x + d[0]});
            } else {
                for (int k = v == B ? 4 : 0; k < (v == R ? 4 : 8); k++) {
                    int a = x, b = y;
                    do {
                        a += RAY[k][0];
                        b += RAY[k][1];
                        if (a < 0 || a > 7 || b < 0 || b > 7 || at[b * 8 + a] * s > 0) break;
                        out.add(new int[]{c, b * 8 + a});
                    } while (v != K && at[b * 8 + a] == 0);
                }
                if (v == K && (castle >> (turn * 2) & 3) != 0 && !hit(c, 1 - turn)) {
                    if ((castle >> (turn * 2) & 1) != 0 && at[c + 1] == 0 && at[c + 2] == 0 && !hit(c + 1, 1 - turn)) out.add(new int[]{c, c + 2});
                    if ((castle >> (turn * 2) & 2) != 0 && at[c - 1] == 0 && at[c - 2] == 0 && at[c - 3] == 0 && !hit(c - 1, 1 - turn)) out.add(new int[]{c, c - 2});
                }
            }
        }
        return out;
    }

    private static void pawn(ArrayList<int[]> out, int from, int to, boolean last) {
        if (!last) out.add(new int[]{from, to});
        else for (int k = Q; k >= N; k--) out.add(new int[]{from, to, CROWN + k});
    }

    @Override
    public ArrayList<int[]> moves() {
        ArrayList<int[]> all = rough(), out = new ArrayList<int[]>(all.size());
        if (winner != RUNNING) return out;
        int me = turn;
        for (int[] m : all) {
            // make it, look at the king, take it back
            int a = m[0], b = m[1], was = at[b], man = at[a], ep = -1;
            if (Math.abs(man) == P && b == passant) ep = b + (me == 0 ? 8 : -8);
            byte gone = ep >= 0 ? at[ep] : 0;
            if (ep >= 0) at[ep] = 0;
            at[b] = (byte) man;
            at[a] = 0;
            int k = king(me);
            if (k < 0 || !hit(k, 1 - me)) out.add(m);
            at[a] = (byte) man;
            at[b] = (byte) was;
            if (ep >= 0) at[ep] = gone;
        }
        return out;
    }

    @Override
    public void play(int[] m) {
        int a = m[0], b = m[1], man = at[a], s = turn == 0 ? 1 : -1, v = man * s;
        quiet = v == P || at[b] != 0 ? 0 : quiet + 1;
        if (v == P && b == passant) at[b + 8 * s] = 0;
        at[b] = (byte) (m.length > 2 ? (m[2] - CROWN) * s : man);
        at[a] = 0;
        if (v == K && Math.abs(a - b) == 2) {
            int rook = b > a ? a + 3 : a - 4;
            at[(a + b) / 2] = at[rook];
            at[rook] = 0;
        }
        for (int c : new int[]{a, b}) castle &= c == 60 ? ~3 : c == 63 ? ~1 : c == 56 ? ~2 : c == 4 ? ~12 : c == 7 ? ~4 : c == 0 ? ~8 : ~0;
        passant = v == P && Math.abs(a - b) == 16 ? (a + b) / 2 : -1;
        turn = 1 - turn;
        if (quiet >= 100 || bare()) winner = DRAW;
    }

    /** Nobody has enough men left for a mate. */
    private boolean bare() {
        int small = 0, tint = -1;
        for (int k = 0; k < 64; k++) {
            int v = Math.abs(at[k]);
            if (v == 0 || v == K) continue;
            if (v == P || v == R || v == Q) return false;
            int t = v == N ? 2 : (k ^ k >> 3) & 1;
            // bishops of one tint can never win
            if (++small > 1 && (t == 2 || t != tint)) return false;
            tint = t;
        }
        return true;
    }

    @Override
    public int stuck() {
        return check() ? 1 - turn : DRAW;
    }

    private static final int[] WORTH = {0, 100, 320, 330, 500, 900, 0};

    @Override
    public int value() {
        int sum = 0, heavy = 0;
        for (int k = 0; k < 64; k++) if (Math.abs(at[k]) > P && Math.abs(at[k]) < K) heavy += WORTH[Math.abs(at[k])];
        boolean late = heavy < 2700;
        for (int k = 0; k < 64; k++) {
            int v = at[k];
            if (v == 0) continue;
            int s = v > 0 ? 1 : -1, t = v * s, x = k & 7, y = v > 0 ? k >> 3 : 7 - (k >> 3), mid = 7 - (Math.abs(2 * x - 7) + Math.abs(2 * y - 7)) / 2, w = WORTH[t];
            if (t == P) {
                w += late ? (6 - y) * (6 - y) * 3 : (6 - y) * 4 + (x > 1 && x < 6 ? (6 - y) * 5 : 0) - (y == 6 && (x == 3 || x == 4) ? 14 : 0);
                if (k + 8 * s >= 0 && k + 8 * s < 64 && at[k + 8 * s] == v) w -= 12;
            } else if (t == N) w += mid * 7 - (y == 7 ? 14 : 0);
            else if (t == B) w += mid * 4 - (y == 7 ? 10 : 0);
            else if (t == R) w += y == 1 ? 18 : x == 3 || x == 4 ? 7 : 0;
            else if (t == Q) w += mid * 2;
            else w += late ? mid * 9 : y == 7 && (x < 3 || x > 5) ? 26 : -(7 - y) * 22 - (x > 2 && x < 6 ? 8 : 0);
            sum += w * s;
        }
        if (late && Math.abs(sum) > 250) {
            // drive the lone king to the edge
            int up = sum > 0 ? 0 : 1, a = king(up), b = king(1 - up);
            if (a >= 0 && b >= 0) sum += (up == 0 ? 1 : -1) * ((Math.abs(2 * (b & 7) - 7) + Math.abs(2 * (b >> 3) - 7)) * 5 - (Math.abs((a & 7) - (b & 7)) + Math.abs((a >> 3) - (b >> 3))) * 6);
        }
        return turn == 0 ? sum : -sum;
    }

    @Override
    public boolean loud(int[] m) {
        return at[m[1]] != 0 || m.length > 2 || Math.abs(at[m[0]]) == P && m[1] == passant;
    }

    @Override
    public ArrayList<int[]> ideas() {
        final ArrayList<int[]> all = moves();
        java.util.Collections.sort(all, new java.util.Comparator<int[]>() {
            @Override
            public int compare(int[] p, int[] q) {
                return gain(q) - gain(p);
            }
        });
        return all;
    }

    int gain(int[] m) {
        return (loud(m) ? 10000 + WORTH[Math.abs(at[m[1]])] * 10 - WORTH[Math.abs(at[m[0]])] : 0) + (m.length > 2 ? WORTH[m[2] - CROWN] * 10 : 0);
    }

    @Override
    public String key() {
        return new String(at, java.nio.charset.Charset.forName("ISO-8859-1")) + turn + "/" + castle + "/" + passant;
    }
}
