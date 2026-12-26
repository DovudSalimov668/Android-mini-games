package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** The shelf with the board games: choose one, choose against whom. */
final class Hall {
    private final Shell s;
    private final Ui ui;
    private final Bitmap[] pic = new Bitmap[Match.GAMES];
    int pick;
    /** 0..2 a robot, 3 a friend. */
    int rival, side, people, all;

    Hall(Shell shell) {
        s = shell;
        ui = shell.ui;
        pick = clampInt(s.host.get("boardGame", 0), 0, Match.GAMES - 1);
        rival = clampInt(s.host.get("boardRival", 0), 0, 3);
        side = s.host.get("boardSide", 0) & 1;
        people = clampInt(s.host.get("boardPeople", 1), 1, 4);
        all = clampInt(s.host.get("boardAll", 4), 2, 4);
    }

    private static int clampInt(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** The characters in the pictures have changed. */
    void forget() {
        pic[Match.LUDO] = null;
    }

    void play() {
        s.host.put("boardGame", pick);
        s.host.put("boardRival", rival);
        s.host.put("boardSide", side);
        s.host.put("boardPeople", people);
        s.host.put("boardAll", all);
        s.match(new Match(s, pick, Math.min(2, rival), rival == 3, side, people, all));
    }

    void draw(Canvas c) {
        float W = s.W;
        bg(c, W, 720, 0xFF8A5A3C, 0xFF3A2030);
        for (int k = 0; k < 9; k++) line(c, 0, k * 90 + 20, W, k * 90 + 20, 2, 0x22000000);
        gbox(c, -80, -80, W + 80, 84, 0, 0xFF5A3424, 0xFF43241C);
        rect(c, -80, 84, W + 80, 88, 0xFF25120C);
        if (ui.round(c, Ui.BACK, 50, 44, 30, Ui.GREY)) {
            s.back();
            return;
        }
        Ui.icon(c, Ui.BOARD, 118, 44, 21, GOLD);
        float ts = fit("BOARD GAMES", 36, W * 0.4f);
        text(c, "BOARD GAMES", 154 + width("BOARD GAMES", ts) / 2, 44, ts, 0xFFFFE9A8);
        String hint = "Three stars: beat the easy, the medium and the hard robot";
        float hl = 190 + width("BOARD GAMES", ts), hs = fit(hint, 20, W - hl - 30);
        text(c, hint, (hl + W - 24) / 2, 44, hs, 0xFFE8CDB0);
        float cw = (W - 44) / 5, ch = 172;
        for (int k = 0; k < Match.GAMES; k++) {
            float in = clamp(s.at * 4 - k * 0.07f, 0, 1), x = 22 + cw * (k % 5 + 0.5f), y = 98 + ch * (k / 5 + 0.5f) + (1 - in) * (1 - in) * 80, l = x - cw / 2 + 7, r = x + cw / 2 - 7, t = y - ch / 2 + 5, d = y + ch / 2 - 7;
            boolean on = k == pick;
            if (on) glow(c, x, y, cw * 0.66f, 0xAAFFD24A);
            box(c, l - 4, t - 4, r + 4, d + 7, 19, on ? GOLD : INK);
            box(c, l, t, r, d, 15, 0xFF4A2F5E);
            float pw = r - l - 8, ph = d - t - 38;
            if (pic[k] == null && !s.screens.thumbMade && s.at > 0.25f) {
                s.screens.thumbMade = true;
                pic[k] = picture(s, k, pw, ph, Math.max(1, Math.min(1.5f, res)));
            }
            if (pic[k] != null) image(c, pic[k], l + 4, t + 4, r - 4, t + 4 + ph);
            text(c, Match.NAME[k], x, d - 17, fit(Match.NAME[k], 21, pw - 6), on ? GOLD : WHITE);
            if (k != Match.LUDO) for (int q = 0; q < 3; q++) {
                boolean won = s.host.get("bw" + k + "_" + q, 0) > 0;
                star(c, r - 18 - (2 - q) * 21, t + 19, 12, 0, INK);
                star(c, r - 18 - (2 - q) * 21, t + 19, 9, 0, won ? GOLD : 0xFF7A6A88);
            }
            if (ui.tap(x, y, cw - 8, ch - 4, Sfx.UI)) pick = k;
        }
        panel(c, W);
    }

    private void panel(Canvas c, float W) {
        Ui.panel(c, 22, 456, W - 22, 700);
        boolean wait = s.host.text("board" + pick, "").length() > 0;
        float bw = Math.min(290, W * 0.24f), bx = W - 44 - bw / 2, l = 46, w = bx - bw / 2 - 26 - l;
        float ns = fit(Match.NAME[pick], 32, w * 0.36f), nw = width(Match.NAME[pick], ns);
        text(c, Match.NAME[pick], l + nw / 2, 492, ns, GOLD);
        float rs = fit(Match.RULE[pick], 23, w - nw - 24);
        text(c, Match.RULE[pick], l + nw + 20 + width(Match.RULE[pick], rs) / 2, 493, rs, WHITE);
        float lw = Math.min(210, w * 0.27f);
        if (pick == Match.LUDO) {
            people = ui.choices(c, Ui.PEOPLE, "PEOPLE", new String[]{"1", "2", "3", "4"}, people - 1, l, 562, lw, w - lw) + 1;
            all = ui.choices(c, Ui.ROBOT, "PLAYERS IN ALL", new String[]{"2", "3", "4"}, Math.max(all, people) - 2, l, 640, lw, w - lw) + 2;
            if (all < people) people = all;
        } else {
            rival = ui.choices(c, Ui.ROBOT, "RIVAL", new String[]{"EASY ROBOT", "MEDIUM ROBOT", "HARD ROBOT", "A FRIEND"}, rival, l, 562, lw, w - lw);
            side = ui.choices(c, Ui.FLAG, "WHO BEGINS", new String[]{Tr.RAW + NAME[0], rival == 3 ? Tr.RAW + NAME[1] : "THE ROBOT"}, side, l, 640, lw, w - lw);
        }
        if (wait) {
            if (ui.button(c, "GO ON", Ui.PLAY, bx, 526, bw, 82, 0xFFFF8A3A)) {
                Match m = Match.load(s, pick);
                if (m == null) play();
                else s.match(m);
                return;
            }
            if (ui.button(c, "NEW GAME", Ui.AGAIN, bx, 630, bw, 74, Ui.MINT)) play();
        } else if (ui.button(c, "PLAY", Ui.PLAY, bx, 576, bw, 112, Ui.PINK)) play();
    }

    static Bitmap picture(Shell s, int game, float w, float h, float z) {
        Bitmap b = Bitmap.createBitmap(Math.round(w * z), Math.round(h * z), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float k = w * z / (game == Match.NARDY ? 900 : 640);
        c.scale(k, k);
        c.translate(w * z / k / 2 - s.W / 2, h * z / k / 2 - (game == Match.CHESS || game == Match.CORNERS ? 500 : game == Match.FOUR ? 470 : 360));
        float keep = res;
        res = Math.max(0.5f, k);
        Match.poster(s, c, game);
        res = keep;
        return b;
    }
}
