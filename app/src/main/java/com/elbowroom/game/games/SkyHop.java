package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Crates slide in from the side. Hop on top of each one, and up the tower grows. */
public class SkyHop extends MiniGame {
    static final int K = 60;
    static final float BH = 42, JUMP = 0.56f;
    /** Offsets of the stacked crates and their widths. */
    final float[][] off = new float[4][K];
    final int[] cnt = new int[4], streak = new int[4], look = new int[4];
    final float[] bx = new float[4], bv = new float[4], rest = new float[4], air = new float[4], stun = new float[4], cam = new float[4], lag = new float[4], px0 = new float[4], jolt = new float[4];
    float lane, foot, size;

    protected void init() {
        theme = Scene.SKY;
        rushes = true;
        limit = 42;
        lane = aw / n;
        size = Math.min(58, lane * 0.23f);
        foot = ay + ah - 70;
        for (int i = 0; i < n; i++) {
            cnt[i] = 1;
            air[i] = -1;
            next(i);
        }
    }

    float lx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + lane * ((n == 4 ? four[i] : three[i]) + 0.5f);
    }

    void next(int i) {
        float side = chance(0.5f) ? 1 : -1;
        bx[i] = side * (lane * 0.5f + size);
        bv[i] = -side * (190 + Math.min(260, cnt[i] * 11)) * rr(0.86f, 1.22f);
        rest[i] = rr(0.12f, 0.5f);
        look[i] = ri(4);
        lag[i] = err(i, 0.17f);
    }

    /** Height of the feet above the top of the tower. */
    float lift(int i) {
        return air[i] < 0 ? 0 : sin(air[i] / JUMP * 3.14f) * 96;
    }

    protected void press(int i) {
        if (air[i] < 0 && stun[i] <= 0) {
            air[i] = 0;
            snd(Sfx.JUMP);
        }
    }

    protected void bot(int i, float dt) {
        if (air[i] >= 0 || stun[i] > 0 || rest[i] > 0) return;
        // It lands 0.48 seconds after the press; the crate should be right below by then.
        if (Math.abs(bx[i] - px0[i]) / Math.abs(bv[i]) < 0.475f + lag[i]) botTap(i);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            stun[i] -= dt;
            jolt[i] = Math.max(0, jolt[i] - dt * 5);
            cam[i] += (Math.max(0, cnt[i] - 5) * BH - cam[i]) * Math.min(1, dt * 6);
            float before = lift(i);
            boolean down = air[i] > JUMP / 2;
            if (air[i] >= 0) {
                air[i] += dt;
                if (air[i] > JUMP) {
                    air[i] = -1;
                    snd(Sfx.LAND);
                }
            }
            if (rest[i] > 0) {
                rest[i] -= dt;
                continue;
            }
            bx[i] += bv[i] * dt;
            float d = bx[i] - px0[i], z = lift(i);
            if (Math.abs(d) < size + 14) {
                if (down && before >= BH - 4 && z <= BH + 6 || down && z < BH && before > BH) {
                    // Landed on it: the crate stays where it is.
                    air[i] = -1;
                    boolean perfect = Math.abs(d) < 13;
                    if (cnt[i] >= K - 2) {
                        System.arraycopy(off[i], 20, off[i], 0, K - 20);
                        cnt[i] -= 20;
                        cam[i] -= 20 * BH;
                    }
                    off[i][cnt[i]++] = perfect ? px0[i] : bx[i];
                    px0[i] = off[i][cnt[i] - 1];
                    // A tower that leans too far is pulled back towards the middle of its lane.
                    float edge0 = lane / 2 - size - 14;
                    if (Math.abs(px0[i]) > edge0) px0[i] = off[i][cnt[i] - 1] = Math.signum(px0[i]) * edge0;
                    streak[i] = perfect ? streak[i] + 1 : 0;
                    int p = perfect ? 1 + Math.min(3, streak[i]) : 1;
                    gain(i, p, lx(i) + px0[i], top(i) - 70);
                    if (perfect) {
                        fx.say(lx(i) + px0[i], top(i) - 104, streak[i] > 1 ? Tr.f("PERFECT x#", streak[i]) : "PERFECT", 24, GOLD);
                        snd(Sfx.N0 + Math.min(3, streak[i] - 1));
                    }
                    jolt[i] = 1;
                    fx.puff(lx(i) + px0[i] - size, top(i) + BH, WHITE);
                    fx.puff(lx(i) + px0[i] + size, top(i) + BH, WHITE);
                    next(i);
                } else if (z < BH - 6 && stun[i] <= 0) {
                    // Hit from the side: the top crates fly off.
                    stun[i] = 1;
                    air[i] = -1;
                    streak[i] = 0;
                    int lost = Math.min(2, cnt[i] - 1);
                    cnt[i] -= lost;
                    px0[i] = off[i][cnt[i] - 1];
                    fx.burst(lx(i) + bx[i], top(i), 0xFFC98F55, 18, 380);
                    fx.shake = Math.max(fx.shake, 7);
                    snd(Sfx.CRASH);
                    if (score[i] > 0) gain(i, -Math.min(2, score[i]), lx(i) + px0[i], top(i) - 60);
                    if (human[i] && !mute) Sfx.vibrate(35);
                    next(i);
                    rest[i] = 1;
                }
            }
            if (Math.abs(bx[i]) > lane * 0.5f + size + 30) next(i);
        }
    }

    float top(int i) { return foot - (cnt[i] - 1) * BH + cam[i]; }

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            gbox(c, x - lane / 2 + 7, ay - 8, x + lane / 2 - 7, ay + ah - 4, 22, alpha(LIGHT[i], 0.35f), alpha(COL[i], 0.4f));
            frame(c, x - lane / 2 + 7, ay - 8, x + lane / 2 - 7, ay + ah - 4, 22, 5, COL[i]);
        }
    }

    void crate(Canvas c, float x, float y, int k, int i) {
        int[] col = {0xFFC98F55, 0xFFE8A85A, 0xFFB5785A, 0xFFD9B36A};
        obox(c, x - size, y, x + size, y + BH - 3, 6, col[k]);
        frame(c, x - size + 7, y + 6, x + size - 7, y + BH - 10, 3, 4, shade(col[k], 0.25f));
        line(c, x - size + 11, y + BH - 14, x + size - 11, y + 10, 4, shade(col[k], 0.25f));
        dot(c, x, y + BH / 2 - 2, 7, COL[i]);
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            c.save();
            c.clipRect(x - lane / 2 + 10, ay - 5, x + lane / 2 - 10, ay + ah - 7);
            // clouds that pass by as the tower grows
            for (int k = 0; k < 3; k++) {
                float y = ((k * 260 + cam[i] * 0.5f) % 780) - 60;
                Scene.cloud(c, x + (k - 1) * lane * 0.3f, y, 0.42f, 0xFFFFFFFF);
            }
            float g0 = foot + BH + cam[i];
            if (g0 < H + 60) {
                gbox(c, x - lane / 2, g0 - 4, x + lane / 2, g0 + 90, 0, 0xFF8AD467, 0xFF4F9F4A);
                Scene.bush(c, x - lane * 0.34f, g0, 0.6f, 0xFF57B257);
            }
            float sway = sin(time * 1.6f + i) * Math.min(7, cnt[i] * 0.4f);
            for (int k = Math.max(0, cnt[i] - 13); k < cnt[i]; k++) {
                float q = Math.max(0, k - cnt[i] + 13) / 13f;
                crate(c, x + off[i][k] + sway * q * q, foot - k * BH + cam[i] - (k == cnt[i] - 1 ? jolt[i] * -5 : 0), k * 7 % 4, i);
            }
            float ty = top(i);
            if (rest[i] <= 0) {
                crate(c, x + bx[i], ty - BH, look[i], i);
                float e = -Math.signum(bv[i]);
                for (int k = 0; k < 3; k++) line(c, x + bx[i] + e * (size + 10), ty - BH + 9 + k * 11, x + bx[i] + e * (size + 32 - k % 2 * 9), ty - BH + 9 + k * 11, 4, 0x99FFFFFF);
            } else if (stun[i] <= 0) {
                float e = -Math.signum(bv[i]);
                arrow(c, x + e * (lane / 2 - 34), ty - BH / 2, 13 + sin(time * 16) * 3, e > 0 ? 3.1416f : 0, 0xFFFF5F6D);
            }
            float z = lift(i), r = 26, px1 = x + px0[i] + sway;
            shadow(c, px1, ty + 2, 28 - z * 0.12f);
            critter(c, i, px1, ty - r - 2 - z, r, Math.signum(bx[i] - px0[i]) * 0.8f, z > 0 ? 0.6f : 0, stun[i] > 0 ? DIZZY : z > 0 ? HAPPY : rest[i] <= 0 && Math.abs(bx[i] - px0[i]) < 130 ? SCARED : CALM, 1 - z * 0.001f + jolt[i] * 0.14f, 1 + z * 0.0015f - jolt[i] * 0.14f, 0);
            c.restore();
            otext(c, scoreText(i), x, ay + 30, 46, rush ? GOLD : COL[i]);
        }
    }
}
