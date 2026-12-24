package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** What the bigger learning games share: a question, a short celebration or a card, the next question. */
abstract class Quest extends Lesson {
    /** The question is over; the next one comes when the card is gone. */
    final boolean[] stale = new boolean[4];
    /** Above zero while a right answer is celebrated. */
    final float[] joy = new float[4];
    float span = 0.9f;

    abstract void ask(int i);

    abstract void touch(int i, float x, float y);

    void life(float dt) {}

    /** 0 for the first two school years, 1 for the third, 2 for the fourth. */
    final int lv(int i) {
        return Math.max(0, grade[i] - 1);
    }

    final void begin(float seconds) {
        limit = seconds;
        for (int i = 0; i < n; i++) ask(i);
    }

    final void win(int i, float x, float y) {
        good(i, x, y);
        joy[i] = 0.01f;
    }

    final void lose(int i, String answer, String why) {
        bad(i, answer, why);
        stale[i] = true;
    }

    final boolean open(int i) {
        return joy[i] <= 0 && !stale[i];
    }

    @Override
    protected final void tapped(int i, float x, float y) {
        if (open(i)) touch(i, x, y);
    }

    @Override
    protected final void tick(float dt) {
        for (int i = 0; i < n; i++) {
            if (joy[i] > 0 && (joy[i] += dt) > span) {
                joy[i] = 0;
                ask(i);
            }
            if (stale[i] && card[i] <= 0) {
                stale[i] = false;
                ask(i);
            }
        }
        life(dt);
    }

    // ---------------------------------------------------------------- number keys: 0..9, 10 erases, 11 is done

    static int key(float x, float y) {
        if (y < 230) return -1;
        int col = (int) clamp((x - 114) / 79, 0, 5), r = y < 279 ? 0 : 1;
        return col == 5 ? 10 + r : (r * 5 + col + 1) % 10;
    }

    static float keyX(int k) {
        return 114 + 79 * ((k >= 10 ? 5 : (k + 9) % 10 % 5) + 0.5f);
    }

    static float keyY(int k) {
        return k == 11 || k != 10 && (k + 9) % 10 >= 5 ? 302 : 255;
    }

    final void keys(Canvas c, boolean done) {
        for (int k = 0; k < (done ? 12 : 11); k++) {
            float x = keyX(k), y = keyY(k);
            slab(c, x - 36, y - 21, x + 36, y + 20, 10, 5, k == 11 ? 0xFF4FD07A : k == 10 ? 0xFFFF8A7A : 0xFF7F8FE0);
            if (k == 11) tick(c, x, y, 13);
            else if (k == 10) {
                line(c, x - 8, y - 8, x + 8, y + 8, 6, WHITE);
                line(c, x + 8, y - 8, x - 8, y + 8, 6, WHITE);
            } else otext(c, String.valueOf(k), x, y, 29, WHITE);
        }
    }

    static void tick(Canvas c, float x, float y, float s) {
        line(c, x - s, y, x - s * 0.25f, y + s * 0.7f, s * 0.42f, WHITE);
        line(c, x - s * 0.25f, y + s * 0.7f, x + s, y - s * 0.7f, s * 0.42f, WHITE);
    }

    /** The big green button for "I am done". */
    final void okay(Canvas c, float x, float y, float w, float h) {
        slab(c, x - w / 2, y - h / 2, x + w / 2, y + h / 2, 15, 7, 0xFF4FD07A);
        tick(c, x, y, h * 0.27f);
    }

    /** Lays words out in centred lines; x, y are the middles, w the widths. Returns the number of lines. */
    static int flow(String[] s, float size, float gap, float max, float top, float step, float[] x, float[] y, float[] w) {
        int from = 0, lines = 0;
        float all = 0;
        for (int k = 0; k <= s.length; k++) {
            float d = k < s.length ? width(s[k], size) : 0;
            if (k == s.length || k > from && all + gap + d > max) {
                float l = MX - all / 2;
                for (int q = from; q < k; q++) {
                    x[q] = l + w[q] / 2;
                    y[q] = top + lines * step;
                    l += w[q] + gap;
                }
                lines++;
                from = k;
                all = 0;
            }
            if (k == s.length) break;
            w[k] = d;
            all += (k > from ? gap : 0) + d;
        }
        return lines;
    }

    /** Russian plural: 1 дом, 2 дома, 5 домов. */
    static String many(int n, String one, String few, String many) {
        int a = n % 10, b = n % 100;
        return n + " " + (a == 1 && b != 11 ? one : a >= 2 && a <= 4 && (b < 12 || b > 14) ? few : many);
    }
}
