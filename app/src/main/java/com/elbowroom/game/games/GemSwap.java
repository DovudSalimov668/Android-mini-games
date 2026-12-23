package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Swap two neighbours to line up three. Long rows and chain reactions pay best. */
public class GemSwap extends PadGame {
    static final int CO = 7, RO = 5, N = CO * RO;
    static final float Q = 64, GX = L + 14, GY = 10;
    static final int[] GC = {0xFFFF5F6D, 0xFF4FB4FF, 0xFFFFC93C, 0xFF5FD98A, 0xFFB98CFF};
    final int[][] g = new int[4][N];
    /** How far each gem still has to travel to its place, sideways and down. */
    final float[][] ox = new float[4][N], oy = new float[4][N];
    final float[] busy = new float[4], sx0 = new float[4], sy0 = new float[4];
    final int[] hold = {-1, -1, -1, -1}, chain = new int[4];
    final boolean[] mark = new boolean[N];

    protected void init() {
        theme = Scene.CAVE;
        paper = 0xFF3A2A6A;
        rushes = true;
        limit = 46;
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < N; k++) do g[i][k] = ri(5);
            while (k % CO > 1 && g[i][k] == g[i][k - 1] && g[i][k] == g[i][k - 2] || k >= CO * 2 && g[i][k] == g[i][k - CO] && g[i][k] == g[i][k - CO * 2]);
            if (move(i) == null) shuffle(i);
        }
    }

    /** Marks every gem that is part of a line; returns how many there are. */
    int lines(int i) {
        java.util.Arrays.fill(mark, false);
        int q = 0;
        for (int k = 0; k < N; k++) {
            int a = k % CO, b = k / CO, v = g[i][k];
            if (v < 0) continue;
            if (a < CO - 2 && g[i][k + 1] == v && g[i][k + 2] == v) mark[k] = mark[k + 1] = mark[k + 2] = true;
            if (b < RO - 2 && g[i][k + CO] == v && g[i][k + CO * 2] == v) mark[k] = mark[k + CO] = mark[k + CO * 2] = true;
        }
        for (boolean m : mark) if (m) q++;
        return q;
    }

    void swap(int i, int a, int b) {
        int v = g[i][a];
        g[i][a] = g[i][b];
        g[i][b] = v;
    }

    /** Best swap as {from, to}, or null when nothing fits. */
    int[] move(int i) {
        int[] best = null;
        int bq = 0;
        for (int k = 0; k < N; k++) for (int s = 0; s < 2; s++) {
            int o = s == 0 ? k + 1 : k + CO;
            if (s == 0 && k % CO == CO - 1 || o >= N) continue;
            swap(i, k, o);
            int q = lines(i);
            swap(i, k, o);
            if (q > bq || q == bq && q > 0 && chance(0.4f)) {
                bq = q;
                best = new int[]{k, o};
            }
        }
        return best;
    }

    void shuffle(int i) {
        do for (int k = N - 1; k > 0; k--) swap(i, k, ri(k + 1)); while (lines(i) > 0 || move(i) == null);
        for (int k = 0; k < N; k++) oy[i][k] = -260 - k % CO * 14;
        busy[i] = 0.4f;
    }

    void swipe(int i, int k, int dx, int dy) {
        int a = k % CO + dx, b = k / CO + dy, o = a + b * CO;
        if (busy[i] > 0 || a < 0 || b < 0 || a >= CO || b >= RO) return;
        swap(i, k, o);
        ox[i][o] = -dx * Q;
        oy[i][o] = -dy * Q;
        ox[i][k] = dx * Q;
        oy[i][k] = dy * Q;
        busy[i] = 0.17f;
        chain[i] = 0;
        if (lines(i) == 0) {
            // Nothing lines up: they slide straight back.
            swap(i, k, o);
            ox[i][k] = ox[i][o] = oy[i][k] = oy[i][o] = 0;
            ox[i][k] = dx * 16;
            oy[i][k] = dy * 16;
            snd(Sfx.BUZZ);
        } else snd(Sfx.SLIDE);
    }

    int cell(float x, float y) {
        int a = (int) Math.floor((x - GX) / Q), b = (int) Math.floor((y - GY) / Q);
        return a < 0 || b < 0 || a >= CO || b >= RO ? -1 : a + b * CO;
    }

    @Override
    protected void down(int i, float x, float y) {
        int k = cell(x, y);
        // Tapping the neighbour of a chosen gem works as well as swiping.
        if (hold[i] >= 0 && k >= 0) {
            int dx = k % CO - hold[i] % CO, dy = k / CO - hold[i] / CO;
            if (Math.abs(dx) + Math.abs(dy) == 1) {
                int from = hold[i];
                hold[i] = -1;
                swipe(i, from, dx, dy);
                return;
            }
        }
        hold[i] = k;
        sx0[i] = x;
        sy0[i] = y;
        if (k >= 0) snd(Sfx.TAP);
    }

    @Override
    protected void move(int i, float x, float y) {
        if (hold[i] < 0) return;
        float dx = x - sx0[i], dy = y - sy0[i];
        if (Math.max(Math.abs(dx), Math.abs(dy)) < 24) return;
        int k = hold[i];
        hold[i] = -1;
        if (Math.abs(dx) > Math.abs(dy)) swipe(i, k, dx > 0 ? 1 : -1, 0);
        else swipe(i, k, 0, dy > 0 ? 1 : -1);
    }

    protected void bot(int i, float dt) {
        if (busy[i] > 0 || !every(i, dt, 0.5f, 2 - sk[i] * 1.2f)) return;
        int[] m = move(i);
        if (m == null) return;
        swipe(i, m[0], m[1] == m[0] + 1 ? 1 : 0, m[1] == m[0] + 1 ? 0 : 1);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            float s = dt * 620;
            for (int k = 0; k < N; k++) {
                ox[i][k] -= clamp(ox[i][k], -s, s);
                oy[i][k] -= clamp(oy[i][k], -s, s);
            }
            if (busy[i] <= 0) continue;
            busy[i] -= dt;
            if (busy[i] > 0) continue;
            int q = lines(i);
            if (q == 0) {
                if (chain[i] > 0 && move(i) == null) {
                    fx.say(worldX(i, MX), worldY(i, MY), "SHUFFLE!", 40, WHITE);
                    shuffle(i);
                }
                chain[i] = 0;
                continue;
            }
            chain[i]++;
            float mx = 0, my = 0;
            for (int k = 0; k < N; k++) if (mark[k]) {
                float x = GX + (k % CO + 0.5f) * Q, y = GY + (k / CO + 0.5f) * Q;
                mx += x / q;
                my += y / q;
                pop(i, x, y, GC[g[i][k]], 4);
                g[i][k] = -1;
            }
            int p = (q - 2) * chain[i];
            point(i, p, mx, my, "+" + p);
            if (chain[i] > 1) fx.say(worldX(i, mx), worldY(i, my + 44), Tr.f("CHAIN x#", chain[i]), 30 * 1.0f, GOLD);
            snd(Sfx.N0 + Math.min(3, chain[i] - 1));
            for (int a = 0; a < CO; a++) {
                int put = RO - 1;
                for (int b = RO - 1; b >= 0; b--) if (g[i][a + b * CO] >= 0) {
                    int from = a + b * CO, to = a + put * CO;
                    g[i][to] = g[i][from];
                    if (to != from) {
                        g[i][from] = -1;
                        oy[i][to] = (b - put) * Q;
                    }
                    put--;
                }
                for (int b = put; b >= 0; b--) {
                    g[i][a + b * CO] = ri(5);
                    oy[i][a + b * CO] = -(put + 1) * Q;
                }
            }
            busy[i] = 0.42f;
        }
    }

    @Override
    protected int mood(int i) {
        return chain[i] > 0 ? HAPPY : CALM;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -90, 1100, 430, 0, 0xFF6A54B4, 0xFF3A2670);
        obox(c, GX - 7, GY - 6, GX + CO * Q + 7, GY + RO * Q + 6, 14, 0xFF2A1A52);
        for (int k = 0; k < N; k++) {
            float x = GX + k % CO * Q, y = GY + k / CO * Q;
            gbox(c, x + 2, y + 2, x + Q - 2, y + Q - 2, 10, (k % CO + k / CO) % 2 == 0 ? 0xFF4A3888 : 0xFF3F2E78, 0xFF35256A);
        }
    }

    static void gem(Canvas c, int k, float x, float y, float r) {
        int col = GC[k];
        float[] p;
        int m;
        if (k == 0) p = new float[]{x - r * 0.62f, y - r * 0.8f, x + r * 0.62f, y - r * 0.8f, x + r, y - r * 0.2f, x, y + r, x - r, y - r * 0.2f};
        else if (k == 1) p = new float[]{x, y - r, x + r * 0.8f, y, x, y + r, x - r * 0.8f, y};
        else if (k == 2) {
            star(c, x, y, r * 1.12f, 0, col);
            circ(c, x - r * 0.2f, y - r * 0.24f, r * 0.2f, 0x99FFFFFF);
            return;
        } else if (k == 3) p = new float[]{x - r * 0.45f, y - r * 0.92f, x + r * 0.45f, y - r * 0.92f, x + r * 0.92f, y - r * 0.4f, x + r * 0.92f, y + r * 0.4f, x + r * 0.45f, y + r * 0.92f, x - r * 0.45f, y + r * 0.92f, x - r * 0.92f, y + r * 0.4f, x - r * 0.92f, y - r * 0.4f};
        else {
            dot(c, x, y, r * 0.88f, col);
            ring(c, x, y, r * 0.5f, r * 0.16f, 0x55FFFFFF);
            return;
        }
        m = p.length / 2;
        opoly(c, col, 6, p, m);
        gpoly(c, light(col, 0.5f), shade(col, 0.18f), p, m);
        for (int q = 0; q < m; q++) line(c, x, y - r * 0.1f, p[q * 2] * 0.92f + x * 0.08f, p[q * 2 + 1] * 0.92f + y * 0.08f, 2, 0x44FFFFFF);
        circ(c, x - r * 0.3f, y - r * 0.38f, r * 0.16f, 0xCCFFFFFF);
    }

    /** Every gem is painted once and then only copied: 140 of them move on the screen. */
    private static final Bitmap[] SPRITE = new Bitmap[5];

    private static Bitmap sprite(int k) {
        if (SPRITE[k] == null) {
            SPRITE[k] = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
            Canvas m = new Canvas(SPRITE[k]);
            float keep = res;
            res = 1.5f;
            m.scale(1.5f, 1.5f);
            gem(m, k, 32, 32, 22);
            res = keep;
        }
        return SPRITE[k];
    }

    protected void panel(Canvas c, int i) {
        c.save();
        c.clipRect(GX - 2, GY - 2, GX + CO * Q + 2, GY + RO * Q + 2);
        if (hold[i] >= 0) {
            float x = GX + (hold[i] % CO + 0.5f) * Q, y = GY + (hold[i] / CO + 0.5f) * Q;
            glow(c, x, y, 52, 0xDDFFFFFF);
        }
        for (int k = 0; k < N; k++) if (g[i][k] >= 0) {
            float x = GX + (k % CO + 0.5f) * Q + ox[i][k], y = GY + (k / CO + 0.5f) * Q + oy[i][k], h = 32 * (1 + (k == hold[i] ? sin(time * 10) * 0.1f : 0));
            if (y > GY - 40) image(c, sprite(g[i][k]), x - h, y - h, x + h, y + h);
        }
        c.restore();
    }
}
