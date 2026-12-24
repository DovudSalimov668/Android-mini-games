package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;

import android.graphics.Canvas;

/** School diary: for every player and every topic the answers so far and a mark for the latest ones. */
final class Diary {
    private static final int N = Games.END - Games.LEARN;
    private static final float TOP = 200, ROW = 62;
    private final Shell s;
    private final Ui ui;
    /** All answers, right and wrong. */
    final int[][] right = new int[4][N], wrong = new int[4][N];
    /** Share of right answers lately, 1..1000; 0 means that the topic has not been tried. */
    final int[][] lately = new int[4][N];
    int who, page;
    private float scroll, speed;

    Diary(Shell shell) {
        s = shell;
        ui = shell.ui;
        for (int i = 0; i < 4; i++) for (int k = 0; k < N; k++) {
            int v = s.host.get("dia" + i + "_" + k, 0);
            right[i][k] = v >>> 16;
            wrong[i][k] = v & 0xFFFF;
            lately[i][k] = s.host.get("mark" + i + "_" + k, 0);
        }
    }

    /** Player i has finished a lesson. Newer answers weigh more, so that practice shows. */
    void note(int i, int id, int good, int bad) {
        int k = id - Games.LEARN, all = good + bad;
        if (all == 0) return;
        right[i][k] = Math.min(32767, right[i][k] + good);
        wrong[i][k] = Math.min(65535, wrong[i][k] + bad);
        float now = 1000f * good / all, weight = lately[i][k] == 0 ? 1 : 0.6f * Math.min(1, all / 8f);
        lately[i][k] = Math.max(1, Math.round(lately[i][k] + (now - lately[i][k]) * weight));
        s.host.put("dia" + i + "_" + k, right[i][k] << 16 | wrong[i][k]);
        s.host.put("mark" + i + "_" + k, lately[i][k]);
    }

    /** A school mark, 5 is the best; 0 without answers. */
    int mark(int i, int k) {
        int v = lately[i][k];
        return v == 0 ? 0 : v >= 900 ? 5 : v >= 750 ? 4 : v >= 500 ? 3 : 2;
    }

    /** Five topics of a page that need practice most: weak ones, then new ones, then those known best. */
    int[] weak(int i, int page) {
        int[] a = Games.page(page).clone();
        float[] v = new float[a.length];
        for (int q = 0; q < a.length; q++) {
            int m = lately[i][a[q] - Games.LEARN];
            v[q] = (m == 0 ? 950 : m >= 900 ? 1000 + m : m) + s.rnd.nextFloat() * 40;
        }
        for (int q = 1; q < a.length; q++) for (int z = q; z > 0 && v[z] < v[z - 1]; z--) {
            float f = v[z];
            v[z] = v[z - 1];
            v[z - 1] = f;
            int d = a[z];
            a[z] = a[z - 1];
            a[z - 1] = d;
        }
        return java.util.Arrays.copyOf(a, 5);
    }

    void drag(float dy) {
        scroll -= dy;
        speed = speed * 0.6f - dy * 60 * 0.4f;
    }

    void step(float dt) {
        scroll += speed * dt;
        speed *= (float) Math.exp(-4 * dt);
    }

    static final int[] TINT = {0xFF6A7A9A, 0, 0xFFFF7A6A, 0xFFFFB02E, 0xFF5FB4FF, 0xFF4FD07A};

