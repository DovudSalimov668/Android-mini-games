package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;
import static com.elbowroom.game.MiniGame.cos;
import static com.elbowroom.game.MiniGame.sin;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import java.util.Random;

/** Paints every screen of the {@link Shell} and reacts to its buttons. */
final class Screens {
    private final Shell s;
    private final Ui ui;
    private final float H = 720;

    // menu
    private final float[] jump = new float[4];
    private float gooseX = -300, honk;
    // grid
    private float scroll, scrollV;
    private int filter = -1;
    private final Bitmap[] thumb = new Bitmap[Games.COUNT];
    boolean thumbMade;
    final Arena arena;
    final School school;
    final Trophies trophies;
    final Review review;
    final Hall hall;
    // wardrobe
    int wardrobeFrom = Shell.MENU;
    int who, part;
    private Bitmap sheet;
    private String sheetOf = "";
    /** The shelf is painted cell by cell, a few in every frame. */
    private int sheetAt;
    private float spin;

    Screens(Shell shell) {
        s = shell;
        ui = shell.ui;
        arena = new Arena(shell);
        school = new School(shell);
        trophies = new Trophies(shell);
        review = new Review(shell);
        hall = new Hall(shell);
    }

    void entered(int screen) {
        scrollV = 0;
        if (screen == Shell.CREDITS) scroll = 0;
        if (screen == Shell.REVIEW) review.open();
    }

    void dragged(float dx, float dy) {
        if (s.screen == Shell.ARENA) arena.drag(dx);
        if (s.screen == Shell.TROPHIES) trophies.drag(dy);
        if (s.screen == Shell.SCHOOL) school.drag(dy);
        if (s.screen == Shell.REVIEW) review.drag(dy);
        if (s.screen == Shell.DIARY) s.diary.drag(dy);
        if (s.screen != Shell.GRID && s.screen != Shell.CREDITS) return;
        scroll -= dy;
        scrollV = scrollV * 0.6f - dy * 60 * 0.4f;
    }

    void step(float dt) {
        thumbMade = false;
        for (int i = 0; i < 4; i++) jump[i] = Math.max(0, jump[i] - dt * 1.7f);
        honk = Math.max(0, honk - dt * 1.6f);
        spin = Math.max(0, spin - dt * 2.4f);
        arena.step(dt);
        trophies.step(dt);
        school.step(dt);
        review.step(dt);
        s.diary.step(dt);
        if (s.screen == Shell.BOARD) s.match.step(dt);
        gooseX += dt * 62;
        if (gooseX > s.W + 1400) gooseX = -200;
        if (s.screen == Shell.GRID || s.screen == Shell.CREDITS) {
            scroll += scrollV * dt;
            scrollV *= (float) Math.exp(-4 * dt);
        }
    }

    void draw(Canvas c) {
        switch (s.screen) {
            case Shell.MENU: menu(c); break;
            case Shell.SETUP: setup(c); break;
            case Shell.GRID: grid(c); break;
            case Shell.SCHOOL: school.draw(c); break;
            case Shell.INTRO: intro(c); break;
            case Shell.PLAY: play(c); break;
            case Shell.RESULT: result(c); break;
            case Shell.WARDROBE: wardrobe(c); break;
            case Shell.SETTINGS: settings(c); break;
            case Shell.CREDITS: credits(c); break;
            case Shell.ARENA: arena.draw(c); break;
            case Shell.TROPHIES: trophies.draw(c); break;
            case Shell.REVIEW: review.draw(c); break;
            case Shell.DIARY: s.diary.draw(c); break;
            case Shell.STYLES: styles(c); break;
            case Shell.HALL: hall.draw(c); break;
            case Shell.BOARD: board(c); break;
            default: podium(c);
        }
        s.fx.draw(c);
        trophies.news(c);
        if (s.wipe > 0) {
            float k = 1 - s.wipe, r = k * k * s.W * 1.1f;
            ring(c, s.wipeX, s.wipeY, r + s.W * 1.2f, s.W * 2.4f, 0xFF24153F);
            if (r > 4) ring(c, s.wipeX, s.wipeY, r, 12, GOLD);
        }
    }

    // ---------------------------------------------------------------- backdrop

    private Bitmap plate;
    private int plateOf = -1;

    /** Draws a painted scene, kept as one picture so that it costs next to nothing per frame. */
    private void scene(Canvas c, int theme) {
        float z = fine ? Math.min(1.5f, Math.max(1, res)) : 1;
        int w = Math.round(s.W * z), h = Math.round(H * z);
        if (plate == null || plate.getWidth() != w) {
            plate = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            plateOf = -1;
        }
        if (plateOf != theme) {
            plateOf = theme;
            float keep = res;
            res = z;
            Canvas m = new Canvas(plate);
            m.scale(z, z);
            if (theme >= 1000) s.match.scenery(m);
            else if (theme == home()) village(m);
            else Scene.paint(m, theme, s.W, H, 77);
            res = keep;
        }
        image(c, plate, 0, 0, s.W, H);
        if (theme < 1000) Scene.air(c, theme, s.W, H);
    }

    /** The table with a board game. */
    private void board(Canvas c) {
        Match m = s.match;
        scene(c, 1000 + m.game * 16 + m.side * 8 + m.all);
        m.draw(c);
    }

    private boolean night() {
        return s.hour >= 20 || s.hour < 6;
    }

    /** The scene behind the menus follows the calendar and the clock. */
    private int home() {
        return s.festive ? Scene.SNOW : s.hour >= 17 || s.hour < 6 ? Scene.DUSK : Scene.MEADOW;
    }

    /** Rolling hills with a little village, under the sky of this hour and season. */
    private void village(Canvas c) {
        boolean snow = s.festive, night = night(), dusk = !night && s.hour >= 17;
        float W = s.W, g = 470;
        bg(c, W, H, night ? 0xFF141A55 : dusk ? 0xFF6A4FB8 : 0xFF3FA2F2, night ? 0xFF6A4FA8 : dusk ? 0xFFFFB68A : 0xFFD8F3FF);
        Random r = new Random(3);
        if (night || dusk) for (int k = 0; k < 90; k++) circ(c, r.nextFloat() * W, r.nextFloat() * 330, 0.8f + r.nextFloat() * 1.8f, night ? 0xDDFFFFFF : 0x77FFFFFF);
        float sx = W * 0.8f, sy = dusk ? 330 : 236;
        glow(c, sx, sy, night ? 170 : 290, night ? 0x88BFD0FF : dusk ? 0xBBFFD98A : 0xBBFFF6C8);
        circ(c, sx, sy, night ? 36 : 44, night ? 0xFFF6F2DC : 0xFFFFF3B8);
        if (night) for (int k = 0; k < 3; k++) circ(c, sx - 12 + k * 13, sy - 9 + k * 37 % 21, 5 + k, 0xFFDAD4B8);
        int cloud = night ? 0xFF8F86C8 : dusk ? 0xFFFFD9CF : 0xFFFFFFFF;
        for (int k = 0; k < 6; k++) Scene.cloud(c, W * (0.05f + k * 0.19f), 250 + k * 83 % 90, 0.7f + k % 3 * 0.25f, cloud);
        int dark = night ? 0xFF1C1A5A : dusk ? 0xFF7A4A8A : 0xFFFFFFFF;
        float dim = night ? 0.5f : dusk ? 0.22f : 0;
        Scene.peaks(c, W, 440, 130, mix(snow ? 0xFFA9C2E8 : 0xFF8FB8E0, dark, dim), true, 5);
        Scene.hills(c, W, 420, 60, mix(snow ? 0xFFDCE9F8 : 0xFF7CC68A, dark, dim), 11);
        for (int k = 0; k < 9; k++) {
            float x = W * (k + 0.5f) / 9 + r.nextFloat() * 40;
            if (Math.abs(x - W / 2) > W * 0.1f) Scene.pine(c, x, 442 + k % 3 * 6, 0.42f, mix(0xFF3F9A6A, dark, dim), snow);
        }
        Scene.hills(c, W, 462, 44, mix(snow ? 0xFFEDF5FF : 0xFF86D578, dark, dim), 23);
        for (int k = 0; k < 2; k++) {
            float x = k == 0 ? W * 0.085f : W * 0.915f;
            if (snow) Scene.pine(c, x + (k == 0 ? 116 : -116), g + 26, 1, 0xFF2F8F63, true);
            else Scene.tree(c, x + (k == 0 ? 116 : -116), g + 26, 1, 0xFF5FBF5A);
            if (night || dusk) glow(c, x, g - 30, 130, 0x99FFD98A);
            Scene.house(c, x, g + 6, 1.15f, k == 0 ? 0xFFFFD9A0 : 0xFFBFE0FF, k == 0 ? 0xFFE8604F : 0xFF6F7FE0, snow);
        }
        // the clearing where the players stand
        gbox(c, -30, 520, W + 30, H + 40, 0, mix(snow ? 0xFFF6FBFF : 0xFF86D578, dark, dim), mix(snow ? 0xFFC6DAF2 : 0xFF3F9A4C, dark, dim));
        oval(c, W / 2, 520, W * 0.56f, 56, mix(snow ? 0xFFF6FBFF : 0xFF8FDC80, dark, dim));
        if (snow) Scene.pine(c, W * 0.5f, g + 34, 1.7f, 0xFF2A8A5C, false);
        for (int k = 0; k < 20; k++) {
            float x = r.nextFloat() * W, y = 536 + r.nextFloat() * 160;
            if (snow) oval(c, x, y, 26, 5, 0x66FFFFFF);
            else if (k % 2 == 0) Scene.flower(c, x, y, 1.1f, k % 3 == 0 ? WHITE : k % 3 == 1 ? 0xFFFFD23F : 0xFFFF9BD2);
            else for (int q = -1; q <= 1; q++) line(c, x, y, x + q * 6, y - 13, 3, 0xFF6FC25F);
        }
    }

