package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hop from log to log across the river, then straight back to the start for more. */
public class LilyLeap extends MiniGame {
    static final int COLS = 7;
    final float[] off = new float[COLS], sp = new float[COLS], len = new float[COLS];
    final int[] col = new int[4];
    final float[] y = new float[4], hop = new float[4], wet = new float[4], from = new float[4];
    float gap, span;
    final boolean[] croc = new boolean[COLS];
    final float[] stay = new float[4], jolt = new float[4];
    static final int F = 3;
    final float[] fcol = new float[F], fyy = new float[F];

    void fly(int k) {
        fcol[k] = 1 + ri(COLS);
        fyy[k] = ay + rr(0.1f, 0.9f) * ah;
    }

    protected void init() {
        rushes = true;
        limit = 44;
        gap = aw / (COLS + 1.2f);
        span = ah / 2;
        for (int k = 0; k < COLS; k++) {
            off[k] = rr(0, span);
            sp[k] = (k % 2 == 0 ? 1 : -1) * rr(65, 135);
            len[k] = rr(100, 142);
            // Some logs are not logs at all.
            croc[k] = k == 2 || k == 5;
        }
        for (int k = 0; k < F; k++) fly(k);
        for (int i = 0; i < n; i++) home(i);
    }

    void home(int i) {
        col[i] = 0;
        hop[i] = -1;
        y[i] = spawnY(i, i > 1 ? 0.3f : 0.75f);
    }

    /** Column 0 is the start bank, 4 the island, 8 the far bank. */
    boolean dry(int k, float yy, float ahead, float margin) {
        if (k == 0 || k == 4 || k > COLS) return true;
        float o = (yy - ay - (off[k - 1] + sp[k - 1] * ahead)) % span;
        if (o < 0) o += span;
        return o > margin && o < len[k - 1] - margin;
    }

    protected void press(int i) {
        if (hop[i] >= 0 || wet[i] > 0) return;
        hop[i] = 0;
        snd(Sfx.JUMP);
    }

