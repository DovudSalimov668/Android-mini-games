package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

/** English games in which one of a few answers is right. The class of a game brings the question and the picture. */
abstract class Choice extends Quest {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], yes = new int[4];
    final String[][] opt = new String[4][];
    /** For the card after a mistake, and for the voice. */
    final String[] answer = new String[4], why = new String[4], aloud = new String[4];

    final void bags(int[] size) {
        for (int i = 0; i < n; i++) bag[i] = new Bag(size[grade[i]]);
    }

    static int[] sizes(String[][] data) {
        int[] k = new int[data.length];
        for (int q = 0; q < k.length; q++) k[q] = data[q].length;
        return k;
    }

    /** The right answer comes first; it is moved to a random place. */
    final void options(int i, String... all) {
        opt[i] = all;
        yes[i] = 0;
        for (int k = all.length - 1; k > 0; k--) {
            int j = ri(k + 1);
            String s = all[k];
            all[k] = all[j];
            all[j] = s;
            yes[i] = yes[i] == k ? j : yes[i] == j ? k : yes[i];
        }
    }

    /** Answers of the same kind that are not the right one. */
    final String[] others(String right, String[] pool, int many) {
        String[] r = new String[many + 1];
        r[0] = right;
        for (int k = 1; k <= many; k++) {
            boolean twin;
            do {
                r[k] = pool[ri(pool.length)];
                twin = false;
                for (int q = 0; q < k; q++) twin |= r[q].equals(r[k]);
            } while (twin);
        }
        return r;
    }

    // four answers lie in two rows, three in one; games with other plans change these

    float bx(int i, int k) {
        int m = opt[i].length;
        return m == 4 ? 232 + k % 2 * 238 : MX + (k - (m - 1) / 2f) * (m == 2 ? 238 : 159);
    }

    float by(int i, int k) {
        return opt[i].length == 4 ? 236 + k / 2 * 58 : 278;
    }

    float bw(int i) {
        return opt[i].length == 3 ? 148 : 226;
    }

    float bh(int i) {
        return opt[i].length == 4 ? 48 : 68;
    }

    @Override
    void touch(int i, float x, float y) {
        for (int k = 0; k < opt[i].length; k++) if (in(x, y, bx(i, k), by(i, k), bw(i) + 8, bh(i) + 8)) {
            if (k == yes[i]) win(i, bx(i, k), by(i, k) - 50);
            else {
                bag[i].again(at[i]);
                lose(i, answer[i], why[i]);
            }
            say(i, aloud[i]);
            return;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1.2f, 3.4f - sk[i] * 1.2f)) return;
        int k = knows(i) ? yes[i] : ri(opt[i].length);
        touch(i, bx(i, k), by(i, k));
    }

    final void buttons(Canvas c, int i, int col) {
        for (int k = 0; k < opt[i].length; k++) {
            boolean ok = joy[i] > 0 && k == yes[i];
            key(c, bx(i, k), by(i, k) - (ok ? Math.abs(sin(joy[i] * 9)) * 8 : 0), bw(i), bh(i), ok ? 0xFF4FD07A : col, opt[i][k], 32, joy[i] > 0 && !ok);
        }
    }

    /** A line of text that fits. */
    static void caption(Canvas c, String s, float y, float size, int col) {
        text(c, s, MX, y, fit(s, size, 440), col);
    }
}
