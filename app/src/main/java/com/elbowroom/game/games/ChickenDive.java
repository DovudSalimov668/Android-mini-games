package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Skydiving for show-offs. Last one to open the parachute wins, provided they land. */
public class ChickenDive extends MiniGame {
    float alt, v, wait, show, glitch;
    int round;
    final float[] open = new float[4], plan = new float[4];
    static final float SAFE = 150;

    protected void init() {
        limit = 120;
        fresh();
    }

    void fresh() {
        round++;
        alt = rr(2300, 3600);
        v = 0;
        wait = 1.2f;
        show = 0;
        glitch = rr(700, 1500);
        for (int i = 0; i < n; i++) {
            open[i] = -1;
            plan[i] = SAFE + 60 + rr(0, 420) * (1.15f - sk[i]) + err(i, 130);
        }
    }

    protected void press(int i) {
        if (wait > 0 || show > 0 || open[i] >= 0) return;
        open[i] = alt;
        snd(Sfx.WHOOSH);
        fx.burst(xx(i), cy, LIGHT[i], 8, 200);
    }

    protected void bot(int i, float dt) {
        if (open[i] < 0 && alt < plan[i] && wait <= 0 && show <= 0) botTap(i);
    }

    boolean safe(int i) {
        return open[i] >= SAFE;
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
        v = Math.min(560, v + 260 * dt);
        alt -= v * dt;
        boolean all = true;
        for (int i = 0; i < n; i++) all &= open[i] >= 0;
        if (alt <= 0 || all && alt < 1200) {
            alt = Math.max(0, alt);
            show = 2.6f;
            float best = 1e9f;
            for (int i = 0; i < n; i++) if (safe(i)) best = Math.min(best, open[i]);
            for (int i = 0; i < n; i++) {
                if (safe(i)) {
                    int p = Math.max(1, Math.round(60 - (open[i] - SAFE) * 0.05f)) + (open[i] == best ? 40 : 0);
                    gain(i, p, xx(i), cy - 80);
                } else {
                    fx.burst(xx(i), cy + 60, WHITE, 22, 420);
                    fx.shake = 14;
                    snd(Sfx.HIT);
                }
            }
        }
    }

    float xx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + aw * ((n == 4 ? four[i] : three[i]) + 0.5f) / n;
    }

    public void draw(Canvas c) {
        bg(c, W, H, mix(0xFF9ADBFF, 0xFF2C6FC9, alt / 3600));
        for (int k = 0; k < 12; k++) {
            float y = ((k * 163 + alt * 1.3f) % 1100 + 1100) % 1100 - 180, x = k * 283 % W;
            for (int q = -1; q <= 1; q++) circ(c, x + q * 46, y + Math.abs(q) * 10, 40 - Math.abs(q) * 8, 0x99FFFFFF);
        }
        float ground = cy + 74 + alt * 0.9f;
        if (ground < H + 60) {
            rect(c, -80, ground, W + 80, H + 200, 0xFF63B75A);
            rect(c, -80, ground, W + 80, ground + 10, 0xFF3F8F43);
            for (int k = 0; k < 9; k++) {
                float x = 60 + k * W / 8;
                dot(c, x, ground - 18, 25, 0xFF3F8F43);
                line(c, x, ground - 2, x, ground + 16, 8, 0xFF7A5230);
            }
        }
        for (int i = 0; i < n; i++) {
            float x = xx(i) + sin(time * 3 + i * 2) * 6, y = cy;
            if (open[i] >= 0) {
                boolean ok = show <= 0 || safe(i);
                y -= show > 0 ? 0 : Math.min(120, (open[i] - alt) * 0.3f);
                if (ok) {
                    line(c, x - 56, y - 92, x - 16, y - 14, 3, INK);
                    line(c, x + 56, y - 92, x + 16, y - 14, 3, INK);
                    pie(c, x, y - 86, 70, 180, 180, INK);
                    pie(c, x, y - 89, 64, 180, 180, COL[i]);
                    pie(c, x, y - 89, 64, 220, 32, WHITE);
                    pie(c, x, y - 89, 64, 288, 32, WHITE);
                }
            }
            boolean splat = show > 0 && !safe(i);
            if (splat) {
                oval(c, x, y + 66, 56, 15, DARK[i]);
                critter(c, i, x, y + 52, 26, 0, 0, DIZZY);
            } else critter(c, i, x, y, 34, 0, open[i] < 0 ? 1 : 0, open[i] >= 0 ? HAPPY : alt < 900 ? SCARED : CALM);
            if (open[i] < 0 && show <= 0 && v > 100) for (int q = -1; q <= 1; q++) line(c, x + q * 24, y - 60, x + q * 24, y - 100 - q * q * 14, 4, 0x88FFFFFF);
            if (show > 0) otext(c, open[i] < 0 ? "NO CHUTE" : safe(i) ? Math.round(open[i]) + " m" : "TOO LOW", x, y + 104, 30, safe(i) ? WHITE : 0xFFFF8080);
        }
        String s = alt > glitch || show > 0 ? Math.round(alt) + " m" : chance(0.5f) ? "?#%! m" : "ERR-0R";
        for (int side = 0; side < (twoSided() ? 2 : 1); side++) {
            c.save();
            // The upright copy moves to the bottom when the top one is turned to face the far side.
            if (twoSided()) c.rotate(side == 0 ? 180 : 0, cx, cy);
            float y = twoSided() ? ay + ah - 32 : ay + 32;
            obox(c, cx - 120, y - 30, cx + 120, y + 30, 14, INK);
            text(c, s, cx, y, 40, alt > glitch ? 0xFF8CFFB0 : 0xFFFF6B6B);
            c.restore();
        }
        if (wait > 0) banner(c, "OPEN ABOVE " + (int) SAFE + " m. DIVE " + round + "/3", cy - 130, 48, GOLD);
    }
}