    private void garland(Canvas c, float y) {
        int m = 17;
        float step = s.W / (m - 1);
        int[] col = {0xFFFF5F6D, 0xFFFFD23F, 0xFF5FD4FF, 0xFF7CF29A, 0xFFFF9BE8};
        for (int k = 0; k < m; k++) {
            float x = k * step, yy = y + Math.abs(sin(k * 0.785f)) * 30;
            if (k < m - 1) line(c, x, yy, x + step, y + Math.abs(sin((k + 1) * 0.785f)) * 30, 4, 0xFF2A5A44);
            float on = 0.5f + 0.5f * sin(time * 3 + k * 1.7f);
            glow(c, x, yy + 12, 34, alpha(col[k % 5], on));
            dot(c, x, yy + 12, 9, mix(shade(col[k % 5], 0.3f), light(col[k % 5], 0.4f), on));
        }
    }

    // ---------------------------------------------------------------- menu

    private void menu(Canvas c) {
        float W = s.W, x = W / 2;
        scene(c, home());
        if (s.festive) {
            // lights on the fir
            for (int k = 0; k < 13; k++) {
                float y = 330 + k * 13, w = (k + 2) * 5.6f, q = sin(k * 2.4f) * w, on = 0.5f + 0.5f * sin(time * 4 + k * 2);
                int col = Look.PAINT[k % 6];
                glow(c, x + q, y, 22, alpha(col, on));
                circ(c, x + q, y, 6, light(col, on * 0.5f));
            }
            garland(c, 4);
        }
        // a goose crosses the meadow, minding its own business
        float gy = 508 - Math.abs(sin(gooseX * 0.12f)) * 5;
        shadow(c, gooseX, 548, 40);
        goose(c, gooseX, gy, 34, 1, honk > 0.4f);
        if (honk > 0) otext(c, "HONK!", gooseX + 40, gy - 70 - (1 - honk) * 30, 34, WHITE);
        if (ui.tap(gooseX, gy, 120, 120, Sfx.HONK)) honk = 1;
        float gap = Math.min(178, W / 7.2f);
        for (int i = 0; i < 4; i++) {
            float bx = x + (i - 1.5f) * gap * 1.12f, by = 452 + (i == 1 || i == 2 ? 12 : -6), idle = Math.abs(sin(time * 3.1f + i * 0.8f)), j = sin(jump[i] * 3.14f);
            shadow(c, bx, by + 62, 64 - idle * 8 - j * 20);
            float q = (1 - idle) * 0.05f;
            critter(c, i, bx, by - idle * 14 - j * 110, 62, sin(time * 0.9f + i * 1.7f), jump[i] > 0 ? -0.6f : 0.15f, jump[i] > 0 || i == (int) (time * 0.7f) % 4 ? HAPPY : CALM, 1 + q, 1 - q, sin(time * 1.4f + i) * 4);
            if (jump[i] > 0.4f) otext(c, NAME[i], bx, by - 190 - j * 60, 32, COL[i]);
            if (ui.hit(bx, by - 10, gap, 150)) {
                ui.clicked = false;
                jump[i] = 1;
                Sfx.voice(i);
            }
        }
        // title, with every letter on its own spring
        String t = "OISHA ROOM";
        float size = Math.min(118, 118 * (W - 400) / titleWidth(t, 118)), w = titleWidth(t, size), lx = x - w / 2;
        int[] col = {COL[0], GOLD, COL[1], COL[2], 0xFFFF7FBF};
        for (int k = 0; k < t.length(); k++) {
            String ch = t.substring(k, k + 1);
            float cw = titleWidth(ch, size);
            c.save();
            float y = 128 + sin(time * 2.2f + k * 0.55f) * 7, in = clamp(s.at * 3 - k * 0.12f, 0, 1);
            c.rotate(sin(time * 1.7f + k) * 3, lx + cw / 2, y);
            if (k != 5) title(c, ch, lx + cw / 2, y - (1 - in) * (1 - in) * 240, size, col[k % 5]);
            c.restore();
            lx += cw;
        }
        Ui.ribbon(c, Tr.f("# party games, # big ones, # for school. One phone, up to four players.", Games.COUNT, Games.ALL - Games.COUNT, Games.END - Games.LEARN), x, 226, 25, 0xFF6A4FD0, W - 300);

        // six doors, the two in the middle a little bigger
        float u = Math.min(250, (W - 120) / 6.1f), pulse = 1 + sin(time * 3) * 0.012f, dl = x - (u * 6.1f + 70) / 2;
        float[] dw = {u * 0.9f, u * 1.15f, u * 1.15f, u, u, u * 0.9f};
        String[] dn = {"ALL GAMES", "BIG GAMES", "PARTY", "SCHOOL", "BOARD GAMES", "WARDROBE"};
        int[] di = {Ui.GRID, Ui.SPARK, Ui.PLAY, Ui.PENCIL, Ui.BOARD, Ui.HANGER}, dc = {Ui.MINT, 0xFF7A4BFF, Ui.PINK, 0xFF2FB8A0, 0xFFC07A45, Ui.AMBER};
        int door = -1;
        for (int k = 0; k < 6; k++) {
            boolean main = k == 1 || k == 2;
            if (ui.button(c, dn[k], dw[k] < 175 ? -1 : di[k], dl + dw[k] / 2, main ? 628 : 634, dw[k] * (main ? pulse : 1), (main ? 104 * pulse : 86), dc[k])) door = k;
            dl += dw[k] + 14;
        }
        int[] w8 = s.waiting();
        if (w8 != null && door < 0) {
            String go = Tr.f("GO ON WITH THE PARTY: # OF #", w8[0], w8[1]);
            if (ui.button(c, go, Ui.FLAG, x, 292, Math.min(560, W - 380), 56, 0xFFFF8A3A)) {
                s.resume();
                return;
            }
        }
        if (door == 5) dressing(0, Shell.MENU);
        else if (door >= 0) s.go(new int[]{Shell.GRID, Shell.ARENA, Shell.SETUP, Shell.SCHOOL, Shell.HALL}[door]);
        else if (ui.round(c, Ui.GEAR, W - 62, 62, 36, Ui.BLUE)) s.go(Shell.SETTINGS);
        else if (trophies.badge(c, 22, 32)) s.go(Shell.TROPHIES);
    }

    private void dressing(int player, int from) {
        who = player;
        wardrobeFrom = from;
        s.go(Shell.WARDROBE);
    }

    // ---------------------------------------------------------------- party set-up

    private float corner(int i, boolean yAxis, float inset) {
        return yAxis ? i == 0 || i == 2 ? H - inset : inset : i == 0 || i == 3 ? inset : s.W - inset;
    }

    private void setup(Canvas c) {
        float W = s.W, x = W / 2;
        scene(c, home());
        rect(c, 0, 0, W, H, 0x66301A60);
        for (int i = 0; i < 4; i++) {
            float px = corner(i, false, 104), py = corner(i, true, i == 0 || i == 2 ? 108 : 124), ex = corner(i, false, 0), ey = corner(i, true, 0);
            boolean in = i < s.seats();
            glow(c, ex, ey, 330, 0x66100820);
            circ(c, ex, ey, 240, edge(in ? COL[i] : 0xFF5A4585));
            gcirc(c, ex, ey, 233, in ? light(COL[i], 0.25f) : 0xFF4A3575, in ? shade(COL[i], 0.12f) : 0xFF2F1F55);
            ring(c, ex, ey, 220, 5, in ? 0x66FFFFFF : 0x22FFFFFF);
            float ty = corner(i, true, i == 0 || i == 2 ? 30 : 26), tx = px - (i == 0 || i == 3 ? 6 : -6);
            if (in) {
                shadow(c, px, py + 48, 48);
                critter(c, i, px, py + 4 - Math.abs(sin(time * 3 + i)) * 6, 48, 0, 0, s.isHuman(i) ? HAPPY : CALM);
                String nm = s.isHuman(i) ? NAME[i] : Tr.f("ROBOT #", NAME[i]);
                otext(c, nm, tx, ty, fit(nm, 25, 176), WHITE);
                float kx = corner(i, false, 196), ky = corner(i, true, i == 0 || i == 2 ? 196 : 200);
                if (ui.round(c, Ui.HANGER, kx, ky, 27, Ui.VIOLET) || ui.tap(px, py, 170, 190, Sfx.UI)) {
                    dressing(i, Shell.SETUP);
                    return;
                }
            } else {
                Ui.icon(c, Ui.PLUS, px, py, 26, 0xFF8A74C0);
                if (ui.tap(px, py, 200, 200, Sfx.POP)) {
                    if (s.humans < 4 && s.bots == 0) s.humans++;
                    else s.bots++;
                    s.fixCounts();
                    s.save();
                }
            }
        }
        float hw = Math.min(410, W / 2 - 214), l = x - hw + 26, w = hw * 2 - 52, lw = w * 0.34f, tw = w - lw;
        Ui.panel(c, x - hw, 84, x + hw, 548);
        Ui.ribbon(c, "WHO IS PLAYING?", x, 52, 42, Ui.PINK, hw * 2 + 40);
        int was = s.humans * 100 + s.bots;
        s.humans = 1 + ui.choices(c, Ui.PEOPLE, "PEOPLE", new String[]{"1", "2", "3", "4"}, s.humans - 1, l, 128, lw, tw);
        s.fixCounts();
        int least = s.humans == 1 ? 1 : 0;
        if (s.humans == 4) {
            Ui.icon(c, Ui.ROBOT, l + 16, 183, 14, 0xFFCDB9F5);
            text(c, "FULL HOUSE!", l + lw + tw / 2, 183, 24, 0xFFCBB8E8);
        } else {
            String[] rb = new String[5 - s.humans - least];
            for (int k = 0; k < rb.length; k++) rb[k] = String.valueOf(k + least);
            s.bots = least + ui.choices(c, Ui.ROBOT, "ROBOTS", rb, Math.min(s.bots, 4 - s.humans) - least, l, 183, lw, tw);
        }
        s.fixCounts();
        s.brain = ui.choices(c, Ui.SPARK, "ROBOT BRAINS", new String[]{"SLEEPY", "DECENT", "RUTHLESS"}, s.brain, l, 238, lw, tw);
        s.roundsAt = ui.choices(c, Ui.FLAG, "ROUNDS", new String[]{"5", "10", "15", Tr.f("ALL #", Games.COUNT)}, s.roundsAt, l, 293, lw, tw);
        s.learn = ui.choices(c, Ui.PENCIL, "LEARNING GAMES", new String[]{"NONE", "EVERY SECOND", "ONLY THEM"}, s.learn, l, 348, lw, tw);
        s.table = ui.choices(c, Ui.TABLE, "SEATS", new String[]{"ROUND THE TABLE", "ALL ONE SIDE"}, s.table ? 0 : 1, l, 403, lw, tw) == 0;
        s.twists = ui.choices(c, Ui.DICE, "TWISTS", new String[]{"OFF", "SURPRISE ME"}, s.twists ? 1 : 0, l, 458, lw, tw) == 1;
        if (was != s.humans * 100 + s.bots) s.save();
        String tip = s.humans > s.maxTouches ? Tr.f("This screen only feels # fingers at once.", s.maxTouches)
                : s.humans > 1 && s.table ? "Sit around the phone. Everyone reads their own side." : "Tap a character to change its clothes.";
        text(c, tip, x, 512, fit(tip, 20, w), s.humans > s.maxTouches ? 0xFFFFB3B8 : 0xFFBBA6E8);
        float bw = Math.min(420, hw * 1.1f);
        if (ui.button(c, "START THE PARTY", Ui.PLAY, x, 630, bw, 96, Ui.PINK)) {
            s.save();
            s.startParty();
        } else if (ui.round(c, Ui.BACK, x - bw / 2 - 62, 634, 38, Ui.GREY)) {
            s.save();
            s.go(Shell.MENU);
        } else if (ui.round(c, Ui.GRID, x + bw / 2 + 62, 634, 38, Ui.MINT)) {
            s.save();
            s.go(Shell.GRID);
        }
    }