    void draw(Canvas c) {
        float W = s.W, H = 720;
        who = Math.min(who, s.humans - 1);
        bg(c, W, H, 0xFF3F5FA8, 0xFF1C2A5A);
        // squared paper
        for (int k = 0; k * 48 < W; k++) line(c, k * 48, 0, k * 48, H, 1.5f, 0x14FFFFFF);
        for (int k = 0; k * 48 < H; k++) line(c, 0, k * 48, W, k * 48, 1.5f, 0x14FFFFFF);
        if (rows(c, W, H)) return;
        gbox(c, -80, -80, W + 80, TOP - 6, 0, 0xFF3B2470, 0xFF262A5E);
        rect(c, -80, TOP - 6, W + 80, TOP - 1, 0xFF1D1138);
        if (ui.round(c, Ui.BACK, 50, 46, 30, Ui.GREY)) {
            s.go(Shell.SCHOOL);
            return;
        }
        Ui.icon(c, Ui.BOOK, 116, 46, 20, GOLD);
        float tw = Math.min(240, W * 0.2f), ts = fit("DIARY", 34, tw - 50);
        text(c, "DIARY", 148 + width("DIARY", ts) / 2, 46, ts, 0xFFFFE9A8);
        float tl = 120 + tw, pw = W - 30 - tl;
        int was = who * 4 + page;
        if (s.humans > 1) {
            String[] nm = new String[s.humans];
            for (int i = 0; i < nm.length; i++) nm[i] = NAME[i];
            who = ui.tabs(c, nm, who, tl, 46, pw * 0.47f, 50);
        } else text(c, NAME[0], tl + pw * 0.24f, 46, fit(NAME[0], 28, pw * 0.45f), light(COL[0], 0.5f));
        int tab = ui.tabs(c, new String[]{"MATHS", "RUSSIAN", "ENGLISH WORDS"}, page == 3 ? 2 : page, tl + pw * 0.5f, 46, pw * 0.5f, 50);
        page = tab == 2 ? 3 : tab;
        if (was != who * 4 + page) {
            scroll = speed = 0;
            s.at = 0.3f;
        }
        int good = 0, all = 0, sum = 0, n = 0;
        for (int id : Games.page(page)) {
            int k = id - Games.LEARN, m = mark(who, k);
            good += right[who][k];
            all += right[who][k] + wrong[who][k];
            sum += m;
            if (m > 0) n++;
        }
        critter(c, who, 56, 136, 30, 0, 0, HAPPY);
        float bw = Math.min(430, W * 0.33f), l = 104, r = W - 34 - bw, m = (l + r) / 2;
        String one = n == 0 ? "No marks yet. Play a lesson!" : Tr.f("Right answers: # of #", good, all), two = n == 0 ? "" : Tr.f("Average mark: #", (sum * 10 + n / 2) / n / 10 + (Tr.ru ? "," : ".") + (sum * 10 + n / 2) / n % 10);
        text(c, one, m, n == 0 ? 138 : 122, fit(one, 25, r - l), WHITE);
        text(c, two, m, 156, fit(two, 23, r - l), 0xFFFFE9A8);
        if (ui.button(c, "TRAIN WEAK TOPICS", Ui.FLAG, W - 22 - bw / 2, 136, bw, 66, 0xFFFF8A3A)) s.drill(who, page);
    }

    /** All topics of the subject. True when one of the games has been started. */
    private boolean rows(Canvas c, float W, float H) {
        int[] all = Games.page(page);
        int rows = (all.length + 1) / 2;
        float w = (W - 76) / 2, max = Math.max(0, rows * ROW + 24 - (H - TOP));
        scroll = clamp(scroll, 0, max);
        for (int q = 0; q < all.length; q++) {
            int id = all[q], k = id - Games.LEARN, m = mark(who, k), a = right[who][k] + wrong[who][k];
            float in = clamp(s.at * 4 - q % rows * 0.06f, 0, 1), l = 30 + q / rows * (w + 16), y = TOP + 40 + q % rows * ROW - scroll + (1 - in) * (1 - in) * 60;
            if (y < TOP - 40 || y > H + 40) continue;
            box(c, l, y - 27, l + w, y + 27, 15, 0xFF1D1C40);
            gbox(c, l + 2, y - 25, l + w - 2, y + 23, 13, 0xFF5A62B8, 0xFF464C98);
            circ(c, l + 32, y - 1, 21, INK);
            circ(c, l + 32, y - 1, 18, TINT[m]);
            text(c, m == 0 ? "–" : String.valueOf(m), l + 32, y - 1, 25, WHITE);
            float bar = Math.min(150, w * 0.26f), br = l + w - 18, t = br - bar - 18 - (l + 64);
            String name = Tr.t(Games.TOPIC[k]), game = Tr.t(Games.NAME[id]);
            float s1 = fit(name, 21, t), s2 = fit(game, 15, t);
            text(c, name, l + 64 + width(name, s1) / 2, y - 9, s1, WHITE);
            text(c, game, l + 64 + width(game, s2) / 2, y + 12, s2, 0xFFB9C0F0);
            if (a > 0) {
                box(c, br - bar, y + 3, br, y + 16, 6, 0xFF24264F);
                if (right[who][k] > 0) box(c, br - bar + 2, y + 5, br - bar + 2 + (bar - 4) * right[who][k] / a, y + 14, 5, TINT[m]);
                String n = Tr.f("# of #", right[who][k], a);
                text(c, n, br - bar / 2, y - 10, fit(n, 17, bar), 0xFFE6E9FF);
            } else text(c, "new", br - bar / 2, y, 17, 0xFF9AA2DC);
            if (ui.clickY > TOP && ui.tap(l + w / 2, y, w, ROW - 6, Sfx.OPEN)) {
                s.third = false;
                s.startSingle(id);
                return true;
            }
        }
        if (max > 0) box(c, W - 12, TOP + 12 + (H - TOP - 110) * scroll / max, W - 5, TOP + 92 + (H - TOP - 110) * scroll / max, 4, 0xAAFFFFFF);
        return false;
    }
}
