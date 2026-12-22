package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Ten friends, one impostor. Spot it before the others do. */
public class OddOneOut extends PadGame {
    int who, md, ht, odd, kind, round, order;
    float lkx, lky, rest = 0.6f, age;
    final float[] ice = new float[4];
    final int[] got = new int[4];
    final float[] think = new float[4];

    protected void init() {
        limit = 70;
        paper = 0xFFE8F0FF;
        desk = 0xFF3D4F9A;
        round = 0;
    }

    void fresh() {
        round++;
        who = ri(4);
        md = ri(5) == 0 ? HAPPY : CALM;
        ht = ri(HATS);
        odd = ri(10);
        kind = ri(4);
        float a = rr(0, 6.28f);
        lkx = cos(a);
        lky = sin(a);
        if (kind == 2) md = CALM;
        age = order = 0;
        for (int i = 0; i < n; i++) {
            got[i] = 0;
            ice[i] = 0;
            think[i] = rr(0.9f, 2.2f) + (1 - sk[i]) * rr(0.3f, 3.4f);
        }
        snd(Sfx.POP);
    }

    float bx(int k) { return L + 48 + k % 5 * 95; }

    float by(int k) { return 104 + k / 5 * 158; }

    @Override
    protected void down(int i, float x, float y) {
        if (rest > 0 || got[i] != 0 || ice[i] > 0) return;
        for (int k = 0; k < 10; k++) if (Math.abs(x - bx(k)) < 47 && Math.abs(y - by(k)) < 76) {
            if (k == odd) {
                got[i] = 1;
                int p = Math.max(1, 3 - order++);
                point(i, p, bx(k), by(k) - 30, "+" + p);
                pop(i, bx(k), by(k), COL[i], 14);
            } else {
                ice[i] = 1.6f;
                snd(Sfx.BUZZ);
            }
            return;
        }
    }

    protected void bot(int i, float dt) {
        if (rest > 0 || got[i] != 0 || ice[i] > 0 || age < think[i]) return;
        int k = chance(0.5f + sk[i] * 0.5f) ? odd : ri(10);
        down(i, bx(k), by(k));
        think[i] = age + rr(0.4f, 1.2f);
    }

    protected void update(float dt) {
        if (rest > 0) {
            rest -= dt;
            if (rest <= 0) {
                if (round >= 9) finish();
                else fresh();
            }
            return;
        }
        age += dt;
        boolean all = true;
        for (int i = 0; i < n; i++) {
            ice[i] -= dt;
            all &= got[i] != 0;
        }
        if (all || age > 7) rest = 1.1f;
    }

    @Override
    protected int mood(int i) {
        return ice[i] > 0 ? DIZZY : got[i] != 0 ? HAPPY : CALM;
    }

    protected void panel(Canvas c, int i) {
        if (round == 0) {
            otext(c, "FIND THE ODD ONE", MX, MY, 40, WHITE);
            return;
        }
        for (int k = 0; k < 10; k++) {
            boolean o = k == odd;
            int w = o && kind == 0 ? (who + 1) % 4 : who, m = o && kind == 1 ? md == CALM ? ANGRY : CALM : md;
            float q = o && kind == 2 ? -1 : 1;
            int keep = hat[w];
            hat[w] = o && kind == 3 ? (ht + 1) % HATS : ht;
            if (o && (rest > 0 || got[i] != 0)) circ(c, bx(k), by(k) + 4, 52, 0xFFFFD84D);
            // md == HAPPY hides the pupils, so look-direction puzzles force CALM above.
            critter(c, w, bx(k), by(k) + 8, 33, lkx * q, lky * q, m);
            hat[w] = keep;
        }
        if (ice[i] > 0) {
            box(c, L - 6, T, R, B, 18, 0x99BFE4FF);
            otext(c, "FROZEN", MX, MY, 54, WHITE);
        }
    }
}
