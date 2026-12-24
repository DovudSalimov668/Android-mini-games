package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** am, is, are, have, do: one word is missing in the sentence. */
public class GrammarKeys extends Choice {
    private final String[] text = new String[4], ru = new String[4];

    protected void init() {
        theme = Scene.LAB;
        paper = 0xFFD8E4F8;
        desk = 0xFF3F4F8A;
        span = 1.5f;
        bags(sizes(English.GAP));
        begin(90);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String e = English.GAP[grade[i]][at[i]];
        String[] p = e.split("[|]"), no = p[2].split(",");
        text[i] = p[0];
        ru[i] = p[3];
        options(i, en(p[1]), en(no[0]), en(no[1]));
        aloud[i] = English.gap(e);
        answer[i] = en(aloud[i]);
        why[i] = English.RULE.get(p.length > 4 ? p[4] : p[1]);
    }

    @Override
    protected int goal() {
        return 10;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -5; k < 12; k++) line(c, -400, k * 56, 1000, k * 56, 2, 0x336A7AB8);
        obox(c, 118, 16, 584, 206, 20, 0xFF2A3560);
        gbox(c, 128, 26, 574, 196, 14, 0xFF16204A, 0xFF24306A);
    }

    protected void board(Canvas c, int i) {
        String s = en(joy[i] > 0 ? aloud[i] : text[i].replace("_", "___"));
        text(c, s, MX, 86, fit(s, 40, 420), joy[i] > 0 ? 0xFF8CF2A8 : 0xFFFFF0B8);
        text(c, ru[i], MX, 152, fit(ru[i], 24, 420), 0xFFA8B8F0);
        buttons(c, i, 0xFF6A7AE8);
    }
}
