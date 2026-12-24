package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** a, an, or nothing at all? */
public class ArticleShop extends Choice {
    private final String[] word = new String[4];

    protected void init() {
        theme = Scene.FAIR;
        paper = 0xFFFFE4EC;
        desk = 0xFFB84F7A;
        bags(sizes(English.ARTICLE));
        begin(75);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String e = English.ARTICLE[grade[i]][at[i]];
        String[] p = e.split("/");
        word[i] = p[0];
        opt[i] = grade[i] < 2 ? new String[]{en("a"), en("an")} : new String[]{en("a"), en("an"), "–"};
        yes[i] = p[1].equals("a") ? 0 : p[1].equals("an") ? 1 : 2;
        aloud[i] = English.article(e);
        answer[i] = en(aloud[i]);
        why[i] = why(p[0], p[1]);
    }

    static String why(String w, String a) {
        if (a.equals("-")) return "Предметов много или их не посчитать по штукам: a и an не нужны.";
        boolean vowel = "aeiou".indexOf(Character.toLowerCase(w.charAt(0))) >= 0;
        if (a.equals("an")) return vowel ? "Слово начинается с гласного звука, поэтому an." : "Буква h здесь не читается, первый звук гласный: an.";
        return vowel ? "Первый звук здесь согласный, хотя буква гласная: a." : "Слово начинается с согласного звука, поэтому a.";
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -9; k < 19; k++) rect(c, k * 46, -400, k * 46 + 23, 800, 0x44FFFFFF);
        gbox(c, -500, 206, 1100, 800, 0, 0xFFC87A5A, 0xFF9A5A42);
    }

    protected void board(Canvas c, int i) {
        caption(c, "what goes before the word?", 34, 24, 0xFFA83F6A);
        float hop = joy[i] > 0 ? Math.abs(sin(joy[i] * 7)) * 10 : 0;
        slab(c, 124, 74 - hop, 578, 170 - hop, 16, 9, 0xFFFFC86A);
        obox(c, 138, 90 - hop, 246, 154 - hop, 12, joy[i] > 0 ? 0xFF7CE08A : 0xFFFFF8E8);
        String a = joy[i] > 0 ? opt[i][yes[i]] : "?";
        text(c, a, 192, 122 - hop, 44, joy[i] > 0 ? 0xFF1F5A34 : 0xFFE8344F);
        text(c, en(word[i]), 412, 122 - hop, fit(en(word[i]), 46, 310), 0xFF4A2A1A);
        buttons(c, i, 0xFFE8609A);
    }
}
