package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** One letter or its twin as well? */
public class TwinLetters extends Quest {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4];
    final String[] word = new String[4], full = new String[4], let = new String[4], why = new String[4];
    final boolean[] two = new boolean[4];

    protected void init() {
        theme = Scene.FAIR;
        paper = 0xFFFFE8D8;
        desk = 0xFFA85A4A;
        for (int i = 0; i < n; i++) bag[i] = new Bag(Words3.TWINS[lv(i)].length);
        begin(75);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words3.TWINS[lv(i)][at[i]].split("/");
        String w = e[0];
        int k = 1;
        while (!Character.isUpperCase(w.charAt(k))) k++;
        two[i] = k + 1 < w.length() && w.charAt(k + 1) == w.charAt(k);
        let[i] = String.valueOf(w.charAt(k)).toLowerCase();
        word[i] = w.substring(0, k) + "_" + w.substring(k + (two[i] ? 2 : 1));
        full[i] = word[i].replace("_", two[i] ? let[i] + let[i] : let[i]);
        why[i] = why(e.length > 1 ? e[1] : "", let[i], two[i]);
    }

    static String why(String s, String let, boolean two) {
        if (s.equals("*ин")) return "В суффиксе -ин- пишется одна буква Н.";
        if (s.equals("*ан")) return "В суффиксах -ан-, -ян- пишется одна буква Н.";
        if (s.equals("*3")) return "Три исключения с НН: деревянный, оловянный, стеклянный.";
        if (s.equals("*в")) return "Слово-исключение: «ветреный» – с одной Н.";
        if (s.length() > 0) return s + ". Одинаковые буквы встретились: пишем обе.";
        return two ? "Запомни: в этом слове две буквы «" + let + "»." : "Запомни: в этом слове только одна «" + let + "».";
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 186) return;
        boolean t0 = x > MX;
        if (t0 == two[i]) {
            snd(t0 ? Sfx.BOING : Sfx.POP);
            win(i, t0 ? 470 : 232, 170);
        } else {
            bag[i].again(at[i]);
            lose(i, full[i], why[i]);
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1.1f, 3 - sk[i] * 1.1f)) return;
        touch(i, two[i] == knows(i) ? 470 : 232, 250);
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -8; k < 18; k++) rect(c, k * 50, -400, k * 50 + 25, 800, 0x44FFFFFF);
        gbox(c, -500, 318, 1100, 800, 0, 0xFFD89A7A, 0xFFA8684A);
    }

    protected void board(Canvas c, int i) {
        sign(c, MX, 62, 440, 84);
        spell(c, word[i], MX, 62, 52, 400, 0xFF3A2A5E, joy[i] > 0 ? 0xFF2FA85A : 0xFFE8344F, -1, joy[i] > 0 ? two[i] ? let[i] + let[i] : let[i] : null);
        text(c, "one letter or two?", MX, 134, fit("one letter or two?", 22, 420), 0xFF8A4A3A);
        for (int e = 0; e < 2; e++) {
            float x = e == 0 ? 232 : 470;
            slab(c, x - 104, 164, x + 104, 314, 20, 8, e == 0 ? 0xFFFFA85A : 0xFF6FB4FF);
            for (int q = 0; q <= e; q++) {
                float cx0 = x + (e == 0 ? 0 : q * 84 - 42), hop = joy[i] > 0 && two[i] == (e == 1) ? Math.abs(sin(joy[i] * 9 + q)) * 14 : 0;
                critter(c, i, cx0, 212 - hop, 25, 0, 0, mood(i));
                obox(c, cx0 - 26, 238 - hop, cx0 + 26, 296 - hop, 8, WHITE);
                text(c, let[i].toUpperCase(), cx0, 267 - hop, 44, 0xFF3A2A5E);
            }
        }
    }
}
