package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Three houses: he, she and it. Drag every word home. */
public class ThreeHouses extends Lesson {
    static final String[] WHO = {"ОН", "ОНА", "ОНО"}, MINE = {"мой", "моя", "моё"};
    static final int[] TINT = {0xFF5FA8FF, 0xFFFF7FA8, 0xFFFFC23F};
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], kind = new int[4], to = new int[4];
    final String[] word = new String[4];
    final float[] x = new float[4], y = new float[4], home = new float[4], gx = new float[4], gy = new float[4], sx0 = new float[4], sy0 = new float[4];
    final boolean[] grab = new boolean[4], stale = new boolean[4];

    protected void init() {
        theme = Scene.DUSK;
        paper = 0xFFFFE4C8;
        desk = 0xFF6A4A8A;
        limit = 75;
        for (int i = 0; i < n; i++) {
            String[][] w = Words.GENDER[grade[i]];
            bag[i] = new Bag(w[0].length + w[1].length + w[2].length);
            ask(i);
        }
    }

    void ask(int i) {
        int k = at[i] = bag[i].next();
        kind[i] = 0;
        while (k >= Words.GENDER[grade[i]][kind[i]].length) k -= Words.GENDER[grade[i]][kind[i]++].length;
        word[i] = Words.GENDER[grade[i]][kind[i]][k];
        x[i] = MX;
        y[i] = 74;
        home[i] = 0;
        grab[i] = stale[i] = false;
    }

    static String why(String w, int kind, int grade) {
        String s = "Подставь «" + MINE[kind] + "»: " + MINE[kind] + " " + w + ". Значит, " + WHO[kind].toLowerCase() + ".";
        if (grade == 2 && w.endsWith("мя")) return s + " Слова на -мя – среднего рода.";
        return grade == 3 ? s + " Это слово надо запомнить." : s;
    }

    float hx(int k) {
        return 192 + k * 159;
    }

    @Override
    protected void tapped(int i, float px0, float py0) {
        if (home[i] > 0) return;
        if (py0 > 170) {
            // a tap on a house works as well
            put(i, (int) clamp((px0 - 112) / 159, 0, 2));
            return;
        }
        grab[i] = true;
        gx[i] = px0 - x[i];
        gy[i] = py0 - y[i];
        snd(Sfx.CARD);
    }

    @Override
    protected void move(int i, float px0, float py0) {
        if (!grab[i]) return;
        x[i] = clamp(px0 - gx[i], L + 40, R - 40);
        y[i] = clamp(py0 - gy[i], 50, 300);
        if (y[i] > 176) put(i, (int) clamp((x[i] - 112) / 159, 0, 2));
    }

    @Override
    protected void up(int i, float px0, float py0) {
        grab[i] = false;
    }

    private void put(int i, int k) {
        grab[i] = false;
        to[i] = k;
        sx0[i] = x[i];
        sy0[i] = y[i];
        if (k == kind[i]) {
            home[i] = 0.01f;
            snd(Sfx.DOOR);
            good(i, hx(k), 160);
        } else {
            bag[i].again(at[i]);
            bad(i, MINE[kind[i]] + " " + word[i], why(word[i], kind[i], grade[i]));
            stale[i] = true;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (home[i] > 0 || !every(i, dt, 1.1f, 3.2f - sk[i] * 1.2f)) return;
        tapped(i, hx(knows(i) ? kind[i] : ri(3)), 250);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            if (stale[i]) {
                if (card[i] <= 0) ask(i);
                continue;
            }
            if (home[i] > 0) {
                home[i] += dt * 2.6f;
                if (home[i] > 1.2f) ask(i);
            } else if (!grab[i]) {
                x[i] += (MX - x[i]) * Math.min(1, dt * 8);
                y[i] += (74 - y[i]) * Math.min(1, dt * 8);
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF8A6AC8, 0xFFFFC09A);
        java.util.Random r = new java.util.Random(3);
        for (int k = 0; k < 40; k++) circ(c, -100 + r.nextFloat() * 800, -60 + r.nextFloat() * 190, 1.4f, 0xBBFFFFFF);
        gbox(c, -500, 292, 1100, 800, 0, 0xFF6FAF6A, 0xFF3F7A4A);
        for (int k = 0; k < 3; k++) {
            float x = hx(k);
            oval(c, x, 312, 80, 9, 0x44102010);
            obox(c, x - 60, 214, x + 60, 314, 6, light(TINT[k], 0.45f));
            float[] p = {x - 76, 220, x, 160, x + 76, 220};
            opoly(c, TINT[k], 6, p, 3);
            obox(c, x - 26, 256, x + 26, 314, 8, shade(TINT[k], 0.4f));
            circ(c, x + 17, 288, 3, GOLD);
            for (int e = -1; e <= 1; e += 2) box(c, x + e * 44 - 9, 262, x + e * 44 + 9, 284, 3, 0xFFFFF3B0);
            otext(c, WHO[k], x, 200, 28, WHITE);
            text(c, MINE[k], x, 236, 25, 0xFF3A2A5E);
        }
    }

    protected void board(Canvas c, int i) {
        text(c, "drag the word to its house", MX, 28, fit("drag the word to its house", 20, 420), 0xFFFFF0D8);
        if (stale[i]) return;
        float f = clamp(home[i], 0, 1), px0 = home[i] > 0 ? sx0[i] + (hx(to[i]) - sx0[i]) * f : x[i], py0 = home[i] > 0 ? sy0[i] + (286 - sy0[i]) * f * f : y[i], z = 1 - f * 0.8f;
        if (f >= 1) return;
        float w = Math.max(100, width(word[i], 40) + 44) * z / 2;
        c.save();
        c.rotate(grab[i] ? sin(time * 7) * 2.5f : 0, px0, py0);
        box(c, px0 - w + 4, py0 - 26 * z + 7, px0 + w + 4, py0 + 32 * z + 7, 12, 0x44200830);
        obox(c, px0 - w, py0 - 30 * z, px0 + w, py0 + 30 * z, 13 * z, 0xFFFFFBF0);
        text(c, word[i], px0, py0 + 1, 40 * z, 0xFF3A2A5E);
        c.restore();
    }
}
