package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The mountain is waking up. You climb by yourself; press to leap to the other wall, away from the spikes. */
public class VolcanoRun extends MiniGame {
    static final int S = 160;
    /** Spikes, the same in every shaft: height above the start and side. 0 is a gem. */
    final float[] sh = new float[S];
    final int[] ss = new int[S];
    final boolean[][] got = new boolean[4][S];
    final float[] h = new float[4], v = new float[4], pos = new float[4], stun = new float[4], safe = new float[4];
    final int[] side = {-1, -1, -1, -1};
    float lava = -260, cam, lane, half;

    protected void init() {
        theme = Scene.LAVA;
        elim = true;
        limit = 60;
        lane = aw / n;
        half = Math.min(92, lane * 0.33f);
        float at = 420;
        int last = 1;
        for (int k = 0; k < S; k++) {
            sh[k] = at;
            boolean gem = k % 5 == 4;
            ss[k] = gem ? -last * 2 : chance(0.66f) ? -last : last;
            if (!gem) last = ss[k];
            // Denser towards the top, but never impossible.
            at += (gem ? 90 : 176) + rr(0, Math.max(40, 150 - k * 1.4f));
        }
        for (int i = 0; i < n; i++) pos[i] = -1;
    }

    float speed() { return 235 + t * 5.2f; }

    protected void press(int i) {
        if (stun[i] > 0 || Math.abs(pos[i] - side[i]) > 0.1f) return;
        side[i] = -side[i];
        snd(Sfx.JUMP);
        fx.puff(px(i), py(i), 0xAAFFE0B0);
    }

    protected void bot(int i, float dt) {
        if (stun[i] > 0 || Math.abs(pos[i] - side[i]) > 0.1f) return;
        for (int k = 0; k < S; k++) {
            float d = sh[k] - h[i];
            if (Math.abs(ss[k]) == 2 || d < -10 || d > speed() * (0.34f + bt[i])) continue;
            if (ss[k] == side[i]) {
                bt[i] = err(i, 0.21f);
                botTap(i);
            }
            return;
        }
    }

