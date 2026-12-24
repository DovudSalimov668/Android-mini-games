package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A conversation: which reply fits? */
public class SmallTalk extends Choice {
    private final String[] line = new String[4];

    protected void init() {
        theme = Scene.CITY;
        paper = 0xFFD0F0F0;
        desk = 0xFF2F7A8A;
        span = 1.8f;
        bags(sizes(English.TALK));
        begin(90);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] p = English.TALK[grade[i]][at[i]].split("[|]"), no = p[2].split(",");
        // a comma can be a part of a reply: the second wrong one starts with a capital letter
        if (no.length > 2) no = p[2].split(",(?=[A-Z])");
        line[i] = p[0];
        options(i, en(p[1]), en(no[0]), en(no[1]));
        aloud[i] = p[1];
        answer[i] = en(p[1]);
        why[i] = p[3];
    }

    @Override
    float bx(int i, int k) {
        return MX;
    }

    @Override
    float by(int i, int k) {
        return 190 + k * 51;
    }

    @Override
    float bw(int i) {
        return 450;
    }

    @Override
    float bh(int i) {
        return 42;
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 150) say(i, line[i]);
        else super.touch(i, x, y);
    }

    @Override
    protected int goal() {
        return 9;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFBFEAF4, 0xFFE8F8E8);
        java.util.Random r = new java.util.Random(3);
        for (int k = -8; k < 20; k++) {
            float h = 40 + r.nextFloat() * 90;
            rect(c, k * 54, 190 - h, k * 54 + 48, 190, 0x4460A0B8);
        }
        gbox(c, -500, 164, 1100, 800, 0, 0xFF9FCFC0, 0xFF6FA898);
    }

    protected void board(Canvas c, int i) {
        Look.draw(c, GUEST, 160, 108, 32, 1, 0, joy[i] > 0 ? HAPPY : CALM);
        String s = en(joy[i] > 0 ? aloud[i] : line[i]);
        float l = 216, r = 578;
        opoly(c, WHITE, 4, new float[]{l + 6, 78, l - 18, 96, l + 6, 100}, 3);
        obox(c, l, 24, r, 136, 24, joy[i] > 0 ? 0xFFD8FFE0 : WHITE);
        rect(c, l + 1, 82, l + 8, 97, joy[i] > 0 ? 0xFFD8FFE0 : WHITE);
        text(c, s, (l + r) / 2, joy[i] > 0 ? 56 : 80, fit(s, 34, r - l - 34), 0xFF2A3A5A);
        if (joy[i] > 0) {
            String[] two = why[i].split(" – ", 2);
            text(c, two[0], (l + r) / 2, 91, fit(two[0], 21, r - l - 24), 0xFF3A6A5A);
            text(c, "– " + two[1], (l + r) / 2, 117, fit("– " + two[1], 21, r - l - 24), 0xFF3A6A5A);
        }
        buttons(c, i, 0xFF3F9AC0);
    }

    private static final Look GUEST = new Look(9, Look.PENGUIN, 0, 0, 0, 0, 3);
}
