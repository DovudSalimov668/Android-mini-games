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

    protected void init() {
        limit = 42;
        gap = aw / (COLS + 1.2f);
        span = ah / 2;
        for (int k = 0; k < COLS; k++) {
            off[k] = rr(0, span);
            sp[k] = (k % 2 == 0 ? 1 : -1) * rr(65, 135);
            len[k] = rr(100, 142);
        }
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
        snd(Sfx.BOING);
    }

    protected void bot(int i, float dt) {
        if (hop[i] >= 0 || wet[i] > 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        if (dry(col[i] + 1, y[i], 0.2f, 10 + sk[i] * 14) || chance((1 - sk[i]) * 0.012f)) {
            botTap(i);
            bt[i] = rr(0.2f, 0.75f - sk[i] * 0.4f);
        }
    }

    protected void update(float dt) {
        for (int k = 0; k < COLS; k++) off[k] = (off[k] + sp[k] * dt) % span;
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
                    if (col[i] > COLS) {
                        gain(i, 1, ax + aw - 40, y[i] - 40);
                        fx.burst(ax + aw - 40, y[i], COL[i], 16, 300);
                        home(i);
                    } else if (!dry(col[i], y[i], 0, -9)) {
                        wet[i] = 0.9f;
                        snd(Sfx.SPLASH);
                        fx.burst(xx(col[i]), y[i], WHITE, 14, 280);
                        // The island is a checkpoint.
                        if (col[i] > 4) { col[i] = 4; wet[i] = -1; hop[i] = -1; fx.say(xx(4), y[i] - 40, "SAVED", 24, WHITE); }
                    } else snd(Sfx.TAP);
                }
            } else if (col[i] > 0 && col[i] != 4) {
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

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF3AA7D8);
        for (int k = 0; k < 30; k++) arc(c, ax + k * 173 % aw, (k * 97 + time * 20) % H, 22, 200, 140, 5, 0x44FFFFFF);
        box(c, -80, -80, xx(0) + gap * 0.42f, H + 80, 30, 0xFF7CCB5A);
        box(c, xx(4) - gap * 0.4f, -80, xx(4) + gap * 0.4f, H + 80, 30, 0xFFEBD28C);
        box(c, xx(8) - gap * 0.5f, -80, W + 80, H + 80, 30, 0xFF7CCB5A);
        c.save();
        c.clipRect(ax, ay, ax + aw, ay + ah);
        for (int k = 1; k <= COLS; k++) {
            if (k == 4) continue;
            for (int q = -1; q < 3; q++) {
                float yy = ay + off[k - 1] + q * span, x = xx(k), w = gap * 0.34f;
                if (k % 2 == 0) {
                    obox(c, x - w, yy, x + w, yy + len[k - 1], 26, 0xFF3FAE62);
                    line(c, x, yy + 16, x, yy + len[k - 1] - 16, 5, 0xFF2F8F4E);
                } else {
                    obox(c, x - w, yy, x + w, yy + len[k - 1], 16, 0xFFA9713F);
                    line(c, x - w * 0.4f, yy + 14, x - w * 0.4f, yy + len[k - 1] - 14, 5, 0xFF8A5930);
                    line(c, x + w * 0.4f, yy + 24, x + w * 0.4f, yy + len[k - 1] - 20, 5, 0xFF8A5930);
                }
            }
        }
        c.restore();
        for (int i = 0; i < n; i++) {
            if (wet[i] > 0) {
                ring(c, xx(col[i]), y[i], 20 + (0.9f - wet[i]) * 40, 5, alpha(WHITE, wet[i]));
                continue;
            }
            float h = Math.max(0, hop[i]);
            float x = xx(col[i]) + h * gap, z = sin(h * 3.14f) * 34;
            shadow(c, x, y[i] + 22, 24);
            critter(c, i, x, y[i] - z, 26 + z * 0.12f, 0.8f, 0, z > 0 ? HAPPY : CALM);
        }
    }
}
