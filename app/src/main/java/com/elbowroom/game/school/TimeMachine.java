package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Verbs: what is it in English, and how was it yesterday? */
public class TimeMachine extends Choice {
    private final String[] verb = new String[4], ru = new String[4];

    protected void init() {
        theme = Scene.SPACE;
        paper = 0xFF3A3478;
        desk = 0xFF1A1644;
        bags(sizes(English.VERB));
        begin(75);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] all = English.VERB[grade[i]];
        if (grade[i] < 2) {
            String[] e = all[at[i]].split("="), names = new String[all.length];
            for (int k = 0; k < names.length; k++) names[k] = en(all[k].split("=")[0]);
            verb[i] = ru[i] = e[1];
            aloud[i] = e[0];
            options(i, others(names[at[i]], names, 2));
            answer[i] = en(e[0] + " – " + e[1]);
            why[i] = "«" + e[1] + "» по-английски – «" + e[0] + "».";
            return;
        }
        String[] p = all[at[i]].split("[|]"), no = p[2].split(",");
        verb[i] = en(p[0]);
        ru[i] = p[3];
        aloud[i] = p[1];
        options(i, en(p[1]), en(no[0]), en(no[1]));
        answer[i] = en(p[0] + " – " + p[1]);
        why[i] = why(p[0], p[1]);
    }

    static String why(String v, String past) {
        if (past.equals(v + "ed")) return "Правильный глагол: в прошлом добавляем -ed.";
        if (past.equals(v + "d")) return "Глагол уже кончается на -e: добавляем только -d.";
        if (v.endsWith("y") && past.endsWith("ied")) return "Согласная и -y: меняем -y на -i и добавляем -ed.";
        if (past.endsWith("ed")) return "Короткий слог: согласная удваивается, потом -ed.";
        return "Неправильный глагол: его прошедшее время надо запомнить.";
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF1A1448, 0xFF5A3A94);
        java.util.Random r = new java.util.Random(5);
        for (int k = 0; k < 70; k++) circ(c, -100 + r.nextFloat() * 900, -100 + r.nextFloat() * 560, 1.4f, 0xAAFFFFFF);
    }

    protected void board(Canvas c, int i) {
        boolean past = grade[i] > 1;
        float turn = joy[i] > 0 ? joy[i] * 500 : time * 40;
        for (int e = 0; e < 2; e++) {
            float x = e == 0 ? 210 : 492;
            for (int k = 0; k < 3; k++) arc(c, x, 126, 80 - k * 9, turn * (e == 0 ? 1 : -1) + k * 100, 210, 6, alpha(e == 0 ? 0xFF6FD0FF : 0xFFFFB05A, 0.9f - k * 0.25f));
        }
        text(c, verb[i], 210, 120, fit(verb[i], 34, 122), WHITE);
        if (past) text(c, ru[i], 210, 150, fit(ru[i], 17, 112), 0xFFB8C8F8);
        text(c, past ? "today" : "in Russian", 210, 22, fit(past ? "today" : "in Russian", 20, 180), 0xFF9FE0FF);
        text(c, past ? "yesterday" : "in English", 492, 22, fit(past ? "yesterday" : "in English", 20, 180), 0xFFFFCF9A);
        String a = joy[i] > 0 ? en(aloud[i]) : "?";
        text(c, a, 492, 126, fit(a, 36, 124), joy[i] > 0 ? 0xFF8CF2A8 : 0xFFFFE9A8);
        arrow(c, MX, 126, 26, 0, 0xFFFFE9A8);
        buttons(c, i, 0xFF7A5AE0);
    }
}
