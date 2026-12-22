package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hop over the sweeping lighthouse beam. It speeds up, changes its mind and brings a friend. */
public class LighthouseLeap extends MiniGame {
    final float[] q = new float[4], air = new float[4], safe = new float[4];
    float b1, b2, dir = 1, flipAt = 9, warn;
    float rx, ry;
    static final float JUMP = 0.62f;

    protected void init() {
        hearts(3);
        limit = 60;
        rx = aw * 0.40f;
        ry = ah * 0.36f;
        for (int i = 0; i < n; i++) {
            q[i] = ang((i == 0 || i == 3 ? -1 : 1) * 0.75f, (i == 0 || i == 2 ? 1 : -1) * 0.7f);
            air[i] = -1;
        }
        b1 = 0.1f;
        b2 = 0.1f + 3.14f;
    }

    float speed() {
        return 1.6f + t * 0.1f;
    }

    protected void press(int i) {
        if (air[i] < 0) {
            air[i] = 0;
            snd(Sfx.BOING);
        }
    }

    protected void bot(int i, float dt) {
        if (air[i] >= 0 || warn > 0.15f) return;
        float d = adiff(q[i], b1) * dir;
        if (d < 0) d += 6.283f;
        if (t > 14) {
            float e = adiff(q[i], b2) * dir;
            if (e < 0) e += 6.283f;
            d = Math.min(d, e);
        }
        if (bt[i] > 1) bt[i] = JUMP * 0.42f + err(i, 0.24f);
        if (d / speed() < bt[i]) {
            btn(i, true);
            btn(i, false);
            bt[i] = 9;
        }
    }

    protected void update(float dt) {
        if (warn > 0) {
            warn -= dt;
            if (warn <= 0) dir = -dir;
        } else {
            float o1 = b1, o2 = b2, s = speed() * dir * dt;
            b1 += s;
            b2 += s;
            for (int i = 0; i < n; i++) {
                if (out[i]) continue;
                boolean hit = cross(o1, b1, q[i]) || t > 14 && cross(o2, b2, q[i]);
                if (hit && safe[i] <= 0) {
                    float z = air[i] < 0 ? 0 : sin(air[i] / JUMP * 3.14f);
                    if (z < 0.42f) {
                        safe[i] = 0.9f;
                        snd(Sfx.BUZZ);
                        hurt(i, px(i), py(i));
                    } else fx.puff(px(i), py(i), WHITE);
                }
            }
            if (t > flipAt) {
                flipAt = t + rr(4, 8);
                warn = 0.7f;
                snd(Sfx.TICK);
            }
        }
        for (int i = 0; i < n; i++) {
            safe[i] -= dt;
            if (air[i] >= 0) {
                air[i] += dt;
                if (air[i] > JUMP) air[i] = -1;
            }
        }
    }

    boolean cross(float from, float to, float at) {
        float u = adiff(from, at), v = adiff(to, at);
        return Math.abs(u) < 1 && (u <= 0 && v > 0 || u >= 0 && v < 0);
    }

    float px(int i) { return cx + cos(q[i]) * rx; }

    float py(int i) { return cy + sin(q[i]) * ry; }

    void beam(Canvas c, float a) {
        float l = Math.max(W, H);
        int col = warn > 0 && (int) (warn * 12) % 2 == 0 ? 0xEEFF5D73 : 0xDDFFE98A;
        line(c, cx, cy, cx + cos(a) * l, cy + sin(a) * l, 74, alpha(col, 0.25f));
        line(c, cx, cy, cx + cos(a) * l, cy + sin(a) * l, 36, col);
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF1C2452);
        for (int k = 0; k < 40; k++) circ(c, k * 397 % W, k * 233 % H, 2 + k % 3, 0x55FFFFFF);
        oval(c, cx, cy, rx + 110, ry + 90, 0xFF2C3A7D);
        oval(c, cx, cy, rx + 80, ry + 64, 0xFF3E4FA3);
        for (int i = 0; i < n; i++) {
            oval(c, px(i), py(i) + 34, 54, 24, INK);
            oval(c, px(i), py(i) + 28, 50, 21, LIGHT[i]);
        }
        beam(c, b1);
        if (t > 14) beam(c, b2);
        circ(c, cx, cy + 14, 62, INK);
        dot(c, cx, cy, 56, 0xFFFF5D73);
        circ(c, cx, cy, 40, WHITE);
        circ(c, cx, cy, 25, 0xFFFFE98A);
        if (warn > 0) otext(c, "!", cx, cy - 4, 60, 0xFFFF5D73);
        for (int i = 0; i < n; i++) {
            if (out[i]) {
                critter(c, i, px(i), py(i) + 14, 24, 0, 0, DIZZY);
                continue;
            }
            float z = air[i] < 0 ? 0 : sin(air[i] / JUMP * 3.14f);
            shadow(c, px(i), py(i) + 28, 30 - z * 10);
            if (safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) continue;
            critter(c, i, px(i), py(i) - z * 62, 32 + z * 6, 0, z > 0 ? 0.6f : 0, z > 0.2f ? HAPPY : safe[i] > 0 ? SCARED : CALM);
        }
    }
}
