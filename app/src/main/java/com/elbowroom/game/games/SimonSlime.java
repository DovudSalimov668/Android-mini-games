package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The slimes sing a tune. Tap it back, one note longer every round. */
public class SimonSlime extends PadGame {
    static final int[] SC = {0xFFFF6FA5, 0xFF45C4E8, 0xFFFFB02E, 0xFF8A6BE8};
    static final int[] NOTE = {Sfx.N0, Sfx.N1, Sfx.N2, Sfx.N3};
    final int[] seq = new int[40], pos = new int[4], state = new int[4], lit = new int[4];
    final float[] glow = new float[4];
    int len = 3, show, first;
    float clock = 0.9f, over;
    boolean input;
    int sing = -1;

    protected void init() {
        hearts(2);
        limit = 80;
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
        if (seq[pos[i]] == k) {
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
        int k = seq[pos[i]];
        if (chance((1 - sk[i]) * 0.02f * len)) k = (k + 1) % 4;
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
                show = 0;
                sing = -1;
                input = false;
                clock = 0.5f;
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

    protected void panel(Canvas c, int i) {
        for (int k = 0; k < 4; k++) {
            boolean on = !input && sing == k || glow[i] > 0 && lit[i] == k;
            float x = bx(k), y = by(k), r = on ? 74 : 64, sq = on ? 0.82f : 0.72f;
            oval(c, x, y + 16, r * 1.3f + 5, r * sq + 5, INK);
            oval(c, x, y + 16, r * 1.3f, r * sq, on ? mix(SC[k], WHITE, 0.45f) : mix(SC[k], INK, input ? 0.05f : 0.3f));
            circ(c, x - 24, y + 4, 11, WHITE);
            circ(c, x + 24, y + 4, 11, WHITE);
            circ(c, x - 24, y + 5, 6, INK);
            circ(c, x + 24, y + 5, 6, INK);
            if (on) circ(c, x, y + 30, 13, INK);
            else arc(c, x, y + 20, 15, 25, 130, 5, INK);
        }
        if (!input) text(c, "LISTEN", MX, MY + 2, 26, INK);
        else if (state[i] == 0) text(c, pos[i] + "/" + len, MX, MY + 2, 28, INK);
        else text(c, state[i] == 1 ? "DONE" : "OOPS", MX, MY + 2, 28, state[i] == 1 ? 0xFF27934B : 0xFFD93A4A);
    }
}
