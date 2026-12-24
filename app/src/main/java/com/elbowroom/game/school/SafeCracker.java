package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The number of the safe is hidden in an equation. */
public class SafeCracker extends Quest {
    final String[] text = new String[4], why = new String[4], way = new String[4], typed = {"", "", "", ""};
    final int[] value = new int[4];
    final float[] shake = new float[4];

    protected void init() {
        theme = Scene.LAB;
        paper = 0xFFB8C4DC;
        desk = 0xFF3A4260;
        span = 1.3f;
        begin(85);
    }

    void ask(int i) {
        String was = text[i], t = Sums.times(), d = Sums.over();
        int g = grade[i];
        do {
            int k = g < 2 ? ri(3) : g == 2 ? ri(6) : 3 + ri(6), a, b;
            int top = g == 0 ? 10 : g == 1 ? 60 : 90;
            if (k == 0) {
                a = 1 + ri(top - 1);
                b = 1 + ri(top);
                set(i, "x + " + b + " = " + (a + b), a, a + b + " − " + b, "To find a part of a sum, take the other part away from the sum.");
            } else if (k == 1) {
                a = 2 + ri(top);
                b = 1 + ri(a - 1);
                set(i, "x − " + b + " = " + (a - b), a, a - b + " + " + b, "To find what it was before, add what was taken away.");
            } else if (k == 2) {
                a = 2 + ri(top);
                b = 1 + ri(a - 1);
                set(i, a + " − x = " + (a - b), b, a + " − " + (a - b), "To find what was taken away, take the rest away from the whole.");
            } else if (k == 3) {
                a = 2 + ri(8);
                b = 2 + ri(8);
                set(i, "x" + t + b + " = " + a * b, a, a * b + d + b, "To find a factor, divide the product by the other factor.");
            } else if (k == 4) {
                a = 2 + ri(8);
                b = 2 + ri(8);
                set(i, "x" + d + b + " = " + a, a * b, a + t + b, "To find the number that was divided, multiply the answer by the divisor.");
            } else if (k == 5) {
                a = 2 + ri(8);
                b = 2 + ri(8);
                set(i, a * b + d + "x = " + a, b, a * b + d + a, "To find the divisor, divide the number by the answer.");
            } else if (k == 6) {
                a = 2 + ri(8);
                b = 2 + ri(8);
                int e = 1 + ri(20);
                set(i, "x" + t + b + " + " + e + " = " + (a * b + e), a, "(" + (a * b + e) + " − " + e + ")" + d + b, "Go backwards: first take away what was added, then divide.");
            } else if (k == 7) {
                a = 2 + ri(8);
                b = 2 + ri(8);
                int e = 1 + ri(12);
                set(i, "(x − " + e + ")" + t + b + " = " + a * b, a + e, a * b + d + b + " + " + e, "Go backwards: first divide, then add.");
            } else {
                a = 3 + ri(9);
                b = 12 + ri(8);
                set(i, "x" + t + a + " = " + a * b, b, a * b + d + a, "To find a factor, divide the product by the other factor.");
            }
        } while (text[i].equals(was));
        typed[i] = "";
    }

    private void set(int i, String s, int v, String w, String r) {
        text[i] = s;
        value[i] = v;
        way[i] = "x = " + w + " = " + v;
        why[i] = r;
    }

    @Override
    void touch(int i, float x, float y) {
        int k = key(x, y);
        if (k < 0) return;
        if (k == 10) typed[i] = "";
        else if (k < 10) {
            if (typed[i].length() < 3) typed[i] += k;
        } else {
            if (typed[i].length() == 0) return;
            if (Integer.parseInt(typed[i]) == value[i]) {
                snd(Sfx.CHEST);
                win(i, 480, 100);
            } else {
                snd(Sfx.METAL);
                lose(i, way[i], Tr.t(why[i]));
            }
            return;
        }
        snd(Sfx.TICK);
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.7f, 1.9f - sk[i] * 0.7f)) return;
        String s = String.valueOf(value[i]);
        int k = typed[i].length() < s.length() ? s.charAt(typed[i].length()) - '0' : 11;
        if (k < 10 && !chance(0.88f + 0.11f * sk[i])) k = ri(10);
        touch(i, keyX(k), keyY(k));
    }

    @Override
    protected int goal() {
        return 7;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && typed[i].length() > 0;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFC8D2E8, 0xFF8490B0);
        for (int k = 0; k < 10; k++) for (int r = 0; r < 5; r++) circ(c, -60 + k * 90, -20 + r * 90, 5, 0x44303858);
        obox(c, 398, 18, 578, 218, 16, 0xFF5A6484);
        gbox(c, 410, 30, 566, 206, 10, 0xFF7F8CB4, 0xFF4F5A80);
    }

    protected void board(Canvas c, int i) {
        sign(c, 252, 74, 264, 100);
        text(c, text[i], 252, 75, fit(text[i], 40, 238), 0xFF3A2A5E);
        obox(c, 130, 146, 374, 212, 12, 0xFF1A2A30);
        text(c, "x = " + (typed[i].length() == 0 ? "?" : typed[i]), 252, 179, 40, 0xFF9BFFB4);
        // the door swings open
        float f = clamp(joy[i] * 2.4f, 0, 1);
        if (f > 0) {
            box(c, 418, 38, 558, 198, 8, 0xFF1A1428);
            glow(c, 488, 130, 80, 0xCCFFD86A);
            for (int k = 0; k < 9; k++) circ(c, 450 + k * 37 % 80, 176 - k / 4 * 17, 11, k % 2 == 0 ? GOLD : 0xFFF2A51E);
            star(c, 488, 112, 20, time, WHITE);
        }
        float w = 1 - f * 0.86f;
        c.save();
        c.translate(418, 0);
        c.scale(w, 1);
        obox(c, 0, 38, 140, 198, 8, 0xFF98A6CC);
        circ(c, 74, 118, 40, INK);
        gcirc(c, 74, 118, 36, 0xFFE4EAF8, 0xFF9AA6C4);
        float a = typed[i].length() * 1.3f + time * 0.2f;
        for (int k = 0; k < 5; k++) line(c, 74, 118, 74 + cos(a + k * 1.257f) * 30, 118 + sin(a + k * 1.257f) * 30, 6, 0xFF5A6484);
        circ(c, 74, 118, 10, 0xFFE8344F);
        c.restore();
        keys(c, true);
    }
}
