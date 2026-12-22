package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Draw it in one stroke. The machine measures how far you wandered. */
public class PerfectShape extends PadGame {
    static final int M = 240;
    final float[][] p = new float[4][M * 2];
    /** The same stroke as line segments, ready to be drawn in one go. */
    final float[][] seg = new float[4][M * 4];
    final int[] cnt = new int[4], st = new int[4], mark = new int[4];
    final float[] plan = new float[4], ph = new float[4];
    static final String[] SN = {"CIRCLE", "SQUARE", "TRIANGLE", "DIAMOND"};
    final int[] deck = {0, 1, 2, 3};
    int round;
    float clock, show;
    static final float TIME = 7;

    protected void init() {
        limit = 60;
        paper = 0xFFFFFFFF;
        desk = 0xFF2C7A7B;
        for (int k = 3; k > 0; k--) {
            int j = ri(k + 1), v = deck[k];
            deck[k] = deck[j];
            deck[j] = v;
        }
        fresh();
    }

    void fresh() {
        round++;
        clock = TIME;
        show = 0;
        for (int i = 0; i < n; i++) {
            cnt[i] = st[i] = mark[i] = 0;
            plan[i] = rr(0.6f, 2.4f);
            ph[i] = 0;
        }
    }

    int shape() { return deck[round - 1]; }

    /** Size of the shape that passes through (x, y): constant along a perfect outline. */
    static float gauge(int s, float x, float y) {
        if (s == 0) return (float) Math.sqrt(x * x + y * y);
        if (s == 1) return Math.max(Math.abs(x), Math.abs(y));
        if (s == 3) return (Math.abs(x) + Math.abs(y)) * 0.707f;
        return Math.max(y, Math.max(-y * 0.5f + x * 0.866f, -y * 0.5f - x * 0.866f));
    }

    float spread(int i, float ox, float oy) {
        float s = 0, q = 0;
        int m = cnt[i], sh = shape();
        for (int k = 0; k < m; k++) {
            float g = gauge(sh, p[i][k * 2] - ox, p[i][k * 2 + 1] - oy);
            s += g;
            q += g * g;
        }
        s /= m;
        return s < 1 ? 9 : (float) Math.sqrt(Math.max(0, q / m - s * s)) / s;
    }

    int judge(int i) {
        int m = cnt[i];
        if (m < 12) return 0;
        float l = 1e9f, r = -1e9f, u = 1e9f, d = -1e9f, len = 0;
        for (int k = 0; k < m; k++) {
            l = Math.min(l, p[i][k * 2]);
            r = Math.max(r, p[i][k * 2]);
            u = Math.min(u, p[i][k * 2 + 1]);
            d = Math.max(d, p[i][k * 2 + 1]);
            if (k > 0) len += dist(p[i][k * 2], p[i][k * 2 + 1], p[i][k * 2 - 2], p[i][k * 2 - 1]);
        }
        if (Math.max(r - l, d - u) < 90) return 0;
        float ox = (l + r) / 2, oy = (u + d) / 2, best = spread(i, ox, oy);
        for (float step = 16; step > 0.4f; step *= 0.6f) for (int turn = 0; turn < 4; turn++) for (int q = 0; q < 4; q++) {
            float nx = ox + (q == 0 ? step : q == 1 ? -step : 0), ny = oy + (q == 2 ? step : q == 3 ? -step : 0), v = spread(i, nx, ny);
            if (v < best) {
                best = v;
                ox = nx;
                oy = ny;
            }
        }
        // How much of the way round was drawn?
        boolean[] seen = new boolean[24];
        int cover = 0;
        for (int k = 0; k < m; k++) {
            int b = (int) ((ang(p[i][k * 2] - ox, p[i][k * 2 + 1] - oy) + 3.1416f) / 6.2833f * 24) % 24;
            if (!seen[b]) {
                seen[b] = true;
                cover++;
            }
        }
        float gap = dist(p[i][0], p[i][1], p[i][m * 2 - 2], p[i][m * 2 - 1]) / Math.max(1, len);
        return Math.round(clamp((1 - best * 4.2f) * Math.min(1, cover / 22f) - gap * 0.6f, 0, 1) * 100);
    }