    protected void bot(int i, float dt) {
        if (hop[i] >= 0 || wet[i] > 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        if (dry(col[i] + 1, y[i], 0.2f, 10 + sk[i] * 14) || chance((1 - sk[i]) * 0.012f) || stay[i] > 1.1f && chance(sk[i] * 0.2f)) {
            botTap(i);
            bt[i] = rr(0.2f, 0.75f - sk[i] * 0.4f);
        }
    }

    protected void update(float dt) {
        for (int k = 0; k < COLS; k++) off[k] = (off[k] + sp[k] * dt) % span;
        for (int i = 0; i < n; i++) jolt[i] = Math.max(0, jolt[i] - dt * 5);
        for (int i = 0; i < n; i++) {
            if (wet[i] > 0) {
                wet[i] -= dt;
                if (wet[i] <= 0) home(i);
                continue;
            }
            if (hop[i] >= 0) {
                hop[i] += dt / 0.2f;
                if (hop[i] >= 1) {
                    hop[i] = -1;
                    col[i]++;
                    stay[i] = 0;
                    jolt[i] = 1;
                    for (int k = 0; k < F; k++) if (fcol[k] == col[i] && Math.abs(fyy[k] - y[i]) < 46) {
                        gain(i, 1, xx(col[i]), y[i] - 50);
                        snd(Sfx.CHOMP);
                        fly(k);
                    }
                    if (col[i] > COLS) {
                        gain(i, 2, ax + aw - 60, y[i] - 40);
                        fx.burst(ax + aw - 40, y[i], COL[i], 16, 300);
                        home(i);
                    } else if (!dry(col[i], y[i], 0, -9)) {
                        wet[i] = 0.9f;
                        snd(Sfx.SPLASH);
                        fx.burst(xx(col[i]), y[i], WHITE, 14, 280);
                        // The island is a checkpoint.
                        if (col[i] > 4) { col[i] = 4; wet[i] = -1; hop[i] = -1; fx.say(xx(4), y[i] - 40, "SAVED", 24, WHITE); }
                    } else snd(Sfx.LAND);
                }
            } else if (col[i] > 0 && col[i] != 4) {
                stay[i] += dt;
                if (croc[col[i] - 1] && stay[i] > 1.5f) {
                    // Nobody rides a crocodile for long.
                    snd(Sfx.CHOMP);
                    fx.splash(xx(col[i]), y[i], 0xFFBFEFFF, 16);
                    fx.say(xx(col[i]), y[i] - 50, "CHOMP!", 28, 0xFFFF8080);
                    if (col[i] > 4) col[i] = 4;
                    else wet[i] = 0.9f;
                    stay[i] = 0;
                    continue;
                }
                y[i] += sp[col[i] - 1] * dt;
                if (y[i] < ay + 12) y[i] += ah - 24;
                if (y[i] > ay + ah - 12) y[i] -= ah - 24;
            }
        }
    }

    public float rankValue(int i) {
        return score[i] * 100 + col[i];
    }

    float xx(int k) {
        return ax + gap * (k + 0.6f);
    }

    protected void scenery(Canvas c) {
        Scene.paint(c, Scene.SEA, W, H, 21);
        float e1 = xx(0) + gap * 0.42f, i0 = xx(4) - gap * 0.4f, i1 = xx(4) + gap * 0.4f, e2 = xx(8) - gap * 0.5f;
        java.util.Random r = new java.util.Random(6);
        for (int k = 0; k < 3; k++) {
            float l = k == 0 ? -60 : k == 1 ? i0 : e2, q = k == 0 ? e1 : k == 1 ? i1 : W + 60;
            int col = k == 1 ? 0xFFEFCF8E : 0xFF8AD467;
            box(c, l - 7, -60, q + 7, H + 60, 30, 0x55FFFFFF);
            box(c, l + 8, -60, q + 12, H + 60, 30, 0x44082A4A);
            gbox(c, l, -60, q, H + 60, 28, light(col, 0.12f), shade(col, 0.12f));
            Scene.skin(c, k == 1 ? Scene.SAND : Scene.GRASS, l, -60, q, H + 60, 28);
            for (int s = 0; s < 34; s++) {
                float x = l + 24 + r.nextFloat() * Math.max(10, q - l - 48), y = 40 + r.nextFloat() * (H - 80);
                if (k == 1) circ(c, x, y, 3, 0x66A8743A);
                else if (s % 3 == 0) Scene.flower(c, x, y, 1, s % 2 == 0 ? WHITE : 0xFFFF9BD2);
                else for (int g = -1; g <= 1; g++) line(c, x, y, x + g * 5, y - 12, 3, 0xFF6AB84F);
            }
        }
        Scene.tree(c, 44, 330, 0.9f, 0xFF4FA850);
        Scene.tree(c, W - 40, 390, 0.95f, 0xFF4FA850);
        Scene.bush(c, 60, 470, 0.8f, 0xFF57B257);
        Scene.bush(c, W - 66, 220, 0.8f, 0xFF57B257);
    }

    public void draw(Canvas c) {
        c.save();
        c.clipRect(ax, 0, ax + aw, H);
        for (int k = 1; k <= COLS; k++) {
            if (k == 4) continue;
            float x = xx(k), w = gap * 0.34f, d = Math.signum(sp[k - 1]);
            for (int q = -1; q < 3; q++) {
                float yy = ay + off[k - 1] + q * span, ye = yy + len[k - 1];
                box(c, x - w + 6, yy + 8, x + w + 8, ye + 12, 22, 0x44062A4A);
                arc(c, x, d > 0 ? yy : ye, w * 1.05f, d > 0 ? 200 : 20, 140, 4, 0x88FFFFFF);
                if (croc[k - 1]) {
                    obox(c, x - w * 0.8f, yy, x + w * 0.8f, ye, 24, 0xFF5BA858);
                    for (float z = yy + 20; z < ye - 14; z += 20) poly(c, 0xFF3F7F42, x - 9, z + 12, x, z - 4, x + 9, z + 12);
                    float hy = d > 0 ? ye - 16 : yy + 16;
                    for (int s = -1; s <= 1; s += 2) {
                        dot(c, x + s * 17, hy, 9, 0xFFEFFFB0);
                        circ(c, x + s * 17, hy + d * 2, 4, INK);
                    }
                } else if (k % 2 == 0) {
                    float my = (yy + ye) / 2, ry = len[k - 1] / 2;
                    oval(c, x, my, w * 1.04f + 3, ry + 3, edge(0xFF45B868));
                    oval(c, x, my, w * 1.04f, ry, 0xFF45B868);
                    oval(c, x - 4, my - 6, w * 0.8f, ry * 0.8f, 0xFF63CF82);
                    for (int s = 0; s < 6; s++) line(c, x, my, x + cos(s * 1.047f) * w * 0.8f, my + sin(s * 1.047f) * ry * 0.8f, 3, 0x553A9A56);
                    if (q % 2 == 0) for (int s = 0; s < 6; s++) dot(c, x + w * 0.55f + cos(s * 1.047f) * 8, yy + 26 + sin(s * 1.047f) * 8, 6, 0xFFFF9BD2);
                } else {
                    obox(c, x - w, yy, x + w, ye, 17, 0xFFB57A46);
                    for (int s = -1; s <= 1; s++) line(c, x + s * w * 0.5f, yy + 16 + s * 6, x + s * w * 0.5f, ye - 20 + s * 5, 4, 0xFF8A5930);
                    oval(c, x, yy + 9, w * 0.7f, 7, 0xFFE0B27A);
                    oval(c, x, yy + 9, w * 0.4f, 4, 0xFFB57A46);
                }
            }
        }
        c.restore();
        for (int k = 0; k < F; k++) {
            float x = xx((int) fcol[k]) + sin(time * 5 + k) * 9, y0 = fyy[k] - 16 + cos(time * 6 + k) * 7, f = Math.abs(sin(time * 30)) * 6;
            shadow(c, x, fyy[k] + 12, 12);
            glow(c, x, y0, 30, 0x99FFF6A0);
            oval(c, x - 8, y0 - 7, 8, 3 + f, 0xCCFFFFFF);
            oval(c, x + 8, y0 - 7, 8, 3 + f, 0xCCFFFFFF);
            dot(c, x, y0, 7.5f, 0xFFFFD23F);
        }
        for (int i = 0; i < n; i++) {
            if (wet[i] > 0) {
                for (int k = 0; k < 2; k++) ring(c, xx(col[i]), y[i], 20 + (0.9f - wet[i]) * (44 + k * 30), 5, alpha(WHITE, wet[i] * (1 - k * 0.4f)));
                continue;
            }
            float h = Math.max(0, hop[i]), x = xx(col[i]) + h * gap, z = sin(h * 3.14f) * 44, q = jolt[i] * 0.2f;
            boolean sink = col[i] > 0 && col[i] <= COLS && croc[col[i] - 1] && stay[i] > 0.9f;
            shadow(c, x, y[i] + 24, 27 - z * 0.2f);
            critter(c, i, x + (sink ? rnd.nextFloat() * 5 - 2.5f : 0), y[i] - z, 27, 0.8f, 0, z > 0 ? HAPPY : sink ? SCARED : CALM, 1 + q - z * 0.003f, 1 - q + z * 0.004f, z > 0 ? 10 : 0);
        }
    }
}
