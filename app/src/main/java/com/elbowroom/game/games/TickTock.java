package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Stop the clock on the exact second. Halfway there, a curtain hides it. */
public class TickTock extends MiniGame {
    float target, clock, show, wait;
    int round;
    final float[] stop = new float[4], plan = new float[4];

    protected void init() {
        limit = 99;
        fresh();
    }

    void fresh() {
        round++;
        target = 4 + ri(5);
        clock = 0;
        show = 0;
        wait = 1.6f;
        for (int i = 0; i < n; i++) {
            stop[i] = -1;
            plan[i] = target + err(i, 0.7f) + rr(-0.12f, 0.12f);
        }
    }

    protected void press(int i) {
        if (wait > 0 || show > 0 || stop[i] >= 0) return;
        stop[i] = clock;
        snd(Sfx.TAP);
    }

    protected void bot(int i, float dt) {
        if (wait <= 0 && show <= 0 && stop[i] < 0 && clock > plan[i]) botTap(i);
    }

    int pts(int i) {
        return stop[i] < 0 ? 0 : Math.max(0, Math.round(100 - Math.abs(stop[i] - target) * 60));
    }

    protected void update(float dt) {
        if (wait > 0) {
            wait -= dt;
            return;
        }
        if (show > 0) {
            show -= dt;
            if (show <= 0) {
                if (round >= 3) finish();
                else fresh();
            }
            return;
        }
        float b = clock;
        clock += dt;
        if ((int) b != (int) clock && clock < target * 0.5f) snd(Sfx.TICK);
        boolean all = true;
        for (int i = 0; i < n; i++) all &= stop[i] >= 0;
        if (all || clock > target + 2.5f) {
            show = 2.6f;
            for (int i = 0; i < n; i++) if (pts(i) > 0) gain(i, pts(i), spawnX(i, 0.7f), spawnY(i, 0.55f) - 60);
        }
    }

    static String sec(float v) {
        int q = Math.round(v * 100);
        return q / 100 + "." + (q % 100 < 10 ? "0" : "") + q % 100;
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF3C3A8C);
        stripes(c, W, H, 70, 0, 0xFF444298);
        float r = 190;
        for (int s = -1; s <= 1; s += 2) dot(c, cx + s * 110, cy - 170, 52, 0xFFFF7F6B);
        dot(c, cx, cy, r, 0xFFFF7F6B);
        circ(c, cx, cy, r - 24, CREAM);
        for (int k = 0; k < 12; k++) {
            float a = k * 0.5236f;
            line(c, cx + cos(a) * (r - 44), cy + sin(a) * (r - 44), cx + cos(a) * (r - 34), cy + sin(a) * (r - 34), 8, INK);
        }
        boolean hidden = clock > target * 0.5f && show <= 0;
        float a = clock / 12 * 6.283f - 1.571f;
        if (!hidden) line(c, cx, cy, cx + cos(a) * (r - 60), cy + sin(a) * (r - 60), 11, INK);
        banner(c, "STOP AT " + (int) target + ".00", ay + 34, 46, GOLD);
        if (hidden) {
            for (int k = 0; k < 7; k++) box(c, cx - 150 + k * 43, cy - 90, cx - 107 + k * 43, cy + 90, 18, k % 2 == 0 ? 0xFFE8475F : 0xFFC93A50);
            otext(c, "???", cx, cy, 80, WHITE);
        } else {
            for (int side = 0; side < (twoSided() ? 2 : 1); side++) {
                c.save();
                if (side == 1) c.rotate(180, cx, cy);
                obox(c, cx - 88, cy + 34, cx + 88, cy + 96, 14, 0xFF2B1B3D);
                text(c, sec(clock), cx, cy + 65, 44, 0xFF8CFFB0);
                c.restore();
            }
        }
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.7f), y = spawnY(i, 0.55f);
            shadow(c, x, y + 44, 42);
            critter(c, i, x, y, 42, 0, 0, show > 0 ? pts(i) > 70 ? HAPPY : pts(i) > 20 ? CALM : DIZZY : stop[i] >= 0 ? SLEEPY : CALM);
            if (show > 0) otext(c, stop[i] < 0 ? "ASLEEP" : sec(stop[i]), x, y + 72, 32, WHITE);
            else if (stop[i] >= 0) otext(c, "LOCKED", x, y + 72, 26, LIGHT[i]);
        }
    }
}
