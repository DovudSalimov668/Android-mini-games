package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;
import static com.elbowroom.game.MiniGame.sin;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.games.NeonGp;

/** The screen on which a full-size game is chosen: poster, two choices, people, and a shelf of all games. */
final class Arena {
    private static final int M = Games.ALL - Games.COUNT;
    private static final int[] HUE = {0xFF6A4BFF, 0xFFFF3F9A, 0xFF2FD08A, 0xFFFF8A2E, 0xFFE8344F, 0xFF2FA8FF, 0xFFB0702E, 0xFF16B8A6, 0xFF3FBF4F, 0xFF4F7BFF, 0xFFD8A02E};
    private final Shell s;
    private final Ui ui;
    private final Bitmap[] poster = new Bitmap[M];
    int door;
    /** Shelf: position of its left end, and where it wants to be. */
    private float shelf, speed, flip;
    private boolean free;

    Arena(Shell shell) {
        s = shell;
        ui = shell.ui;
    }

    void drag(float dx) {
        shelf -= dx;
        speed = speed * 0.6f - dx * 60 * 0.4f;
        free = true;
    }

    void step(float dt) {
        flip = Math.max(0, flip - dt * 4);
        if (s.screen != Shell.ARENA) return;
        shelf += speed * dt;
        speed *= (float) Math.exp(-4 * dt);
        float max = M * 204 + 46 - s.W;
        if (!free) shelf += (door * 204 + 102 + 23 - s.W / 2 - shelf) * Math.min(1, dt * 9);
        shelf = clamp(shelf, 0, Math.max(0, max));
    }

    private void open(int k) {
        door = (k + M) % M;
        free = false;
        speed = 0;
        flip = 1;
    }

    void draw(Canvas c) {
        float W = s.W, H = 720, x = W / 2;
        int id = Games.COUNT + door, hue = HUE[door];
        bg(c, W, H, mix(hue, 0xFF120A24, 0.55f), 0xFF0C0718);
        rays(c, W * 0.36f, 330, W * 0.8f, time * 4, 0x12FFFFFF);
        for (int q = 0; q < M; q++) {
            int k = (door + q) % M;
            if (poster[k] != null || s.screens.thumbMade) continue;
            s.screens.thumbMade = true;
            poster[k] = s.host.preview(Games.COUNT + k);
            if (poster[k] == null) poster[k] = Screens.bigPicture(Games.COUNT + k, 1440, 0.4f);
        }
        if (ui.round(c, Ui.BACK, 54, 46, 32, Ui.GREY)) {
            s.go(Shell.MENU);
            return;
        }
        float pw = Math.min(W * 0.56f, 796), ph = pw / 2, pl = 30, pt = 90, in = flip * flip * 26, pb = pt + Math.max(ph, 386);
        glow(c, pl + pw / 2, pt + ph / 2, pw * 0.75f, alpha(hue, 0.5f));
        box(c, pl - 7, pt - 7, pl + pw + 7, pt + ph + 11, 24, INK);
        c.save();
        c.clipRect(pl, pt, pl + pw, pt + ph);
        if (poster[door] != null) image(c, poster[door], pl - in * 2, pt - in, pl + pw + in * 2, pt + ph + in);
        gbox(c, pl, pt + ph * 0.55f, pl + pw, pt + ph, 0, 0x000C0718, 0xD80C0718);
        c.restore();
        frame(c, pl - 2, pt - 2, pl + pw + 2, pt + ph + 2, 18, 6, light(hue, 0.3f));
        String nm = Games.NAME[id];
        title(c, nm, pl + pw / 2, pt + ph - 48, Math.min(62, 62 * (pw - 60) / titleWidth(nm, 62)), WHITE);
        if (side(c, pl + 40, pt + ph / 2, -1)) open(door - 1);
        else if (side(c, pl + pw - 40, pt + ph / 2, 1)) open(door + 1);

        float rl = pl + pw + 30, rw = W - rl - 26, rx = rl + rw / 2, tw = rw - 36;
        Ui.panel(c, rl, pt - 4, rl + rw, pb + 4);
        float y = pt + 26;
        para(c, Games.RULE[id], rx, y, Math.min(19, rw / 24), rw - 36, 0xFFE6D9FF);
        int lv = s.level[door], st = s.stage[door], best = s.record[door][lv][st];
        if (best > 0) {
            String rec = record(door, lv, st, best);
            text(c, rec, rx, pt + 94, fit(rec, 20, rw - 40), GOLD);
        }
        s.level[door] = pick(c, Games.LEVEL_IS[door], Games.LEVEL[door], lv, rl + 18, pt + 158, tw, hue);
        s.stage[door] = pick(c, Games.STAGE_IS[door], Games.STAGE[door], st, rl + 18, pt + 236, tw, hue);
        float ly = pb - 90;
        text(c, "PLAYERS", rx, ly, 17, 0xFFBBA6E8);
        int was = s.humans * 100 + s.bots;
        float half = tw * 0.48f, py = ly + 34;
        Ui.icon(c, Ui.PEOPLE, rl + 32, py, 13, 0xFFCDB9F5);
        s.humans = 1 + ui.tabs(c, new String[]{"1", "2", "3", "4"}, s.humans - 1, rl + 54, py, half - 40, 42);
        s.fixCounts();
        int least = s.humans == 1 ? 1 : 0;
        Ui.icon(c, Ui.ROBOT, rl + 18 + half + 24, py, 13, 0xFFCDB9F5);
        if (s.humans < 4) {
            String[] rb = new String[5 - s.humans - least];
            for (int k = 0; k < rb.length; k++) rb[k] = String.valueOf(k + least);
            s.bots = least + ui.tabs(c, rb, Math.min(s.bots, 4 - s.humans) - least, rl + 18 + half + 46, py, tw - half - 46, 42);
        } else text(c, "0", rl + 18 + half + 80, py, 22, 0xFFCBB8E8);
        s.fixCounts();
        if (was != s.humans * 100 + s.bots) s.save();

        float cw = 190, ch = 92, cy = 557;
        for (int k = 0; k < M; k++) {
            float cx = 23 + 102 + k * 204 - shelf + (M * 204 + 46 < W ? (W - M * 204 - 46) / 2 : 0), up = k == door ? 7 : 0;
            if (cx < -110 || cx > W + 110) continue;
            box(c, cx - cw / 2 - 5, cy - ch / 2 - 5 - up, cx + cw / 2 + 5, cy + ch / 2 + 9 - up, 15, k == door ? light(HUE[k], 0.35f) : INK);
            if (poster[k] != null) {
                c.save();
                c.clipRect(cx - cw / 2, cy - ch / 2 - up, cx + cw / 2, cy + ch / 2 - up);
                image(c, poster[k], cx - cw / 2, cy - cw / 4 - up, cx + cw / 2, cy + cw / 4 - up);
                c.restore();
            }
            if (k != door) rect(c, cx - cw / 2, cy - ch / 2, cx + cw / 2, cy + ch / 2, 0x55100820);
            otext(c, Games.NAME[Games.COUNT + k], cx, cy + ch / 2 - 13 - up, fit(Games.NAME[Games.COUNT + k], 19, cw - 12), WHITE);
            if (k != door && ui.tap(cx, cy, cw, ch + 12, Sfx.CARD)) open(k);
        }
        for (int i = 0; i < s.seats(); i++) critter(c, i, W - 250 + i * 62, 50, 21, 0, 0, s.isHuman(i) ? HAPPY : CALM);
        s.screens.trophies.purse(c, W - 306, 46, true);
        if (ui.button(c, "START", Ui.PLAY, x, 668, Math.min(420, W * 0.4f), 74, mix(hue, WHITE, 0.12f))) {
            Sfx.play(Sfx.OPEN);
            s.save();
            s.startBig(id);
        }
    }

