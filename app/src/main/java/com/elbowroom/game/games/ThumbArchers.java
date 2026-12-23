package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The bow swings, the thumb decides. Hold to draw the string, let go to shoot whatever floats by. */
public class ThumbArchers extends MiniGame {
    static final int A = 16, M = 11;
    final float[] ph = new float[4], cool = new float[4], want = new float[4];
    final float[] x = new float[A], y = new float[A], vx = new float[A], vy = new float[A];
    final boolean[] on = new boolean[A];
    final int[] who = new int[A], pierced = new int[A], combo = new int[4];
    /** Targets: 0 balloon, 1 small fast balloon, 2 golden bird, 3 bomb. */
    final float[] tx = new float[M], ty = new float[M], tv = new float[M], tw = new float[M];
    final int[] tk = new int[M], tc = new int[M];
    static final int[] PTS = {1, 2, 5, -3};

    protected void init() {
        theme = Scene.MEADOW;
        rushes = true;
        limit = 44;
        for (int i = 0; i < n; i++) ph[i] = rr(0, 6.28f);
        for (int k = 0; k < M; k++) hatch(k, true);
    }

    void hatch(int k, boolean any) {
        float q = rnd.nextFloat();
        tk[k] = q < 0.5f ? 0 : q < 0.72f ? 1 : q < 0.82f ? 2 : 3;
        tc[k] = ri(5);
        tw[k] = rr(0, 6.28f);
        if (tk[k] == 2) {
            boolean l = chance(0.5f);
            tx[k] = any ? cx + rr(-0.4f, 0.4f) * aw : l ? -60 - rr(0, 200) : W + 60 + rr(0, 200);
            ty[k] = cy + rr(-0.2f, 0.2f) * ah;
            tv[k] = (l ? 1 : -1) * rr(150, 210);
        } else {
            tx[k] = cx + rr(-0.32f, 0.32f) * aw;
            // Half of them rise and half of them sink, so that all four seats see as much of them.
            float up = chance(0.5f) ? 1 : -1;
            ty[k] = any ? cy + rr(-0.4f, 0.4f) * ah : cy + up * (H / 2 + 60 + rr(0, 150));
            tv[k] = up * (tk[k] == 1 ? rr(95, 140) : rr(45, 85));
        }
    }

    float rad(int k) { return tk[k] == 0 ? 30 : tk[k] == 1 ? 19 : tk[k] == 2 ? 26 : 23; }

    float mx(int i) { return spawnX(i, 0.93f); }

    float my(int i) { return spawnY(i, 0.72f); }

    /** Where the bow points now. Drawing the string steadies it. */
    float aim(int i) {
        float mid = ang(cx - mx(i), (cy - my(i)) * 0.9f);
        return mid + sin(ph[i]) * 0.86f;
    }

    static float pull(float held) { return Math.min(1, held / 0.75f); }

    protected void press(int i) {
        if (cool[i] <= 0) snd(Sfx.OPEN);
    }

    protected void release(int i) {
        if (cool[i] > 0) return;
        float p = pull(heldFor[i]), v = 330 + 620 * p;
        cool[i] = 0.28f;
        for (int k = 0; k < A; k++) if (!on[k]) {
            on[k] = true;
            who[k] = i;
            pierced[k] = 0;
            float a = aim(i);
            x[k] = mx(i) + cos(a) * 30;
            y[k] = my(i) + sin(a) * 30;
            vx[k] = cos(a) * v;
            vy[k] = sin(a) * v;
            break;
        }
        snd(Sfx.ARROW);
    }

