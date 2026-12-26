package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Sumo on melting ice. Hold to wind up; let go inside the golden flash for a super dash. */
public class BumperBlobs extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], a = new float[4], spin = new float[4], fall = new float[4], want = new float[4],
            dash = new float[4], squash = new float[4];
    float r0, r;
    static final float FULL = 0.8f;

    protected void init() {
        theme = Scene.SEA;
        goods = new int[]{BIG, SHIELD, FREEZE};
        heats = 3;
        limit = 40;
        startHeat();
    }

    protected void startHeat() {
        r0 = r = Math.min(aw, ah) / 2;
        float turn = rr(0, 6.283f);
        for (int i = 0; i < n; i++) {
            float q = i * 6.283f / n + turn;
            vx[i] = vy[i] = fall[i] = dash[i] = 0;
            x[i] = cx + cos(q) * r * 0.62f;
            y[i] = cy + sin(q) * r * 0.62f;
            a[i] = q + 3.14f;
            spin[i] = 1;
        }
    }

    protected boolean goodPlace(float[] p) {
        float q = rr(0, 6.28f), d = rr(0, r * 0.7f);
        p[0] = cx + cos(q) * d;
        p[1] = cy + sin(q) * d;
        return true;
    }

    boolean sweet(int i) {
        return held[i] && heldFor[i] > FULL - 0.02f && heldFor[i] < FULL + 0.24f;
    }

    float mass(int i) {
        return big[i] > 0 ? 2.6f : 1;
    }

    protected void release(int i) {
        boolean s = heldFor[i] > FULL - 0.02f && heldFor[i] < FULL + 0.26f;
        float p = (250 + 600 * Math.min(1, heldFor[i] / FULL)) * (s ? 1.22f : heldFor[i] > 1.4f ? 0.6f : 1);
        vx[i] += cos(a[i]) * p;
        vy[i] += sin(a[i]) * p;
        spin[i] = -spin[i];
        dash[i] = s ? 0.5f : 0.25f;
        squash[i] = 1;
        if (s) {
            fx.wave(x[i], y[i], 80, GOLD);
            fx.say(x[i], y[i] - 50, "SUPER!", 28, GOLD);
        }
        snd(s ? Sfx.JUMP : Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        if (held[i]) {
            if (heldFor[i] > want[i]) btn(i, false);
            return;
        }
        bt[i] -= dt;
        if (bt[i] > 0) return;
        float goal;
        boolean edge = dist(x[i], y[i], cx, cy) > r * 0.68f;
        float[] gift = edge ? null : nearGood(x[i], y[i], 190);
        if (edge) goal = ang(cx - x[i], cy - y[i]);
        else if (gift != null && chance(0.7f)) goal = ang(gift[0] - x[i], gift[1] - y[i]);
        else {
            int b = -1;
            float bd = 1e9f;
            for (int j = 0; j < n; j++) if (j != i && !out[j]) {
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < bd) { bd = d; b = j; }
            }
            if (b < 0) return;
            goal = ang(x[b] + vx[b] * 0.2f - x[i], y[b] + vy[b] * 0.2f - y[i]);
        }
        if (Math.abs(adiff(a[i], goal)) < 0.12f + (1 - sk[i]) * 0.4f) {
            btn(i, true);
            // Glide length is speed / 1.9; clever robots stop short of the edge.
            float dx = x[i] - cx, dy = y[i] - cy, k = dx * cos(a[i]) + dy * sin(a[i]);
            float room = -k + (float) Math.sqrt(Math.max(0, k * k + r * r - dx * dx - dy * dy)) - 34 + err(i, 130);
            want[i] = clamp((room * 1.9f - 250) / 600 * FULL, 0.02f, rr(0.2f, 0.86f));
            bt[i] = rr(0.3f, 1.5f - sk[i] * 0.8f);
        }
    }

    protected void update(float dt) {
        r = r0 * (1 - 0.74f * clamp((t - 4) / 28, 0, 1));
        goods(dt, x, y, 34);
        for (int i = 0; i < n; i++) {
            if (out[i]) {
                fall[i] = Math.min(1, fall[i] + dt * 1.6f);
                continue;
            }
            dash[i] -= dt;
            squash[i] = Math.max(0, squash[i] - dt * 5);
            if (!held[i]) a[i] += spin[i] * 2.7f * pace(i) * dt;
            float f = (float) Math.exp(-1.9f * dt);
            vx[i] *= f;
            vy[i] *= f;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            if (dash[i] > 0 && chance(0.7f)) fx.puff(x[i], y[i] + 14, 0xCCFFFFFF);
            for (int j = 0; j < i; j++) {
                if (out[j]) continue;
                float d = dist(x[i], y[i], x[j], y[j]), reach = 32 * (girth(i) + girth(j));
                if (d < reach && d > 0.1f) {
                    float nx = (x[i] - x[j]) / d, ny = (y[i] - y[j]) / d, o = (reach - d) / 2;
                    x[i] += nx * o; y[i] += ny * o; x[j] -= nx * o; y[j] -= ny * o;
                    float rel = (vx[i] - vx[j]) * nx + (vy[i] - vy[j]) * ny;
                    if (rel < 0) {
                        float k = -rel * 2.32f, mi = mass(i), mj = mass(j), ki = k * mj / (mi + mj), kj = k * mi / (mi + mj);
                        vx[i] += nx * ki; vy[i] += ny * ki; vx[j] -= nx * kj; vy[j] -= ny * kj;
                        squash[i] = squash[j] = 1;
                        if (k > 240) {
                            snd(Sfx.BOING);
                            fx.burst((x[i] + x[j]) / 2, (y[i] + y[j]) / 2, WHITE, 12, 300);
                            fx.shake = Math.min(14, k / 110);
                            fx.punch = Math.max(fx.punch, Math.min(0.8f, k / 1500));
                        }
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) if (!out[i] && dist(x[i], y[i], cx, cy) > r + 8) {
            if (shield[i] > 0) {
                // The bubble bounces off the water once.
                shield[i] = 0;
                float q = ang(cx - x[i], cy - y[i]);
                x[i] = cx - cos(q) * (r - 6);
                y[i] = cy - sin(q) * (r - 6);
                vx[i] = cos(q) * 420;
                vy[i] = sin(q) * 420;
                fx.wave(x[i], y[i], 100, 0xFF7FE8FF);
                snd(Sfx.BOING);
                continue;
            }
            snd(Sfx.SPLASH);
            fx.splash(x[i], y[i], 0xFFBFEFFF, 20);
            kill(i, x[i], y[i]);
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        java.util.Random q = new java.util.Random(5);
        for (int k = 0; k < 9; k++) {
            float bx = k % 2 == 0 ? 30 + q.nextFloat() * 210 : W - 30 - q.nextFloat() * 210, by = 60 + q.nextFloat() * (H - 120), s = 26 + q.nextFloat() * 34;
            oval(c, bx, by + s * 0.5f, s * 1.5f, s * 0.4f, 0x4411406A);
            float[] p = {bx - s * 1.2f, by + s * 0.4f, bx - s * 0.6f, by - s * 0.5f, bx, by - s, bx + s * 0.5f, by - s * 0.4f, bx + s * 1.2f, by + s * 0.4f};
            opoly(c, 0xFFE6F8FF, 6, p, 5);
            gpoly(c, WHITE, 0xFF9CCFEA, p, 5);
            java.util.Random z = new java.util.Random(k);
            for (int e = 0; e < 9; e++) {
                float ex = bx + (z.nextFloat() - 0.6f) * s, ey = by + s * (0.35f - z.nextFloat() * 0.8f);
                if (Math.abs(ex - bx) < (ey - by + s) * 0.7f) line(c, ex, ey, ex + s * 0.16f, ey - s * 0.2f, 1.8f, e % 2 == 0 ? 0xAAFFFFFF : 0x664A9CD0);
            }
            poly(c, 0xCCFFFFFF, bx - s * 0.6f, by - s * 0.5f, bx, by - s, bx - s * 0.12f, by - s * 0.42f);
            oval(c, bx, by + s * 0.42f, s * 1.25f, 4, 0x99FFFFFF);
            poly(c, 0x443A8FC0, bx, by - s, bx + s * 0.5f, by - s * 0.4f, bx + s * 1.2f, by + s * 0.4f, bx + s * 0.2f, by + s * 0.4f);
        }
    }

    public void draw(Canvas c) {
        float w = sin(time * 1.6f) * 3;
        for (int k = 0; k < 3; k++) ring(c, cx, cy + 14, r + 30 + k * 26 + w * (k + 1), 5 - k, alpha(WHITE, 0.4f - k * 0.12f));
        glow(c, cx, cy + 34, r * 1.35f, 0x88062A4A);
        gcirc(c, cx, cy + 24, r + 9, 0xFF7FB9DA, 0xFF2F78A8);
        circ(c, cx, cy, r + 10, 0xFFFFFFFF);
        gcirc(c, cx, cy, r, 0xFFEFFBFF, 0xFFAEDDF4);
        if (!lite) Scene.skin(c, Scene.ICE, cx - r, cy - r, cx + r, cy + r, r);
        ring(c, cx, cy, r * 0.62f, 5, 0x668FCDEB);
        ring(c, cx, cy, r * 0.22f, 5, 0x668FCDEB);
        for (int k = 0; k < 12; k++) {
            float q = k * 2.4f, d = r * (0.3f + k % 4 * 0.18f);
            line(c, cx + cos(q) * d, cy + sin(q) * d, cx + cos(q) * d + 34, cy + sin(q) * d - 18, 3, 0x77FFFFFF);
        }
        float crack = clamp((t - 4) / 28, 0, 1);
        for (int k = 0; k < 7; k++) {
            float q = k * 0.9f + 0.3f, l = r * (0.2f + 0.4f * crack);
            line(c, cx + cos(q) * r, cy + sin(q) * r, cx + cos(q + 0.09f) * (r - l * 0.5f), cy + sin(q + 0.09f) * (r - l * 0.5f), 4, 0x884A93BC);
            line(c, cx + cos(q + 0.09f) * (r - l * 0.5f), cy + sin(q + 0.09f) * (r - l * 0.5f), cx + cos(q - 0.04f) * (r - l), cy + sin(q - 0.04f) * (r - l), 3, 0x884A93BC);
        }
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            if (fall[i] >= 1) continue;
            float g = girth(i), s = 32 * g * (1 - fall[i]);
            if (!out[i]) {
                float ch = held[i] ? Math.min(1, heldFor[i] / FULL) : 0;
                boolean sw = sweet(i);
                shadow(c, x[i], y[i] + 30 * g, 34 * g);
                if (sw) glow(c, x[i], y[i], 90, 0xCCFFE27A);
                float al = (62 + ch * 50) * g, st = 40 * g;
                line(c, x[i] + cos(a[i]) * st, y[i] + sin(a[i]) * st, x[i] + cos(a[i]) * al, y[i] + sin(a[i]) * al, 13, INK);
                line(c, x[i] + cos(a[i]) * st, y[i] + sin(a[i]) * st, x[i] + cos(a[i]) * al, y[i] + sin(a[i]) * al, 7, sw ? GOLD : mix(COL[i], WHITE, ch));
                arrow(c, x[i] + cos(a[i]) * al, y[i] + sin(a[i]) * al, 21, a[i], INK);
                arrow(c, x[i] + cos(a[i]) * al, y[i] + sin(a[i]) * al, 13, a[i], sw ? GOLD : mix(COL[i], WHITE, ch));
            }
            float q = squash[i] * 0.22f + (held[i] ? 0.12f * Math.min(1, heldFor[i] / FULL) : 0), tr = held[i] ? sin(time * 60) * 2.4f * Math.min(1, heldFor[i]) : 0;
            critter(c, i, x[i] + tr, y[i], s, cos(a[i]), sin(a[i]), out[i] ? DIZZY : held[i] ? ANGRY : dash[i] > 0 ? HAPPY : CALM, 1 + q, 1 - q, clamp(vx[i] * 0.03f, -16, 16));
            if (!out[i]) aura(c, i, x[i], y[i], s);
        }
    }
}
