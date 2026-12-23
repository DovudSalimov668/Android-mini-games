package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Drag to aim, lift to slide a penguin. Only where they stop counts, so shove politely. Your last one is golden: double. */
public class PenguinCurling extends MiniGame {
    static final int M = 20, EACH = 5;
    final float[] qx = new float[M], qy = new float[M], qvx = new float[M], qvy = new float[M], rot = new float[M];
    final int[] own = new int[M], left = {EACH, EACH, EACH, EACH};
    final boolean[] on = new boolean[M];
    final float[] cool = new float[4], idle = new float[4];
    final boolean[] gold = new boolean[M];
    float calm;
    int used;

    protected void init() {
        theme = Scene.SNOW;
        limit = 46;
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
        gold[k] = left[i] == 0;
        cool[i] = 1;
        snd(Sfx.SLIDE);
        if (gold[k]) snd(Sfx.BELL);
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
                if (s == 0 && v > 260 && chance(0.4f)) fx.puff(qx[k], qy[k] + 20, 0xCCFFFFFF);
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
                        if (rel < -60) {
                            snd(rel < -260 ? Sfx.HIT : Sfx.LAND);
                            fx.burst((qx[k] + qx[j]) / 2, (qy[k] + qy[j]) / 2, WHITE, 5, 200);
                            if (rel < -260) fx.punch = Math.max(fx.punch, 0.4f);
                        }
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
        return (d < 52 ? 5 : d < 124 ? 3 : d < 208 ? 1 : 0) * (gold[k] ? 2 : 1);
    }

    void penguin(Canvas c, float x, float y, int i, float tilt, boolean au) {
        shadow(c, x, y + 24, 29);
        if (au) glow(c, x, y, 62, 0xAAFFE27A);
        c.save();
        c.rotate(tilt, x, y);
        int body = au ? 0xFFE8A92E : 0xFF4A4470;
        for (int s = -1; s <= 1; s += 2) {
            oval(c, x + s * 11, y + 24, 10, 6, edge(0xFFFF9A3C));
            oval(c, x + s * 11, y + 24, 7.5f, 4, 0xFFFF9A3C);
            oval(c, x + s * 24, y + 6, 8, 16, edge(body));
            oval(c, x + s * 24, y + 6, 5.5f, 13, body);
        }
        dot(c, x, y, 25, body);
        oval(c, x, y + 7, 17, 17, WHITE);
        for (int s = -1; s <= 1; s += 2) {
            circ(c, x + s * 8, y - 7, 7, WHITE);
            circ(c, x + s * 7, y - 6, 3.4f, INK);
            circ(c, x + s * 7 - 1.2f, y - 7.4f, 1.3f, WHITE);
        }
        poly(c, 0xFFFF9A3C, x - 7, y - 3, x + 7, y - 3, x, y + 7);
        obox(c, x - 20, y + 9, x + 20, y + 18, 4, COL[i]);
        obox(c, x + 8, y + 13, x + 16, y + 30, 3, COL[i]);
        c.restore();
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        Scene.floor(c, Scene.ICE, ax, ay, ax + aw, ay + ah - 4, 30, 14, 3);
        glow(c, cx, cy, 300, 0x66FFFFFF);
        int[] cc = {0xFF5FA8E8, 0xFFFFFFFF, 0xFFFF6F7D};
        float[] rr = {208, 124, 52};
        for (int k = 0; k < 3; k++) {
            circ(c, cx, cy, rr[k] + 4, shade(cc[k], 0.24f));
            circ(c, cx, cy, rr[k], cc[k]);
        }
        ring(c, cx, cy, 166, 3, 0x55FFFFFF);
        text(c, "5", cx, cy, 44, 0x88FFFFFF);
        text(c, "3", cx, cy + 88, 36, 0x88407AA8);
        text(c, "1", cx, cy + 166, 36, 0xAAFFFFFF);
        for (int k = 0; k < 9; k++) line(c, ax + 80 + k * aw / 9, ay + 60 + k * 137 % (ah - 120), ax + 150 + k * aw / 9, ay + 40 + k * 137 % (ah - 120), 4, 0x55FFFFFF);
        for (int i = 0; i < n; i++) {
            circ(c, hx(i), hy(i), 50, alpha(COL[i], 0.35f));
            ring(c, hx(i), hy(i), 46, 7, COL[i]);
        }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            if (left[i] > 0 && cool[i] < 0.5f) {
                float l = dist(0, 0, sx[i], sy[i]);
                if (held[i] && l > 0.2f) {
                    float a = ang(sx[i], sy[i]);
                    for (int q = 1; q < 9; q++) if (q / 8f <= l) dot(c, hx(i) + cos(a) * (34 + q * 24), hy(i) + sin(a) * (34 + q * 24), 7, COL[i]);
                    arrow(c, hx(i) + cos(a) * (60 + l * 192), hy(i) + sin(a) * (60 + l * 192), 27, a, INK);
                    arrow(c, hx(i) + cos(a) * (60 + l * 192), hy(i) + sin(a) * (60 + l * 192), 18, a, COL[i]);
                }
                penguin(c, hx(i), hy(i) + sin(time * 5 + i) * 2, i, sin(time * 3 + i) * 5, left[i] == 1);
            }
            for (int q = 0; q < left[i]; q++) dot(c, hx(i) - 36 + q * 18, hy(i) + 62, 6, q == 0 ? GOLD : COL[i]);
        }
        for (int k = 0; k < used; k++) if (on[k]) {
            penguin(c, qx[k], qy[k], own[k], sin(rot[k] * 0.05f) * 14, gold[k]);
            if (pts(k) > 0 && Math.abs(qvx[k]) + Math.abs(qvy[k]) < 40) otext(c, "+" + pts(k), qx[k], qy[k] - 42, 26, gold[k] ? GOLD : LIGHT[own[k]]);
        }
    }
}
