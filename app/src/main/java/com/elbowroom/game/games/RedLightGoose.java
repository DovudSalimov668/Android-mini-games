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
    boolean fake;

    protected void init() {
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
            v[i] += ((go ? 112 : 0) - v[i]) * Math.min(1, dt * (go ? 2.6f : 12));
            if (st == 2 && v[i] > 26 && stun[i] <= 0) {
                stun[i] = 1.2f;
                v[i] = 0;
                fx.burst(ax + 70 + x[i], ly(i), WHITE, 10, 260);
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

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF6DBB63);
        for (int k = 0; k < 14; k++) rect(c, ax + k * aw / 14, ay, ax + (k + 0.5f) * aw / 14, ay + ah, 0xFF76C56B);
        float fx0 = ax + 70 + dist;
        for (int k = 0; k < 16; k++) for (int q = 0; q < 2; q++)
            rect(c, fx0 + 20 + q * 16, ay + k * ah / 16, fx0 + 36 + q * 16, ay + (k + 1) * ah / 16, (k + q) % 2 == 0 ? WHITE : INK);
        if (st == 2) {
            rect(c, ax, ay, fx0 + 60, ay + ah, 0x40FF4040);
        }
        for (int i = 0; i < n; i++) {
            float yy = ly(i), xx = ax + 70 + x[i];
            line(c, ax + 20, yy + 38, fx0 + 10, yy + 38, 4, 0x33203010);
            shadow(c, xx, yy + 34, 32);
            float hop = v[i] > 20 ? Math.abs(sin(t * 13 + i)) * 10 : 0;
            critter(c, i, xx, yy - hop, 32, 0.9f, 0, stun[i] > 0 ? DIZZY : x[i] >= dist ? HAPPY : st > 0 ? SCARED : CALM);
        }
        goose(c, fx0 + 110, cy, 84, st == 2 ? -1 : 1, st == 2);
        if (st == 1) otext(c, "?", fx0 + 110, cy - 130, 70, GOLD);
        if (st == 2) otext(c, "!", fx0 + 60, cy - 150, 80, 0xFFFF5D5D);
    }
}
