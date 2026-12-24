package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;
import static com.elbowroom.game.MiniGame.sin;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** The screen of the learning games: maths on one page, Russian on the other, and a grade for everybody. */
final class School {
    private static final int[] HUE = {0xFF4F8BFF, 0xFF2FB8D8, 0xFF4FB86A, 0xFFFF7FAA, 0xFF8FB83A, 0xFFFFA82E, 0xFFD8804A,
            0xFF5FAF5A, 0xFF4F9BD8, 0xFFB04F9A, 0xFFFF8A3A, 0xFF4FB0F0, 0xFF8A6AD8, 0xFF6A56B8, 0xFF3FA890};
    private final Shell s;
    private final Ui ui;
    private final Bitmap[] thumb = new Bitmap[Games.END - Games.LEARN];
    int page;

    School(Shell shell) {
        s = shell;
        ui = shell.ui;
    }

    void draw(Canvas c) {
        float W = s.W, H = 720;
        bg(c, W, H, 0xFF2F7A6A, 0xFF1A4A48);
        // a blackboard with chalk on it
        for (int k = 0; k < 14; k++) text(c, new String[]{"2+2", "ЖИ", "7", "8", "=", "Ъ", "½", "×", "ШИ", "9", "Б", "÷", "?", "3"}[k], 60 + k * 173 % (int) W, 150 + k * 97 % 540, 60 + k % 3 * 22, 0x12FFFFFF);
        gbox(c, -80, -80, W + 80, 92, 0, 0xFF3B2470, 0xFF2A1854);
        rect(c, -80, 92, W + 80, 97, 0xFF1D1138);
        if (ui.round(c, Ui.BACK, 50, 44, 30, Ui.GREY)) {
            s.save();
            s.go(Shell.MENU);
            return;
        }
        int was = page;
        page = ui.tabs(c, new String[]{"MATHS", "RUSSIAN"}, page, 108, 46, Math.min(560, W * 0.44f), 54);
        if (was != page) s.at = 0.2f;
        s.screens.trophies.purse(c, W - 24, 46, true);
        // how many people and robots
        float l = 108 + Math.min(560, W * 0.44f) + 44, r = W - 170, w = r - l;
        int count = s.humans * 100 + s.bots;
        Ui.icon(c, Ui.PEOPLE, l - 20, 46, 13, 0xFFCDB9F5);
        s.humans = 1 + ui.tabs(c, new String[]{"1", "2", "3", "4"}, s.humans - 1, l, 46, w * 0.5f, 46);
        s.fixCounts();
        int least = s.humans == 1 ? 1 : 0;
        Ui.icon(c, Ui.ROBOT, l + w * 0.5f + 24, 46, 13, 0xFFCDB9F5);
        if (s.humans < 4) {
            String[] rb = new String[5 - s.humans - least];
            for (int k = 0; k < rb.length; k++) rb[k] = String.valueOf(k + least);
            s.bots = least + ui.tabs(c, rb, Math.min(s.bots, 4 - s.humans) - least, l + w * 0.5f + 44, 46, w * 0.5f - 44, 46);
        }
        s.fixCounts();
        if (count != s.humans * 100 + s.bots) s.save();
        // everybody's grade
        float cw = Math.min(330, (W - 48) / 4);
        for (int i = 0; i < 4; i++) {
            float x = W / 2 + (i - 1.5f) * cw, y = 146;
            boolean here = s.isHuman(i), robot = !here && i < s.seats();
            obox(c, x - cw / 2 + 7, y - 36, x + cw / 2 - 7, y + 36, 20, here ? shade(COL[i], 0.3f) : 0xFF1F4A48);
            if (!here && !robot) {
                Ui.icon(c, Ui.PLUS, x, y, 15, 0xFF6FA8A0);
                if (ui.tap(x, y, cw - 14, 76, Sfx.POP)) {
                    if (s.bots == 0) s.humans++;
                    else s.bots++;
                    s.fixCounts();
                    s.save();
                }
                continue;
            }
            critter(c, i, x - cw / 2 + 48, y + 7, 25, 0, 0, here ? HAPPY : CALM);
            float gx = x + 30, gw = cw - 118;
            text(c, here ? NAME[i] : Tr.f("ROBOT #", NAME[i]), gx, y - 20, fit(here ? NAME[i] : Tr.f("ROBOT #", NAME[i]), 17, gw), here ? light(COL[i], 0.6f) : 0xFF8FC0B8);
            String t = Tr.f("GRADE #", s.grade[here ? i : 0] + 1);
            text(c, t, gx, y + 11, fit(t, 24, gw - 60), here ? WHITE : 0xFF8FC0B8);
            if (!here) continue;
            for (int e = -1; e <= 1; e += 2) {
                float ax = gx + e * (gw / 2 - 12);
                boolean can = s.grade[i] + e >= 0 && s.grade[i] + e < 4;
                line(c, ax - 4 * e, y + 1, ax + 5 * e, y + 11, 5, can ? 0xFFFFE9A8 : 0x44FFFFFF);
                line(c, ax - 4 * e, y + 21, ax + 5 * e, y + 11, 5, can ? 0xFFFFE9A8 : 0x44FFFFFF);
                if (can && ui.tap(ax - e * 6, y + 6, Math.min(80, gw / 2), 72, Sfx.TICK)) {
                    s.grade[i] += e;
                    s.host.put("grade" + i, s.grade[i]);
                }
            }
        }
        // the games
        int from = page == 0 ? Games.LEARN : Games.RUSSIAN, to = page == 0 ? Games.RUSSIAN : Games.END;
        float gap = 18, tw = Math.min((W - 44 - gap * 3) / 4, 410), img = Math.min(tw * 0.5f, 188), th = img + 44, top = 198 + (H - 198 - th * 2 - gap) / 2;
        for (int id = from; id < to; id++) {
            int q = id - from, k = id - Games.LEARN, rowLen = q < 4 ? 4 : to - from - 4;
            float x = W / 2 + (q % 4 - (rowLen - 1) / 2f) * (tw + gap), y = top + q / 4 * (th + gap);
            float in = clamp(s.at * 4 - q * 0.12f, 0, 1);
            y += (1 - in) * (1 - in) * 80;
            if (thumb[k] == null && !s.screens.thumbMade) {
                s.screens.thumbMade = true;
                thumb[k] = s.host.preview(id);
                if (thumb[k] == null) thumb[k] = Screens.lessonPicture(id, 0.28f);
            }
            int hue = HUE[k];
            box(c, x - tw / 2 - 4, y - 4, x + tw / 2 + 4, y + th + 9, 20, edge(hue));
            gbox(c, x - tw / 2, y + 20, x + tw / 2, y + th + 5, 16, shade(hue, 0.35f), shade(hue, 0.35f));
            gbox(c, x - tw / 2, y, x + tw / 2, y + th, 16, light(hue, 0.25f), hue);
            if (thumb[k] != null) {
                c.save();
                c.clipRect(x - tw / 2 + 7, y + 7, x + tw / 2 - 7, y + img);
                float iw = Math.max(tw - 14, (img - 7) * 2);
                image(c, thumb[k], x - iw / 2, y + 7, x + iw / 2, y + 7 + iw / 2);
                c.restore();
            }
            frame(c, x - tw / 2 + 5, y + 5, x + tw / 2 - 5, y + img + 2, 9, 4, light(hue, 0.7f));
            otext(c, Games.NAME[id], x - 32, y + img + 23, fit(Games.NAME[id], 23, tw - 88), WHITE);
            // stars of the first player in this grade
            int have = s.star[k][s.grade[0]];
            for (int e = 0; e < 3; e++) {
                star(c, x + tw / 2 - 58 + e * 20, y + img + 23, 12, 0, INK);
                star(c, x + tw / 2 - 58 + e * 20, y + img + 23, 9, 0, e < have ? GOLD : shade(hue, 0.25f));
            }
            if (ui.clickY > 188 && ui.hit(x, y + th / 2, tw, th)) {
                Sfx.play(Sfx.OPEN);
                s.save();
                s.startSingle(id);
                return;
            }
        }
    }
}
