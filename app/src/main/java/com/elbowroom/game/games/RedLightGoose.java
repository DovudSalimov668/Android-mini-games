package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hold to sneak forward. If the goose turns round and you are moving, you get honked. */
public class RedLightGoose extends MiniGame {
    final float[] x = new float[4], v = new float[4], stun = new float[4], late = new float[4];
    /** 0 looking away, 1 about to turn, 2 staring. */
    int st;
    float clock = 2, dist;
    int done0;
    final float[] run = new float[4];
    boolean fake;

    protected void init() {
        theme = Scene.MEADOW;
        ground = Scene.GRASS;
        limit = 60;
        dist = aw - 250;
    }

    protected void bot(int i, float dt) {
        if (x[i] >= dist) return;
        if (st == 2) {
            btn(i, false);
            late[i] = rr(0.05f, 0.35f);
        } else if (st == 1) {
            late[i] -= dt;
            if (late[i] < (1 - sk[i]) * 0.12f - 0.1f) btn(i, false);
        } else {
            late[i] = rr(0.02f, 0.62f) * (1.1f - sk[i]);
            if (chance(0.08f)) btn(i, true);
        }
    }

    protected void update(float dt) {
        clock -= dt;
        if (clock <= 0) {
            if (st == 0) {
                st = 1;
                clock = rr(0.32f, 0.6f);
                fake = chance(0.22f);
                snd(Sfx.SQUEAK);
            } else if (st == 1) {
                st = fake ? 0 : 2;
                clock = fake ? rr(0.6f, 1.6f) : rr(0.8f, 1.7f);
                if (!fake) snd(Sfx.HONK);
            } else {
                st = 0;
                clock = rr(0.9f, 3.0f);
            }
        }
        for (int i = 0; i < n; i++) {
            if (x[i] >= dist) continue;
            stun[i] -= dt;
            boolean go = held[i] && stun[i] <= 0;
            // The longer you run, the faster you get, and the further you skid when you let go.
            run[i] = go ? Math.min(1, run[i] + dt * 0.42f) : Math.max(0, run[i] - dt * 2);
            v[i] += ((go ? 92 + 74 * run[i] : 0) - v[i]) * Math.min(1, dt * (go ? 2.6f : 13 - run[i] * 7.5f));
            if (!go && v[i] > 40) fx.puff(ax + 60 + x[i], ly(i) + 26, 0x99E8DCB0);
            if (st == 2 && v[i] > 26 && stun[i] <= 0) {
                stun[i] = 1.2f;
                v[i] = run[i] = 0;
                fx.burst(ax + 70 + x[i], ly(i), WHITE, 12, 280);
                fx.punch = Math.max(fx.punch, 0.35f);
                fx.say(ax + 90 + x[i], ly(i) - 40, "HONKED!", 26, 0xFFFF8080);
                fx.shake = 8;
                snd(Sfx.HIT);
                x[i] = Math.max(0, x[i] - dist * 0.2f);
            }
            x[i] = Math.min(dist, x[i] + v[i] * dt);
            score[i] = x[i] / dist * 100;
            if (x[i] >= dist) {
                score[i] = 200 - done0 * 10;
                done0++;
                snd(Sfx.WIN);
                fx.party(ax + 90 + x[i], ly(i), 24);
                fx.burst(ax + 70 + x[i], ly(i), COL[i], 20, 360);
                if (done0 >= Math.max(1, n - 1)) finish();
                else limit = Math.min(limit, t + 9);
            }
        }
    }

    public String scoreText(int i) {
        return score[i] >= 100 ? "HOME" : Math.round(score[i]) + "%";
    }

    float ly(int i) {
        int[] row = {3, 0, 2, 1};
        return n == 4 ? ay + ah * (0.16f + row[i] * 0.23f) : ay + ah * (0.2f + (n == 2 ? 1 - i : i == 0 ? 2 : i - 1) * (n == 2 ? 0.6f : 0.3f));
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        float f = ax + 70 + dist;
        for (int i = 0; i < n; i++) {
            float y = ly(i);
            gbox(c, ax + 16, y - 2, f + 14, y + 46, 20, 0xFFE0B77A, 0xFFC99558);
            Scene.skin(c, Scene.DIRT, ax + 16, y - 2, f + 14, y + 46, 20);
            for (int k = 0; k < 26; k++) circ(c, ax + 34 + k * (dist + 20) / 26, y + 8 + k * 17 % 32, 2.6f, 0x55805020);
            Scene.bush(c, ax + 46, y - 20, 0.5f, 0xFF57B257);
        }
        for (int k = 0; k < 16; k++) for (int q = 0; q < 2; q++) rect(c, f + 18 + q * 17, ay + 6 + k * (ah - 20) / 16, f + 35 + q * 17, ay + 6 + (k + 1) * (ah - 20) / 16, (k + q) % 2 == 0 ? WHITE : INK);
        for (int s = 0; s < 2; s++) {
            float y = s == 0 ? ay + 8 : ay + ah - 8;
            line(c, f + 35, y, f + 35, y - 60, 7, INK);
            for (int k = 0; k < 3; k++) for (int q = 0; q < 4; q++) rect(c, f + 37 + q * 12, y - 60 + k * 11, f + 49 + q * 12, y - 49 + k * 11, (k + q) % 2 == 0 ? WHITE : INK);
        }
        oval(c, f + 112, cy + 92, 104, 30, 0x55302010);
        oval(c, f + 112, cy + 86, 98, 27, 0xFFD8A868);
    }

    public void draw(Canvas c) {
        float fx0 = ax + 70 + dist;
        if (st == 2) {
            float k = 0.12f + 0.05f * sin(time * 14);
            rect(c, ax + 4, ay + 4, fx0 + 60, ay + ah - 8, alpha(0xFFFF3030, k));
            glow(c, fx0 + 70, cy - 84, 170, 0xAAFF4A4A);
        }
        for (int i = 0; i < n; i++) {
            float yy = ly(i), xx = ax + 70 + x[i];
            boolean mov = v[i] > 20;
            float hop = mov ? Math.abs(sin(t * (10 + run[i] * 7) + i)) * 12 : 0;
            if (run[i] > 0.6f && mov) for (int k = 0; k < 3; k++) line(c, xx - 44 - k * 10, yy - 14 + k * 14, xx - 74 - k * 12, yy - 14 + k * 14, 4, 0x88FFFFFF);
            shadow(c, xx, yy + 33, 34);
            critter(c, i, xx, yy - hop, 33, 0.9f, 0, stun[i] > 0 ? DIZZY : x[i] >= dist ? HAPPY : st > 0 ? SCARED : CALM, 1 - hop * 0.006f, 1 + hop * 0.008f, mov ? 6 + run[i] * 9 : 0);
            if (stun[i] > 0) for (int s = 0; s < 3; s++) star(c, xx + cos(time * 5 + s * 2.1f) * 36, yy - 40 + sin(time * 5 + s * 2.1f) * 10, 9, 0, GOLD);
        }
        float sq = st == 1 ? sin(time * 40) * 0.05f : 0;
        shadow(c, fx0 + 104, cy + 84, 100);
        c.save();
        c.scale(1 + sq, 1 - sq, fx0 + 110, cy + 84);
        goose(c, fx0 + 110, cy, 88, st == 2 ? -1 : 1, st == 2);
        c.restore();
        if (st == 1) otext(c, "?", fx0 + 110, cy - 140, 80, GOLD);
        if (st == 2) otext(c, "!", fx0 + 60, cy - 158, 92, 0xFFFF5D5D);
    }
}
