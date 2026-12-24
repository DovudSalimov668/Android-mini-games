package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hundreds, tens and ones on an abacus. */
public class Abacus extends Quest {
    static final int[] TINT = {0xFFFFC23F, 0xFF5FB4FF, 0xFFFF7A8A, 0xFF8FDC6A};
    final int[] want = new int[4];
    final int[][] set = new int[4][4];
    final String[] text = new String[4];
    final int[] hand = {-1, -1, -1, -1};

    protected void init() {
        theme = Scene.STAGE;
        paper = 0xFFFFE8C0;
        desk = 0xFF7A3F5A;
        begin(80);
    }

    int rods(int i) {
        return grade[i] < 2 ? 2 : grade[i] == 2 ? 3 : 4;
    }

    void ask(int i) {
        int g = grade[i], was = want[i], k = ri(100);
        do want[i] = g == 0 ? 10 + ri(40) : g == 1 ? 10 + ri(90) : g == 2 ? 100 + ri(900) : 1000 + ri(9000); while (want[i] == was);
        // a zero in the middle is what one stumbles over
        if (g == 2 && k < 25) want[i] = (1 + ri(9)) * 100 + ri(10);
        if (g == 3 && k < 30) want[i] = (1 + ri(9)) * 1000 + ri(100);
        int v = want[i];
        if (k % 3 == 0 && g > 0) text[i] = name(v);
        else if (k % 3 == 1) text[i] = g < 2 || chance(0.4f) ? Tr.f("# tens, # ones", v / 10, v % 10) : v > 999 ? Tr.f("# hundreds, # ones", v / 100, v % 100) : Tr.f("# hundreds, # tens, # ones", v / 100, v / 10 % 10, v % 10);
        else text[i] = String.valueOf(v);
        for (int q = 0; q < 4; q++) set[i][q] = 0;
        hand[i] = -1;
    }

    /** The number in words. */
    static String name(int v) {
        return Tr.ru ? russian(v) : english(v);
    }

    private static String russian(int v) {
        String[] one = {"", "один", "два", "три", "четыре", "пять", "шесть", "семь", "восемь", "девять", "десять", "одиннадцать", "двенадцать", "тринадцать", "четырнадцать", "пятнадцать", "шестнадцать", "семнадцать",
                "восемнадцать", "девятнадцать"}, ten = {"", "", "двадцать", "тридцать", "сорок", "пятьдесят", "шестьдесят", "семьдесят", "восемьдесят", "девяносто"},
                hun = {"", "сто", "двести", "триста", "четыреста", "пятьсот", "шестьсот", "семьсот", "восемьсот", "девятьсот"};
        int t = v / 1000, r = v % 100;
        String s = t == 0 ? "" : t == 1 ? "одна тысяча" : t == 2 ? "две тысячи" : t < 5 ? one[t] + " тысячи" : one[t] + " тысяч";
        s += " " + hun[v / 100 % 10] + " " + (r < 20 ? one[r] : ten[r / 10] + " " + one[r % 10]);
        return s.trim().replaceAll(" +", " ");
    }

    private static String english(int v) {
        String[] one = {"", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen"},
                ten = {"", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"};
        int r = v % 100;
        String low = r < 20 ? one[r] : ten[r / 10] + (r % 10 > 0 ? "-" + one[r % 10] : ""), s = v / 1000 > 0 ? one[v / 1000] + " thousand " : "";
        if (v / 100 % 10 > 0) s += one[v / 100 % 10] + " hundred ";
        return (s + (s.length() > 0 && r > 0 ? "and " : "") + low).trim();
    }

    /** Rod q counts 10 to the power of q; the ones are on the right. */
    float rx(int i, int q) {
        int m = rods(i);
        return 286 + ((m - 1) / 2f - q) * (m == 4 ? 78 : 92);
    }

    @Override
    void touch(int i, float x, float y) {
        if (x > 470 && y > 214) {
            int v = 0;
            for (int q = rods(i) - 1; q >= 0; q--) v = v * 10 + set[i][q];
            if (v == want[i]) {
                snd(Sfx.BELL);
                win(i, 286, 110);
            } else {
                String s = grade[i] == 3 ? Tr.f("# thousands, # hundreds, # tens, # ones", want[i] / 1000, want[i] / 100 % 10, want[i] / 10 % 10, want[i] % 10)
                        : grade[i] == 2 ? Tr.f("# hundreds, # tens, # ones", want[i] / 100, want[i] / 10 % 10, want[i] % 10) : Tr.f("# tens, # ones", want[i] / 10, want[i] % 10);
                lose(i, String.valueOf(want[i]), Tr.f("You have set #. The right one:", v) + " " + s + ".");
            }
            return;
        }
        if (y < 88) return;
        for (int q = 0; q < rods(i); q++) if (Math.abs(x - rx(i, q)) < 40) {
            hand[i] = q;
            slide(i, y);
        }
    }

    private void slide(int i, float y) {
        int v = (int) clamp((306 - y) / 21 + 0.5f, 0, 9), q = hand[i];
        if (v != set[i][q]) snd(Sfx.TAP);
        set[i][q] = v;
    }

    @Override
    protected void move(int i, float x, float y) {
        if (hand[i] >= 0 && open(i) && card[i] <= 0) slide(i, y);
    }

    @Override
    protected void up(int i, float x, float y) {
        hand[i] = -1;
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.8f, 2 - sk[i] * 0.7f)) return;
        for (int q = rods(i) - 1; q >= 0; q--) {
            int d = ColumnSum.digit(want[i], q);
            if (set[i][q] != d) {
                set[i][q] = d;
                return;
            }
        }
        if (!knows(i)) set[i][0] = (set[i][0] + 1) % 10;
        touch(i, 530, 270);
    }

    @Override
    protected int goal() {
        return 7;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && set[i][1] > 2 && set[i][0] == 0;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -6; k < 14; k++) gbox(c, k * 60, -400, k * 60 + 30, 800, 0, 0x33FFFFFF, 0x11FFFFFF);
        obox(c, 118, 300, 454, 326, 9, 0xFF9A5A34);
        obox(c, 118, 84, 454, 98, 7, 0xFF9A5A34);
        for (int e = 0; e < 2; e++) obox(c, e == 0 ? 118 : 440, 84, e == 0 ? 132 : 454, 326, 6, 0xFFB87044);
    }

    protected void board(Canvas c, int i) {
        sign(c, MX, 42, 450, 58);
        text(c, text[i], MX, 43, fit(text[i], 36, 418), 0xFF3A2A5E);
        for (int q = 0; q < rods(i); q++) {
            float x = rx(i, q);
            line(c, x, 98, x, 300, 6, 0xFF8A93A8);
            for (int k = 0; k < 9; k++) {
                boolean low = k < set[i][q];
                float y = low ? 290 - k * 21 : 110 + (8 - k) * 9.5f;
                if (low) {
                    oval(c, x, y, 34, 11.5f, INK);
                    oval(c, x, y, 31, 9, TINT[q]);
                    oval(c, x - 9, y - 3, 11, 2.6f, 0x88FFFFFF);
                } else oval(c, x, y, 17, 3.6f, 0x55806A50);
            }
            text(c, String.valueOf(set[i][q]), x, 313, 21, WHITE);
        }
        int v = 0;
        for (int q = rods(i) - 1; q >= 0; q--) v = v * 10 + set[i][q];
        obox(c, 474, 100, 584, 164, 12, 0xFF1A2A30);
        text(c, String.valueOf(v), 529, 132, fit(String.valueOf(v), 40, 94), 0xFF9BFFB4);
        okay(c, 529, 268, 104, 92);
    }
}
