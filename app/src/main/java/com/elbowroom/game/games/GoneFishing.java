package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hold to let the hook sink, let go to reel in. Deep fish pay, eels bite back. */
public class GoneFishing extends MiniGame {
    static final int M = 22;
    final float[] fx0 = new float[M], fy = new float[M], fv = new float[M];
    /** 0 sprat, 1 bass, 2 golden koi, 3 boot, 4 eel, 5 treasure chest. */
    final int[] fk = new int[M], prey = new int[4];
    static final int[] PTS = {1, 2, 5, -1, 0, 8};
    final float[] pull = new float[4];
    float chestIn = 7;
    static final int[] FCOL = {0xFFFF9F5A, 0xFF9BE27A, 0xFFFFD23F, 0xFF8B6B52, 0xFFB07CF0, 0xFFC98F55};
    final float[] d = new float[4], stun = new float[4], cast = new float[4];
    float top, depth;

    protected void init() {
        theme = Scene.DEEP;
        rushes = true;
        limit = 44;
        top = ay + 104;
        depth = ay + ah - top - 24;
        for (int k = 0; k < M; k++) spawn(k, true);
        for (int i = 0; i < n; i++) prey[i] = -1;
    }

    void spawn(int k, boolean any) {
        float q = rnd.nextFloat();
        fk[k] = q < 0.4f ? 0 : q < 0.68f ? 1 : q < 0.79f ? 2 : q < 0.89f ? 3 : 4;
        float[] lo = {0.12f, 0.36f, 0.8f, 0.25f, 0.4f}, hi = {0.55f, 0.85f, 0.98f, 0.9f, 0.9f};
        fy[k] = top + depth * rr(lo[fk[k]], hi[fk[k]]);
        fv[k] = (chance(0.5f) ? 1 : -1) * rr(55, 120) * (fk[k] == 2 ? 1.5f : fk[k] == 3 ? 0.4f : 1);
        fx0[k] = any ? rr(ax, ax + aw) : fv[k] > 0 ? ax - 60 : ax + aw + 60;
    }

