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
        hearts(3);
        limit = 55;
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

    protected void update(float dt) {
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
            x[i] = clamp(x[i] + sx[i] * 235 * dt, cx - fw + 22, cx + fw - 22);
            y[i] = clamp(y[i] + sy[i] * 235 * dt, cy - fh + 22, cy + fh - 22);
            float d = dist(x[i], y[i], cx, cy);
            if (d < 92 && d > 0.1f) {
                x[i] = cx + (x[i] - cx) / d * 92;
                y[i] = cy + (y[i] - cy) / d * 92;
            }
            if (safe[i] > 0) continue;
            for (int k = 0; k < M; k++) if (on[k] && dist(bx[k], by[k], x[i], y[i]) < 28) {
                on[k] = false;
                safe[i] = 1.5f;
                hurt(i, x[i], y[i]);
                break;
            }
        }
    }

    public void draw(Canvas c) {
        int[] pc = {0xFFFF5FA2, 0xFF5FD4FF, 0xFFFFD23F, 0xFF8CFF8A, 0xFFC68BFF};
        bg(c, W, H, 0xFF150F33);
        float cell = 92;
        int k0 = (int) (beat * 2.2f), q = 0;
        for (float gy = ay; gy < ay + ah - 10; gy += cell) {
            int p = 0;
            for (float gx = ax; gx < ax + aw - 10; gx += cell, p++) {
                int col = (p * 7 + q * 5 + k0 * 3) % 11 < 3 ? mix(pc[(p + q + k0) % 5], 0xFF241A4D, 0.72f) : 0xFF241A4D;
                box(c, gx + 3, gy + 3, Math.min(gx + cell - 3, ax + aw), Math.min(gy + cell - 3, ay + ah), 10, col);
            }
            q++;
        }
        // the lights go out from the walls inward
        rect(c, ax - 4, ay - 4, cx - fw, ay + ah + 4, 0xD0150F33);
        rect(c, cx + fw, ay - 4, ax + aw + 4, ay + ah + 4, 0xD0150F33);
        rect(c, cx - fw, ay - 4, cx + fw, cy - fh, 0xD0150F33);
        rect(c, cx - fw, cy + fh, cx + fw, ay + ah + 4, 0xD0150F33);
        frame(c, cx - fw, cy - fh, cx + fw, cy + fh, 12, 6, pc[k0 % 5]);
        for (int k = 0; k < 8; k++) {
            float a = k * 0.7854f + sin(time * 2) * 0.2f;
            for (int s = 1; s < 5; s++) circ(c, cx + cos(a + sin(time * 4 + s * 0.6f) * 0.2f) * (42 + s * 13), cy + sin(a + sin(time * 4 + s * 0.6f) * 0.2f) * (42 + s * 13), 17 - s * 2, INK);
            for (int s = 1; s < 5; s++) circ(c, cx + cos(a + sin(time * 4 + s * 0.6f) * 0.2f) * (42 + s * 13), cy + sin(a + sin(time * 4 + s * 0.6f) * 0.2f) * (42 + s * 13), 14 - s * 2, 0xFFE0559A);
        }
        float bop = Math.abs(sin(beat * 6.9f)) * 5;
        dot(c, cx, cy - bop, 56, 0xFFFF74B1);
        obox(c, cx - 40, cy - 20 - bop, cx - 4, cy + 4 - bop, 8, 0xFF241A4D);
        obox(c, cx + 4, cy - 20 - bop, cx + 40, cy + 4 - bop, 8, 0xFF241A4D);
        line(c, cx - 30, cy - 14 - bop, cx - 20, cy - 4 - bop, 4, WHITE);
        line(c, cx + 14, cy - 14 - bop, cx + 24, cy - 4 - bop, 4, WHITE);
        arc(c, cx, cy + 14 - bop, 14, 20, 140, 5, INK);
        for (int k = 0; k < M; k++) if (on[k]) {
            circ(c, bx[k], by[k], 13, INK);
            circ(c, bx[k], by[k], 10, pc[bc[k]]);
            circ(c, bx[k] - 3, by[k] - 3, 3, WHITE);
        }
        for (int i = 0; i < n; i++) {
            if (out[i] || safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) continue;
            critter(c, i, x[i], y[i] - Math.abs(sin(beat * 6.9f + i)) * 5, 23, sx[i], sy[i], safe[i] > 0 ? DIZZY : CALM);
        }
    }
}