    void add(int i, float x, float y) {
        int m = cnt[i];
        x = clamp(x, L - 6, R + 4);
        y = clamp(y, 4, 336);
        if (m >= M || m > 0 && dist(x, y, p[i][m * 2 - 2], p[i][m * 2 - 1]) < 5) return;
        // Fill long jumps so that fast strokes are judged fairly.
        if (m > 0) {
            float ox = p[i][m * 2 - 2], oy = p[i][m * 2 - 1];
            int parts = (int) (dist(x, y, ox, oy) / 14);
            for (int k = 1; k <= parts && cnt[i] < M - 1; k++) put(i, ox + (x - ox) * k / (parts + 1), oy + (y - oy) * k / (parts + 1));
        }
        put(i, x, y);
    }

    void put(int i, float x, float y) {
        int m = cnt[i]++;
        p[i][m * 2] = x;
        p[i][m * 2 + 1] = y;
        if (m == 0) return;
        seg[i][m * 4 - 4] = p[i][m * 2 - 2];
        seg[i][m * 4 - 3] = p[i][m * 2 - 1];
        seg[i][m * 4 - 2] = x;
        seg[i][m * 4 - 1] = y;
    }

    @Override
    protected void down(int i, float x, float y) {
        if (st[i] == 2 || show > 0) return;
        st[i] = 1;
        cnt[i] = 0;
        add(i, x, y);
    }

    @Override
    protected void move(int i, float x, float y) {
        if (st[i] == 1) add(i, x, y);
    }

    @Override
    protected void up(int i, float x, float y) {
        if (st[i] != 1) return;
        if (cnt[i] < 14) {
            st[i] = 0;
            return;
        }
        st[i] = 2;
        mark[i] = judge(i);
        snd(Sfx.POP);
    }

    protected void bot(int i, float dt) {
        if (show > 0 || st[i] == 2) return;
        plan[i] -= dt;
        if (plan[i] > 0) return;
        float a = ph[i] * 6.2832f - 2.2f, x = cos(a), y = sin(a), r = 112 / gauge(shape(), x, y);
        float wob = 1 + sin(a * 2 + i) * (1.05f - sk[i]) * 0.1f + sin(a * 5 + i * 3) * (1.05f - sk[i]) * 0.05f;
        x = MX + x * r * wob * (shape() == 2 ? 0.72f : 1);
        y = MY + (shape() == 2 ? 44 : 0) + y * r * wob * (shape() == 2 ? 0.72f : 1);
        if (st[i] == 0) down(i, x, y);
        else move(i, x, y);
        ph[i] += dt * 0.5f;
        if (ph[i] > 1.01f) up(i, x, y);
    }

    protected void update(float dt) {
        if (show > 0) {
            show -= dt;
            if (show <= 0) {
                if (round >= 4) finish();
                else fresh();
            }
            return;
        }
        clock -= dt;
        boolean all = true;
        for (int i = 0; i < n; i++) all &= st[i] == 2;
        if (all || clock <= 0) {
            show = 2.3f;
            for (int i = 0; i < n; i++) {
                if (st[i] == 1) mark[i] = judge(i);
                st[i] = 2;
                if (mark[i] > 0) point(i, mark[i], MX, 70, "+" + mark[i]);
            }
        }
    }

    protected void panel(Canvas c, int i) {
        for (float gx = L; gx <= R; gx += 40) line(c, gx, 14, gx, 326, 2, 0xFFE3EEF2);
        for (float gy = 20; gy <= 326; gy += 40) line(c, L, gy, R, gy, 2, 0xFFE3EEF2);
        if (st[i] == 0) {
            text(c, "DRAW A", MX, MY - 34, 26, 0xFF7A8C99);
            text(c, SN[shape()], MX, MY + 8, 52, DARK[i]);
        }
        lines(c, seg[i], 0, (cnt[i] - 1) * 4, 10, COL[i]);
        if (show > 0) otext(c, mark[i] + "%", MX, MY, 68, mark[i] > 80 ? GOLD : WHITE);
        else box(c, L, B - 8, L + (R - L) * Math.max(0, clock) / TIME, B - 1, 3, COL[i]);
    }
}
