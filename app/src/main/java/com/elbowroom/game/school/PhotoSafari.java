package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A photo comes out of the camera. What is on it, in English? */
public class PhotoSafari extends Choice {
    final int[] pic = new int[4];

    protected void init() {
        theme = Scene.JUNGLE;
        paper = 0xFFE2F2C4;
        desk = 0xFF4A6A3A;
        bags(sizes(English.PICTURE));
        begin(75);
    }

    void ask(int i) {
        String[] all = English.PICTURE[grade[i]];
        at[i] = bag[i].next();
        String[] names = new String[all.length];
        for (int k = 0; k < names.length; k++) names[k] = en(all[k].split("/")[0]);
        pic[i] = Integer.parseInt(all[at[i]].split("/")[1]);
        String w = names[at[i]];
        options(i, others(w, names, 3));
        answer[i] = w;
        aloud[i] = w.substring(1);
        why[i] = "На фотографии – «" + aloud[i] + "». Скажи это слово вслух.";
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFCFEFB0, 0xFF8FCF8A);
        Scene.hills(c, 700, 330, 90, 0xFF5FAF6A, 3);
        Scene.tree(c, 160, 190, 0.9f, 0xFF4FA85A);
        Scene.tree(c, 556, 196, 0.8f, 0xFF5FBF5A);
    }

    protected void board(Canvas c, int i) {
        float in = clamp(at(i) * 4, 0, 1);
        c.save();
        c.rotate(-3 + sin(time + i) * 1.5f, MX, 104);
        obox(c, MX - 88, 14, MX + 88, 196, 8, WHITE);
        gbox(c, MX - 76, 26, MX + 76, 168, 4, 0xFFBFE6FF, 0xFFE8F8D8);
        Pic.draw(c, pic[i], MX, 98, 1.12f + (joy[i] > 0 ? sin(joy[i] * 10) * 0.07f : 0));
        text(c, joy[i] > 0 ? answer[i] : "?", MX, 182, fit(answer[i], 24, 150), 0xFF3A2A5E);
        c.restore();
        // the flash
        if (in < 1) box(c, MX - 88, 14, MX + 88, 196, 8, alpha(WHITE, 1 - in));
        buttons(c, i, 0xFF4F9BD8);
    }

    private final float[] age = new float[4];
    private final int[] seen = {-1, -1, -1, -1};

    private float at(int i) {
        return age[i];
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) {
            if (seen[i] != at[i]) {
                seen[i] = at[i];
                age[i] = 0;
            }
            age[i] += dt;
        }
    }
}
