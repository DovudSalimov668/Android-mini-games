package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;
import static com.elbowroom.game.MiniGame.sin;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** The screen of the learning games: maths, Russian, and everything for the third grade; a grade for everybody. */
final class School {
    private static final int[] HUE = {0xFF4F8BFF, 0xFF2FB8D8, 0xFF4FB86A, 0xFFFF7FAA, 0xFF8FB83A, 0xFFFFA82E, 0xFFD8804A, 0xFF5FAF5A, 0xFF4F9BD8, 0xFFB04F9A, 0xFFFF8A3A, 0xFF4FB0F0, 0xFF8A6AD8, 0xFF6A56B8, 0xFF3FA890,
            0xFF7FA83F, 0xFFE8709A, 0xFFE88A3A, 0xFF4F6AD8, 0xFF5F8FD0, 0xFF7080A8, 0xFFC8703A, 0xFF9A6AC8, 0xFF8A70E0, 0xFF5A7AD8,
            0xFF4F9BE0, 0xFF6A84C8, 0xFF6A5AB0, 0xFFD87A5A, 0xFFC86A7A, 0xFF4FA0C0, 0xFF5A5AC0, 0xFF5FAF50, 0xFFB07A4A, 0xFFA8764A, 0xFF5F9A5A,
            0xFF5FB04A, 0xFFF09A3A, 0xFFE8A82E, 0xFF4F8AD8, 0xFFE0609A, 0xFF5A6AD8, 0xFFF08A4A, 0xFF8A6AD8, 0xFFC8804A, 0xFF9A6AE0, 0xFF6A4FC8, 0xFF3F9AC0};
    private static final float TOP = 192;
    private final Shell s;
    private final Ui ui;
    private final Bitmap[] thumb = new Bitmap[Games.END - Games.LEARN];
    /** Language of the pictures: some of them have words in them. */
    private boolean ru;
    int page;
    float scroll;
    private float speed;

    School(Shell shell) {
        s = shell;
        ui = shell.ui;
        page = Math.max(0, Math.min(3, shell.host.get("page", 0)));
    }

    void drag(float dy) {
        scroll -= dy;
        speed = speed * 0.6f - dy * 60 * 0.4f;
    }

    void step(float dt) {
        if (s.screen != Shell.SCHOOL) return;
        scroll += speed * dt;
        speed *= (float) Math.exp(-4 * dt);
    }

    void draw(Canvas c) {
        float W = s.W, H = 720;
        bg(c, W, H, page == 2 ? 0xFF3A5A9A : 0xFF2F7A6A, page == 2 ? 0xFF1F2F64 : 0xFF1A4A48);
        // a blackboard with chalk on it
        for (int k = 0; k < 14; k++) text(c, new String[]{"2+2", "ЖИ", "7", "8", "=", "Ъ", "½", "×", "ШИ", "9", "Б", "÷", "?", "3"}[k], 60 + k * 173 % (int) W, 150 + k * 97 % 540, 60 + k % 3 * 22, 0x12FFFFFF);
        if (cards(c, W, H)) return;
        gbox(c, -80, -80, W + 80, 92, 0, 0xFF3B2470, 0xFF2A1854);
        gbox(c, -80, 92, W + 80, TOP - 4, 0, 0xFF2A1854, page == 2 ? 0xFF223266 : 0xFF1F4F4C);
        rect(c, -80, TOP - 4, W + 80, TOP + 1, 0xFF1D1138);
        if (ui.round(c, Ui.BACK, 50, 44, 30, Ui.GREY)) {
            s.save();
            s.go(Shell.MENU);
            return;
        }
        float tabs = Math.min(720, W * 0.49f);
        int was = page;
        // on the tabs English stands before the third grade
        int tab = ui.tabs(c, new String[]{"MATHS", "RUSSIAN", "ENGLISH WORDS", "GRADE 3"}, page < 2 ? page : 5 - page, 104, 46, tabs, 54);
        page = tab < 2 ? tab : 5 - tab;
        if (was != page) {
            s.at = 0.2f;
            scroll = speed = 0;
            s.host.put("page", page);
        }
        s.screens.trophies.purse(c, W - 20, 46, true);
        // how many people and robots
        float l = 104 + tabs + 44, r = W - 150, w = r - l;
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
        float mw = Math.min(440, W * 0.31f), cw = (W - 34 - mw) / 4;
        for (int i = 0; i < 4; i++) {
            float x = 14 + cw * (i + 0.5f), y = 142;
            boolean here = s.isHuman(i), robot = !here && i < s.seats();
            obox(c, x - cw / 2 + 6, y - 34, x + cw / 2 - 6, y + 34, 20, here ? shade(COL[i], 0.3f) : 0xFF1F4A48);
            if (!here && !robot) {
                Ui.icon(c, Ui.PLUS, x, y, 15, 0xFF6FA8A0);
                if (ui.tap(x, y, cw - 14, 72, Sfx.POP)) {
                    // a new person sits down; the robots keep their chairs as long as there is room
                    s.humans++;
                    s.fixCounts();
                    s.save();
                }
                continue;
            }
            boolean slim = cw < 230;
            critter(c, i, x - cw / 2 + (slim ? 36 : 46), y + 7, slim ? 20 : 24, 0, 0, here ? HAPPY : CALM);
            float gx = x + (slim ? 26 : 30), gw = cw - (slim ? 84 : 112);
            String nm = here ? NAME[i] : Tr.f("ROBOT #", NAME[i]), t = Tr.f(slim ? "#" : "GRADE #", page == 2 ? 3 : s.grade[here ? i : 0] + 1);
            text(c, nm, gx, y - 19, fit(nm, 17, gw), here ? light(COL[i], 0.6f) : 0xFF8FC0B8);
            text(c, t, gx, y + 11, slim ? 28 : fit(t, 24, gw - 60), here ? WHITE : 0xFF8FC0B8);
            if (!here || page == 2) continue;
            for (int e = -1; e <= 1; e += 2) {
                float ax = gx + e * (gw / 2 - 12);
                boolean can = s.grade[i] + e >= 0 && s.grade[i] + e < 4;
                line(c, ax - 4 * e, y + 1, ax + 5 * e, y + 11, 5, can ? 0xFFFFE9A8 : 0x44FFFFFF);
                line(c, ax - 4 * e, y + 21, ax + 5 * e, y + 11, 5, can ? 0xFFFFE9A8 : 0x44FFFFFF);
                if (can && ui.tap(ax - e * 6, y + 6, Math.min(80, gw / 2), 70, Sfx.TICK)) {
                    s.grade[i] += e;
                    s.host.put("grade" + i, s.grade[i]);
                }
            }
        }
        // the diary, more time, and a tournament
        float d = 34, bx = W - 14 - d;
        text(c, "DIARY", bx, 175, fit("DIARY", 15, 76), 0xFFFFE9A8);
        text(c, "NO RUSH", bx - 78, 175, fit("NO RUSH", 15, 74), s.calm ? 0xFF9CF2B8 : 0xFFB9A9DC);
        if (ui.round(c, Ui.BOOK, bx, 134, 27, Ui.AMBER)) {
            s.save();
            s.diary.page = page == 2 ? 0 : page;
            s.go(Shell.DIARY);
            return;
        }
        if (ui.round(c, Ui.CLOCK, bx - 78, 134, 27, s.calm ? Ui.MINT : Ui.GREY)) {
            s.calm = !s.calm;
            s.save();
            s.fx.say(W / 2, 330, Tr.t(s.calm ? "NO RUSH: more time for every task" : "The clock is running again"), 40, s.calm ? 0xFF9CF2B8 : WHITE);
        }
        float ml = 14 + cw * 4 + 8, mr = bx - 78 - 44;
        if (ui.button(c, "5 GAMES IN A ROW", mr - ml < 200 ? -1 : Ui.FLAG, (ml + mr) / 2, 142, mr - ml, 66, 0xFFFF8A3A)) {
            s.save();
            s.marathon(page);
        }
    }