    static String record(int k, int lv, int st, int best) {
        switch (k) {
            case 7: return lv < 2 ? Tr.f("RECORD: TIME #", NeonGp.clock((10000 - best) / 10f)) : Tr.f("RECORD: # COINS", best);
            case 8: return Tr.f("RECORD: # GOALS AHEAD", best);
            case 0:
            case 10: return Tr.f("RECORD: WAVE #", best);
            case 1: return Tr.f("RECORD: TIME #", NeonGp.clock((10000 - best) / 10f));
            case 3: return Tr.f("RECORD: PLACE #", best >= 16 ? 1 : 16 - best);
            case 5: return Tr.f("RECORD: SECTOR #", best);
            case 6: return Tr.f("RECORD: FLOOR #", best);
            default: return Tr.f("RECORD: #", best);
        }
    }

    /** Arrow at the edge of the poster. */
    private boolean side(Canvas c, float x, float y, int dir) {
        circ(c, x, y, 26, 0x88120A24);
        float d = sin(time * 4) * 2.5f * dir;
        line(c, x - 5 * dir + d, y - 11, x + 6 * dir + d, y, 6, WHITE);
        line(c, x - 5 * dir + d, y + 11, x + 6 * dir + d, y, 6, WHITE);
        return ui.tap(x, y, 80, 130, Sfx.CARD);
    }

    /** One choice out of any number, with arrows on both sides. */
    private int pick(Canvas c, String label, String[] opt, int cur, float l, float y, float w, int hue) {
        text(c, label, l + w / 2, y - 34, 17, 0xFFBBA6E8);
        box(c, l, y - 22, l + w, y + 22, 16, 0xFF24153F);
        gbox(c, l + 44, y - 18, l + w - 44, y + 18, 13, light(hue, 0.25f), shade(hue, 0.12f));
        text(c, opt[cur], l + w / 2, y, fit(opt[cur], 21, w - 104), WHITE);
        for (int e = -1; e <= 1; e += 2) {
            float x = e < 0 ? l + 22 : l + w - 22;
            line(c, x - 4 * e, y - 9, x + 5 * e, y, 5, 0xFFE6D9FF);
            line(c, x - 4 * e, y + 9, x + 5 * e, y, 5, 0xFFE6D9FF);
        }
        if (opt.length > 1) for (int k = 0; k < opt.length; k++) circ(c, l + w / 2 + (k - (opt.length - 1) / 2f) * 11, y + 29, k == cur ? 3.6f : 2.4f, k == cur ? GOLD : 0xFF7A68B0);
        if (ui.tap(l + 34, y, 78, 54, Sfx.TICK)) return (cur + opt.length - 1) % opt.length;
        if (ui.tap(l + w / 2 + 34, y, w - 68, 54, Sfx.TICK)) return (cur + 1) % opt.length;
        return cur;
    }
}
