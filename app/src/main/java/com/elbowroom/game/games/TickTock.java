package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Stop the clock on the exact second. Halfway there, a curtain hides it. */
public class TickTock extends MiniGame {
    float rate = 1, target, clock, show, wait;
    int round;
    final float[] stop = new float[4], plan = new float[4];

    protected void init() {
        theme = Scene.LAB;
        limit = 120;
        fresh();
    }

    void fresh() {
        round++;
        // The clock itself runs slow or fast from the second round on.
        rate = round == 1 ? 1 : rr(0.62f, 1.5f);
        target = 3 + ri(5) + (round > 2 ? 0.5f : 0);
        clock = 0;
        show = 0;
        wait = 1.6f;
        for (int i = 0; i < n; i++) {
            stop[i] = -1;
            plan[i] = target + (err(i, 0.7f) + rr(-0.12f, 0.12f)) * rate;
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
        return stop[i] < 0 ? 0 : Math.max(0, Math.round(100 - Math.abs(stop[i] - target) / rate * 60));
    }

    protected void update(float dt) {
        if (wait > 0) {
            wait -= dt;
            return;
        }
        if (show > 0) {
            show -= dt;
            if (show <= 0) {
                if (round >= 4) finish();
                else fresh();
            }
            return;
        }
        float b = clock;
        clock += dt * rate;
        if ((int) b != (int) clock && clock < target * 0.5f) snd(Sfx.TICK);
        boolean all = true;
        for (int i = 0; i < n; i++) all &= stop[i] >= 0;
        if (all || clock > target + 2.5f) {
            show = 2.6f;
            for (int i = 0; i < n; i++) if (pts(i) >= 95) {
                fx.say(spawnX(i, 0.7f), spawnY(i, 0.55f) - 96, "BULLSEYE!", 30, GOLD);
                fx.party(spawnX(i, 0.7f), spawnY(i, 0.55f), 16);
            }
            snd(Sfx.GONG);
            for (int i = 0; i < n; i++) if (pts(i) > 0) gain(i, pts(i), spawnX(i, 0.7f), spawnY(i, 0.55f) - 60);
        }
    }

    static String sec(float v) {
        int q = Math.round(v * 100);
        return q / 100 + "." + (q % 100 < 10 ? "0" : "") + q % 100;
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (int k = 0; k < 7; k++) gear(c, k % 2 == 0 ? 60 + k * 44 : W - 40 - k * 46, 90 + k * 137 % 560, 44 + k * 23 % 50, k % 2 == 0 ? 0xFF6A7AB0 : 0xFF7F6AB0);
        glow(c, cx, cy + 30, 330, 0x66000820);
        float r = 206;
        for (int s = -1; s <= 1; s += 2) {
            obox(c, cx + s * 120 - 18, cy + 150, cx + s * 120 + 18, cy + 226, 9, 0xFF8F3A4A);
            dot(c, cx + s * 118, cy - 176, 56, 0xFFFFC23A);
        }
        obox(c, cx - 10, cy - 262, cx + 10, cy - 200, 6, 0xFFB9C3D6);
        circ(c, cx, cy + 10, r + 6, edge(0xFFFF6F61));
        dot(c, cx, cy, r, 0xFFFF6F61);
        circ(c, cx, cy, r - 21, edge(0xFFFF6F61));
        gcirc(c, cx, cy, r - 25, 0xFFFFFDF4, 0xFFF0E0C0);
        for (int k = 0; k < 60; k++) {
            float a = k * 0.10472f;
            boolean big0 = k % 5 == 0;
            line(c, cx + cos(a) * (r - (big0 ? 48 : 40)), cy + sin(a) * (r - (big0 ? 48 : 40)), cx + cos(a) * (r - 34), cy + sin(a) * (r - 34), big0 ? 8 : 3, big0 ? INK : 0xFFA89A88);
        }
        for (int i = 0; i < n; i++) oval(c, spawnX(i, 0.7f), spawnY(i, 0.55f) + 46, 74, 25, alpha(COL[i], 0.7f));
    }

    static void gear(Canvas c, float x, float y, float r, int col) {
        for (int k = 0; k < 9; k++) {
            c.save();
            c.rotate(k * 40, x, y);
            obox(c, x - r * 0.16f, y - r * 1.2f, x + r * 0.16f, y - r * 0.8f, 3, col);
            c.restore();
        }
        dot(c, x, y, r, col);
        circ(c, x, y, r * 0.42f, 0xFF2A3560);
    }

    public void draw(Canvas c) {
        float r = 206;
        boolean hidden = clock > target * 0.5f && show <= 0;
        float a = clock / 12 * 6.283f - 1.571f;
        String goal = target == (int) target ? (int) target + ".00" : (int) target + ".50";
        banner(c, Tr.f("STOP AT #", goal), ay + 34, 50, GOLD);
        if (hidden) {
            for (int k = 0; k < 8; k++) {
                float w = sin(time * 2 + k) * 4;
                gbox(c, cx - 172 + k * 43 + w, cy - 100, cx - 128 + k * 43 + w, cy + 100, 12, k % 2 == 0 ? 0xFFFF6F86 : 0xFFE8475F, k % 2 == 0 ? 0xFFB52C49 : 0xFF97203A);
            }
            obox(c, cx - 186, cy - 116, cx + 186, cy - 96, 9, GOLD);
            otext(c, "???", cx, cy, 90 + sin(time * 6) * 5, WHITE);
        } else {
            line(c, cx + 3, cy + 5, cx + cos(a) * (r - 58) + 3, cy + sin(a) * (r - 58) + 5, 12, 0x44201030);
            line(c, cx, cy, cx + cos(a) * (r - 58), cy + sin(a) * (r - 58), 13, INK);
            line(c, cx, cy, cx + cos(a) * (r - 62), cy + sin(a) * (r - 62), 6, 0xFFFF6F61);
            dot(c, cx, cy, 13, 0xFFFF6F61);
            for (int side = 0; side < (twoSided() ? 2 : 1); side++) {
                c.save();
                if (side == 1) c.rotate(180, cx, cy);
                obox(c, cx - 92, cy + 36, cx + 92, cy + 100, 14, 0xFF2B2140);
                text(c, sec(clock), cx, cy + 67, 46, 0xFF8CFFB0);
                c.restore();
            }
        }
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.7f), y = spawnY(i, 0.55f);
            shadow(c, x, y + 44, 46);
            critter(c, i, x, y, 44, clamp((cx - x) / 200, -1, 1), 0, show > 0 ? pts(i) > 70 ? HAPPY : pts(i) > 20 ? CALM : DIZZY : stop[i] >= 0 ? SLEEPY : CALM);
            if (show > 0) otext(c, stop[i] < 0 ? "ASLEEP" : sec(stop[i]), x, y + 76, 34, WHITE);
            else if (stop[i] >= 0) otext(c, "LOCKED", x, y + 76, 26, LIGHT[i]);
        }
    }
}
