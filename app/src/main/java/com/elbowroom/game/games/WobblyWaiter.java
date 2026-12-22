package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Keep the tower of plates upright: slide your finger toward the side it is falling to. */
public class WobblyWaiter extends PadGame {
    final float[] th = new float[4], om = new float[4], fx0 = new float[4], base = new float[4], down = new float[4], push = new float[4];

    protected void init() {
        hearts(3);
        limit = 55;
        paper = 0xFFFFE9EC;
        desk = 0xFF8B3A5A;
        for (int i = 0; i < n; i++) reset(i);
    }

    void reset(int i) {
        th[i] = chance(0.5f) ? 0.06f : -0.06f;
        om[i] = 0;
        fx0[i] = base[i] = 0;
        down[i] = 0.7f;
    }

    @Override
    protected void down(int i, float x, float y) { fx0[i] = clamp((x - MX) / 190, -1, 1); }

    @Override
    protected void move(int i, float x, float y) { fx0[i] = clamp((x - MX) / 190, -1, 1); }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.08f + (1 - sk[i]) * 0.24f;
        fx0[i] = clamp(th[i] * 2.6f + om[i] * 0.85f + err(i, 0.75f), -1, 1);
    }

    protected void update(float dt) {
        float hard = 1 + t * 0.045f;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            if (down[i] > 0) {
                down[i] -= dt;
                continue;
            }
            if (chance(dt * 1.1f)) push[i] = (chance(0.5f) ? 1 : -1) * rr(1.2f, 3.4f) * hard;
            push[i] *= (float) Math.exp(-2.5f * dt);
            base[i] += (fx0[i] - base[i]) * Math.min(1, dt * 14);
            om[i] += (th[i] * 5.4f * hard - base[i] * 6.6f + push[i]) * dt;
            om[i] *= (float) Math.exp(-0.75f * dt);
            th[i] += om[i] * dt;
            if (Math.abs(th[i]) > 0.95f) {
                snd(Sfx.CRASH);
                pop(i, MX + sin(th[i]) * 200, 280 - cos(th[i]) * 200, WHITE, 20);
                reset(i);
                hurt(i, worldX(i, MX), worldY(i, MY));
            }
        }
    }

    @Override
    protected int mood(int i) {
        return out[i] ? DIZZY : Math.abs(th[i]) > 0.5f ? SCARED : CALM;
    }

    protected void panel(Canvas c, int i) {
        box(c, L, 300, R, 326, 8, 0xFFE8A0B4);
        for (float k = L + 8; k < R - 10; k += 34) box(c, k, 304, k + 18, 322, 4, 0xFFF4C3CF);
        if (out[i]) {
            otext(c, "CRASHED", MX, MY, 54, WHITE);
            return;
        }
        float bx = MX + base[i] * 150, by = 272, a = th[i], px0 = bx + sin(a) * 118, py0 = by - 24 - cos(a) * 118;
        critter(c, i, bx, by, 30, clamp(a * 2, -1, 1), -1, mood(i));
        line(c, bx, by - 34, px0, py0, 13, INK);
        line(c, bx, by - 34, px0, py0, 7, 0xFFB98A5B);
        for (int k = 0; k < 6; k++) {
            float q = a * (1 + k * 0.1f), x = px0 + sin(q) * (8 + k * 17), y = py0 - cos(q) * (8 + k * 17);
            c.save();
            c.rotate(q * 57.3f, x, y);
            float w = 56 - k * 4;
            obox(c, x - w, y - 6, x + w, y + 5, 6, k % 2 == 0 ? WHITE : LIGHT[i]);
            c.restore();
        }
        float da = Math.abs(a) / 0.95f;
        arrow(c, MX + (a > 0 ? 200 : -200), 46, 26 * da, a > 0 ? 0 : 3.1416f, mix(0xFFFFC93C, 0xFFFF4040, da));
        if (down[i] > 0) text(c, "READY...", MX + 150, 210, 28, INK);
    }
}
