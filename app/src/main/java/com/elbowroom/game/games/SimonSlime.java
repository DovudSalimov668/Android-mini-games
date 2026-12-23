package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The slimes sing a tune. Tap it back, one note longer every round, and now and then backwards. */
public class SimonSlime extends PadGame {
    static final int[] SC = {0xFFFF6FA5, 0xFF45C4E8, 0xFFFFB02E, 0xFF8A6BE8};
    static final int[] NOTE = {Sfx.N0, Sfx.N1, Sfx.N2, Sfx.N3};
    final int[] seq = new int[40], pos = new int[4], state = new int[4], lit = new int[4];
    final float[] glow = new float[4];
    int len = 3, show, first;
    float clock = 0.9f, over;
    boolean input;
    int sing = -1;
    /** This round is tapped from the last note to the first. */
    boolean back;

    int want(int i) {
        return seq[back ? len - 1 - pos[i] : pos[i]];
    }

    protected void init() {
        hearts(2);
        theme = Scene.CAVE;
        limit = 84;
        paper = 0xFFE9F7EF;
        desk = 0xFF2F6B5E;
        for (int k = 0; k < 40; k++) seq[k] = ri(4);
    }

    float bx(int k) { return L + 122 + k % 2 * 236; }

    float by(int k) { return 88 + k / 2 * 164; }

    @Override
    protected void down(int i, float x, float y) {
        if (!input || state[i] != 0) return;
        int k = (x < MX ? 0 : 1) + (y < MY ? 0 : 2);
        if (x < L - 10) return;
        lit[i] = k;
        glow[i] = 0.22f;
        if (want(i) == k) {
            snd(NOTE[k]);
            if (++pos[i] == len) {
                state[i] = 1;
                if (first++ == 0) score[i] += 1;
                pop(i, MX, MY, COL[i], 14);
                fx.say(worldX(i, MX), worldY(i, MY), first == 1 ? "FASTEST!" : "YES!", 34, LIGHT[i]);
            }
        } else {
            state[i] = 2;
            snd(Sfx.BUZZ);
            hurt(i, worldX(i, MX), worldY(i, MY));
        }
    }

