package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The octopus is on the decks and its bubbles hit hard. Keep dancing. */
public class DiscoOctopus extends MiniGame {
    static final int M = 240;
    final float[] bx = new float[M], by = new float[M], bvx = new float[M], bvy = new float[M];
    final boolean[] on = new boolean[M];
    final int[] bc = new int[M];
    final float[] x = new float[4], y = new float[4], safe = new float[4];
    int pat;
    float pt, shot, spin, beat;
    /** Half the size of the lit dance floor. */
    float fw, fh;

    protected void init() {
        theme = Scene.STAGE;
        goods = new int[]{SHIELD, HEART, FAST};
        hearts(3);
        limit = 58;
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.72f);
            y[i] = spawnY(i, 0.7f);
        }
        pt = 1;
        pat = -1;
        fw = aw / 2;
        fh = ah / 2;
    }

    void fire(float a, float v, int col) {
        for (int k = 0; k < M; k++) if (!on[k]) {
            on[k] = true;
            bx[k] = cx + cos(a) * 60;
            by[k] = cy + sin(a) * 60;
            bvx[k] = cos(a) * v;
            bvy[k] = sin(a) * v;
            bc[k] = col;
            return;
        }
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.09f + (1 - sk[i]) * 0.3f;
        float best = 1e9f, bdx = 0, bdy = 0;
        for (int k = 0; k < 9; k++) {
            float dx = k == 8 ? 0 : cos(k * 0.7854f), dy = k == 8 ? 0 : sin(k * 0.7854f);
            float qx = clamp(x[i] + dx * 62, cx - fw + 24, cx + fw - 24), qy = clamp(y[i] + dy * 62, cy - fh + 24, cy + fh - 24);
            float v = rr(0, 1.8f) * (1.1f - sk[i]) + (k == 8 ? 0 : 0.12f);
            v += dist(qx, qy, cx + (spawnX(i, 0.6f) - cx) * fw * 2 / aw, cy + (spawnY(i, 0.6f) - cy) * fh * 2 / ah) * 0.0012f;
            if (dist(qx, qy, cx, cy) < 150) v += 5;
            for (int b = 0; b < M; b++) if (on[b]) {
                for (int s = 1; s <= 3; s++) {
                    float d = dist(bx[b] + bvx[b] * s * 0.13f, by[b] + bvy[b] * s * 0.13f, x[i] + (qx - x[i]) * s / 3, y[i] + (qy - y[i]) * s / 3);
                    if (d < 64) v += (64 - d) * 0.06f;
                }
            }
            if (v < best) { best = v; bdx = dx; bdy = dy; }
        }
        stick(i, bdx, bdy);
    }

    protected boolean goodPlace(float[] p) {
        p[0] = cx + rr(-0.8f, 0.8f) * fw;
        p[1] = cy + rr(-0.8f, 0.8f) * fh;
        return dist(p[0], p[1], cx, cy) > 140;
    }

    /** Near misses: brave dancers earn style, and ten of those mend a heart. */
    final float[] graze = new float[4], style = new float[4];

    protected void update(float dt) {
        goods(dt, x, y, 22);
        beat += dt;
        pt -= dt;
        float q0 = clamp((t - 6) / 34, 0, 1);
        fw = aw / 2 * (1 - 0.5f * q0);
        fh = ah / 2 * (1 - 0.3f * q0);
        if (pt <= 0) {
            pat = (pat + 1 + ri(3)) % 5;
            pt = rr(3.2f, 4.6f);
            shot = 0.3f;
            snd(Sfx.BELL);
        }
        shot -= dt;
        spin += dt;
        float v = 175 + t * 5;
        if (shot <= 0 && pat >= 0 && pt > 0.5f) {
            float hard = clamp(t / 32, 0, 1);
            if (pat == 0) {
                shot = 0.13f - hard * 0.03f;
                for (int k = 0; k < 3; k++) fire(spin * 1.9f + k * 2.094f, v, 0);
            } else if (pat == 1) {
                shot = 0.95f - hard * 0.4f;
                int gap = ri(16);
                for (int k = 0; k < 16; k++) if (k != gap && k != (gap + 1) % 16) fire(k * 0.3927f + spin, v * 0.85f, 1);
                snd(Sfx.DRUM);
            } else if (pat == 2) {
                shot = 0.44f - hard * 0.12f;
                int j = ri(n);
                while (out[j]) j = (j + 1) % n;
                for (int k = -2; k <= 2; k++) fire(ang(x[j] - cx, y[j] - cy) + k * 0.2f, v * 1.25f, 2);
            } else if (pat == 3) {
                shot = 0.1f;
                fire(sin(spin * 1.4f) * 3 + spin, v * 0.9f, 3);
                fire(sin(spin * 1.4f) * 3 + spin + 3.14f, v * 0.9f, 3);
            } else {
                shot = 0.6f - hard * 0.15f;
                for (int k = 0; k < 8; k++) fire(k * 0.7854f + spin * 0.7f, v * 0.75f, 4);
            }
            if (pat != 1) snd(Sfx.TICK);
        }
        for (int k = 0; k < M; k++) if (on[k]) {
            if (bc[k] == 4) {
                float a = ang(bvx[k], bvy[k]) + 0.65f * dt, q = dist(0, 0, bvx[k], bvy[k]);
                bvx[k] = cos(a) * q;
                bvy[k] = sin(a) * q;
            }
            bx[k] += bvx[k] * dt;
            by[k] += bvy[k] * dt;
            if (bx[k] < ax || bx[k] > ax + aw || by[k] < ay || by[k] > ay + ah) on[k] = false;
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            safe[i] -= dt;
            x[i] = clamp(x[i] + sx[i] * 235 * pace(i) * dt, cx - fw + 22, cx + fw - 22);
            y[i] = clamp(y[i] + sy[i] * 235 * pace(i) * dt, cy - fh + 22, cy + fh - 22);
            float d = dist(x[i], y[i], cx, cy);
            if (d < 92 && d > 0.1f) {
                x[i] = cx + (x[i] - cx) / d * 92;
                y[i] = cy + (y[i] - cy) / d * 92;
            }
            graze[i] -= dt;
            if (safe[i] > 0) continue;
            for (int k = 0; k < M && graze[i] <= 0; k++) if (on[k]) {
                float g = dist(bx[k], by[k], x[i], y[i]);
                if (g < 50 && g > 30) {
                    graze[i] = 0.35f;
                    style[i]++;
                    fx.puff(x[i], y[i] - 20, 0xCCFFF3B0);
                    if (style[i] >= 10) {
                        style[i] = 0;
                        lives[i] = Math.min(4, lives[i] + 1);
                        fx.say(x[i], y[i] - 48, "WHAT STYLE!", 28, GOLD);
                        fx.stars(x[i], y[i], 0xFFFF7F92, 8);
                        snd(Sfx.POWER);
                    }
                }
            }
            for (int k = 0; k < M; k++) if (on[k] && dist(bx[k], by[k], x[i], y[i]) < 28) {
                on[k] = false;
                safe[i] = 1.5f;
                style[i] = 0;
                hurt(i, x[i], y[i]);
                break;
            }
        }
    }

    private static final int[] pc = {0xFFFF5FA2, 0xFF5FD4FF, 0xFFFFD23F, 0xFF8CFF8A, 0xFFC68BFF};

    protected void scenery(Canvas c) {
        super.scenery(c);
        box(c, ax - 6, ay - 6, ax + aw + 6, ay + ah + 8, 16, 0xFF0C0620);
        floor(c, 0, 0, false);
    }

    /** All tiles dark, or only the ones that are lit on this beat. */
    private void floor(Canvas c, int k0, float pulse, boolean lights) {
        int q = 0;
        for (float gy = ay; gy < ay + ah - 10; gy += 92, q++) {
            int p = 0;
            for (float gx = ax; gx < ax + aw - 10; gx += 92, p++) {
                if (lights && (p * 7 + q * 5 + k0 * 3) % 11 >= 4) continue;
                int col = lights ? mix(pc[(p + q + k0) % 5], 0xFF241A4D, 0.55f - pulse * 0.25f) : 0xFF2C2058;
                float r = Math.min(gx + 89, ax + aw), b = Math.min(gy + 89, ay + ah);
                gbox(c, gx + 3, gy + 3, r, b, 9, light(col, 0.16f), shade(col, 0.2f));
                box(c, gx + 12, gy + 7, r - 9, gy + 11, 2, lights ? 0x66FFFFFF : 0x22FFFFFF);
            }
        }
    }

    public void draw(Canvas c) {
        float pulse = Math.max(0, 1 - beat * 2.2f % 1 * 2);
        int k0 = (int) (beat * 2.2f);
        floor(c, k0, pulse, true);
        // the lights go out from the walls inward
        rect(c, ax - 6, ay - 6, cx - fw, ay + ah + 8, 0xE00C0620);
        rect(c, cx + fw, ay - 6, ax + aw + 6, ay + ah + 8, 0xE00C0620);
        rect(c, cx - fw, ay - 6, cx + fw, cy - fh, 0xE00C0620);
        rect(c, cx - fw, cy + fh, cx + fw, ay + ah + 8, 0xE00C0620);
        frame(c, cx - fw, cy - fh, cx + fw, cy + fh, 12, 12, alpha(pc[k0 % 5], 0.4f));
        frame(c, cx - fw, cy - fh, cx + fw, cy + fh, 12, 5, light(pc[k0 % 5], 0.4f));
        for (int k = 0; k < 5; k++) {
            float a = time * 0.9f + k * 1.2566f;
            glow(c, cx + cos(a) * fw * 0.8f, cy + sin(a * 1.3f) * fh * 0.8f, 110, alpha(pc[k], 0.35f));
        }
        drawGoods(c);
        float bop = Math.abs(sin(beat * 6.9f)) * 8;
        shadow(c, cx, cy + 58, 90);
        for (int k = 0; k < 8; k++) {
            float a = k * 0.7854f + sin(time * 2) * 0.2f;
            for (int s = 5; s >= 1; s--) {
                float w = a + sin(time * 4 + s * 0.6f) * 0.2f;
                dot(c, cx + cos(w) * (40 + s * 14), cy + sin(w) * (40 + s * 13), 18 - s * 2, s % 2 == 0 ? 0xFFFF8FC4 : 0xFFE8559C);
            }
        }
        dot(c, cx, cy - bop, 62, 0xFFFF6FB0);
        obox(c, cx - 48, cy - 24 - bop, cx - 5, cy + 6 - bop, 9, 0xFF2A1D54);
        obox(c, cx + 5, cy - 24 - bop, cx + 48, cy + 6 - bop, 9, 0xFF2A1D54);
        line(c, cx - 8, cy - 15 - bop, cx + 8, cy - 15 - bop, 6, 0xFF2A1D54);
        line(c, cx - 38, cy - 15 - bop, cx - 25, cy - 3 - bop, 5, 0xAAFFFFFF);
        line(c, cx + 15, cy - 15 - bop, cx + 28, cy - 3 - bop, 5, 0xAAFFFFFF);
        arc(c, cx, cy + 14 - bop, 17, 15, 150, 6, INK);
        for (int s = -1; s <= 1; s += 2) obox(c, cx + s * 66 - 11, cy - 26 - bop, cx + s * 66 + 11, cy + 16 - bop, 8, 0xFF5FD4FF);
        arc(c, cx, cy - 6 - bop, 66, 200, 140, 8, 0xFF2A1D54);
        for (int k = 0; k < M; k++) if (on[k]) {
            glow(c, bx[k], by[k], 27, alpha(pc[bc[k]], 0.7f));
            circ(c, bx[k], by[k], 12, pc[bc[k]]);
            circ(c, bx[k], by[k], 7.5f, light(pc[bc[k]], 0.65f));
        }
        for (int i = 0; i < n; i++) {
            if (out[i] || safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) continue;
            float up = Math.abs(sin(beat * 6.9f + i)) * 7;
            shadow(c, x[i], y[i] + 23, 25);
            critter(c, i, x[i], y[i] - up, 25, sx[i], sy[i], safe[i] > 0 ? DIZZY : style[i] > 5 ? HAPPY : CALM, 1 + (up < 2 ? 0.08f : 0), 1 - (up < 2 ? 0.08f : 0), sin(beat * 6.9f + i) * 9);
            if (style[i] > 0) arc(c, x[i], y[i], 34, -90, 36 * style[i], 4, GOLD);
            aura(c, i, x[i], y[i], 25);
        }
    }
}
