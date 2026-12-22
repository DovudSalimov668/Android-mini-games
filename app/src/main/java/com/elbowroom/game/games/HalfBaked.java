package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Slice every cookie into two equal halves. The scales are merciless. */
public class HalfBaked extends PadGame {
    static final int V = 18;
    final float[] shp = new float[V * 2];
    final float[] x1 = new float[4], y1 = new float[4], x2 = new float[4], y2 = new float[4], pct = new float[4], plan = new float[4];
    /** 0 waiting, 1 dragging, 2 cut. */
    final int[] st = new int[4];
    final float[] tmp = new float[V * 8];
    int round, look;
    float clock, show;

    protected void init() {
        limit = 70;
        paper = 0xFFFDEBD2;
        desk = 0xFF9A5A3C;
        fresh();
    }

    void fresh() {
        round++;
        clock = 7.5f;
        show = 0;
        look = ri(3);
        int kind = ri(4);
        float ph = rr(0, 6.28f), wob = rr(0.12f, 0.34f);
        for (int k = 0; k < V; k++) {
            float a = k * 6.2832f / V, r;
            if (kind == 0) r = 1 + wob * sin(a * 3 + ph);
            else if (kind == 1) r = k % 2 == 0 ? 1.1f : 0.62f + 0.2f * sin(a + ph);
            else if (kind == 2) r = 0.72f + 0.42f * Math.abs(cos((a + ph) / 2));
            else r = 1 + wob * sin(a * 2 + ph) + 0.12f * cos(a * 5 + ph);
            shp[k * 2] = MX + cos(a) * r * 158;
            shp[k * 2 + 1] = clamp(MY + sin(a) * r * 128, 20, 320);
        }
        for (int i = 0; i < n; i++) {
            st[i] = 0;
            plan[i] = rr(1, 4);
        }
    }

    /** Area of the part of the cookie left of the line. */
    float left(float ax1, float ay1, float ax2, float ay2) {
        int m = 0;
        float nx = ay2 - ay1, ny = ax1 - ax2;
        for (int k = 0; k < V; k++) {
            float px0 = shp[k * 2], py0 = shp[k * 2 + 1], qx = shp[(k + 1) % V * 2], qy = shp[(k + 1) % V * 2 + 1];
            float a = (px0 - ax1) * nx + (py0 - ay1) * ny, b = (qx - ax1) * nx + (qy - ay1) * ny;
            if (a >= 0) {
                tmp[m++] = px0;
                tmp[m++] = py0;
            }
            if (a * b < 0) {
                float q = a / (a - b);
                tmp[m++] = px0 + (qx - px0) * q;
                tmp[m++] = py0 + (qy - py0) * q;
            }
        }
        float s = 0;
        for (int k = 0; k < m; k += 2) s += tmp[k] * tmp[(k + 3) % m] - tmp[(k + 2) % m] * tmp[k + 1];
        cnt = m / 2;
        return Math.abs(s) / 2;
    }

    int cnt;

    @Override
    protected void down(int i, float x, float y) {
        if (st[i] != 0 || show > 0) return;
        st[i] = 1;
        x1[i] = x2[i] = x;
        y1[i] = y2[i] = y;
    }

    @Override
    protected void move(int i, float x, float y) {
        if (st[i] == 1) {
            x2[i] = x;
            y2[i] = y;
        }
    }

    @Override
    protected void up(int i, float x, float y) {
        if (st[i] != 1) return;
        float all = left(-9999, -9999, 9999, -9999) + left(9999, -9999, -9999, -9999), l = left(x1[i], y1[i], x2[i], y2[i]);
        if (dist(x1[i], y1[i], x2[i], y2[i]) < 50 || l < all * 0.02f || l > all * 0.98f) {
            st[i] = 0;
            return;
        }
        st[i] = 2;
        pct[i] = l / all * 100;
        snd(Sfx.CHOMP);
    }

    protected void bot(int i, float dt) {
        if (st[i] != 0 || 7.5f - clock < plan[i] || show > 0) return;
        float mx = 0, my = 0;
        for (int k = 0; k < V; k++) {
            mx += shp[k * 2] / V;
            my += shp[k * 2 + 1] / V;
        }
        float a = rr(0, 3.14f), o = err(i, 34);
        mx -= sin(a) * o;
        my += cos(a) * o;
        down(i, mx - cos(a) * 200, my - sin(a) * 200);
        move(i, mx + cos(a) * 200, my + sin(a) * 200);
        up(i, 0, 0);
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
            show = 2.4f;
            for (int i = 0; i < n; i++) if (st[i] == 2) {
                int p = Math.max(0, Math.round(100 - Math.abs(pct[i] - 50) * 6));
                point(i, p, MX, 60, "+" + p);
            }
        }
    }

    protected void panel(Canvas c, int i) {
        int[] col = {0xFFE2A25B, 0xFF8A5236, 0xFFF2C6D8};
        if (st[i] == 2) {
            float a = ang(x2[i] - x1[i], y2[i] - y1[i]), g = show > 0 ? 13 : 5;
            for (int s = -1; s <= 1; s += 2) {
                if (s < 0) left(x1[i], y1[i], x2[i], y2[i]);
                else left(x2[i], y2[i], x1[i], y1[i]);
                c.save();
                c.translate(-sin(a) * g * -s, cos(a) * g * -s);
                if (cnt > 2) opoly(c, col[look], 9, tmp, cnt);
                c.restore();
            }
            if (show > 0) {
                float hx = -sin(a), hy = cos(a);
                otext(c, one(pct[i]), MX + hx * 74, MY + hy * 66, 34, WHITE);
                otext(c, one(100 - pct[i]), MX - hx * 74, MY - hy * 66, 34, WHITE);
            }
            return;
        }
        opoly(c, col[look], 10, shp, V);
        for (int k = 0; k < 9; k++) circ(c, MX + cos(k * 2.4f) * (18 + k * 9), MY + sin(k * 2.4f) * (14 + k * 7), 7, look == 1 ? 0xFFFFE6B8 : 0xFF6B3E2A);
        if (st[i] == 1) {
            line(c, x1[i], y1[i], x2[i], y2[i], 9, INK);
            line(c, x1[i], y1[i], x2[i], y2[i], 4, WHITE);
        }
        if (show > 0) otext(c, "TOO SLOW", MX, MY, 44, 0xFFFF8080);
        else box(c, L, B - 8, L + (R - L) * clock / 7.5f, B - 1, 3, COL[i]);
    }

    static String one(float v) {
        int q = Math.round(v * 10);
        return q / 10 + "." + q % 10 + "%";
    }
}