    float bx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + aw * ((n == 4 ? four[i] : three[i]) + 0.5f) / n;
    }

    protected void bot(int i, float dt) {
        if (prey[i] >= 0 || stun[i] > 0) {
            btn(i, false);
            return;
        }
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.08f + (1 - sk[i]) * 0.2f;
        float best = -9, goal = 0.3f;
        for (int k = 0; k < M; k++) {
            float gap = (bx(i) - fx0[k]) / fv[k];
            if (gap < 0 || gap > 2.4f) continue;
            float need = Math.abs(fy[k] - top - d[i]) / 230;
            // Points per second count: deep fish take a while to pull up.
            float time0 = 0.4f + Math.max(gap, need) + (fy[k] - top) / (fk[k] == 5 ? 150 : fk[k] == 2 ? 250 : 340);
            float v = (fk[k] == 3 || fk[k] == 4 ? -4 : PTS[fk[k]] * 4 / time0) - Math.abs(gap - need) * 1.6f + err(i, 1.2f);
            if (v > best) {
                best = v;
                goal = (fy[k] - top) / depth;
            }
        }
        btn(i, d[i] / depth < goal);
    }

    protected void update(float dt) {
        chestIn -= dt;
        if (chestIn < 0) {
            chestIn = rr(11, 15);
            // One slot turns into a chest that lies on the sea bed, under one of the boats.
            for (int k = 0; k < M; k++) {
                boolean used = fk[k] == 5;
                for (int i = 0; i < n; i++) used |= prey[i] == k;
                if (used) continue;
                fk[k] = 5;
                fx0[k] = bx(ri(n)) + rr(-60, 60);
                fv[k] = (fx0[k] < cx ? 1 : -1) * 16;
                fy[k] = top + depth - 14;
                fx.wave(fx0[k], fy[k], 80, GOLD);
                snd(Sfx.BELL);
                break;
            }
        }
        for (int k = 0; k < M; k++) {
            boolean caught = false;
            for (int i = 0; i < n; i++) caught |= prey[i] == k;
            if (caught) continue;
            fx0[k] += fv[k] * dt;
            if (fx0[k] < ax - 80 || fx0[k] > ax + aw + 80) spawn(k, false);
        }
        for (int i = 0; i < n; i++) {
            stun[i] -= dt;
            if (stun[i] > 0) continue;
            // Big catches are heavy.
            float v = prey[i] >= 0 ? fk[prey[i]] == 5 ? -150 : fk[prey[i]] == 2 ? -250 : -340 : held[i] ? 260 : -200;
            d[i] = clamp(d[i] + v * dt, 0, depth);
            float hx = bx(i), hy = top + d[i];
            if (prey[i] >= 0) {
                int k = prey[i];
                fx0[k] = hx;
                fy[k] = hy + 12;
                if (d[i] <= 0) {
                    gain(i, PTS[fk[k]], hx, top - 60);
                    snd(fk[k] == 5 ? Sfx.TILL : fk[k] == 3 ? Sfx.BURP : Sfx.SPLASH);
                    fx.splash(hx, top, 0xFFBFEFFF, 9);
                    prey[i] = -1;
                    spawn(k, false);
                }
            } else if (d[i] > 12) {
                for (int k = 0; k < M; k++) {
                    boolean busy = false;
                    for (int j = 0; j < n; j++) busy |= prey[j] == k;
                    if (busy || Math.abs(fx0[k] - hx) > 26 || Math.abs(fy[k] - hy) > 17) continue;
                    if (fk[k] == 4) {
                        stun[i] = 1.6f;
                        d[i] = 0;
                        snd(Sfx.BUZZ);
                        fx.burst(hx, hy, 0xFFFFF27A, 16, 340);
                        fx.say(hx, top - 60, "ZAP!", 34, 0xFFFFF27A);
                        spawn(k, false);
                    } else {
                        prey[i] = k;
                        snd(Sfx.POP);
                    }
                    break;
                }
            }
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        bgTop(c);
    }

    /** Sky above the water line. */
    void bgTop(Canvas c) {
        gbox(c, -20, -20, W + 20, top + 2, 0, 0xFF8FD4FA, 0xFFE4F7FF);
        Scene.cloud(c, W * 0.2f, 70, 0.7f, 0xFFF6FCFF);
        Scene.cloud(c, W * 0.62f, 54, 0.9f, 0xFFF6FCFF);
        Scene.cloud(c, W * 0.9f, 84, 0.6f, 0xFFF6FCFF);
        glow(c, W * 0.42f, 40, 120, 0xAAFFF3B0);
        circ(c, W * 0.42f, 40, 24, 0xFFFFF3B0);
    }

    void fish(Canvas c, int k) {
        float s = fv[k] > 0 ? 1 : -1, x = fx0[k], y = fy[k];
        int kind = fk[k], col = FCOL[kind];
        if (kind == 5) {
            glow(c, x, y - 6, 70, 0xAAFFE27A);
            obox(c, x - 26, y - 12, x + 26, y + 14, 4, 0xFF9A5F30);
            obox(c, x - 28, y - 28, x + 28, y - 10, 9, 0xFFB5723A);
            for (int q = -1; q <= 1; q++) circ(c, x + q * 13, y - 11, 6, GOLD);
            obox(c, x - 6, y - 14, x + 6, y, 2, GOLD);
        } else if (kind == 3) {
            obox(c, x - 14, y - 20, x + 5, y + 12, 5, col);
            obox(c, x - 15, y + 1, x + 22, y + 15, 6, col);
            line(c, x - 9, y - 12, x + 2, y - 9, 3, CREAM);
        } else if (kind == 4) {
            glow(c, x - s * 20, y, 60, alpha(0xFFE0B0FF, 0.45f + 0.3f * sin(time * 16 + k)));
            for (int q = 6; q >= 0; q--) dot(c, x - s * q * 11, y + sin(time * 9 + q) * 8, 11 - q * 1.2f, q % 2 == 0 ? col : light(col, 0.3f));
            circ(c, x + s * 4, y + sin(time * 9) * 8 - 3, 3.4f, WHITE);
            circ(c, x + s * 5, y + sin(time * 9) * 8 - 3, 1.7f, INK);
        } else {
            float r = kind == 0 ? 13 : kind == 1 ? 20 : 18, wag = sin(time * 12 + k) * 6;
            if (kind == 2) glow(c, x, y, 56, 0x99FFE27A);
            float[] tl = {x - s * r * 0.9f, y, x - s * r * 2.1f, y - r * 0.9f + wag, x - s * r * 1.7f, y + wag * 0.6f, x - s * r * 2.1f, y + r * 0.9f + wag};
            opoly(c, shade(col, 0.12f), 6, tl, 4);
            oval(c, x, y, r * 1.35f + 3, r * 0.85f + 3, edge(col));
            oval(c, x, y, r * 1.35f, r * 0.85f, col);
            oval(c, x, y + r * 0.34f, r * 1.05f, r * 0.42f, light(col, 0.45f));
            lit(c, x, y, r * 1.35f, r * 0.85f);
            poly(c, shade(col, 0.2f), x - s * r * 0.1f, y + 1, x - s * r * 0.7f, y + r * 0.5f + wag * 0.4f, x - s * r * 0.1f, y + r * 0.45f);
            circ(c, x + s * r * 0.75f, y - r * 0.18f, r * 0.27f, WHITE);
            circ(c, x + s * r * 0.84f, y - r * 0.18f, r * 0.15f, INK);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < M; k++) fish(c, k);
        for (float x = -30; x < W + 30; x += 46) {
            float w = sin(time * 2 + x * 0.02f) * 5;
            oval(c, x, top + w, 32, 9, 0xCCEFFBFF);
            oval(c, x + 10, top + 5 + w, 34, 9, 0xFF4FB9E8);
        }
        for (int i = 0; i < n; i++) {
            float x = bx(i), bob = sin(time * 2 + i) * 5, tilt = sin(time * 1.6f + i) * 3 + (prey[i] >= 0 ? 6 : 0), hy = top + d[i];
            line(c, x, top - 44 + bob, x + sin(time * 3 + i) * d[i] * 0.02f, hy, 2.6f, 0xEEFFFFFF);
            arc(c, x - 5, hy + 3, 9, 0, 210, 6, INK);
            arc(c, x - 5, hy + 3, 9, 0, 210, 3, 0xFFDDE6F4);
            c.save();
            c.rotate(tilt, x - 20, top);
            critter(c, i, x - 26, top - 48 + bob, 30, 0.2f, 0.9f, stun[i] > 0 ? DIZZY : prey[i] >= 0 ? HAPPY : CALM);
            line(c, x - 4, top - 34 + bob, x + 2, top - 72 + bob, 7, INK);
            line(c, x - 4, top - 34 + bob, x + 2, top - 72 + bob, 3.5f, 0xFFD9A36A);
            float[] h = {x - 82, top - 26 + bob, x + 36, top - 26 + bob, x + 14, top + 12 + bob, x - 60, top + 12 + bob};
            opoly(c, COL[i], 8, h, 4);
            gpoly(c, light(COL[i], 0.25f), shade(COL[i], 0.3f), h, 4);
            line(c, x - 78, top - 23 + bob, x + 31, top - 23 + bob, 6, light(COL[i], 0.5f));
            c.restore();
        }
    }
}
