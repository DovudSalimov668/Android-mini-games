package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hold to grow a plank, let go to drop it. Too short or too long, and it is a long way down. */
public class PlankYou extends MiniGame {
    static final int M = 40;
    final float[][] gx = new float[4][M], gw = new float[4][M];
    final int[] at = new int[4];
    final float[] len = new float[4], x = new float[4], cam = new float[4], tip = new float[4], fall = new float[4], aim = new float[4];
    /** 0 ready, 1 growing, 2 tipping, 3 walking, 4 falling. */
    final int[] st = new int[4];
    float h;
    /** Bullseyes in a row; every one is worth more than the last. */
    final int[] streak = new int[4];

    protected void init() {
        rushes = true;
        limit = 44;
        h = ah / n;
        for (int i = 0; i < n; i++) {
            float p = 0;
            for (int k = 0; k < M; k++) {
                gw[i][k] = k == 0 ? 90 : Math.max(26, rr(44, 104) - k * 1.6f);
                gx[i][k] = p;
                p += gw[i][k] + rr(70, 250);
            }
            stand(i);
        }
    }

    void stand(int i) {
        st[i] = 0;
        len[i] = 0;
        tip[i] = 0;
        fall[i] = 0;
        x[i] = gx[i][at[i]] + gw[i][at[i]] - 18;
        float gap = gx[i][at[i] + 1] - gx[i][at[i]] - gw[i][at[i]];
        aim[i] = gap + gw[i][at[i] + 1] / 2 + err(i, 40);
        bt[i] = rr(0.15f, 0.55f);
    }

    protected void press(int i) {
        if (st[i] == 0) st[i] = 1;
    }

    protected void release(int i) {
        if (st[i] == 1) {
            st[i] = 2;
            snd(Sfx.TAP);
        }
    }

