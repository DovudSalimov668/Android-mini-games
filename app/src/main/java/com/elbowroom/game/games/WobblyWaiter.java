package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Keep the tower of plates upright: slide toward the side it is falling to. The tower keeps growing. */
public class WobblyWaiter extends PadGame {
    final float[] th = new float[4], om = new float[4], fx0 = new float[4], base = new float[4], down = new float[4], push = new float[4];

    /** Counts down while a gust is on its way. */
    final float[] gust = new float[4];
    int plates = 5;

    protected void init() {
        hearts(3);
        theme = Scene.CITY;
        limit = 56;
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
        int want = Math.min(10, 5 + (int) (t / 8));
        if (want > plates) {
            plates = want;
            snd(Sfx.BELL);
            for (int i = 0; i < n; i++) if (!out[i]) fx.say(worldX(i, 480), worldY(i, 60), "ONE MORE PLATE!", 24 * 1.1f, WHITE);
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            if (down[i] > 0) {
                down[i] -= dt;
                continue;
            }
            if (chance(dt * 1.1f)) gust[i] = 0.5f;
            boolean blow = gust[i] > 0;
            gust[i] -= dt;
            if (blow && gust[i] <= 0) push[i] = (chance(0.5f) ? 1 : -1) * rr(1.2f, 3.4f) * hard;
            push[i] *= (float) Math.exp(-2.5f * dt);
            base[i] += (fx0[i] - base[i]) * Math.min(1, dt * 14);
            om[i] += (th[i] * 5.4f * hard - base[i] * 6.6f + push[i]) * dt;
            om[i] *= (float) Math.exp(-0.75f * dt);
            th[i] += om[i] * dt;
            if (Math.abs(th[i]) > 0.95f) {
                snd(Sfx.CRASH);
                pop(i, MX + sin(th[i]) * 200, 280 - cos(th[i]) * 200, WHITE, 24);
                fx.shake = Math.max(fx.shake, 7);
                reset(i);
                hurt(i, worldX(i, MX), worldY(i, MY));
            }
        }
    }

    @Override
    protected int mood(int i) {
        return out[i] ? DIZZY : Math.abs(th[i]) > 0.5f ? SCARED : CALM;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        // a street cafe in the evening
        gbox(c, -500, -90, 1100, 430, 0, 0xFFFFB98A, 0xFFFFE6C8);
        for (int k = -6; k < 12; k++) {
            float x = 96 + k * 90, h = 120 + (k + 6) * 53 % 70;
            gbox(c, x, 290 - h, x + 84, 300, 0, 0xFFD98FA8, 0xFFB56A8C);
            for (int q = 0; q < 6; q++) box(c, x + 14 + q % 2 * 34, 304 - h + q / 2 * 34, x + 34 + q % 2 * 34, 326 - h + q / 2 * 34, 4, (k + q + 6) % 3 == 0 ? 0xFFB56A8C : 0xFFFFE9A0);
        }
        for (int k = -15; k < 26; k++) {
            float x = 100 + k * 40, y = 22 + sin(k * 0.8f) * 6;
            line(c, x, y, x + 40, 22 + sin((k + 1) * 0.8f) * 6, 3, 0xFF5A3A55);
            glow(c, x, y + 9, 18, 0xAAFFF0A0);
            circ(c, x, y + 9, 5, k % 2 == 0 ? 0xFFFFF3B0 : 0xFFFF9BB5);
        }
        gbox(c, -500, 296, 1100, 430, 0, 0xFFC98A78, 0xFF8F5560);
        for (float k = -500; k < 1100; k += 46) line(c, k, 298, k - 40, 430, 3, 0x33401020);
    }

    protected void panel(Canvas c, int i) {
        if (out[i]) {
            for (int k = 0; k < 9; k++) {
                float x = MX - 130 + k * 33, y = 300 + k * 7 % 16;
                poly(c, k % 2 == 0 ? WHITE : LIGHT[i], x, y, x + 24, y - 9, x + 30, y + 8);
            }
            otext(c, "CRASHED", MX, MY, 54, WHITE);
            return;
        }
        float bx = MX + base[i] * 150, by = 270, a = th[i], px0 = bx + sin(a) * 96, py0 = by - 22 - cos(a) * 96;
        shadow(c, bx, by + 28, 34);
        critter(c, i, bx, by, 30, clamp(a * 2, -1, 1), -1, mood(i), 1, 1, a * 14);
        line(c, bx, by - 34, px0, py0, 14, INK);
        line(c, bx, by - 34, px0, py0, 8, 0xFFE8C08A);
        line(c, bx - 2, by - 34, px0 - 2, py0, 3, 0xFFFFE9C8);
        float gap = Math.min(14, 116f / plates);
        for (int k = 0; k < plates; k++) {
            float q = a * (1 + k * 0.08f), x = px0 + sin(q) * (8 + k * gap), y = py0 - cos(q) * (8 + k * gap), w = 58 - k * 3;
            c.save();
            c.rotate(q * 57.3f, x, y);
            oval(c, x, y + 2, w + 3, 10, edge(0xFF9AA8C0));
            oval(c, x, y + 1, w, 7.5f, k % 2 == 0 ? 0xFFDFE6F2 : COL[i]);
            oval(c, x, y - 2, w, 6.5f, k % 2 == 0 ? WHITE : LIGHT[i]);
            oval(c, x, y - 2, w * 0.6f, 3.5f, k % 2 == 0 ? 0xFFDFE6F2 : light(COL[i], 0.25f));
            if (k == plates - 1) {
                obox(c, x - 11, y - 26, x + 11, y - 5, 5, 0xFFFF7F92);
                arc(c, x + 12, y - 15, 7, -90, 180, 4, 0xFFFF7F92);
            }
            c.restore();
        }
        float da = Math.abs(a) / 0.95f;
        arrow(c, MX + (a > 0 ? 205 : -205), 70, 30 * da, a > 0 ? 0 : 3.1416f, INK);
        arrow(c, MX + (a > 0 ? 205 : -205), 70, 21 * da, a > 0 ? 0 : 3.1416f, mix(0xFFFFC93C, 0xFFFF4040, da));
        if (gust[i] > 0) for (int k = 0; k < 4; k++) {
            float x = L + 40 + (time * 520 + k * 130) % 420, y = 100 + k * 34;
            line(c, x, y, x + 52, y - 5, 5, 0xAAFFFFFF);
        }
        if (down[i] > 0) otext(c, "READY...", MX + 140, 210, 30, WHITE);
    }
}