    protected void bot(int i, float dt) {
        if (!input || state[i] != 0) return;
        if (!every(i, dt, 0.22f, 0.75f - sk[i] * 0.4f)) return;
        int k = want(i);
        if (chance((back ? 1.6f : 1) * (1 - sk[i]) * 0.02f * len)) k = (k + 1) % 4;
        down(i, bx(k), by(k));
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) glow[i] -= dt;
        clock -= dt;
        if (!input) {
            float step = Math.max(0.24f, 0.52f - len * 0.022f);
            if (clock <= 0) {
                if (sing >= 0) {
                    sing = -1;
                    clock = 0.09f;
                } else if (show < len) {
                    sing = seq[show++];
                    snd(NOTE[sing]);
                    clock = step;
                } else {
                    input = true;
                    first = 0;
                    clock = 2.6f + len * 0.75f;
                    for (int i = 0; i < n; i++) pos[i] = state[i] = 0;
                }
            }
            return;
        }
        boolean busy = false;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            if (state[i] == 0 && clock <= 0) {
                state[i] = 2;
                hurt(i, worldX(i, MX), worldY(i, MY));
            }
            busy |= state[i] == 0;
        }
        if (!busy) {
            over += dt;
            if (over > 0.8f) {
                over = 0;
                len++;
                back = len > 4 && chance(0.3f);
                if (back) snd(Sfx.GONG);
                show = 0;
                sing = -1;
                input = false;
                clock = back ? 1.2f : 0.5f;
            }
        }
    }

    @Override
    public float rankValue(int i) {
        return super.rankValue(i) + score[i] * 0.01f;
    }

    @Override
    protected int mood(int i) {
        return out[i] || state[i] == 2 ? DIZZY : state[i] == 1 ? HAPPY : CALM;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -90, 1100, 430, 0, 0xFFD9F7E6, 0xFF8FD8C0);
        for (int k = -9; k < 17; k++) oval(c, 90 + k * 63, 350 - k % 2 * 8, 46, 26, 0xFF6FBF9F);
        for (int k = 0; k < 4; k++) {
            oval(c, bx(k), by(k) + 60, 104, 26, 0x33204030);
            oval(c, bx(k), by(k) + 52, 100, 24, 0xFFB79A6A);
            oval(c, bx(k), by(k) + 48, 92, 19, 0xFFD9BF8A);
        }
        // a mushroom or two
        for (int k = 0; k < 3; k++) {
            float x = 118 + k * 232, y = 172;
            obox(c, x - 5, y - 4, x + 5, y + 14, 3, 0xFFFFF3DA);
            pie(c, x, y, 17, 180, 180, 0xFF8A2F42);
            pie(c, x, y - 1, 13.5f, 180, 180, 0xFFFF5F78);
            circ(c, x - 4, y - 7, 2.6f, WHITE);
            circ(c, x + 5, y - 5, 2, WHITE);
        }
    }

    protected void panel(Canvas c, int i) {
        for (int k = 0; k < 4; k++) {
            boolean on = !input && sing == k || glow[i] > 0 && lit[i] == k;
            float x = bx(k), y = by(k), w = on ? 98 : 84 + sin(time * 3 + k) * 1.5f, h = on ? 62 : 46 - sin(time * 3 + k) * 1.5f, by0 = y + 58;
            int col = on ? mix(SC[k], WHITE, 0.3f) : mix(SC[k], INK, input ? 0 : 0.22f);
            if (on) glow(c, x, y + 20, 130, alpha(SC[k], 0.9f));
            oval(c, x, by0 - h * 0.62f, w * 0.86f + 4, h + 4, edge(SC[k]));
            obox(c, x - w, by0 - h * 0.62f, x + w, by0, h * 0.3f, col);
            oval(c, x, by0 - h * 0.62f, w * 0.86f, h, col);
            box(c, x - w + 3, by0 - h * 0.6f, x + w - 3, by0 - h * 0.24f, h * 0.18f, col);
            lit(c, x, by0 - h * 0.62f, w * 0.86f, h);
            oval(c, x - w * 0.36f, by0 - h * 1.2f, w * 0.17f, h * 0.15f, 0x88FFFFFF);
            for (int s = -1; s <= 1; s += 2) {
                circ(c, x + s * 25, by0 - h * 0.8f, 13, WHITE);
                if (on) arc(c, x + s * 25, by0 - h * 0.76f, 8, 200, 140, 5, INK);
                else {
                    circ(c, x + s * 25, by0 - h * 0.76f, 7, INK);
                    circ(c, x + s * 25 - 2, by0 - h * 0.76f - 3, 2.4f, WHITE);
                }
            }
            if (on) {
                oval(c, x, by0 - h * 0.36f, 13, 12, INK);
                oval(c, x, by0 - h * 0.3f, 8, 6, 0xFFFF7F92);
                for (int q = 0; q < 2; q++) text(c, q == 0 ? "\u266A" : "\u266B", x + (q == 0 ? -92 : 88), y - 6 - 10 * sin(time * 9 + q), 34, INK);
            } else arc(c, x, by0 - h * 0.5f, 13, 25, 130, 5, INK);
        }
        String s = !input ? back ? "BACKWARDS!" : "LISTEN" : state[i] == 0 ? pos[i] + "/" + len : state[i] == 1 ? "DONE" : "OOPS";
        int col = !input ? back ? 0xFFE8559C : 0xFF5A3D9A : state[i] == 0 ? back ? 0xFFE8559C : 0xFF3A3558 : state[i] == 1 ? 0xFF27934B : 0xFFD93A4A;
        float w = width(s, 25) / 2 + 20;
        obox(c, MX - w, MY - 21, MX + w, MY + 21, 20, col);
        text(c, s, MX, MY, 25, WHITE);
    }
}