    protected void update(float dt) {
        float top = -1e9f;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            stun[i] -= dt;
            safe[i] -= dt;
            v[i] += ((stun[i] > 0 ? -150 : speed()) - v[i]) * Math.min(1, dt * 7);
            h[i] = Math.max(0, h[i] + v[i] * dt);
            pos[i] += clamp(side[i] - pos[i], -dt * 9, dt * 9);
            score[i] = Math.max(score[i], h[i]);
            for (int k = 0; k < S; k++) {
                if (Math.abs(sh[k] - h[i]) > 34 || got[i][k]) continue;
                if (Math.abs(ss[k]) == 2) {
                    if (Math.abs(pos[i] - ss[k] / 2) > 0.7f) continue;
                    // A feather lifts you a little further away from the heat.
                    got[i][k] = true;
                    v[i] = 560;
                    snd(Sfx.POWER);
                    fx.stars(px(i), py(i), 0xFF9FE8FF, 5);
                } else if (safe[i] <= 0 && Math.abs(pos[i] - ss[k]) < 0.6f) {
                    stun[i] = 0.55f;
                    safe[i] = 1.5f;
                    v[i] = -240;
                    snd(Sfx.HIT);
                    fx.burst(px(i), py(i), COL[i], 12, 320);
                    fx.punch = Math.max(fx.punch, 0.3f);
                    if (human[i] && !mute) Sfx.vibrate(35);
                }
            }
            if (chance(0.25f) && stun[i] <= 0) fx.puff(px(i) + side[i] * 16, py(i) + 20, 0x88C9B8A8);
            top = Math.max(top, h[i]);
        }
        // The lava keeps close behind the leader, so mistakes hurt more and more.
        lava += (speed() * 0.93f + clamp((top - lava - 560) * 0.35f, 0, 200)) * dt;
        cam += (top - 330 - cam) * Math.min(1, dt * 5);
        for (int i = 0; i < n; i++) if (!out[i] && h[i] < lava + 8) {
            snd(Sfx.SPLASH);
            fx.splash(px(i), y(lava), 0xFFFFB02E, 22);
            kill(i, px(i), y(lava));
        }
    }

    float lx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + lane * ((n == 4 ? four[i] : three[i]) + 0.5f);
    }

    float px(int i) { return lx(i) + pos[i] * (half - 27); }

    float y(float height) { return ay + ah * 0.86f - (height - cam) * 0.92f; }

    float py(int i) { return y(h[i]); }

    @Override
    public float rankValue(int i) {
        return out[i] ? outAt[i] : 100000 + h[i];
    }

    protected void scenery(Canvas c) {
        bg(c, W, H, 0xFF4A1F3F, 0xFF8A2F2A);
        glow(c, cx, H, W * 0.6f, 0x88FF7A2E);
        Scene.peaks(c, W, H, 330, 0xFF5A2A48, false, 4);
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            glow(c, x, cy, half * 2.2f, 0x55100410);
            box(c, x - half - 26, -30, x + half + 26, H + 30, 0, edge(0xFF6A4458));
            gbox(c, x - half - 22, -30, x + half + 22, H + 30, 0, 0xFF7A5068, 0xFF5A3048);
            Scene.skin(c, Scene.STONE, x - half - 22, -30, x + half + 22, H + 30, 0);
            for (float y = 0; y < H; y += 46) for (int e = -1; e <= 1; e += 2) line(c, x + e * (half + 2), y, x + e * (half + 20), y + 5, 3, 0x66301028);
            gbox(c, x - half, -30, x + half, H + 30, 0, 0xFF3A1A34, 0xFF6A2430);
            Scene.skin(c, Scene.STONE, x - half, -30, x + half, H + 30, 0);
        }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float x = lx(i), sc = cam * 0.92f % 74;
            c.save();
            c.clipRect(x - half - 26, -20, x + half + 26, H + 20);
            for (int k = -1; k < 11; k++) for (int e = -1; e <= 1; e += 2) {
                float yy = k * 74 + sc + (e > 0 ? 30 : 0);
                box(c, x + e * (half + 11) - 9, yy, x + e * (half + 11) + 9, yy + 62, 6, 0xFF8F6078);
                box(c, x + e * (half + 11) - 6, yy + 4, x + e * (half + 11) + 5, yy + 10, 2, 0x44FFFFFF);
            }
            for (int k = 0; k < S; k++) {
                float yy = y(sh[k]);
                if (yy < -50 || yy > H + 50) continue;
                if (Math.abs(ss[k]) == 2) {
                    if (got[i][k]) continue;
                    float gx = x + ss[k] / 2 * (half - 27), b = sin(time * 5 + k) * 4;
                    glow(c, gx, yy + b, 40, 0xAA9FE8FF);
                    c.save();
                    c.rotate(-30, gx, yy + b);
                    oval(c, gx, yy + b, 10, 19, INK);
                    oval(c, gx, yy + b, 7, 16, 0xFFBFF0FF);
                    line(c, gx, yy + b - 10, gx, yy + b + 22, 3, 0xFF5FA8D0);
                    c.restore();
                    continue;
                }
                float wx = x + ss[k] * half, e = -ss[k];
                for (int q = -1; q <= 1; q++) {
                    float[] p = {wx, yy + q * 17 - 11, wx + e * (q == 0 ? 42 : 31), yy + q * 17, wx, yy + q * 17 + 11};
                    opoly(c, 0xFFE8E0F0, 6, p, 3);
                    poly(c, 0xFFA898C0, wx, yy + q * 17, wx + e * (q == 0 ? 42 : 31), yy + q * 17, wx, yy + q * 17 + 11);
                }
            }
            if (!out[i] && !(safe[i] > 0 && stun[i] <= 0 && (int) (safe[i] * 12) % 2 == 0)) {
                boolean fly = Math.abs(pos[i] - side[i]) > 0.1f;
                float r = Math.min(26, half * 0.36f), bob = fly ? 0 : sin(time * 22 + i) * 3;
                critter(c, i, px(i), py(i) + bob, r, side[i] * 0.4f, -0.8f, stun[i] > 0 ? DIZZY : fly ? HAPPY : h[i] < lava + 190 ? SCARED : CALM, fly ? 1.1f : 1, fly ? 0.92f : 1, fly ? side[i] * 26 : -side[i] * 10);
            }
            c.restore();
            if (!out[i]) otext(c, Tr.f("# m", Math.round(h[i] / 50)), x, ay + 20, 26, LIGHT[i]);
            else otext(c, "TOASTED", x, cy, fit("TOASTED", 40, lane - 40), 0xFFFF9A6A);
        }
        // lava on top of everything
        float ly = y(lava);
        if (ly < H + 40) {
            glow(c, cx, ly, W * 0.55f, 0x66FF9A2E);
            gbox(c, -20, ly, W + 20, H + 60, 0, 0xFFFFB02E, 0xFFD8301E);
            for (float x = -30; x < W + 40; x += 52) {
                float w = sin(time * 3 + x * 0.03f) * 7;
                oval(c, x, ly + w, 36, 13, 0xFFFFE27A);
                oval(c, x + 8, ly + 8 + w, 36, 12, 0xFFFF9A2E);
            }
            for (int k = 0; k < 9; k++) {
                float q = (time * 0.6f + k * 0.37f) % 1, x = (k * 313 + 80) % W;
                circ(c, x, ly + 50 - q * 34, 11 * q, 0xFFFFD23F);
            }
        }
    }
}
