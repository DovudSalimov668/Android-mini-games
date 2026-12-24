package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Is a silent letter hiding in the word, or is it only a ghost? */
public class GhostLetter extends Quest {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4];
    final String[] word = new String[4], check = new String[4];
    final char[] let = new char[4];
    final boolean[] real = new boolean[4];

    protected void init() {
        theme = Scene.DUSK;
        paper = 0xFF4A4480;
        desk = 0xFF241F4A;
        for (int i = 0; i < n; i++) bag[i] = new Bag(Words3.SILENT[lv(i)].length);
        begin(75);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words3.SILENT[lv(i)][at[i]].split("/");
        word[i] = e[0];
        let[i] = e[1].charAt(0);
        real[i] = e[2].equals("+");
        check[i] = e[3];
    }

    static String why(String check, boolean real, char let) {
        if (check.equals("!")) return real ? "Букву «" + let + "» не слышно, но она пишется. Запомни это слово." : "Буквы «" + let + "» здесь нет. Запомни это слово.";
        return "Проверь: «" + check + "». " + (real ? "Здесь букву «" + let + "» слышно, значит, пиши её." : "Буквы «" + let + "» не слышно, значит, её нет.");
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 190) return;
        boolean yes = x < MX;
        if (yes == real[i]) {
            snd(yes ? Sfx.MAGIC : Sfx.WHOOSH);
            win(i, yes ? 232 : 470, 180);
        } else {
            bag[i].again(at[i]);
            lose(i, word[i].replace("_", real[i] ? String.valueOf(let[i]) : ""), why(check[i], real[i], let[i]));
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1.2f, 3.2f - sk[i] * 1.2f)) return;
        touch(i, real[i] == knows(i) ? 232 : 470, 260);
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF3A3474, 0xFF6A5AA8);
        dot(c, 548, 48, 26, 0xFFFFF0C0);
        java.util.Random r = new java.util.Random(8);
        for (int k = 0; k < 40; k++) circ(c, -100 + r.nextFloat() * 800, -80 + r.nextFloat() * 260, 1.3f, 0xAAFFFFFF);
        Scene.hills(c, 700, 330, 60, 0xFF2A2458, 5);
    }

    private static void ghost(Canvas c, float x, float y, float s, int col, String let) {
        float w = s * 0.8f, wob = sin(time * 4 + x) * 3;
        float[] p = {x - w, y + s, x - w, y - s * 0.2f, x - w * 0.7f, y - s * 0.85f, x, y - s * 1.1f, x + w * 0.7f, y - s * 0.85f, x + w, y - s * 0.2f, x + w, y + s, x + w * 0.6f, y + s * 0.74f + wob, x + w * 0.2f, y + s, x - w * 0.2f, y + s * 0.74f - wob, x - w * 0.6f, y + s};
        opoly(c, col, 5, p, 11);
        for (int e = -1; e <= 1; e += 2) circ(c, x + e * w * 0.36f, y - s * 0.5f, s * 0.11f, INK);
        text(c, let, x, y + s * 0.18f, s * 0.95f, 0xFF3A2A5E);
    }

    protected void board(Canvas c, int i) {
        sign(c, 330, 62, 400, 84);
        spell(c, word[i], 330, 62, 52, 360, 0xFF3A2A5E, joy[i] > 0 ? 0xFF2FA85A : 0xFFE8344F, -1, joy[i] > 0 ? real[i] ? String.valueOf(let[i]) : "" : null);
        if (joy[i] <= 0) text(c, "is there a hidden letter?", MX, 130, fit("is there a hidden letter?", 22, 420), 0xFFE8E0FF);
        String l = String.valueOf(let[i]).toUpperCase();
        for (int e = 0; e < 2; e++) {
            float x = e == 0 ? 232 : 470, hop = sin(time * 2 + e * 2) * 4;
            slab(c, x - 104, 180, x + 104, 314, 20, 8, e == 0 ? 0xFF5FC88A : 0xFF8A84C8);
            boolean flee = e == 1 && joy[i] > 0 && !real[i];
            ghost(c, x - 50, 246 + hop - (flee ? joy[i] * 160 : 0), 36, e == 0 ? 0xFFF4F2FF : alpha(0xFFD8D4F4, flee ? 1 - joy[i] : 0.7f), l);
            if (e == 1) line(c, x - 86, 280, x - 14, 212, 7, 0xFFE8344F);
            text(c, e == 0 ? "ЕСТЬ" : "НЕТ", x + 44, 246, 32, WHITE);
        }
    }
}
