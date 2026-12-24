package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Pay the exact price with coins. Few coins earn a tip. */
public class GooseShop extends Lesson {
    static final int[] TINT = {0xFFC98A5A, 0xFFB9C3D6, 0xFFB9C3D6, 0xFFFFC93F, 0xFF8FD8A0, 0xFFE8B4A0};
    static final int[] GOODS = {6, 19, 20, 21, 22, 23, 24, 25, 26, 27, 31, 32, 34, 35, 37, 38, 39, 15, 33, 17};
    final int[] want = new int[4], thing = new int[4], second = new int[4], paid = new int[4], first = new int[4], coins = new int[4];
    final int[][] stack = new int[4][40];
    final float[] fly = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.CANDY;
        paper = 0xFFFFE8D0;
        desk = 0xFFB0507A;
        limit = 80;
        for (int i = 0; i < n; i++) ask(i);
    }

    int[] purse(int i) {
        return grade[i] == 0 ? new int[]{1, 2, 5} : grade[i] == 1 ? new int[]{1, 2, 5, 10} : grade[i] == 2 ? new int[]{1, 2, 5, 10, 50} : new int[]{1, 5, 10, 50, 100};
    }

    void ask(int i) {
        int was = thing[i];
        do thing[i] = GOODS[ri(GOODS.length)]; while (thing[i] == was);
        second[i] = -1;
        first[i] = 0;
        paid[i] = coins[i] = 0;
        stale[i] = false;
        int g = grade[i];
        if (g == 0) want[i] = 2 + ri(right[i] < 5 ? 8 : 14);
        else if (g == 1) want[i] = 8 + ri(right[i] < 5 ? 22 : 40);
        else if (g == 2) {
            // give change
            int note = right[i] % 2 == 0 ? 50 : 100;
            first[i] = note - 3 - ri(note == 50 ? 38 : 80);
            want[i] = note - first[i];
        } else {
            do second[i] = GOODS[ri(GOODS.length)]; while (second[i] == thing[i]);
            first[i] = 15 + ri(120);
            want[i] = first[i] + 15 + ri(120);
        }
    }

    /** The fewest coins for the price: big ones first. */
    int fewest(int i) {
        int rest = want[i], k = 0;
        int[] p = purse(i);
        for (int q = p.length - 1; q >= 0; q--) while (rest >= p[q]) {
            rest -= p[q];
            k++;
        }
        return k;
    }

    float px0(int i, int k) {
        int m = purse(i).length;
        return MX + (k - (m - 1) / 2f) * Math.min(100, 450f / m);
    }

    @Override
    protected void tapped(int i, float x, float y) {
        if (y > 226) {
            int[] p = purse(i);
            for (int k = 0; k < p.length; k++) if (Math.abs(x - px0(i, k)) < Math.min(50, 225f / p.length)) {
                stack[i][coins[i]] = p[k];
                coins[i] = Math.min(39, coins[i] + 1);
                paid[i] += p[k];
                fly[i] = 1;
                snd(Sfx.COIN);
                if (paid[i] == want[i]) {
                    snd(Sfx.TILL);
                    boolean neat = coins[i] <= fewest(i);
                    good(i, 470, 120);
                    if (neat) {
                        score[i]++;
                        fx.say(worldX(i, 300), worldY(i, 200), "FEW COINS! +1", 26, GOLD);
                    }
                    ask(i);
                } else if (paid[i] > want[i]) {
                    bad(i, Tr.f("# is more than #", paid[i], want[i]), Tr.f("The right sum was #. Take the big coins first, then the small ones.", want[i]));
                    stale[i] = true;
                }
            }
        } else if (x > 400 && coins[i] > 0) {
            // take the last coin back
            paid[i] -= stack[i][--coins[i]];
            snd(Sfx.CARD);
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!every(i, dt, 0.5f, 1.7f - sk[i] * 0.7f)) return;
        int[] p = purse(i);
        int k = 0;
        for (int q = 0; q < p.length; q++) if (p[q] <= want[i] - paid[i]) k = q;
        if (!chance(0.9f + 0.09f * sk[i])) k = ri(p.length);
        tapped(i, px0(i, k), 280);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            fly[i] = Math.max(0, fly[i] - dt * 5);
            if (stale[i] && card[i] <= 0) ask(i);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -6; k < 14; k++) rect(c, k * 60, -400, k * 60 + 60, 214, k % 2 == 0 ? 0xFFFFE0EC : 0xFFFFF2F6);
        for (int k = -6; k < 14; k++) pie(c, k * 60 + 30, 8, 30, 0, 180, k % 2 == 0 ? 0xFFFF6F8A : WHITE);
        gbox(c, -500, 214, 1100, 800, 0, 0xFFC98A5A, 0xFF8A5434);
        gbox(c, -500, 208, 1100, 222, 0, 0xFFE8B080, 0xFFC98A5A);
    }

    private void tag(Canvas c, float x, float y, String s) {
        c.save();
        c.rotate(-7, x, y);
        obox(c, x - 38, y - 19, x + 38, y + 19, 7, 0xFFFFE27A);
        circ(c, x - 30, y, 3.4f, INK);
        text(c, s, x + 4, y, fit(s, 28, 58), 0xFF8A2A3A);
        c.restore();
    }

    protected void board(Canvas c, int i) {
        goose(c, 158, 206, 27, 1, yay[i] > 0);
        boolean two = second[i] >= 0;
        glow(c, 280, 130, 90, 0x88FFFFFF);
        Pic.draw(c, thing[i], two ? 240 : 280, 128, two ? 0.85f : 1.15f);
        if (two) {
            Pic.draw(c, second[i], 336, 128, 0.85f);
            tag(c, 244, 190, "" + first[i]);
            tag(c, 338, 190, "" + (want[i] - first[i]));
        } else tag(c, 284, 192, "" + (grade[i] == 2 ? first[i] : want[i]));
        // the till
        obox(c, 404, 54, 580, 206, 14, 0xFF5A6A9A);
        gbox(c, 414, 64, 570, 116, 8, 0xFF1A3A2A, 0xFF24503A);
        String s = grade[i] == 2 ? Tr.f("GIVE CHANGE FROM #", first[i] + want[i]) : two ? Tr.t("PAY FOR BOTH") : Tr.t("PAY EXACTLY");
        text(c, s, 351, 34, fit(s, 21, 400), 0xFFA03A5A);
        text(c, "" + paid[i], 492, 91, 40 + fly[i] * 8, paid[i] == 0 ? 0xFF4F8A6A : 0xFF9BFFB4);
        int from = Math.max(0, coins[i] - 10);
        for (int k = from; k < coins[i]; k++) coin(c, 428 + (k - from) % 5 * 32, 142 + (k - from) / 5 * 30, 14, stack[i][k]);
        if (coins[i] > 0) {
            // a tap on the till gives the last coin back
            arc(c, 562, 188, 9, 200, 230, 4, WHITE);
            poly(c, WHITE, 546, 186, 560, 180, 556, 194);
        }
        int[] p = purse(i);
        for (int k = 0; k < p.length; k++) {
            float r = 27 + k * 3;
            oval(c, px0(i, k), 296, r + 6, 9, 0x44201008);
            coin(c, px0(i, k), 272 + sin(time * 2 + k) * 2, r, p[k]);
        }
    }

    private void coin(Canvas c, float x, float y, float r, int v) {
        int col = TINT[v == 1 ? 0 : v == 2 ? 1 : v == 5 ? 2 : v == 10 ? 3 : v == 50 ? 4 : 5];
        circ(c, x, y, r + r * 0.09f + 1, INK);
        gcirc(c, x, y, r, light(col, 0.45f), shade(col, 0.12f));
        ring(c, x, y, r * 0.8f, r * 0.08f, shade(col, 0.3f));
        text(c, "" + v, x, y, fit("" + v, r * 1.05f, r * 1.3f), 0xFF3A2A40);
    }
}
