package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Cows with jetpacks. Hold to thrust. Land gently, land often, and catch the stars on the way down. */
public class MooLanding extends MiniGame {
    final float[] y = new float[4], v = new float[4], fuel = new float[4], rest = new float[4], noise = new float[4], starY = new float[4], sway = new float[4], face = new float[4];
    final int[] mood = new int[4], combo = new int[4];
    float lane, ground0, topY;

    protected void init() {
        rushes = true;
        limit = 40;
        lane = aw / n;
        ground0 = ay + ah - 62;
        topY = ay + 46;
        for (int i = 0; i < n; i++) launch(i);
    }

    void launch(int i) {
        y[i] = topY;
        v[i] = 0;
        fuel[i] = 1;
        rest[i] = 0;
        mood[i] = CALM;
        noise[i] = 1 + err(i, 0.45f);
        starY[i] = topY + rr(0.3f, 0.75f) * (ground0 - topY);
    }

    /** The landing pad starts to bob up and down after a while. */
    float pad(int i) {
        return ground0 - Math.max(0, sin(t * 1.3f + i * 1.6f)) * clamp((t - 9) * 9, 0, 110);
    }

    protected void bot(int i, float dt) {
        if (rest[i] > 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.03f + (1 - sk[i]) * 0.07f;
        float h = pad(i) - 34 - y[i];
        btn(i, v[i] > (30 + h * 1.3f) * noise[i]);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            if (rest[i] > 0) {
                rest[i] -= dt;
                y[i] = pad(i) - 34;
                if (rest[i] <= 0) launch(i);
                continue;
            }
            v[i] += 620 * dt;
            boolean jet = held[i] && fuel[i] > 0;
            if (jet) {
                v[i] -= 1420 * dt;
                fuel[i] -= dt * 0.55f;
                if (chance(0.8f)) fx.puff(lx(i) + rr(-34, 34), y[i] + 46, chance(0.5f) ? 0xFFFFC23A : 0xFFFF7A3D);
            }
            sway[i] += ((jet ? sin(t * 40) * 2 : 0) - sway[i]) * dt * 20;
            y[i] += v[i] * dt;
            if (starY[i] > 0 && Math.abs(y[i] - starY[i]) < 34) {
                starY[i] = -1;
                gain(i, 1, lx(i), y[i] - 50);
            }
            if (y[i] < topY - 20) {
                y[i] = topY - 20;
                v[i] = Math.max(0, v[i]);
            }
            if (y[i] < pad(i) - 34) continue;
            y[i] = pad(i) - 34;
            float hit = v[i];
            v[i] = 0;
            rest[i] = 0.75f;
            score[i] += Math.max(0, 265 - hit) * 0.0003f;
            for (int k = -2; k <= 2; k++) fx.smoke(lx(i) + k * 26, pad(i), 22, 0x99D8D4EE);
            if (hit < 85) land(i, 3, combo[i] > 0 ? "FEATHER x#" : "FEATHER!", HAPPY);
            else if (hit < 165) land(i, 2, "SOFT", HAPPY);
            else if (hit < 265) land(i, 1, "BUMPY", CALM);
            else {
                combo[i] = 0;
                mood[i] = DIZZY;
                rest[i] = 1.4f;
                fx.say(lx(i), y[i] - 60, "SPLAT", 32, 0xFFFF8080);
                fx.burst(lx(i), pad(i), 0xFFC9C2E0, 20, 360);
                fx.shake = 9;
                snd(Sfx.HIT);
            }
        }
    }

    void land(int i, int p, String s, int m) {
        combo[i] = p == 3 ? combo[i] + 1 : 0;
        p = (p + Math.min(3, Math.max(0, combo[i] - 1))) * bonus(i);
        score[i] += p;
        mood[i] = m;
        fx.say(lx(i), y[i] - 64, Tr.f(s, combo[i]) + " +" + p, 27, combo[i] > 1 ? GOLD : LIGHT[i]);
        if (combo[i] > 0) fx.stars(lx(i), y[i] - 20, GOLD, 4);
        snd(p >= 3 ? Sfx.MOO : Sfx.LAND);
    }

