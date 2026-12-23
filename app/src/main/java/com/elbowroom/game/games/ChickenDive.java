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
    /** Coins float in the last stretch: whoever is still falling collects them. */
    final float[] coin = new float[8];
    int coins;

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
        coins = 8;
        for (int k = 0; k < 8; k++) coin[k] = SAFE + 40 + k * 95;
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
        while (coins > 0 && alt < coin[coins - 1]) {
            coins--;
            for (int i = 0; i < n; i++) if (open[i] < 0) {
                score[i] += 4;
                fx.stars(xx(i), cy, GOLD, 2);
            }
            snd(Sfx.COIN);
        }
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
                    snd(Sfx.CLUCK);
                    for (int k = 0; k < 6; k++) fx.smoke(xx(i) + rr(-40, 40), cy + 60, 40, 0xCCD8C8A8);
                }
            }
        }
    }

    float xx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + aw * ((n == 4 ? four[i] : three[i]) + 0.5f) / n;
    }

    protected void scenery(Canvas c) {
        bg(c, W, H, 0xFF3F8FE8, 0xFFB9E6FF);
        glow(c, W * 0.8f, 90, 260, 0x99FFF6C0);
        circ(c, W * 0.8f, 90, 40, 0xFFFFF6C8);
        Scene.peaks(c, W, H + 30, 150, 0xFF8FB4E0, true, 4);
    }

    public void draw(Canvas c) {
        rect(c, -20, -20, W + 20, H + 20, alpha(0xFF1A3A8A, 0.4f * clamp(alt / 3600, 0, 1)));
        for (int k = 0; k < 11; k++) {
            float dep = 0.5f + k % 3 * 0.35f, y = ((k * 163 + alt * 1.3f * dep) % 1100 + 1100) % 1100 - 180;
            Scene.cloud(c, k * 283 % W, y, dep, 0xFFF6FCFF);
        }
        float ground = cy + 74 + alt * 0.9f;
        if (ground < H + 90) {
            gbox(c, -20, ground, W + 20, H + 260, 0, 0xFF8AD467, 0xFF3F8F43);
            for (float x = -10; x < W; x += 34) line(c, x, ground, x + 6, ground - 11, 4, 0xFF6AB84F);
            for (int k = 0; k < 9; k++) Scene.tree(c, 40 + k * W / 8, ground + 6, 0.75f, k % 2 == 0 ? 0xFF4FA850 : 0xFF6FBF55);
            for (int i = 0; i < n; i++) {
                oval(c, xx(i), ground + 24, 76, 20, 0xFFFFFFFF);
                oval(c, xx(i), ground + 24, 62, 15, COL[i]);
                oval(c, xx(i), ground + 24, 28, 7, WHITE);
            }
        }
        for (int k = 0; k < coins; k++) {
            float y = cy + (alt - coin[k]) * 0.9f;
            if (y > H + 20) continue;
            for (int i = 0; i < n; i++) if (open[i] < 0) {
                float w = Math.abs(cos(time * 5 + k));
                oval(c, xx(i), y, 13 * w + 3, 16, 0xFF9A6A10);
                oval(c, xx(i), y, 11 * w + 1, 13, GOLD);
            }
        }
        for (int i = 0; i < n; i++) {
            float x = xx(i) + sin(time * 3 + i * 2) * 7, y = cy;
            boolean ok = open[i] >= 0 && (show <= 0 || safe(i));
            if (open[i] >= 0) y -= show > 0 ? 0 : Math.min(120, (open[i] - alt) * 0.3f);
            if (ok) {
                for (int s = -2; s <= 2; s++) line(c, x + s * 34, y - 92 + Math.abs(s) * 4, x + s * 6, y - 14, 2.6f, 0xFF4A3A63);
                pie(c, x, y - 86, 80, 180, 180, edge(COL[i]));
                for (int s = 0; s < 6; s++) pie(c, x, y - 90, 74, 180 + s * 30, 30, s % 2 == 0 ? COL[i] : WHITE);
                for (int s = 0; s < 4; s++) circ(c, x - 55 + s * 37, y - 90, 18, s % 2 == 0 ? DARK[i] : 0xFFDFE6F2);
                arc(c, x, y - 90, 60, 200, 60, 6, 0x88FFFFFF);
            }
            boolean splat = show > 0 && !safe(i);
            if (splat) {
                oval(c, x, y + 72, 64, 17, 0x66302010);
                critter(c, i, x, y + 44, 32, 0, 0, DIZZY, 1.35f, 0.62f, 0);
                for (int s = 0; s < 4; s++) star(c, x + cos(time * 5 + s * 1.57f) * 46, y + 14 + sin(time * 5 + s * 1.57f) * 12, 11, 0, GOLD);
            } else {
                float st = open[i] < 0 && show <= 0 ? clamp(v / 560, 0, 1) * 0.14f : 0;
                critter(c, i, x, y, 37, 0, open[i] < 0 ? 1 : 0, open[i] >= 0 ? HAPPY : alt < 900 ? SCARED : CALM, 1 - st, 1 + st, open[i] >= 0 ? sin(time * 2 + i) * 9 : sin(time * 16 + i) * 3);
            }
            if (open[i] < 0 && show <= 0 && v > 100) for (int q = -1; q <= 1; q++) line(c, x + q * 26, y - 66, x + q * 26, y - 116 - q * q * 16, 5, 0x99FFFFFF);
            if (show > 0) otext(c, open[i] < 0 ? "NO CHUTE" : safe(i) ? Tr.f("# m", Math.round(open[i])) : "TOO LOW", x, y + 108, 30, safe(i) ? WHITE : 0xFFFF8080);
        }
        boolean fine = alt > glitch || show > 0;
        String s = fine ? Tr.f("# m", Math.round(alt)) : (int) (time * 9) % 2 == 0 ? "?#%!" : "88:88";
        for (int side = 0; side < (twoSided() ? 2 : 1); side++) {
            c.save();
            // The upright copy moves to the bottom when the top one is turned to face the far side.
            if (twoSided()) c.rotate(side == 0 ? 180 : 0, cx, cy);
            float y = twoSided() ? ay + ah - 34 : ay + 34;
            obox(c, cx - 128, y - 32, cx + 128, y + 32, 14, 0xFF3A3350);
            box(c, cx - 116, y - 23, cx + 116, y + 19, 8, 0xFF14101E);
            text(c, s, cx, y - 2, 40, fine ? 0xFF8CFFB0 : 0xFFFF6B6B);
            c.restore();
        }
        if (wait > 0) banner(c, Tr.f("OPEN ABOVE # m! DIVE # OF 3", (int) SAFE, round), cy - 150, 46, GOLD);
    }
}
