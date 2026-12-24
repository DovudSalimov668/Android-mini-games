package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Glue or scissors: is it one word or two? */
public class GlueScissors extends Lesson {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4];
    final String[] a = new String[4], b = new String[4];
    final boolean[] one = new boolean[4], stale = new boolean[4];
    final float[] act = new float[4];

    protected void init() {
        theme = Scene.ROOM;
        paper = 0xFFD8F0D0;
        desk = 0xFF3F8A7A;
        limit = 75;
        for (int i = 0; i < n; i++) {
            bag[i] = new Bag(Words.GLUE[grade[i]].length);
            ask(i);
        }
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words.GLUE[grade[i]][at[i]].split("[|/]");
        a[i] = e[0];
        b[i] = e[1];
        one[i] = e[2].equals("+");
        act[i] = 0;
        stale[i] = false;
    }

    static String why(int grade, boolean one) {
        if (grade == 2) return one ? "Без НЕ этого слова не бывает, поэтому пишем вместе." : "НЕ с глаголами пишем отдельно.";
        if (grade == 3) return one ? "Это одно слово – наречие. Пишем вместе, запомни." : "Это два слова. Пишем отдельно, запомни.";
        return one ? "Это приставка, часть слова. Вставить слово между ними нельзя – пишем вместе." : "Это предлог. Перед следующим словом можно вставить ещё одно – пишем отдельно.";
    }

    @Override
    protected void tapped(int i, float x, float y) {
        if (act[i] > 0 || y < 196) return;
        boolean glue = x < MX;
        if (glue == one[i]) {
            act[i] = 0.01f;
            snd(glue ? Sfx.BUILD : Sfx.SLASH);
            good(i, glue ? 230 : 472, 180);
        } else {
            bag[i].again(at[i]);
            bad(i, one[i] ? a[i] + b[i] : a[i] + " " + b[i], why(grade[i], one[i]));
            stale[i] = true;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (act[i] > 0 || !every(i, dt, 1.1f, 3.2f - sk[i] * 1.2f)) return;
        tapped(i, one[i] == knows(i) ? 230 : 472, 260);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            if (stale[i] && card[i] <= 0) ask(i);
            if (act[i] > 0) {
                act[i] += dt * 1.4f;
                if (act[i] > 1) ask(i);
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int r = -10; r < 20; r++) line(c, -500, r * 34, 1100, r * 34, 2, 0x3363A890);
        for (int r = -12; r < 30; r++) line(c, r * 34, -400, r * 34, 800, 2, 0x3363A890);
    }

    protected void board(Canvas c, int i) {
        float size = 50, wa = width(a[i], size), wb = width(b[i], size), all = wa + wb + 40, k = Math.min(1, 410 / all);
        size *= k;
        wa *= k;
        wb *= k;
        float open = act[i] > 0 ? one[i] ? 1 - Math.min(1, act[i] * 4) : 1 + Math.min(1, act[i] * 4) * 1.4f : 1, gap = 20 * open, l = MX - (wa + wb + gap) / 2, tilt = act[i] > 0 && !one[i] ? Math.min(1, act[i] * 4) * 4 : 0;
        for (int e = 0; e < 2; e++) {
            float w = e == 0 ? wa : wb, x = e == 0 ? l + wa / 2 : l + wa + gap + wb / 2;
            float lo = x - w / 2 - (e == 0 ? 22 : gap / 2 + (one[i] && act[i] > 0 ? 2 : 0)), hi = x + w / 2 + (e == 0 ? gap / 2 : 22);
            if (act[i] > 0 && !one[i]) {
                if (e == 0) hi -= 8;
                else lo += 8;
            }
            c.save();
            c.rotate(e == 0 ? -tilt : tilt, x, 98);
            box(c, lo + 4, 66, hi + 4, 140, 4, 0x33103020);
            obox(c, lo, 58, hi, 134, 4, 0xFFFFFBF0);
            text(c, e == 0 ? a[i] : b[i], x, 97, size, e == 0 ? 0xFFD8453F : 0xFF2A4A8A);
            c.restore();
        }
        if (act[i] <= 0) for (int q = 0; q < 5; q++) line(c, l + wa + gap / 2, 62 + q * 15, l + wa + gap / 2, 69 + q * 15, 3, 0xFF9AA8A0);
        text(c, "one word or two?", MX, 170, fit("one word or two?", 22, 420), 0xFF2F6A5A);
        for (int e = 0; e < 2; e++) {
            float x = e == 0 ? 230 : 472, y = 256;
            boolean on = act[i] > 0 && one[i] == (e == 0);
            slab(c, x - 108, 200, x + 108, 314, 20, 8, e == 0 ? 0xFFFFC23F : 0xFF6FC8E8);
            c.save();
            c.translate(x - 62, y - (on ? sin(act[i] * 3.14f) * 20 : 0));
            if (e == 0) {
                // a tube of glue
                c.rotate(24);
                obox(c, -17, -22, 17, 30, 7, WHITE);
                box(c, -13, -4, 13, 14, 3, 0xFFFF7A5A);
                float[] p = {-13, -22, 13, -22, 5, -40, -5, -40};
                opoly(c, 0xFFFF7A5A, 4, p, 4);
            } else {
                float s = 16 + (on ? sin(act[i] * 26) * 10 : 4);
                for (int q = -1; q <= 1; q += 2) {
                    c.save();
                    c.rotate(q * s);
                    float[] p = {-5, 4, 5, 4, 3, -42, 0, -46, -3, -42};
                    opoly(c, 0xFFDDE4F2, 4, p, 5);
                    ring(c, q * 3, 20, 11, 11, INK);
                    ring(c, q * 3, 20, 11, 6, 0xFFFF5F6D);
                    c.restore();
                }
                circ(c, 0, 0, 3, INK);
            }
            c.restore();
            String s = e == 0 ? "ВМЕСТЕ" : "ОТДЕЛЬНО";
            otext(c, s, x + 30, y, fit(s, 30, 130), WHITE);
        }
    }
}