    protected void bot(int i, float dt) {
        if (cool[i] > 0) return;
        if (!held[i]) {
            bt[i] -= dt;
            if (bt[i] <= 0) {
                btn(i, true);
                want[i] = rr(0.3f, 0.8f);
                bt[i] = rr(0.1f, 0.7f - sk[i] * 0.4f);
            }
            return;
        }
        if (heldFor[i] < want[i]) return;
        float a = aim(i), v = 330 + 620 * pull(heldFor[i]);
        for (int k = 0; k < M; k++) {
            float d = dist(mx(i), my(i), tx[k], ty[k]), f = d / v, qx = tx[k] + (tk[k] == 2 ? tv[k] * f : 0), qy = ty[k] - (tk[k] == 2 ? 0 : tv[k] * f);
            if (qx < ax - 20 || qx > ax + aw + 20 || qy < 10 || qy > H - 10) continue;
            float off = Math.abs(adiff(a, ang(qx - mx(i), qy - my(i)))) * d;
            if (tk[k] == 3 && off < 30) return;
            if (tk[k] != 3 && off < rad(k) * (0.5f + (1 - sk[i]) * 1.6f)) {
                btn(i, false);
                return;
            }
        }
        if (heldFor[i] > 3) btn(i, false);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            cool[i] -= dt;
            ph[i] += dt * (held[i] ? 0.85f : 2.1f);
        }
        for (int k = 0; k < M; k++) {
            if (tk[k] == 2) {
                tx[k] += tv[k] * dt;
                ty[k] += sin(t * 4 + tw[k]) * 60 * dt;
                if (tx[k] < -280 || tx[k] > W + 280) hatch(k, false);
            } else {
                ty[k] -= tv[k] * dt;
                tx[k] += sin(t * 1.6f + tw[k]) * 16 * dt;
                if (ty[k] * Math.signum(tv[k]) < (tv[k] > 0 ? -70 : -H - 70)) hatch(k, false);
            }
        }
        for (int k = 0; k < A; k++) if (on[k]) {
            x[k] += vx[k] * dt;
            y[k] += vy[k] * dt;
            if (x[k] < -40 || x[k] > W + 40 || y[k] < -40 || y[k] > H + 40) {
                on[k] = false;
                if (pierced[k] == 0) combo[who[k]] = 0;
                continue;
            }
            for (int q = 0; q < M; q++) if (dist(x[k], y[k], tx[q], ty[q]) < rad(q) + 7) {
                int i = who[k], p = PTS[tk[q]];
                if (p > 0) {
                    pierced[k]++;
                    combo[i]++;
                    // Two with one arrow, or a streak without a miss, is worth more.
                    int extra = pierced[k] > 1 ? 2 : combo[i] >= 5 ? 1 : 0;
                    gain(i, p + extra, tx[q], ty[q] - 20);
                    if (pierced[k] > 1) fx.say(tx[q], ty[q] - 56, "DOUBLE HIT!", 28, GOLD);
                    fx.burst(tx[q], ty[q], tk[q] == 2 ? GOLD : Look.PAINT[tc[q]], 14, 340);
                    snd(tk[q] == 2 ? Sfx.CAW : Sfx.POP);
                } else {
                    combo[i] = 0;
                    if (score[i] > 0) gain(i, -Math.min(3, score[i]), tx[q], ty[q] - 20);
                    fx.burst(tx[q], ty[q], 0xFFFF7A2E, 30, 520);
                    for (int z = 0; z < 5; z++) fx.smoke(tx[q] + rr(-30, 30), ty[q] + rr(-30, 30), 40, 0xCC4A3A55);
                    fx.shake = 12;
                    snd(Sfx.BOOM);
                    on[k] = false;
                }
                hatch(q, false);
                if (!on[k]) break;
            }
        }
    }

    protected void scenery(Canvas c) {
        bg(c, W, H, 0xFF5FB8F6, 0xFFFFE6C8);
        glow(c, cx, cy, 380, 0x66FFF6D0);
        for (int k = 0; k < 7; k++) Scene.cloud(c, W * (0.05f + k * 0.16f), 90 + k * 97 % 260, 0.7f + k % 3 * 0.3f, 0xFFF6FCFF);
        Scene.peaks(c, W, H - 60, 170, 0xFF9FB8E4, true, 8);
        Scene.hills(c, W, H - 70, 70, 0xFF86D07A, 4);
        for (int k = 0; k < 8; k++) Scene.tree(c, k * W / 7, H - 12, 0.6f, 0xFF4FA850);
        for (int i = 0; i < n; i++) {
            float x0 = mx(i), y0 = my(i) + 34;
            glow(c, x0, y0 + 30, 100, 0x44204060);
            obox(c, x0 - 52, y0, x0 + 52, y0 + 18, 8, 0xFFC98F55);
            obox(c, x0 - 34, y0 + 18, x0 + 34, y0 + 32, 8, 0xFF9A6636);
            for (int e = -1; e <= 1; e += 2) line(c, x0 + e * 40, y0, x0 + e * 40, y0 - (i == 1 || i == 3 ? 260 : 26), i == 1 || i == 3 ? 4 : 7, 0xFF7A5230);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < M; k++) {
            float r = rad(k), x0 = tx[k], y0 = ty[k];
            if (tk[k] < 2) {
                int col = Look.PAINT[tc[k]];
                line(c, x0, y0 + r, x0 + sin(time * 3 + k) * 5, y0 + r + 28, 3, 0xAA4A3A63);
                poly(c, shade(col, 0.3f), x0, y0 + r - 3, x0 - 8, y0 + r + 9, x0 + 8, y0 + r + 9);
                dot(c, x0, y0, r, col);
                oval(c, x0 - r * 0.38f, y0 - r * 0.42f, r * 0.17f, r * 0.27f, 0xAAFFFFFF);
                if (tk[k] == 1) text(c, "2", x0, y0, 20, WHITE);
            } else if (tk[k] == 2) {
                float d = Math.signum(tv[k]), f = sin(time * 18 + k) * 20;
                glow(c, x0, y0, 64, 0xCCFFE27A);
                poly(c, 0xFFFF8A2E, x0 + d * 20, y0 - 5, x0 + d * 40, y0, x0 + d * 20, y0 + 5);
                dot(c, x0, y0, 23, GOLD);
                float[] w = {x0 - d * 14, y0 + 2, x0 - d * 3, y0 - 12 - f, x0 + d * 9, y0 + 2};
                opoly(c, 0xFFE8952A, 6, w, 3);
                circ(c, x0 + d * 11, y0 - 7, 6, WHITE);
                circ(c, x0 + d * 12, y0 - 7, 3, INK);
            } else {
                line(c, x0, y0 - r, x0 + sin(time * 2 + k) * 6, y0 - r - 46, 3, 0xAA4A3A63);
                dot(c, x0 + sin(time * 2 + k) * 6, y0 - r - 58, 17, 0xFFFF9BB5);
                dot(c, x0, y0, r, 0xFF4A3F68);
                text(c, "!", x0, y0, 30, 0xFFFF6B6B);
                glow(c, x0 + 14, y0 - r, 22, 0xFFFFB04F);
            }
        }
        for (int k = 0; k < A; k++) if (on[k]) arrow0(c, x[k], y[k], ang(vx[k], vy[k]), COL[who[k]]);
        for (int i = 0; i < n; i++) {
            float x0 = mx(i), y0 = my(i), a = aim(i), p = held[i] && cool[i] <= 0 ? pull(heldFor[i]) : 0;
            if (cool[i] <= 0) for (int k = 1; k < 5 + (int) (p * 6); k++) circ(c, x0 + cos(a) * (50 + k * 26), y0 + sin(a) * (50 + k * 26), 4.5f - k * 0.25f, held[i] ? mix(WHITE, 0xFFFF7A3D, p) : 0x99FFFFFF);
            shadow(c, x0, y0 + 33, 34);
            critter(c, i, x0, y0, 32, cos(a), sin(a), p > 0 ? ANGRY : combo[i] >= 5 ? HAPPY : CALM);
            c.save();
            c.translate(x0 + cos(a) * 24, y0 + sin(a) * 24);
            c.rotate(a * 57.2958f);
            float back = -6 - p * 22;
            line(c, 2, -33, back, 0, 2.6f, WHITE);
            line(c, 2, 33, back, 0, 2.6f, WHITE);
            arc(c, -20, 0, 40, -56, 112, 11, INK);
            arc(c, -20, 0, 40, -56, 112, 6, 0xFFE2A25B);
            if (cool[i] <= 0) arrow0(c, back + 40, 0, 0, COL[i]);
            c.restore();
            if (combo[i] >= 5) otext(c, "x" + combo[i], x0 + (x0 < cx ? 54 : -54), y0 - 40, 24, GOLD);
        }
    }

    static void arrow0(Canvas c, float x0, float y0, float a, int col) {
        float ca = cos(a), sa = sin(a);
        line(c, x0 - ca * 34, y0 - sa * 34, x0, y0, 8, INK);
        line(c, x0 - ca * 34, y0 - sa * 34, x0, y0, 4, 0xFFF1CF9C);
        for (int e = -1; e <= 1; e += 2) line(c, x0 - ca * 30, y0 - sa * 30, x0 - ca * 40 - sa * e * 9, y0 - sa * 40 + ca * e * 9, 5, col);
        arrow(c, x0 + ca * 5, y0 + sa * 5, 12, a, INK);
        arrow(c, x0 + ca * 4, y0 + sa * 4, 8, a, 0xFFDDE6F4);
    }
}
