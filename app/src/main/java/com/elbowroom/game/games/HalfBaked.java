package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Slice every cookie into two equal halves. The scales are merciless, and later the cookies start to turn. */
public class HalfBaked extends PadGame {
    static final int V = 18;
    final float[] shp = new float[V * 2];
    final float[] x1 = new float[4], y1 = new float[4], x2 = new float[4], y2 = new float[4], pct = new float[4], plan = new float[4];
    /** 0 waiting, 1 dragging, 2 cut. */
    final int[] st = new int[4];
    final float[] tmp = new float[V * 8];
    int round, look;
    float clock, show;
    /** Turning speed and angle of the cookie; the angle freezes for whoever has cut it. */
    float turn;
    final float[] rot = new float[4];

    protected void init() {
        theme = Scene.KITCHEN;
        limit = 72;
        paper = 0xFFFDEBD2;
        desk = 0xFF9A5A3C;
        fresh();
    }

    void fresh() {
        round++;
        clock = 7.5f;
        show = 0;
        look = ri(3);
        turn = round == 1 ? 0 : (chance(0.5f) ? 1 : -1) * (0.15f + round * 0.14f);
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
            rot[i] = 0;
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
        // Work in the cookie's own frame, which may have turned.
        float ca = cos(-rot[i]), sa = sin(-rot[i]), u1 = x1[i] - MX, v1 = y1[i] - MY, u2 = x2[i] - MX, v2 = y2[i] - MY;
        float keep1 = x1[i], keep2 = y1[i], keep3 = x2[i], keep4 = y2[i];
        x1[i] = MX + u1 * ca - v1 * sa;
        y1[i] = MY + u1 * sa + v1 * ca;
        x2[i] = MX + u2 * ca - v2 * sa;
        y2[i] = MY + u2 * sa + v2 * ca;
        float all = left(-9999, -9999, 9999, -9999) + left(9999, -9999, -9999, -9999), l = left(x1[i], y1[i], x2[i], y2[i]);
        if (dist(x1[i], y1[i], x2[i], y2[i]) < 50 || l < all * 0.02f || l > all * 0.98f) {
            st[i] = 0;
            x1[i] = keep1;
            y1[i] = keep2;
            x2[i] = keep3;
            y2[i] = keep4;
            return;
        }
        st[i] = 2;
        pct[i] = l / all * 100;
        snd(Sfx.CHOP);
        pop(i, MX, MY, 0xFFE2A25B, 14);
    }

