package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hold to let the hook sink, let go to reel in. Deep fish pay, eels bite back. */
public class GoneFishing extends MiniGame {
    static final int M = 22;
    final float[] fx0 = new float[M], fy = new float[M], fv = new float[M];
    /** 0 sprat, 1 bass, 2 golden koi, 3 boot, 4 eel. */
    final int[] fk = new int[M], prey = new int[4];
    static final int[] PTS = {1, 2, 5, -1, 0};
    static final int[] FCOL = {0xFFFF9F5A, 0xFF9BE27A, 0xFFFFD23F, 0xFF8B6B52, 0xFFB07CF0};
    final float[] d = new float[4], stun = new float[4], cast = new float[4];
    float top, depth;

    protected void init() {
        limit = 42;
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
            float v = PTS[fk[k]] * 1.4f - Math.abs(gap - need) * 2 - (fk[k] >= 3 ? 4 : 0) + err(i, 1.2f);
            if (v > best) {
                best = v;
                goal = (fy[k] - top) / depth;
            }
        }
        btn(i, d[i] / depth < goal);
    }

    protected void update(float dt) {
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
            float v = prey[i] >= 0 ? -330 : held[i] ? 250 : -190;
            d[i] = clamp(d[i] + v * dt, 0, depth);
            float hx = bx(i), hy = top + d[i];
            if (prey[i] >= 0) {
                int k = prey[i];
                fx0[k] = hx;
                fy[k] = hy + 12;
                if (d[i] <= 0) {
                    gain(i, PTS[fk[k]], hx, top - 60);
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

    public void draw(Canvas c) {
        bg(c, W, H, 0xFFBDEBFF);
        rect(c, -80, top - 6, W + 80, H + 80, 0xFF3BA3DB);
        rect(c, -80, top + depth * 0.35f, W + 80, H + 80, 0xFF2B80C0);
        rect(c, -80, top + depth * 0.75f, W + 80, H + 80, 0xFF1E5E9B);
        for (float x = -20; x < W; x += 60) circ(c, x + sin(time * 2 + x) * 5, top - 4, 34, 0xFF3BA3DB);
        for (int k = 0; k < M; k++) {
            float s = fv[k] > 0 ? 1 : -1, x = fx0[k], y = fy[k];
            int col = FCOL[fk[k]];
            if (fk[k] == 3) {
                obox(c, x - 14, y - 18, x + 4, y + 12, 4, col);
                obox(c, x - 14, y + 2, x + 20, y + 14, 5, col);
            } else if (fk[k] == 4) {
                for (int q = 0; q < 5; q++) circ(c, x - s * q * 13, y + sin(time * 9 + q) * 7, 11 - q, INK);
                for (int q = 0; q < 5; q++) circ(c, x - s * q * 13, y + sin(time * 9 + q) * 7, 8 - q, col);
                circ(c, x + s * 3, y - 2, 3, WHITE);
            } else {
                float r = fk[k] == 0 ? 13 : fk[k] == 1 ? 19 : 17, wag = sin(time * 12 + k) * 5;
                poly(c, INK, x - s * r * 0.8f, y, x - s * r * 2.1f, y - r * 0.9f + wag, x - s * r * 2.1f, y + r * 0.9f + wag);
                oval(c, x, y, r * 1.35f + 3, r * 0.85f + 3, INK);
                oval(c, x, y, r * 1.35f, r * 0.85f, col);
                circ(c, x + s * r * 0.7f, y - r * 0.2f, r * 0.24f, WHITE);
                circ(c, x + s * r * 0.78f, y - r * 0.2f, r * 0.13f, INK);
            }
        }
        for (int i = 0; i < n; i++) {
            float x = bx(i), bob = sin(time * 2 + i) * 4;
            line(c, x, top - 40 + bob, x, top + d[i], 3, WHITE);
            arc(c, x - 5, top + d[i] + 2, 8, 0, 200, 5, INK);
            critter(c, i, x - 26, top - 44 + bob, 27, 0.2f, 0.9f, stun[i] > 0 ? DIZZY : prey[i] >= 0 ? HAPPY : CALM);
            line(c, x - 6, top - 34 + bob, x, top - 66 + bob, 5, 0xFF8A5930);
            float[] h = {x - 74, top - 26 + bob, x + 26, top - 26 + bob, x + 8, top + 8 + bob, x - 58, top + 8 + bob};
            opoly(c, COL[i], 7, h, 4);
        }
    }
}