    /** The games of this page. True when one of them has been started. */
    private boolean cards(Canvas c, float W, float H) {
        int[] all = Games.page(page);
        if (ru != Tr.ru) {
            ru = Tr.ru;
            java.util.Arrays.fill(thumb, null);
        }
        int cols = W > 1250 ? 5 : 4;
        float gap = 16, tw = (W - 40 - gap * (cols - 1)) / cols, img = tw * 0.5f, th = img + 60, max = Math.max(0, (all.length + cols - 1) / cols * (th + gap) + 14 - (H - TOP));
        scroll = clamp(scroll, 0, max);
        for (int q = 0; q < all.length; q++) {
            int id = all[q], k = id - Games.LEARN, r = q / cols, rowLen = Math.min(cols, all.length - r * cols);
            float x = W / 2 + (q % cols - (rowLen - 1) / 2f) * (tw + gap), y = TOP + 14 + r * (th + gap) - scroll;
            if (y > H || y + th < TOP) continue;
            float in = clamp(s.at * 4 - q * 0.08f, 0, 1);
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
            if (thumb[k] != null) image(c, thumb[k], x - tw / 2 + 7, y + 7, x + tw / 2 - 7, y + img);
            frame(c, x - tw / 2 + 5, y + 5, x + tw / 2 - 5, y + img + 2, 9, 4, light(hue, 0.7f));
            otext(c, Games.NAME[id], x - 26, y + img + 19, fit(Games.NAME[id], 21, tw - 76), WHITE);
            // what is learnt here
            text(c, Games.TOPIC[k], x, y + img + 44, fit(Games.TOPIC[k], 16, tw - 18), 0xFFF4F0FF);
            int have = s.star[k][page == 2 ? 2 : s.grade[0]];
            for (int e = 0; e < 3; e++) {
                star(c, x + tw / 2 - 50 + e * 17, y + img + 19, 10, 0, INK);
                star(c, x + tw / 2 - 50 + e * 17, y + img + 19, 7.5f, 0, e < have ? GOLD : shade(hue, 0.25f));
            }
            if (ui.clickY > TOP && ui.hit(x, y + th / 2, tw, th)) {
                Sfx.play(Sfx.OPEN);
                s.save();
                s.third = page == 2;
                s.startSingle(id);
                return true;
            }
        }
        if (max > 0) box(c, W - 12, TOP + 12 + (H - TOP - 110) * scroll / max, W - 5, TOP + 92 + (H - TOP - 110) * scroll / max, 4, 0xAAFFFFFF);
        return false;
    }
}