    protected void bot(int i, float dt) {
        if (st[i] != 0 || 7.5f - clock < plan[i] || show > 0) return;
        float mx = 0, my = 0;
        for (int k = 0; k < V; k++) {
            mx += shp[k * 2] / V;
            my += shp[k * 2 + 1] / V;
        }
        float a = rr(0, 3.14f), o = err(i, 34), dx = mx - MX, dy = my - MY;
        mx = MX + dx * cos(rot[i]) - dy * sin(rot[i]) - sin(a) * o;
        my = MY + dx * sin(rot[i]) + dy * cos(rot[i]) + cos(a) * o;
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
        for (int i = 0; i < n; i++) if (st[i] != 2) rot[i] += turn * dt;
        boolean all = true;
        for (int i = 0; i < n; i++) all &= st[i] == 2;
        if (all || clock <= 0) {
            show = 2.4f;
            for (int i = 0; i < n; i++) if (st[i] == 2) {
                int p = Math.max(0, Math.round(100 - Math.abs(pct[i] - 50) * 6));
                point(i, p, MX, 60, "+" + p);
                if (p >= 97) {
                    fx.say(worldX(i, MX), worldY(i, 110), "PERFECT", 34, GOLD);
                    fx.party(worldX(i, MX), worldY(i, MY), 14);
                }
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -90, 1100, 430, 0, 0xFFF6D9B0, 0xFFE0B480);
        for (int k = -2; k < 9; k++) line(c, -500, 24 + k * 52, 1100, 18 + k * 54, 3, 0x33A8683C);
        oval(c, MX + 4, MY + 12, 222, 160, 0x44402010);
        oval(c, MX, MY, 222, 158, 0xFFB9C3D6);
        oval(c, MX, MY - 3, 214, 150, 0xFFF4F7FC);
        oval(c, MX, MY - 1, 180, 122, 0xFFE3EAF6);
        oval(c, MX, MY + 1, 176, 118, 0xFFF4F7FC);
    }

    void crumbs(Canvas c) {
        int dark = look == 1 ? 0xFFFFE6B8 : look == 0 ? 0xFF6B3E2A : 0xFFFFFFFF;
        for (int k = 0; k < 11; k++) {
            float a = k * 2.4f, d = 16 + k * 8.5f, x = MX + cos(a) * d, y = MY + sin(a) * d * 0.8f;
            if (look == 2) line(c, x - 5, y - 3, x + 5, y + 3, 5, new int[]{0xFFFF5F9A, 0xFF5FD4FF, 0xFFFFD23F}[k % 3]);
            else {
                circ(c, x, y + 1.5f, 8, shade(dark, 0.4f));
                circ(c, x, y, 7, dark);
                circ(c, x - 2, y - 2, 2, 0x88FFFFFF);
            }
        }
    }

    protected void panel(Canvas c, int i) {
        int[] col = {0xFFE2A25B, 0xFF8A5236, 0xFFF7B8D2};
        c.save();
        c.rotate(rot[i] * 57.2958f, MX, MY);
        if (st[i] == 2) {
            float a = ang(x2[i] - x1[i], y2[i] - y1[i]), g = show > 0 ? 15 : 6;
            for (int s = -1; s <= 1; s += 2) {
                if (s < 0) left(x1[i], y1[i], x2[i], y2[i]);
                else left(x2[i], y2[i], x1[i], y1[i]);
                c.save();
                c.translate(-sin(a) * g * -s, cos(a) * g * -s);
                if (cnt > 2) {
                    c.translate(0, 5);
                    opoly(c, shade(col[look], 0.35f), 10, tmp, cnt);
                    c.translate(0, -5);
                    opoly(c, col[look], 9, tmp, cnt);
                    gpoly(c, light(col[look], 0.22f), shade(col[look], 0.1f), tmp, cnt);
                }
                c.restore();
            }
            c.restore();
            if (show > 0) {
                float b = a + rot[i], hx = -sin(b), hy = cos(b);
                boolean good = Math.abs(pct[i] - 50) < 1;
                otext(c, one(pct[i]), MX + hx * 74, MY + hy * 66, 36, good ? GOLD : WHITE);
                otext(c, one(100 - pct[i]), MX - hx * 74, MY - hy * 66, 36, good ? GOLD : WHITE);
            }
            return;
        }
        c.translate(0, 6);
        opoly(c, shade(col[look], 0.35f), 11, shp, V);
        c.translate(0, -6);
        opoly(c, col[look], 10, shp, V);
        gpoly(c, light(col[look], 0.22f), shade(col[look], 0.1f), shp, V);
        crumbs(c);
        c.restore();
        if (st[i] == 1) {
            line(c, x1[i], y1[i], x2[i], y2[i], 10, INK);
            line(c, x1[i], y1[i], x2[i], y2[i], 4, WHITE);
            // the knife
            float a = ang(x2[i] - x1[i], y2[i] - y1[i]);
            c.save();
            c.translate(x2[i], y2[i]);
            c.rotate(a * 57.2958f);
            float[] k = {-4, -9, 44, -9, 58, 4, -4, 8};
            opoly(c, 0xFFD5DEEA, 6, k, 4);
            obox(c, -40, -8, -2, 8, 5, 0xFF8A4B32);
            c.restore();
        }
        if (show > 0) otext(c, "TOO SLOW", MX, MY, 44, 0xFFFF8080);
        else {
            box(c, L, B - 10, R, B + 2, 6, 0x44402010);
            gbox(c, L, B - 10, L + (R - L) * Math.max(0.02f, clock / 7.5f), B + 2, 6, LIGHT[i], COL[i]);
        }
    }

    static String one(float v) {
        int q = Math.round(v * 10);
        return q / 10 + "." + q % 10 + "%";
    }
}