    // ---------------------------------------------------------------- all games

    /** One big panel of a learning game, with somebody in the middle of it. */
    static Bitmap lessonPicture(int id, float scale) {
        Lesson g = (Lesson) Games.make(id);
        // The newer games show what the third grade does.
        if (id >= 90) for (int i = 0; i < 4; i++) g.grade[i] = 2;
        // This wide, the panel of a single player is exactly 1440 x 720.
        g.setup(2, new boolean[]{true, false, false, false}, 1440 / 0.68f, 720, 0.9f, 21 + id, true, false);
        for (int k = 0; k < 60 * 40 && g.overT < 0 && (g.t < 5 || g.card[0] > 0 || !g.pretty(0)); k++) {
            if (g.card[0] <= 0) g.bot(0, Shell.STEP);
            g.step(Shell.STEP);
        }
        float keep = res;
        Bitmap b = Bitmap.createBitmap(Math.round(1440 * scale), Math.round(720 * scale), Bitmap.Config.ARGB_8888);
        Canvas m = new Canvas(b);
        m.scale(scale, scale);
        res = Math.max(1, scale);
        g.backdrop(m);
        g.draw(m);
        res = keep;
        return b;
    }

    /** Plays a game with robots for a few seconds and keeps the picture. Only used when no ready-made one exists. */
    static Bitmap picture(int id, float w, float scale) {
        MiniGame g = Games.make(id);
        g.setup(4, null, w, 720, 0.75f, 40 + id, true, false);
        int steps = Games.KIND[id] == MiniGame.TURN ? 900 : Games.KIND[id] == MiniGame.PAD ? 300 : 420;
        for (int k = 0; k < steps && g.overT < 0; k++) g.step(Shell.STEP);
        for (int k = 0; k < 200 && g.between(); k++) g.step(Shell.STEP);
        float keep = res;
        Bitmap b = Bitmap.createBitmap(Math.round(w * scale), Math.round(720 * scale), Bitmap.Config.ARGB_8888);
        Canvas m = new Canvas(b);
        m.scale(scale, scale);
        res = Math.max(0.8f, scale);
        g.render(m);
        g.fx.draw(m);
        res = keep;
        return b;
    }

    private void grid(Canvas c) {
        float W = s.W;
        scene(c, home());
        rect(c, 0, 0, W, H, 0x88301A60);
        int cols = W > 1300 ? 5 : 4;
        float gap = 22, tw = (W - 60 - gap * (cols - 1)) / cols, img = tw * 0.5f, th = img + 48, y0 = 112;
        int shown = 0;
        for (int id = 0; id < Games.COUNT; id++) if (filter < 0 || Games.KIND[id] == filter) shown++;
        float max = Math.max(0, (shown + cols - 1) / cols * (th + gap) - (H - y0) + 24);
        scroll = clamp(scroll, 0, max);
        int k = 0, chosen = -1;
        for (int id = 0; id < Games.COUNT; id++) {
            if (filter >= 0 && Games.KIND[id] != filter) continue;
            float x = 30 + k % cols * (tw + gap), y = y0 + k / cols * (th + gap) - scroll;
            int slot = k++;
            if (y > H || y + th < 60) continue;
            float in = clamp(s.at * 4 - (slot % cols + (y - y0) / th) * 0.22f, 0, 1);
            y += (1 - in) * (1 - in) * 90;
            if (thumb[id] == null && !thumbMade) {
                thumbMade = true;
                thumb[id] = s.host.preview(id);
                if (thumb[id] == null) thumb[id] = picture(id, 1440, 0.24f);
            }
            int kc = Ui.kindColour(Games.KIND[id]);
            box(c, x - 4, y - 4, x + tw + 4, y + th + 11, 20, edge(kc));
            gbox(c, x, y + 20, x + tw, y + th + 7, 16, shade(kc, 0.35f), shade(kc, 0.35f));
            gbox(c, x, y, x + tw, y + th, 16, light(kc, 0.3f), kc);
            if (thumb[id] != null) image(c, thumb[id], x + 7, y + 7, x + tw - 7, y + img);
            frame(c, x + 5, y + 5, x + tw - 5, y + img + 2, 9, 5, light(kc, 0.75f));
            Ui.icon(c, Ui.kindIcon(Games.KIND[id]), x + 24, y + img + 26, 11, shade(kc, 0.6f));
            String nm = Games.NAME[id];
            float size = fit(nm, 23, tw - 92);
            text(c, nm, x + tw / 2, y + img + 27, size, shade(kc, 0.6f));
            text(c, nm, x + tw / 2, y + img + 25, size, WHITE);
            if (s.crown[id] > 0) {
                circ(c, x + tw - 25, y + img + 24, 18, INK);
                circ(c, x + tw - 25, y + img + 24, 15, COL[s.crown[id] - 1]);
                wear(c, 1, x + tw - 25, y + img + 34, 18);
            }
            if (ui.clickY > 96 && ui.hit(x + tw / 2, y + th / 2, tw, th)) chosen = id;
        }
        glow(c, W / 2, 96, W * 0.6f, 0x55100820);
        gbox(c, -80, -80, W + 80, 88, 0, 0xFF3B2470, 0xFF2A1854);
        rect(c, -80, 88, W + 80, 93, 0xFF1D1138);
        String[] f = {Tr.f("ALL #", Games.COUNT), "BUTTON", "STEER", "OWN PANEL", "TURNS"};
        int was = filter;
        filter = ui.tabs(c, f, filter + 1, 104, 44, W - 104 - 200, 52) - 1;
        if (was != filter) {
            scroll = scrollV = 0;
            s.at = 0;
            return;
        }
        if (ui.round(c, Ui.BACK, 50, 40, 28, Ui.GREY)) {
            s.go(Shell.MENU);
            return;
        }
        if (ui.button(c, "RANDOM", Ui.DICE, W - 100, 40, 164, 52, Ui.PINK)) chosen = s.rnd.nextInt(Games.COUNT);
        if (max > 0) box(c, W - 14, 104 + (H - 200) * scroll / max, W - 6, 190 + (H - 200) * scroll / max, 4, 0xAAFFFFFF);
        if (chosen >= 0) {
            Sfx.play(Sfx.OPEN);
            s.startSingle(chosen);
        }
    }

    /** A moment from a full-size game played by robots. */
    static Bitmap bigPicture(int id, float w, float scale) {
        BigGame g = (BigGame) Games.make(id);
        int lv = id - Games.COUNT;
        g.level = Games.LEVEL_IS[lv].equals("DIFFICULTY") ? 1 : 0;
        g.stage = Games.STAGE_IS[lv].equals("DIFFICULTY") || lv == 1 ? 1 : 0;
        g.setup(4, null, w, 720, 0.8f, 11 + id, true, false);
        for (int k = 0; k < 150 * 60 && g.overT < 0 && (g.t < g.poster() || !g.posing()); k++) g.step(Shell.STEP);
        float keep = res;
        Bitmap b = Bitmap.createBitmap(Math.round(w * scale), Math.round(720 * scale), Bitmap.Config.ARGB_8888);
        Canvas m = new Canvas(b);
        m.scale(scale, scale);
        res = Math.max(0.8f, scale);
        g.render(m);
        res = keep;
        return b;
    }

    // ---------------------------------------------------------------- wardrobe

    private static final String[] PART = {"ANIMAL", "COLOUR", "FUR", "CLOTHES", "HAT", "EXTRA", "EYES"};

    private static int count(int part) {
        return new int[]{Look.ANIMALS, Look.PAINT.length, Look.FURS, Look.WEARS, Look.HATS, Look.EXTRAS, Look.EYES}[part];
    }

    private static int value(Look k, int part) {
        return new int[]{k.animal, k.color, k.fur, k.wear, k.hat, k.extra, k.eyes}[part];
    }

    private static Look with(Look k, int part, int v) {
        Look q = k.copy();
        if (part == 0) q.animal = v;
        else if (part == 1) q.color = v;
        else if (part == 2) q.fur = v;
        else if (part == 3) q.wear = v;
        else if (part == 4) q.hat = v;
        else if (part == 5) q.extra = v;
        else q.eyes = v;
        return q;
    }

    private static String label(int part, int v) {
        String[] n = part == 0 ? Look.ANIMAL_NAME : part == 2 ? Look.FUR_NAME : part == 3 ? Look.WEAR_NAME : part == 4 ? Look.HAT_NAME : part == 5 ? Look.EXTRA_NAME : Look.EYES_NAME;
        return part == 1 ? "" : n[v];
    }

    private boolean locked(int part, int v) {
        return s.crowns() < (part == 4 ? Shell.hatLock(v) : part == 5 ? Shell.extraLock(v) : 0);
    }

    /** Something from the shop that is only being tried on. */
    private Look trial;
    private int trialPart, trialItem;

