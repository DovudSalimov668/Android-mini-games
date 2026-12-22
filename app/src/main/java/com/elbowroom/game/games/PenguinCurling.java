package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Drag to aim, lift to slide a penguin. Only where they stop counts, so shove politely. */
public class PenguinCurling extends MiniGame {
    static final int M = 16, EACH = 4;
    final float[] qx = new float[M], qy = new float[M], qvx = new float[M], qvy = new float[M], rot = new float[M];
    final int[] own = new int[M], left = {EACH, EACH, EACH, EACH};
    final boolean[] on = new boolean[M];
    final float[] cool = new float[4], idle = new float[4];
    float calm;
    int used;

    protected void init() {
        limit = 45;
    }

    float hx(int i) { return spawnX(i, 0.86f); }

    float hy(int i) { return spawnY(i, 0.74f); }

    protected void release(int i) {
        float l = dist(0, 0, sx[i], sy[i]);
        if (left[i] <= 0 || cool[i] > 0 || l < 0.2f || used >= M) return;
        int k = used++;
        on[k] = true;
        own[k] = i;
        qx[k] = hx(i);
        qy[k] = hy(i);
        qvx[k] = sx[i] * 860;
        qvy[k] = sy[i] * 860;
        left[i]--;
        cool[i] = 1;
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        if (left[i] <= 0 || cool[i] > 0) return;
        if (!held[i]) {
            if (every(i, dt, 0.4f, 1.8f)) {
                btn(i, true);
                float d = dist(hx(i), hy(i), cx, cy);
                // v * (1/friction) is how far a penguin glides
                float p = clamp(d * 1.12f / 860 + err(i, 0.1f), 0.25f, 1), a = ang(cx - hx(i), cy - hy(i)) + err(i, 0.12f);
                stick(i, cos(a) * p, sin(a) * p);
            }
        } else if (heldFor[i] > 0.5f) btn(i, false);
    }

    protected void update(float dt) {
        boolean moving = false;
        int rest = 0;
        for (int i = 0; i < n; i++) {
            cool[i] -= dt;
            rest += left[i];
            idle[i] = held[i] ? 0 : idle[i] + dt;
        }
        for (int s = 0; s < 2; s++) {
            float h = dt / 2, f = (float) Math.exp(-1.05f * h);
            for (int k = 0; k < used; k++) {
                if (!on[k]) continue;
                float v = dist(0, 0, qvx[k], qvy[k]);
                if (v < 9) qvx[k] = qvy[k] = 0;
                else moving = true;
                qvx[k] *= f;
                qvy[k] *= f;
                qx[k] += qvx[k] * h;
                qy[k] += qvy[k] * h;
                rot[k] += qvx[k] * h * 0.4f;
                if (qx[k] < ax + 26 && qvx[k] < 0 || qx[k] > ax + aw - 26 && qvx[k] > 0) { qvx[k] = -qvx[k] * 0.7f; snd(Sfx.TAP); }
                if (qy[k] < ay + 26 && qvy[k] < 0 || qy[k] > ay + ah - 26 && qvy[k] > 0) { qvy[k] = -qvy[k] * 0.7f; snd(Sfx.TAP); }
                for (int j = 0; j < k; j++) {
                    float d = dist(qx[k], qy[k], qx[j], qy[j]);
                    if (!on[j] || d >= 52 || d < 0.1f) continue;
                    float nx = (qx[k] - qx[j]) / d, ny = (qy[k] - qy[j]) / d, o = (52 - d) / 2;
                    qx[k] += nx * o; qy[k] += ny * o; qx[j] -= nx * o; qy[j] -= ny * o;
                    float rel = (qvx[k] - qvx[j]) * nx + (qvy[k] - qvy[j]) * ny;
                    if (rel < 0) {
                        rel *= 0.94f;
                        qvx[k] -= nx * rel; qvy[k] -= ny * rel; qvx[j] += nx * rel; qvy[j] += ny * rel;
                        if (rel < -60) snd(Sfx.BOING);
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) score[i] = 0;
        for (int k = 0; k < used; k++) if (on[k]) score[own[k]] += pts(k);
        calm = moving || rest > 0 ? 0 : calm + dt;
        if (calm > 0.8f) finish();
    }

    int pts(int k) {
        float d = dist(qx[k], qy[k], cx, cy);
        return d < 52 ? 5 : d < 124 ? 3 : d < 208 ? 1 : 0;
    }

    void penguin(Canvas c, float x, float y, int i, float tilt) {
        shadow(c, x, y + 23, 26);
        c.save();
        c.rotate(tilt, x, y);
        dot(c, x, y, 25, 0xFF3B3558);
        oval(c, x, y + 6, 16, 17, WHITE);
        circ(c, x - 8, y - 8, 6, WHITE);
        circ(c, x + 8, y - 8, 6, WHITE);
        circ(c, x - 7, y - 7, 3, INK);
        circ(c, x + 7, y - 7, 3, INK);
        poly(c, 0xFFFF9A3C, x - 6, y - 3, x + 6, y - 3, x, y + 6);
        box(c, x - 19, y + 11, x + 19, y + 19, 4, COL[i]);
        c.restore();
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF3C6FA8);
        obox(c, ax, ay, ax + aw, ay + ah, 24, 0xFFE4F5FF);
        circ(c, cx, cy, 208, 0xFF8CC8F2);
        circ(c, cx, cy, 124, WHITE);
        circ(c, cx, cy, 52, 0xFFFF7A85);
        text(c, "5", cx, cy, 40, 0x55FFFFFF);
        text(c, "3", cx, cy + 88, 34, 0x55407AA8);
        text(c, "1", cx, cy + 166, 34, 0x88FFFFFF);
        for (int i = 0; i < n; i++) {
            circ(c, hx(i), hy(i), 42, LIGHT[i]);
            if (left[i] > 0 && cool[i] < 0.5f) {
                float l = dist(0, 0, sx[i], sy[i]);
                if (held[i] && l > 0.2f) {
                    float a = ang(sx[i], sy[i]);
                    for (int q = 1; q < 9; q++) if (q / 8f <= l) circ(c, hx(i) + cos(a) * (28 + q * 24), hy(i) + sin(a) * (28 + q * 24), 8, COL[i]);
                    arrow(c, hx(i) + cos(a) * (52 + l * 192), hy(i) + sin(a) * (52 + l * 192), 20, a, DARK[i]);
                }
                penguin(c, hx(i), hy(i), i, 0);
            }
            for (int q = 0; q < left[i]; q++) dot(c, hx(i) - 27 + q * 18, hy(i) + 58, 5, COL[i]);
        }
        for (int k = 0; k < used; k++) if (on[k]) {
            penguin(c, qx[k], qy[k], own[k], sin(rot[k] * 0.05f) * 14);
            if (pts(k) > 0 && Math.abs(qvx[k]) + Math.abs(qvy[k]) < 40) otext(c, "+" + pts(k), qx[k], qy[k] - 40, 24, LIGHT[own[k]]);
        }
    }
}