    float lx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + lane * ((n == 4 ? four[i] : three[i]) + 0.5f);
    }

    protected void scenery(Canvas c) {
        Scene.paint(c, Scene.SPACE, W, H, 12);
        float ex = W * 0.5f, ey = 150;
        glow(c, ex, ey, 210, 0x664FA8FF);
        gcirc(c, ex, ey, 88, 0xFF5FB8F5, 0xFF1F5FB0);
        for (int k = 0; k < 5; k++) oval(c, ex - 40 + k * 21, ey - 34 + k * 37 % 70, 24, 14, 0xFF5FCB7A);
        oval(c, ex - 14, ey - 44, 44, 10, 0x99FFFFFF);
        oval(c, ex + 20, ey + 20, 40, 8, 0x99FFFFFF);
        lit(c, ex, ey, 88, 88);
        // the moon itself
        float g = ground0 + 6;
        for (int k = 0; k < 9; k++) gcirc(c, W * k / 8, g + 130, 170, 0xFF8F8AB8, 0xFF4A4674);
        gbox(c, -20, g + 14, W + 20, H + 40, 0, 0xFFB9B4D8, 0xFF6E6998);
        java.util.Random r = new java.util.Random(8);
        for (int k = 0; k < 26; k++) {
            float x = r.nextFloat() * W, yy = g + 26 + r.nextFloat() * 44, s = 8 + r.nextFloat() * 24;
            oval(c, x, yy, s, s * 0.36f, 0xFF7F7AA8);
            oval(c, x, yy + s * 0.08f, s * 0.84f, s * 0.26f, 0xFF67628F);
        }
        for (int i = 1; i < n; i++) for (float yy = ay + 10; yy < g - 10; yy += 26) circ(c, ax + lane * i, yy, 2.4f, 0x55FFFFFF);
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float x = lx(i), p = pad(i);
            gbox(c, x - 14, p + 14, x + 14, H, 3, 0xFF6A6590, 0xFF3F3B66);
            glow(c, x, p, 110, alpha(COL[i], 0.5f));
            obox(c, x - 74, p, x + 74, p + 20, 8, COL[i]);
            for (int q = -1; q <= 1; q++) circ(c, x + q * 46, p + 8, 5.5f, (int) (time * 3 + q) % 3 == 0 ? GOLD : WHITE);
            if (starY[i] > 0) star(c, x, starY[i], 17 + sin(time * 5 + i) * 2, sin(time * 2) * 0.3f, GOLD);
            float gx = x + lane / 2 - 28;
            obox(c, gx, cy - 92, gx + 15, cy + 92, 7, 0xFF2A2550);
            gbox(c, gx + 3, cy + 88 - 176 * Math.max(0.02f, fuel[i]), gx + 12, cy + 88, 4, fuel[i] < 0.25f ? 0xFFFF9A9A : 0xFFB9FFD8, fuel[i] < 0.25f ? 0xFFE83A3A : 0xFF2FC77A);
            float h = p - 34 - y[i];
            shadow(c, x, p + 2, 40 * clamp(1 - h / 520, 0.2f, 1));
            c.save();
            c.rotate(sway[i], x, y[i]);
            for (int s = -1; s <= 1; s += 2) {
                obox(c, x + s * 36 - 11, y[i] - 14, x + s * 36 + 11, y[i] + 24, 8, COL[i]);
                poly(c, 0xFF4A4468, x + s * 36 - 9, y[i] + 24, x + s * 36 + 9, y[i] + 24, x + s * 36 + 13, y[i] + 32, x + s * 36 - 13, y[i] + 32);
                if (held[i] && fuel[i] > 0 && rest[i] <= 0) {
                    float f = 22 + rnd.nextFloat() * 16;
                    poly(c, 0xFFFF7A2E, x + s * 36 - 10, y[i] + 32, x + s * 36 + 10, y[i] + 32, x + s * 36, y[i] + 32 + f);
                    poly(c, 0xFFFFE27A, x + s * 36 - 5, y[i] + 32, x + s * 36 + 5, y[i] + 32, x + s * 36, y[i] + 32 + f * 0.6f);
                }
            }
            cow(c, x, y[i], 36, rest[i] > 0 ? mood[i] : v[i] > 280 ? SCARED : CALM);
            wear(c, Look.of[i].hat, x, y[i] - 30, 32);
            c.restore();
        }
    }
}