    private void wardrobe(Canvas c) {
        float W = s.W, split = W * 0.35f, mx = split / 2 + 12;
        scene(c, home());
        rect(c, 0, 0, W, H, 0x77301A60);
        // who is dressing
        for (int i = 0; i < 4; i++) {
            float x = mx + (i - 1.5f) * Math.min(92, split / 4.6f), y = 60;
            boolean on = i == who;
            circ(c, x, y + 4, on ? 41 : 35, INK);
            gcirc(c, x, y, on ? 38 : 32, on ? 0xFFFFE58A : 0xFF5B429C, on ? Ui.AMBER : 0xFF3A2670);
            critter(c, i, x, y + 7, on ? 24 : 20, 0, 0, CALM);
            if (!on && ui.tap(x, y, 84, 90, -1)) {
                trial = null;
                who = i;
                spin = 1;
                Sfx.voice(i);
            }
        }
        // the podium
        float py = 520;
        glow(c, mx, 380, split * 0.72f, 0x88FFF0C0);
        for (int k = 0; k < 3; k++) {
            oval(c, mx, py + 26 - k * 14, split * 0.42f - k * 22 + 4, 46 - k * 5 + 4, INK);
            oval(c, mx, py + 26 - k * 14, split * 0.42f - k * 22, 46 - k * 5, k == 2 ? LIGHT[who] : k == 1 ? COL[who] : DARK[who]);
        }
        float big = Math.min(116, split * 0.27f), hop = sin(spin * 3.14f);
        shadow(c, mx, py + 2, big * 0.95f - hop * 24);
        c.save();
        c.scale(spin > 0 ? cos(spin * 12.566f) * 0.5f + 0.5f + 0.02f : 1, 1, mx, py);
        Look mine = Look.of[who];
        if (trial != null) Look.of[who] = trial;
        critter(c, who, mx, py - big * 0.94f - hop * 46, big, sin(time * 0.8f), sin(time * 0.53f) * 0.4f, spin > 0 ? HAPPY : (int) (time * 0.4f) % 3 == 0 ? HAPPY : CALM, 1 + sin(time * 3) * 0.012f, 1 - sin(time * 3) * 0.012f, sin(time * 1.3f) * 3);
        Look.of[who] = mine;
        c.restore();
        trophies.purse(c, mx - 50, 134, false);
        if (ui.hit(mx, py - big, big * 2.2f, big * 2.4f)) {
            ui.clicked = false;
            spin = 1;
            Sfx.voice(who);
        }
        if (trial != null) {
            int cost = Progress.price(trialPart, trialItem);
            boolean rich = s.progress.coins >= cost;
            if (ui.button(c, Tr.f("BUY FOR #", cost), -1, mx, 607, Math.min(320, split - 60), 62, rich ? Ui.MINT : Ui.GREY)) {
                if (s.progress.buy(trialPart, trialItem)) {
                    Look k = trial;
                    trial = null;
                    putOn(k);
                    Sfx.play(Sfx.CHEST);
                    s.fx.party(mx, 420, 26);
                } else {
                    Sfx.play(Sfx.BUZZ);
                    s.fx.say(mx, 540, "Play to earn coins", 26, 0xFFFFE9A8);
                }
            }
        } else {
            // name plate
            float nw = Math.min(300, split - 90);
            obox(c, mx - nw / 2, 584, mx + nw / 2, 632, 22, CREAM);
            text(c, NAME[who], mx - 14, 607, fit(NAME[who], 31, nw - 84), shade(COL[who], 0.45f));
            Ui.icon(c, Ui.PENCIL, mx + nw / 2 - 28, 608, 12, 0xFF8A74C0);
            if (ui.tap(mx, 608, nw, 56, Sfx.UI)) s.host.askName(who, NAME[who]);
        }
        if (ui.round(c, Ui.BRUSH, split - 26, 140, 27, Ui.PINK)) {
            trial = null;
            s.save();
            styles(Shell.WARDROBE);
            return;
        }
        if (ui.round(c, Ui.BACK, 54, 664, 34, Ui.GREY)) {
            trial = null;
            s.save();
            s.go(wardrobeFrom);
            return;
        }
        if (ui.button(c, "SURPRISE!", Ui.DICE, mx + 26, 671, Math.min(230, split - 160), 58, Ui.PINK)) {
            Look k = Look.of[who];
            for (int tries = 0; tries < 400; tries++) {
                k = Look.random(s.rnd, Look.HATS, Look.EXTRAS);
                boolean ok = !locked(4, k.hat) && !locked(5, k.extra);
                for (int q = 0; q < 6; q++) ok &= s.progress.owns(q, value(k, q));
                if (ok) break;
                k = Look.of[who];
            }
            trial = null;
            putOn(k);
        }
        // the rail
        float l = split + 26, r = W - 22, t = 24, b = H - 26;
        Ui.panel(c, l, t, r, b);
        int was = part;
        // in most styles the eyes belong to the drawing
        String[] tabs = Toon.eyes() ? PART : java.util.Arrays.copyOf(PART, PART.length - 1);
        part = ui.tabs(c, tabs, Math.min(part, tabs.length - 1), l + 18, t + 44, r - l - 36, 54);
        if (was != part) {
            s.at = 0.3f;
            trial = null;
        }
        int m = count(part);
        float gl = l + 18, gt = t + 88, gw = r - l - 36, gh = b - gt - 18;
        int cols = 1;
        float cell = 0;
        for (int q = 3; q < 13; q++) {
            float z = Math.min(gw / q, gh / ((m + q - 1) / q));
            if (z > cell) {
                cell = z;
                cols = q;
            }
        }
        cell = Math.min(cell, 168);
        cols = Math.min(cols, (int) (gw / cell));
        int rows = (m + cols - 1) / cols;
        float cw = gw / cols, x0 = gl + cw / 2, y0 = gt + (gh - rows * cell) / 2 + cell / 2;
        Look now = Look.of[who];
        String key = part + "/" + who + "/" + with(now, part, 0).pack() + "/" + Toon.style + "/" + W + "/" + s.crowns() + Tr.ru + s.progress.wares();
        if (!key.equals(sheetOf)) {
            sheetOf = key;
            sheetAt = 0;
        }
        if (sheetAt < m) {
            float z = Math.min(1.5f, Math.max(1, res)), keep = res;
            int bw = Math.round(gw * z), bh = Math.round(gh * z);
            if (sheet == null || sheet.getWidth() != bw || sheet.getHeight() != bh) sheet = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            if (sheetAt == 0) sheet.eraseColor(0);
            Canvas q = new Canvas(sheet);
            q.scale(z, z);
            q.translate(-gl, -gt);
            res = z;
            long began = System.nanoTime();
            for (int v = sheetAt; v < m && (v == sheetAt || System.nanoTime() - began < 14000000L); v = sheetAt) {
                sheetAt = v + 1;
                float x = x0 + v % cols * cw, y = y0 + v / cols * cell, h = cell / 2 - 5, hx = Math.min(cw / 2 - 5, h * 1.25f);
                boolean lock = locked(part, v);
                box(q, x - hx - 3, y - h - 3, x + hx + 3, y + h + 5, 19, 0xFF24153F);
                gbox(q, x - hx, y - h, x + hx, y + h, 16, lock ? 0xFF3A2A62 : 0xFFA08BE0, lock ? 0xFF2C1D52 : 0xFF6A54B4);
                glow(q, x, y, h * 1.1f, lock ? 0x22FFFFFF : 0x66FFFFFF);
                float cr = cell * 0.24f;
                if (part == 3) {
                    // clothes are looked at closely
                    q.save();
                    q.clipRect(x - cell * 0.46f, y - cell * 0.46f, x + cell * 0.46f, y + cell * 0.46f);
                    Look.draw(q, with(now, part, v), x, y - cell * 0.2f, cr * 1.7f, 0, 0, CALM);
                    q.restore();
                } else Look.draw(q, with(now, part, v), x, y + cell * (part == 0 ? 0.07f : 0.05f), cr, 0, 0, CALM);
                String nm = label(part, v);
                if (!s.progress.owns(part, v)) {
                    // the price tag hangs in the corner
                    String cost = String.valueOf(Progress.price(part, v));
                    float tw = width(cost, 17) + 34, tr = x + hx - 3;
                    float ty = part == 3 ? y - h + 18 : y + h - 36;
                    if (part != 3) tr = x + tw / 2;
                    obox(q, tr - tw, ty - 13, tr, ty + 13, 10, 0xFF3A2670);
                    Trophies.coin(q, tr - tw + 15, ty, 8.5f);
                    text(q, cost, tr - tw / 2 + 11, ty, 17, 0xFFFFE9A8);
                }
                if (nm.length() > 0) text(q, nm, x, y + h - 11, fit(nm, 16, hx * 2 - 12), lock ? 0xFF8A74C0 : WHITE);
                if (lock) {
                    rect(q, x - hx + 3, y - h + 3, x + hx - 3, y + h - 3, 0x88241548);
                    Ui.icon(q, Ui.LOCK, x, y - 14, 17, 0xFFFFE9A8);
                    wear(q, 1, x - 16, y + 26, 17);
                    text(q, String.valueOf(part == 4 ? Shell.hatLock(v) : Shell.extraLock(v)), x + 14, y + 19, 22, 0xFFFFE9A8);
                }
            }
            res = keep;
        }
        image(c, sheet, gl, gt, gl + gw, gt + gh);
        for (int v = 0; v < m; v++) {
            float x = x0 + v % cols * cw, y = y0 + v / cols * cell, h = cell / 2 - 5, hx = Math.min(cw / 2 - 5, h * 1.25f);
            if (value(now, part) == v) {
                frame(c, x - hx, y - h, x + hx, y + h, 16, 7, GOLD);
                dot(c, x + hx - 6, y - h + 6, 11, 0xFF3CC46A);
                line(c, x + hx - 11, y - h + 6, x + hx - 7, y - h + 10, 3.4f, WHITE);
                line(c, x + hx - 7, y - h + 10, x + hx - 1, y - h + 2, 3.4f, WHITE);
            }
            if (trial != null && trialPart == part && trialItem == v) frame(c, x - hx, y - h, x + hx, y + h, 16, 6, 0xFF7CF29A);
            if (!ui.hit(x, y, cw, cell)) continue;
            ui.clicked = false;
            if (locked(part, v)) {
                Sfx.play(Sfx.BUZZ);
                s.fx.say(x, y - h, Tr.f("Win # crowns first", part == 4 ? Shell.hatLock(v) : Shell.extraLock(v)), 24, 0xFFFFE9A8);
            } else if (!s.progress.owns(part, v)) {
                trial = with(now, part, v);
                trialPart = part;
                trialItem = v;
                spin = 1;
                Sfx.play(Sfx.CARD);
            } else {
                trial = null;
                putOn(with(now, part, v));
            }
        }
    }