    protected void bot(int i, float dt) {
        if (st[i] == 0) {
            bt[i] -= dt;
            if (bt[i] < 0) {
                if (held[i]) btn(i, false);
                btn(i, true);
            }
        } else if (st[i] == 1 && len[i] >= aim[i]) btn(i, false);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            int k = at[i];
            float edge = gx[i][k] + gw[i][k];
            if (st[i] == 1) {
                len[i] = Math.min(480, len[i] + 235 * dt);
                if (len[i] >= 480) st[i] = 2;
            } else if (st[i] == 2) {
                tip[i] += dt * 4.5f;
                if (tip[i] >= 1) {
                    tip[i] = 1;
                    st[i] = 3;
                    snd(Sfx.CHOP);
                    fx.shake = Math.max(fx.shake, 3);
                }
            } else if (st[i] == 3) {
                float end = edge + len[i];
                boolean good = end >= gx[i][k + 1] && end <= gx[i][k + 1] + gw[i][k + 1];
                float goal = good ? gx[i][k + 1] + gw[i][k + 1] - 18 : end + 8;
                x[i] = Math.min(goal, x[i] + 420 * dt);
                if (x[i] >= goal) {
                    if (good) {
                        boolean mid = Math.abs(end - gx[i][k + 1] - gw[i][k + 1] / 2) < 9;
                        at[i]++;
                        streak[i] = mid ? streak[i] + 1 : 0;
                        gain(i, mid ? 1 + Math.min(4, streak[i]) : 1, ax + 150, ly(i) - 40);
                        if (mid) {
                            fx.say(ax + 260, ly(i) - 44, streak[i] > 1 ? Tr.f("BULLSEYE x#", streak[i]) : "BULLSEYE", 25, GOLD);
                            snd(Sfx.BELL);
                        }
                        if (at[i] >= M - 2) {
                            finish();
                            return;
                        }
                        stand(i);
                    } else {
                        st[i] = 4;
                        streak[i] = 0;
                        snd(Sfx.LOSE);
                    }
                }
            } else if (st[i] == 4) {
                fall[i] += dt;
                if (fall[i] > 0.9f) stand(i);
            }
            cam[i] += (gx[i][at[i]] - cam[i]) * Math.min(1, dt * 7);
        }
    }

    float ly(int i) {
        int[] row = {3, 0, 2, 1};
        return ay + h * ((n == 4 ? row[i] : n == 2 ? 1 - i : i == 0 ? 2 : i - 1) + 0.72f);
    }

    protected void scenery(Canvas c) {
        Scene.paint(c, Scene.CAVE, W, H, 14);
        for (int i = 0; i < n; i++) {
            float y = ly(i), top = y - h * 0.68f, bot = y + h * 0.24f;
            slab(c, ax - 8, top - 6, ax + aw + 8, bot + 2, 20, 6, DARK[i]);
            c.save();
            c.clipRect(ax, top, ax + aw, bot);
            c.translate(ax, top);
            int sky = mix(0xFF8FD4F6, LIGHT[i], 0.3f);
            gbox(c, 0, 0, aw, bot - top, 0, sky, light(sky, 0.6f));
            Scene.peaks(c, aw, bot - top, (bot - top) * 0.7f, mix(0xFF8AA8D8, COL[i], 0.25f), true, i + 3);
            Scene.hills(c, aw, bot - top + 8, 34, mix(0xFF6FA88F, COL[i], 0.2f), i + 8);
            c.restore();
        }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float y = ly(i), top = y - h * 0.68f, bot = y + h * 0.24f;
            c.save();
            c.clipRect(ax, top, ax + aw, bot);
            float o = ax + 90 - cam[i];
            for (int q = 0; q < 4; q++) Scene.cloud(c, ax + ((q * 390 - cam[i] * 0.4f) % (aw + 300) + aw + 300) % (aw + 300) - 100, top + 26 + q % 2 * 14, 0.34f, 0xFFF4FBFF);
            for (int k = Math.max(0, at[i] - 1); k < M && o + gx[i][k] < ax + aw; k++) {
                float l = o + gx[i][k], r = l + gw[i][k];
                box(c, l - 3.5f, y - 3.5f, r + 3.5f, bot + 20, 5, edge(DARK[i]));
                gbox(c, l, y, r, bot + 20, 3, DARK[i], shade(DARK[i], 0.45f));
                box(c, l, y, r, y + 9, 3, light(COL[i], 0.15f));
                float m = (l + r) / 2;
                box(c, m - 9, y, m + 9, y + 9, 2, GOLD);
                for (float yy = y + 20; yy < bot; yy += 14) line(c, l + 5, yy, l + gw[i][k] * 0.4f, yy, 3, 0x33FFFFFF);
            }
            float e = o + gx[i][at[i]] + gw[i][at[i]] - 3, a = -1.5708f * (1 - tip[i] * tip[i]) + (st[i] == 4 ? Math.min(1, fall[i] * 3) * 1.4f : 0);
            // while growing, tall planks are drawn shorter so that they stay inside the lane
            float dl = st[i] < 2 ? Math.min(len[i], h * 0.6f) : len[i];
            if (len[i] > 1) {
                line(c, e, y, e + cos(a) * dl, y + sin(a) * dl, 15, INK);
                line(c, e, y, e + cos(a) * dl, y + sin(a) * dl, 9, 0xFFC98F55);
                line(c, e, y - 2, e + cos(a) * dl, y + sin(a) * dl - 2, 3, 0xFFF0C08A);
                if (st[i] == 1) {
                    line(c, e, y + 4, e + len[i], y + 4, 3, 0x66FFFFFF);
                    dot(c, e + len[i], y + 2, 7, GOLD);
                }
            }
            float cr = Math.min(24, h * 0.18f), up = st[i] == 3 ? Math.abs(sin(t * 18)) * 6 : 0, gr = st[i] == 1 ? 0.08f : 0;
            critter(c, i, o + x[i], y - cr + fall[i] * fall[i] * 600 - up, cr, 0.8f, 0, st[i] == 4 ? DIZZY : st[i] == 1 ? ANGRY : streak[i] > 1 ? HAPPY : CALM, 1 + gr, 1 - gr, st[i] == 3 ? 9 : st[i] == 4 ? fall[i] * 260 : 0);
            c.restore();
            otext(c, scoreText(i), ax + aw - 56, top + 34, 42, rush ? GOLD : COL[i]);
        }
    }
}
