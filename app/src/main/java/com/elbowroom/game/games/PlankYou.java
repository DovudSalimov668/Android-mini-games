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

    protected void init() {
        limit = 42;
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
                    snd(Sfx.TAP);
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
                        gain(i, mid ? 2 : 1, ax + 150, ly(i) - 40);
                        if (mid) fx.say(ax + 230, ly(i) - 40, "BULLSEYE", 24, WHITE);
                        if (at[i] >= M - 2) {
                            finish();
                            return;
                        }
                        stand(i);
                    } else {
                        st[i] = 4;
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

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF26547C);
        for (int i = 0; i < n; i++) {
            float y = ly(i), top = y - h * 0.68f, bot = y + h * 0.24f;
            obox(c, ax, top, ax + aw, bot, 18, mix(0xFFBFE6F5, LIGHT[i], 0.5f));
            c.save();
            c.clipRect(ax, top, ax + aw, bot);
            float o = ax + 90 - cam[i];
            for (int q = 0; q < 6; q++) circ(c, ax + ((q * 260 - cam[i] * 0.4f) % (aw + 300) + aw + 300) % (aw + 300) - 100, top + 30, 22, 0x88FFFFFF);
            for (int k = Math.max(0, at[i] - 1); k < M && o + gx[i][k] < ax + aw; k++) {
                float l = o + gx[i][k];
                rect(c, l - 3, y - 3, l + gw[i][k] + 3, bot + 9, INK);
                rect(c, l, y, l + gw[i][k], bot + 9, DARK[i]);
                rect(c, l, y, l + gw[i][k], y + 8, COL[i]);
                rect(c, l + gw[i][k] / 2 - 6, y, l + gw[i][k] / 2 + 6, y + 8, WHITE);
            }
            float e = o + gx[i][at[i]] + gw[i][at[i]] - 3, a = -1.5708f * (1 - tip[i] * tip[i]) + (st[i] == 4 ? Math.min(1, fall[i] * 3) * 1.4f : 0);
            // while growing, tall planks are drawn shorter so that they stay inside the lane
            float dl = st[i] < 2 ? Math.min(len[i], h * 0.6f) : len[i];
            if (len[i] > 1) {
                line(c, e, y, e + cos(a) * dl, y + sin(a) * dl, 13, INK);
                line(c, e, y, e + cos(a) * dl, y + sin(a) * dl, 7, 0xFFE2A25B);
                if (st[i] == 1) ring(c, e + len[i], y, 9, 5, 0x66FFFFFF);
            }
            float cr = Math.min(22, h * 0.17f);
            critter(c, i, o + x[i], y - cr + fall[i] * fall[i] * 600 - (st[i] == 3 ? Math.abs(sin(t * 18)) * 5 : 0), cr, 0.8f, 0, st[i] == 4 ? DIZZY : st[i] == 1 ? ANGRY : CALM);
            c.restore();
            otext(c, scoreText(i), ax + aw - 50, top + 36, 40, COL[i]);
        }
    }
}