    // ---------------------------------------------------------------- drawing styles

    int stylesFrom = Shell.SETTINGS;
    private final Bitmap[] gallery = new Bitmap[Toon.STYLES];
    private String galleryOf = "";

    private void styles(int from) {
        stylesFrom = from;
        s.go(Shell.STYLES);
    }

    /** All drawing styles, each shown with the four players. */
    private void styles(Canvas c) {
        float W = s.W;
        scene(c, home());
        rect(c, 0, 0, W, H, 0x88301A60);
        Ui.ribbon(c, "HOW SHALL WE DRAW THE CHARACTERS?", W / 2 + 20, 52, 36, Ui.PINK, W - 200);
        if (ui.round(c, Ui.BACK, 54, 50, 32, Ui.GREY)) {
            s.back();
            return;
        }
        String now = W + "/" + s.seats();
        for (Look k : Look.of) now += "/" + k.pack();
        if (!now.equals(galleryOf)) {
            galleryOf = now;
            java.util.Arrays.fill(gallery, null);
        }
        float cw = (W - 40) / 5, ch = 296;
        for (int q = 0; q < Toon.STYLES; q++) {
            int k = Toon.ORDER[q];
            float in = clamp(s.at * 4 - q * 0.08f, 0, 1), x = 20 + cw * (q % 5 + 0.5f), y = 104 + ch * (q / 5 + 0.5f) + (1 - in) * (1 - in) * 90, l = x - cw / 2 + 9, r = x + cw / 2 - 9, t = y - ch / 2 + 8, b = y + ch / 2 - 10;
            boolean on = k == Toon.style;
            if (on) glow(c, x, y, cw * 0.7f, 0xAAFFD24A);
            box(c, l - 5, t - 5, r + 5, b + 9, 25, on ? GOLD : INK);
            gbox(c, l, t, r, b, 20, on ? 0xFFB7A4F4 : 0xFFA08BE0, 0xFF6A54B4);
            glow(c, x, y - 26, cw * 0.45f, 0x55FFFFFF);
            float pw = r - l - 8, ph = b - t - 50;
            if (gallery[k] == null && !thumbMade && s.at > 0.25f) {
                thumbMade = true;
                gallery[k] = portrait(k, pw, ph);
            }
            if (gallery[k] != null) image(c, gallery[k], l + 4, t + 4, r - 4, t + 4 + ph);
            box(c, l, b - 46, r, b, 19, 0xFF3A2670);
            text(c, Toon.NAME[k], x, b - 23, fit(Toon.NAME[k], 27, pw - 30), on ? GOLD : WHITE);
            if (on) {
                dot(c, r - 20, t + 20, 14, 0xFF3CC46A);
                line(c, r - 26, t + 20, r - 21, t + 25, 4, WHITE);
                line(c, r - 21, t + 25, r - 13, t + 14, 4, WHITE);
            }
            if (ui.tap(x, y, cw - 8, ch - 6, Sfx.CARD) && !on) {
                s.style(k);
                s.fx.stars(x, y, GOLD, 12);
                Sfx.voice(0);
            }
        }
    }

    /** The players in one style. */
    private static Bitmap portrait(int style, float w, float h) {
        float z = Math.max(1, Math.min(1.5f, res)), keep = res;
        Bitmap b = Bitmap.createBitmap(Math.round(w * z), Math.round(h * z), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(z, z);
        int was = Toon.style;
        Toon.style = style;
        res = z;
        float r = Math.min(w * 0.125f, 34);
        for (int i = 3; i >= 0; i--) {
            float x = w * (i % 2 == 0 ? 0.29f : 0.71f), y = h * (i < 2 ? 0.8f : 0.33f);
            shadow(c, x, y + r, r * 1.1f);
            critter(c, i, x, y, r, 0, 0, CALM);
        }
        res = keep;
        Toon.style = was;
        return b;
    }

    private void putOn(Look k) {
        s.dress(who, k);
        spin = 1;
        Sfx.play(Sfx.CARD);
        Sfx.voice(who);
        s.fx.stars(s.W * 0.175f + 12, 400, LIGHT[who], 9);
    }

    // ---------------------------------------------------------------- settings

    private void settings(Canvas c) {
        float W = s.W, split = W * 0.42f;
        scene(c, home());
        rect(c, 0, 0, W, H, 0x77301A60);
        float l = 24, r = split, w = r - l - 44, lw = w * 0.36f;
        Ui.panel(c, l, 96, r, H - 28);
        Ui.ribbon(c, "SETTINGS", (l + r) / 2 + 30, 52, 40, Ui.BLUE, r - l - 90);
        if (ui.round(c, Ui.BACK, 58, 48, 32, Ui.GREY)) {
            s.save();
            s.go(Shell.MENU);
            return;
        }
        int lang = ui.choices(c, Ui.GLOBE, "LANGUAGE", new String[]{"AUTO", "ENGLISH", "\u0420\u0423\u0421\u0421\u041a\u0418\u0419"}, s.language, l + 22, 146, lw, w - lw);
        if (lang != s.language) {
            s.language = lang;
            s.speak();
            s.save();
        }
        Sfx.musicVol = ui.slider(c, Ui.NOTE, "MUSIC", Sfx.musicVol, l + 22, 212, lw, w - lw);
        Sfx.soundVol = ui.slider(c, Ui.SPEAKER, "SOUND", Sfx.soundVol, l + 22, 278, lw, w - lw);
        boolean b = ui.choices(c, Ui.BUZZ, "VIBRATION", new String[]{"OFF", "ON"}, Sfx.buzz ? 1 : 0, l + 22, 344, lw, w - lw) == 1;
        if (b && !Sfx.buzz) {
            Sfx.buzz = true;
            Sfx.vibrate(60);
        }
        Sfx.buzz = b;
        s.brain = ui.choices(c, Ui.ROBOT, "ROBOT BRAINS", new String[]{"SLEEPY", "DECENT", "RUTHLESS"}, s.brain, l + 22, 410, lw, w - lw);
        int look = ui.choices(c, Ui.SPARK, "GRAPHICS", new String[]{"AUTO", "LIGHT", "FULL"}, s.graphics, l + 22, 476, lw, w - lw);
        if (look != s.graphics) s.graphics(look);
        String note = s.graphics == 1 || Art.lite ? "Light graphics: fewer effects, smoother on weak phones." : s.graphics == 0 ? "Auto: light graphics if the phone is slow." : "Full graphics: all effects.";
        text(c, note, (l + r) / 2, 517, fit(note, 16, w), 0xFFBBA6E8);
        float mid = (l + r) / 2, bw = w / 3 - 8;
        if (ui.button(c, "CHARACTERS", bw < 150 ? -1 : Ui.BRUSH, mid, 574, bw, 70, Ui.PINK)) {
            s.save();
            styles(Shell.SETTINGS);
            return;
        }
        if (ui.button(c, "WARDROBE", bw < 150 ? -1 : Ui.HANGER, mid - bw - 12, 574, bw, 70, Ui.VIOLET)) {
            s.save();
            dressing(0, Shell.SETTINGS);
            return;
        }
        if (ui.button(c, "CREDITS", bw < 150 ? -1 : Ui.INFO, mid + bw + 12, 574, bw, 70, Ui.MINT)) {
            s.save();
            s.go(Shell.CREDITS);
            return;
        }
        text(c, "Version 8.2", mid, 656, 18, 0xFF9A86CC);

        // the jukebox
        float jl = split + 24, jr = W - 24, jw = jr - jl - 40, jm = (jl + jr) / 2;
        Ui.panel(c, jl, 96, jr, H - 28);
        Ui.ribbon(c, "CHOOSE THE MUSIC", jm, 52, 36, Ui.PINK, jr - jl);
        int now = Sfx.choice;
        float half = jw / 2 - 6, y = 138;
        boolean mine = !Sfx.mine.isEmpty();
        if (tune(c, "EVERY GAME ITS OWN", Ui.SPARK, now == Sfx.AUTO, jm - half / 2 - 6, y, half, Ui.AMBER)) pick(Sfx.AUTO);
        if (tune(c, mine ? Tr.f("MY SONGS: #", Sfx.mine.size()) : "ADD MY OWN SONGS", mine ? Ui.NOTE : Ui.PLUS, now == Sfx.MINE, jm + half / 2 + 6 - (mine ? 56 : 0), y, half - (mine ? 112 : 0), Ui.MINT)) {
            if (mine) pick(Sfx.MINE);
            else s.host.pickSongs();
        }
        if (mine) {
            if (ui.round(c, Ui.NEXT, jm + half + 6 - 82, y, 22, Ui.BLUE)) {
                pick(Sfx.MINE);
                Sfx.skipMine();
            }
            if (ui.round(c, Ui.PLUS, jm + half + 6 - 26, y, 22, Ui.MINT)) s.host.pickSongs();
        }
        int n = Sfx.TRACK.length, rows = (n + 2) / 3;
        float step = (H - 28 - 190 - 12) / rows, tw = (half * 2 + 12 - 20) / 3;
        for (int k = 0; k < n; k++) {
            float x = jm + (k / rows - 1) * (tw + 10), yy = 192 + step * (k % rows + 0.5f) - 4;
            if (tune(c, Sfx.TRACK_NAME[k], Ui.NOTE, now == k, x, yy, tw, Math.min(21, step / 2 - 4.5f), k < 12 || k > 17 ? 0xFF7A62D8 : 0xFF3F9FD0)) pick(k);
        }
    }

    private void pick(int choice) {
        Sfx.choice = choice;
        if (Sfx.musicVol == 0) Sfx.musicVol = 6;
        s.save();
    }

    private boolean tune(Canvas c, String nm, int icon, boolean on, float x, float y, float w, int col) {
        return tune(c, nm, icon, on, x, y, w, 21, col);
    }

    private boolean tune(Canvas c, String nm, int icon, boolean on, float x, float y, float w, float h, int col) {
        if (on) glow(c, x, y, w * 0.6f, 0x99FFE27A);
        box(c, x - w / 2 - 3, y - h - 3, x + w / 2 + 3, y + h + 6, 16, 0xFF1D1138);
        gbox(c, x - w / 2, y - h, x + w / 2, y + h + 2, 13, on ? 0xFFFFE58A : light(col, 0.2f), on ? Ui.AMBER : shade(col, 0.12f));
        int ink = on ? INK : WHITE;
        if (on && Sfx.musicVol > 0) for (int k = 0; k < 4; k++) {
            float bh = 4 + 10 * Math.abs(sin(time * (5 + k * 1.3f) + k));
            box(c, x - w / 2 + 14 + k * 7, y + 11 - bh * 1.5f, x - w / 2 + 19 + k * 7, y + 11, 2, ink);
        }
        else Ui.icon(c, icon, x - w / 2 + 27, y + 1, 10, ink);
        text(c, nm, x + 16, y + 1, fit(nm, 21, w - 78), ink);
        return ui.tap(x, y, w, h * 2 + 4, Sfx.TICK);
    }

    // ---------------------------------------------------------------- credits

    private void credits(Canvas c) {
        float W = s.W, x = W / 2, hw = Math.min(560, W / 2 - 40);
        scene(c, home());
        rect(c, 0, 0, W, H, 0x77301A60);
        Ui.panel(c, x - hw, 30, x + hw, H - 30);
        c.save();
        c.clipRect(x - hw, 38, x + hw, H - 38);
        float y = 90 - scroll;
        for (String q : Credits.LINES) {
            boolean big = q.startsWith("#");
            String line = big ? q.substring(1) : q;
            if (line.length() == 0) y += 18;
            else if (big) {
                y += 14;
                otext(c, line, x, y, fit(line, 36, hw * 2 - 60), GOLD);
                y += 44;
            } else y += para(c, line, x, y, 21, hw * 2 - 70, 0xFFE6D9FF) + 5;
        }
        c.restore();
        scroll = clamp(scroll, 0, Math.max(0, y + scroll - H + 60));
        if (ui.round(c, Ui.BACK, 58, 48, 32, Ui.GREY)) s.go(Shell.SETTINGS);
    }

    // ---------------------------------------------------------------- before a game

    static String how(int kind) {
        return kind == MiniGame.BTN ? "ONE BUTTON: press anywhere in your corner" : kind == MiniGame.STICK ? "STEER: drag your thumb in your corner"
                : kind == MiniGame.PAD ? "OWN PANEL: touch inside your panel" : "TURNS: tap the board when it is your turn";
    }

    private void introText(Canvas c) {
        float x = s.W / 2, max = s.W - 480;
        String nm = Games.NAME[s.gameId], rule = Games.RULE[s.gameId];
        otext(c, nm, x, H - 158, fit(nm, 56, max), GOLD);
        float size = 27;
        while (size > 19 && width(rule, size) > max * 1.9f) size -= 1;
        para(c, rule, x, H - 104 + (width(rule, size) > max ? 0 : 14), size, max, WHITE);
        String h = how(Games.KIND[s.gameId]);
        float hs = fit(h, 20, max - 40), w = width(h, hs);
        int kc = Ui.kindColour(Games.KIND[s.gameId]);
        box(c, x - w / 2 - 40, H - 39, x + w / 2 + 18, H - 7, 15, shade(kc, 0.45f));
        Ui.icon(c, Ui.kindIcon(Games.KIND[s.gameId]), x - w / 2 - 19, H - 23, 10, WHITE);
        text(c, h, x + 4, H - 23, hs, WHITE);
    }

    private void intro(Canvas c) {
        float W = s.W;
        int kc = Ui.kindColour(Games.KIND[s.gameId]);
        bg(c, W, H, mix(kc, 0xFF4A2F8F, 0.62f), 0xFF24153F);
        rays(c, W / 2, H / 2, W * 0.75f, time * 6, 0x14FFFFFF);
        boolean both = s.table && s.humans > 1;
        float k = both ? 0.42f : 0.55f, in = clamp(s.at * 4, 0, 1), dw = W * k, dh = H * k, x = W / 2, y = both ? H / 2 : 64 + dh / 2;
        glow(c, x, y + dh * 0.4f, dw * 0.8f, 0x66080418);
        slab(c, x - dw / 2 - 14, y - dh / 2 - 14, x + dw / 2 + 14, y + dh / 2 + 14, 22, 10, kc);
        if (s.demo != null) {
            c.save();
            c.clipRect(x - dw / 2, y - dh / 2, x + dw / 2, y + dh / 2);
            c.translate(x - dw / 2, y - dh / 2);
            c.scale(k, k);
            s.demo.render(c);
            s.demo.fx.draw(c);
            c.restore();
            frame(c, x - dw / 2 - 2, y - dh / 2 - 2, x + dw / 2 + 2, y + dh / 2 + 2, 8, 6, INK);
            // on the frame, so that it never hides a part of the game
            float lw = width("DEMO", 18) / 2 + 13, lx = x + dw / 2 - lw - 8, ly = y - dh / 2 - 13;
            obox(c, lx - lw, ly - 14, lx + lw, ly + 13, 12, 0xFF4A2F8F);
            text(c, "DEMO", lx, ly, 18, WHITE);
        }
        c.save();
        c.translate(0, (1 - in) * 60);
        introText(c);
        c.restore();
        if (both) {
            c.save();
            c.rotate(180, W / 2, H / 2);
            introText(c);
            c.restore();
        } else if (s.party) Ui.ribbon(c, Tr.f("ROUND # OF #", s.round + 1, s.list.length), x, 28, 25, 0xFF6A4FD0, 420);
        if (s.twist != Shell.NONE) {
            String tw = s.party && s.round == s.list.length - 1 ? "FINAL ROUND! DOUBLE POINTS" : Shell.TWIST[s.twist];
            float p = 1 + sin(time * 6) * 0.03f;
            c.save();
            c.scale(p, p, x, y + dh / 2);
            Ui.ribbon(c, tw, x, y + dh / 2 - 4, 28, 0xFFFF4F79, dw + 40);
            c.restore();
        } else if (both && s.party) Ui.ribbon(c, Tr.f("ROUND # OF #", s.round + 1, s.list.length), x, y + dh / 2 - 2, 22, 0xFF6A4FD0, 360);
        for (int i = 0; i < s.seats(); i++) {
            boolean ok = s.ready[i] || !s.isHuman(i);
            float cx = corner(i, false, 0), cy = corner(i, true, 0), r = 190 + (ok ? 0 : sin(time * 6 + i) * 9);
            glow(c, cx, cy, r * 1.4f, ok ? alpha(COL[i], 0.6f) : 0x55100820);
            circ(c, cx, cy, r + 7, edge(COL[i]));
            gcirc(c, cx, cy, r, ok ? light(COL[i], 0.3f) : mix(COL[i], INK, 0.3f), ok ? COL[i] : mix(COL[i], INK, 0.5f));
            ring(c, cx, cy, r - 13, 5, ok ? 0x88FFFFFF : 0x44FFFFFF);
            boolean turned = both && s.isHuman(i) && (i == 1 || i == 3), low = i == 0 || i == 2 || turned;
            float px = corner(i, false, 74), py = corner(i, true, low ? 78 : 96);
            c.save();
            if (turned) c.rotate(180, px, py);
            shadow(c, px, py + 28, 38);
            critter(c, i, px, py - 8 - (ok && s.isHuman(i) ? Math.abs(sin(time * 8)) * 9 : 0), 38, 0, 0, ok ? HAPPY : CALM);
            String word = !s.isHuman(i) ? "ROBOT" : ok ? "READY!" : "TAP!";
            otext(c, word, px, py + (low ? 54 : 47), fit(word, low ? 27 : 23, 128), ok ? WHITE : GOLD);
            c.restore();
        }
        if (ui.round(c, Ui.BACK, 54, H / 2, 34, Ui.GREY)) {
            s.go(s.party ? Shell.MENU : s.shelf());
            return;
        }
        if (ui.round(c, Ui.DICE, W - 54, H / 2, 34, Ui.VIOLET)) s.another();
    }

    // ---------------------------------------------------------------- the game

    private void play(Canvas c) {
        MiniGame g = s.game;
        float W = s.W;
        c.save();
        if (!s.paused) {
            if (g.fx.shake > 0) c.translate((s.rnd.nextFloat() - 0.5f) * g.fx.shake, (s.rnd.nextFloat() - 0.5f) * g.fx.shake);
            float z = 1 + g.fx.punch * g.fx.punch * 0.03f + (g.overT >= 0 ? Math.min(1, g.overT * 3) * 0.02f : 0);
            if (z > 1) c.scale(z, z, W / 2, H / 2);
        }
        if (s.twist == Shell.FLIP) c.rotate(180, W / 2, H / 2);
        g.render(c);
        if (!s.big()) g.fx.draw(c);
        c.restore();
        if (s.big()) ((BigGame) g).overlay(c, s.countdown > 0 || g.t < 5);
        if (g.fx.flash > 0) rect(c, 0, 0, W, H, alpha(g.fx.flashCol, g.fx.flash * 0.5f));
        if (g.rush && g.overT < 0) frame(c, 4, 4, W - 4, H - 4, 20, 9, alpha(GOLD, 0.4f + 0.35f * sin(time * 9)));
        if (s.twist == Shell.CURTAIN && s.countdown <= 0) {
            float p = (time * 0.16f) % 1.5f - 0.25f;
            for (int k = 0; k < 2; k++) {
                float x = (k == 0 ? p : 1 - p) * W;
                for (int q = 0; q < 4; q++) gbox(c, x - 100 + q * 50, -20, x - 46 + q * 50, H + 20, 22, q % 2 == 0 ? 0xFFE8506C : 0xFFC93A56, q % 2 == 0 ? 0xFFA82845 : 0xFF8F1F3A);
            }
        }
        if (s.twist == Shell.FLY) fly(c);
        if (s.twist == Shell.PARADE && s.countdown <= 0) for (int k = 0; k < 5; k++) {
            float x = (time * 150 + k * 118) % (W + 700) - 350, y = H * 0.5f + sin(time * 0.6f) * 120 - Math.abs(sin(time * 9 + k)) * 9;
            shadow(c, x, y + 52, 46);
            goose(c, x, y, k == 4 ? 44 : 32, 1, k == 4 && sin(time * 2) > 0.7f);
        }
        hud(c, g);
        if (s.countdown > 0) {
            float q = s.countdown - 0.2f, z = q > 0 ? q % 1 : 1;
            String n = q > 0 ? String.valueOf((int) Math.ceil(q)) : "GO!";
            rect(c, -80, -80, W + 80, H + 80, 0x66201040);
            glow(c, W / 2, H / 2, 300, alpha(GOLD, 0.3f * z));
            title(c, n, W / 2, H / 2, 130 + z * 120, q > 2 ? 0xFFFF7F8F : q > 1 ? GOLD : 0xFF6CE58A);
        }
        if (g.overT >= 0) {
            float z = Math.min(1, g.overT * 5);
            glow(c, W / 2, H / 2, 420 * z, 0x88FFE27A);
            title(c, "FINISH!", W / 2, H / 2, Math.min(40 + 100 * z, 150 * (W - 300) / Math.max(1, titleWidth("FINISH!", 150))), GOLD);
        }
        if (s.paused) pauseMenu(c);
    }

    private void fly(Canvas c) {
        float x = s.flyX, y = s.flyY, b = s.flyRest < 0 ? sin(time * 90) * 12 : 0;
        shadow(c, x + 6, y + 44, 40);
        for (int q = -1; q <= 1; q += 2) {
            for (int k = -1; k <= 1; k++) line(c, x, y + k * 14, x + q * 58, y + k * 26 + sin(time * 9 + k) * 3, 6, INK);
            oval(c, x + q * 34, y - 18 + b, 34, 20, 0xAAD9EEFF);
        }
        oval(c, x, y + 10, 30, 42, INK);
        oval(c, x, y + 12, 24, 35, 0xFF4B3D66);
        lit(c, x, y + 12, 24, 35);
        for (int q = -1; q <= 1; q += 2) dot(c, x + q * 16, y - 34, 15, 0xFFE8475F);
    }

    private void hud(Canvas c, MiniGame g) {
        int kind = Games.KIND[s.gameId];
        float W = s.W;
        if (s.big()) {
            float y = s.humans > 1 ? H / 2 : 24;
            key(c, W / 2, y);
            return;
        }
        if (kind != MiniGame.PAD) for (int i = 0; i < g.n; i++) {
            float cx = corner(i, false, 0), cy = corner(i, true, 0);
            boolean down = g.held[i] && !g.out[i], go = g.turn() == i && g.overT < 0;
            float r = kind == MiniGame.BTN ? down ? 108 : 119 : go ? 112 + sin(time * 8) * 6 : 96;
            int col = g.out[i] ? 0xFF6B5B7D : COL[i];
            glow(c, cx, cy, r * 1.5f, down || go ? alpha(LIGHT[i], 0.8f) : 0x66100820);
            circ(c, cx, cy, r + 5, edge(col));
            gcirc(c, cx, cy, r, light(col, down ? 0.6f : 0.25f), down ? light(col, 0.2f) : shade(col, 0.2f));
            if (kind == MiniGame.BTN && s.isHuman(i)) ring(c, cx, cy, r - 12, 5, 0x77FFFFFF);
            boolean up = g.upsideDown(i);
            float px = corner(i, false, 46), py = corner(i, true, 46);
            c.save();
            if (up) c.rotate(180, px, py);
            critter(c, i, px, py, 25, 0, 0, g.out[i] ? DIZZY : CALM);
            c.restore();
            if (go) {
                px = corner(i, false, 64);
                py = corner(i, true, 212);
                c.save();
                if (up) c.rotate(180, px, py);
                otext(c, "GO!", px, py, fit("GO!", 46, 118), WHITE);
                c.restore();
            }
            px = corner(i, false, 60);
            py = corner(i, true, 154);
            if (g.lives != null) {
                float hs = g.lives[i] > 3 ? 23 : 28;
                for (int k = 0; k < g.lives[i]; k++) heart(c, px + (k - (g.lives[i] - 1) / 2f) * hs, py, hs * 0.42f, 0xFFFF4F6D);
            } else {
                String t = g.scoreText(i);
                if (t.length() > 0) {
                    c.save();
                    if (up) c.rotate(180, px, py);
                    otext(c, t, px, py, fit(t, 46, 104), g.rush ? GOLD : COL[i]);
                    c.restore();
                }
            }
        }
        if (kind == MiniGame.STICK) for (int i = 0; i < s.humans; i++) {
            int id = s.finger(i);
            if (id < 0 || g.out[i]) continue;
            circ(c, s.stickX(id), s.stickY(id), 62, 0x22FFFFFF);
            ring(c, s.stickX(id), s.stickY(id), 62, 6, alpha(COL[i], 0.65f));
            glow(c, ui.qx[id], ui.qy[id], 50, alpha(COL[i], 0.6f));
            circ(c, ui.qx[id], ui.qy[id], 28, alpha(light(COL[i], 0.3f), 0.8f));
        }
        // The timer doubles as the pause button.
        float left = Math.max(0, g.limit - g.t), x = W / 2;
        boolean endless = g.limit >= 99 && !s.lesson(), hurry = left < 6 && g.overT < 0 && !endless && (int) (left * 4) % 2 == 0, mid = s.timerInMiddle();
        float y = mid ? H / 2 : 19;
        int tc = hurry ? 0xFFFF4F5D : g.rush ? 0xFFE8952A : 0xFF4A2F8F;
        obox(c, x - 60, mid ? y - 19 : -20, x + 60, y + 19, 17, tc);
        text(c, endless ? "" : String.valueOf((int) Math.ceil(left)), x + 15, y, 28, WHITE);
        Ui.icon(c, Ui.PAUSE, endless ? x : x - 26, y, 12, WHITE);
        if (g.between() && g.overT < 0) {
            String t = Tr.f("HEAT # OF #", g.heat + 1, g.heats);
            title(c, t, W / 2, H / 2, Math.min(80, 80 * (W - 300) / titleWidth(t, 80)), GOLD);
        }
    }

    /** Pause key of the full-size games. */
    private void key(Canvas c, float x, float y) {
        circ(c, x, y, 25, INK);
        circ(c, x, y, 21, 0xFF4A2F8F);
        Ui.icon(c, Ui.PAUSE, x, y, 11, WHITE);
    }

    private void pauseMenu(Canvas c) {
        float x = s.W / 2;
        rect(c, -80, -80, s.W + 80, H + 80, 0xAA201040);
        Ui.panel(c, x - 290, 92, x + 290, 662);
        Ui.ribbon(c, "PAUSED", x, 86, 50, Ui.PINK, 560);
        para(c, Games.RULE[s.gameId], x, 158, 22, 500, WHITE);
        if (ui.button(c, "KEEP PLAYING", Ui.PLAY, x, 306, 430, 82, Ui.MINT)) s.setPaused(false);
        if (ui.button(c, "RESTART", Ui.AGAIN, x, 410, 430, 70, Ui.BLUE)) {
            s.play();
            return;
        }
        if (ui.button(c, s.party ? "SKIP THIS GAME" : "PICK ANOTHER", s.party ? Ui.NEXT : Ui.GRID, x, 502, 430, 70, Ui.AMBER)) {
            s.game = null;
            if (s.party) s.next();
            else s.go(s.shelf());
            return;
        }
        if (ui.button(c, "QUIT", Ui.HOME, x, 594, 430, 66, Ui.PINK)) {
            s.game = null;
            s.go(Shell.MENU);
        }
    }

    // ---------------------------------------------------------------- after a game

    private static final String[] TH = {"1st", "2nd", "3rd", "4th"};

    /** A round column with a lit top on which a player stands. */
    private static void column(Canvas c, float x, float w, float floor, float h, int col) {
        float ry = w * 0.2f;
        glow(c, x, floor + ry, w * 0.9f, 0x66080418);
        oval(c, x, floor, w / 2 + 5, ry + 5, edge(col));
        box(c, x - w / 2 - 5, floor - h, x + w / 2 + 5, floor, 0, edge(col));
        oval(c, x, floor, w / 2, ry, shade(col, 0.3f));
        gbox(c, x - w / 2, floor - h, x + w / 2, floor, 0, col, shade(col, 0.3f));
        rect(c, x - w * 0.4f, floor - h, x - w * 0.27f, floor + ry * 0.55f, 0x33FFFFFF);
        rect(c, x + w * 0.3f, floor - h, x + w * 0.41f, floor + ry * 0.68f, 0x1E100820);
        rect(c, x + w * 0.41f, floor - h, x + w / 2, floor + ry * 0.25f, 0x34100820);
        oval(c, x, floor - h, w / 2 + 5, ry + 5, edge(col));
        oval(c, x, floor - h, w / 2, ry, light(col, 0.35f));
        oval(c, x, floor - h, w * 0.36f, ry * 0.68f, light(col, 0.55f));
    }

    private void result(Canvas c) {
        float W = s.W;
        if (s.game != null) {
            if (s.big()) s.game.draw(c);
            s.game.backdrop(c);
            rect(c, -20, -20, W + 20, H + 20, 0xB0301A60);
        } else scene(c, home());
        rays(c, W / 2, 330, W * 0.7f, time * 7, 0x16FFFFFF);
        int n = s.seats();
        float x0 = W / 2, gap = Math.min(250, (W - 240) / n), floor = 520, k = Math.min(1, Math.max(0, s.at - 0.5f) / 0.7f);
        Ui.ribbon(c, Games.NAME[s.gameId], x0, 48, 38, Ui.kindColour(Games.KIND[s.gameId]), W - 160);
        if (s.party) text(c, Tr.f("after round # of #", s.round + 1, s.list.length), x0, 104, 24, CREAM);
        else if (s.big() && s.game != null) {
            String sum = ((BigGame) s.game).summary();
            if (s.newRecord) sum = sum.length() == 0 ? Tr.t("NEW RECORD!") : sum + "   " + Tr.t("NEW RECORD!");
            otext(c, sum, x0, 106, fit(sum, 28, W - 120), s.newRecord ? GOLD : CREAM);
        }
        int top = 1;
        for (int i = 0; i < n; i++) top = Math.max(top, s.total[i]);
        int[] order = {0, 3, 2, 1};
        for (int q = 0; q < n; q++) {
            int i = n == 4 ? order[q] : q, p = s.place[i];
            float x = x0 + (q - (n - 1) / 2f) * gap;
            float v = s.party ? s.before[i] + (s.total[i] - s.before[i]) * k : (n - p) * k, h = 40 + 180 * v / (s.party ? top : n);
            if (p == 0) glow(c, x, floor - h - 40, 190, alpha(GOLD, 0.55f + 0.2f * sin(time * 5)));
            column(c, x, gap * 0.66f, floor, h, COL[i]);
            String on = s.party ? String.valueOf(Math.round(v)) : TH[p];
            otext(c, on, x, floor - h * 0.36f + 6, h > 60 ? 42 : 28, WHITE);
            float hop = p == 0 ? Math.abs(sin(s.at * 6)) * 26 : 0, sq = p == 0 ? (1 - Math.abs(sin(s.at * 6))) * 0.08f : 0;
            shadow(c, x, floor - h + 2, 44 - hop * 0.6f);
            critter(c, i, x, floor - h - 44 - hop, 46, 0, 0, p == 0 ? HAPPY : p == n - 1 ? DIZZY : CALM, 1 + sq, 1 - sq, p == 0 ? sin(s.at * 6) * 7 : 0);
            if (p == 0) wear(c, 1, x + 58, floor - h - 96 - hop + sin(time * 4) * 5, 26);
            otext(c, TH[p], x, floor + 42, 36, p == 0 ? GOLD : WHITE);
            String t = s.game == null ? "" : s.game.scoreText(i);
            if (s.party && s.earned[i] > 0 && s.at > 0.3f) otext(c, "+" + s.earned[i], x + Math.max(gap * 0.3f, 70), floor - h - 96, 40, WHITE);
            if (s.game instanceof Lesson) {
                Lesson g = (Lesson) s.game;
                text(c, Tr.f("right: #, wrong: #", g.right[i], g.wrong[i]), x, floor + 72, fit(Tr.f("right: #, wrong: #", g.right[i], g.wrong[i]), 21, gap - 14), LIGHT[i]);
                for (int e = 0; e < 3; e++) star(c, x + (e - 1) * 30, floor + 95 - (e == 1 ? 3 : 0), 11, 0, e < g.stars(i) ? GOLD : 0x44FFFFFF);
            } else if (t.length() > 0) text(c, Tr.f("scored #", t), x, floor + 80, 23, LIGHT[i]);
        }
        if (s.at < 0.7f) return;
        // what it brought: coins on the right, experience on the left
        Progress pr = s.progress;
        float in = Math.min(1, (s.at - 0.7f) * 3), rx = W - 30, lx = 74;
        trophies.purse(c, rx, 164 - (1 - in) * 260, true);
        otext(c, "+" + pr.lastCoins, rx - 60, 212 - (1 - in) * 260, 30, GOLD);
        circ(c, lx, 176 - (1 - in) * 260, 40, INK);
        gcirc(c, lx, 176 - (1 - in) * 260, 36, 0xFFB98CFF, 0xFF6A3FD8);
        arc(c, lx, 176 - (1 - in) * 260, 36, -90, 360 * pr.along(), 7, GOLD);
        text(c, String.valueOf(pr.level()), lx, 176 - (1 - in) * 260, 32, WHITE);
        otext(c, Tr.f("+# XP", pr.lastXp), lx, 236 - (1 - in) * 260, 22, 0xFFE6D9FF);
        int slips = s.lesson() ? review.count() : 0;
        if (s.party) {
            boolean last = s.round + 1 >= s.list.length;
            if (ui.button(c, last ? "THE PODIUM" : "NEXT GAME", last ? Ui.CROWN : Ui.PLAY, x0, 666, 360, 72, Ui.MINT)) s.next();
            else if (s.lesson() && slips > 0 && ui.button(c, Tr.f("MISTAKES: #", slips), Ui.BOOK, x0 + 196 + (W / 2 - 212) / 2, 666, Math.min(270, W / 2 - 212), 66, 0xFF4F8BE8)) s.go(Shell.REVIEW);
        } else {
            float bw = Math.min(270, W / 4 - 10);
            if (s.big()) {
                if (ui.button(c, "AGAIN", Ui.AGAIN, x0 - bw / 2 - 14, 666, bw, 70, Ui.MINT)) s.startBig(s.gameId);
                else if (ui.button(c, "BIG GAMES", Ui.SPARK, x0 + bw / 2 + 14, 666, bw, 70, Ui.VIOLET)) s.go(Shell.ARENA);
                return;
            }
            if (s.lesson()) {
                // the button for the mistakes only comes when there are some
                int m = slips > 0 ? 4 : 3;
                float gp = 16, step;
                bw = Math.min(270, (W - 24) / m - gp);
                step = bw + gp;
                float bx = x0 - (m - 1) / 2f * step;
                if (ui.button(c, "AGAIN", Ui.AGAIN, bx, 666, bw, 70, Ui.MINT)) s.startSingle(s.gameId);
                else if (slips > 0 && ui.button(c, Tr.f("MISTAKES: #", slips), Ui.BOOK, bx + step, 666, bw, 70, 0xFF4F8BE8)) s.go(Shell.REVIEW);
                else if (ui.button(c, "NEXT GAME", Ui.PLAY, bx + step * (m - 2), 666, bw, 70, Ui.AMBER)) s.startSingle(s.nextLesson());
                else if (ui.button(c, "SCHOOL", Ui.PENCIL, bx + step * (m - 1), 666, bw, 70, 0xFF2FB8A0)) s.go(Shell.SCHOOL);
                return;
            }
            if (ui.button(c, "AGAIN", Ui.AGAIN, x0 - bw - 22, 666, bw, 70, Ui.MINT)) s.startSingle(s.gameId);
            else if (ui.button(c, "RANDOM", Ui.DICE, x0, 666, bw, 70, Ui.AMBER)) s.startSingle(s.rnd.nextInt(Games.COUNT));
            else if (ui.button(c, "ALL GAMES", Ui.GRID, x0 + bw + 22, 666, bw, 70, Ui.BLUE)) s.go(Shell.GRID);
        }
    }

    private int most(int[] v, boolean least) {
        int b = 0;
        for (int i = 1; i < s.seats(); i++) if (least ? v[i] < v[b] : v[i] > v[b]) b = i;
        return b;
    }

    private void podium(Canvas c) {
        float W = s.W;
        scene(c, Scene.STAGE);
        rays(c, W / 2, 300, W * 0.7f, time * 9, 0x1CFFFFFF);
        for (int k = 0; k < 3; k++) glow(c, W * (0.25f + k * 0.25f) + sin(time + k * 2) * 90, 330, 230, alpha(Look.PAINT[k * 2 + 1], 0.35f));
        int n = s.seats();
        int[] rank = new int[n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (s.total[j] > s.total[i] || s.total[j] == s.total[i] && s.wins[j] > s.wins[i]) rank[i]++;
        float x0 = W / 2, floor = 512, gap = Math.min(250, (W - 160) / n);
        int best = 0;
        for (int i = 0; i < n; i++) if (rank[i] == 0) best = i;
        String t = Tr.f("# WINS!", NAME[best]);
        title(c, t, x0, 66, Math.min(66, 66 * (W - 160) / titleWidth(t, 66)), COL[best]);
        int[] slot = {1, 0, 2, 3};
        int next = 0;
        for (int r = 0; r < n; r++) for (int i = 0; i < n; i++) if (rank[i] == r) {
            float x = x0 + (slot[next] - 1) * gap - (n == 4 ? gap / 2 : n == 2 ? -gap / 2 : 0), in = Math.min(1, Math.max(0, s.at - (n - next) * 0.35f) * 3);
            float h = (236 - r * 52) * in;
            next++;
            if (r == 0) glow(c, x, floor - h - 60, 240, alpha(GOLD, 0.6f + 0.2f * sin(time * 5)));
            column(c, x, gap * 0.8f, floor, h, COL[i]);
            if (h > 50) {
                otext(c, String.valueOf(r + 1), x, floor - h * 0.5f + 12, Math.min(66, h * 0.4f), WHITE);
                String pts = Tr.f("# pts", s.total[i]);
                otext(c, pts, x, floor - 4, fit(pts, 26, gap * 0.7f), WHITE);
            }
            float hop = r == 0 ? Math.abs(sin(s.at * 6)) * 30 : r == 1 ? Math.abs(sin(s.at * 5 + 1)) * 8 : 0;
            shadow(c, x, floor - h + 2, 50 - hop * 0.6f);
            critter(c, i, x, floor - h - 48 - hop, 52, 0, 0, r == 0 ? HAPPY : r == n - 1 ? SLEEPY : CALM, 1, 1, r == 0 ? sin(s.at * 6) * 8 : 0);
            if (r == 0) for (int q = 0; q < 3; q++) star(c, x + cos(time * 2 + q * 2.1f) * 84, floor - h - 70 - hop + sin(time * 2 + q * 2.1f) * 34, 16, time * 2, GOLD);
        }
        String[] a = {Tr.f("#: BUTTON MASHER (# touches)", NAME[most(s.tapsAll, false)], s.tapsAll[most(s.tapsAll, false)]),
                Tr.f("#: ZEN MASTER (# touches)", NAME[most(s.tapsAll, true)], s.tapsAll[most(s.tapsAll, true)]),
                Tr.f("#: BRAVEST LOSER (last # times)", NAME[most(s.lasts, false)], s.lasts[most(s.lasts, false)])};
        int k = (int) (s.at / 2.6f) % 3;
        Ui.ribbon(c, a[k], x0, 582, 25, 0xFF6A4FD0, W - 140);
        if (s.at < 1.4f) return;
        if (ui.button(c, "REMATCH", Ui.AGAIN, x0 - 180, 662, 320, 78, Ui.MINT)) s.startParty();
        else if (ui.button(c, "MENU", Ui.HOME, x0 + 180, 662, 320, 78, Ui.BLUE)) s.go(Shell.MENU);
    }
}
