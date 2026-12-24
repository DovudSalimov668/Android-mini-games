package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;
import static com.elbowroom.game.MiniGame.sin;

import android.graphics.Canvas;

/** Tasks of the day, trophies and statistics; the purse, and the news that drop in from above. */
final class Trophies {
    private final Shell s;
    private final Ui ui;
    int tab;
    private float scroll, speed;
    private String[] now;
    private float left;

    Trophies(Shell shell) {
        s = shell;
        ui = shell.ui;
    }

    void drag(float dy) {
        scroll -= dy;
        speed = speed * 0.6f - dy * 60 * 0.4f;
    }

    void step(float dt) {
        scroll += speed * dt;
        speed *= (float) Math.exp(-4 * dt);
        // News wait until a game is over.
        if (now == null && !s.progress.news.isEmpty() && s.screen != Shell.PLAY && s.at > 0.8f) {
            now = s.progress.news.poll();
            left = 2.7f;
            Sfx.play(Sfx.LEVELUP);
        }
        if (now != null && (left -= dt) <= 0) now = null;
    }

    void news(Canvas c) {
        if (now == null) return;
        float k = clamp((2.7f - left) * 4, 0, 1) * clamp(left * 4, 0, 1), y = -60 + 118 * (1 - (1 - k) * (1 - k)), w = Math.min(560, s.W * 0.6f), x = s.W / 2;
        glow(c, x, y, w * 0.6f, 0x88FFD23F);
        obox(c, x - w / 2, y - 42, x + w / 2, y + 42, 26, 0xFF5A3AA8);
        frame(c, x - w / 2 + 5, y - 37, x + w / 2 - 5, y + 37, 21, 3, GOLD);
        star(c, x - w / 2 + 48, y, 25, time * 2, GOLD);
        String t = now[0].indexOf('#') >= 0 ? Tr.f(now[0], now[1]) : now[0];
        boolean two = now[0].indexOf('#') < 0;
        text(c, t, x - 6, y - (two ? 14 : 0), fit(t, 25, w - 210), 0xFFFFE9A8);
        if (two) text(c, now[1], x - 6, y + 16, fit(now[1], 19, w - 210), WHITE);
        coin(c, x + w / 2 - 92, y, 15);
        text(c, "+" + now[2], x + w / 2 - 48, y, fit("+" + now[2], 24, 58), GOLD);
    }

    static void coin(Canvas c, float x, float y, float r) {
        circ(c, x, y, r + 2.5f, INK);
        gcirc(c, x, y, r, 0xFFFFE27A, 0xFFF2A51E);
        ring(c, x, y, r * 0.68f, r * 0.14f, 0xFFD98A12);
        star(c, x, y, r * 0.42f, 0, 0xFFFFF6C8);
    }

    /** Coins that can be spent. */
    void purse(Canvas c, float x, float y, boolean left0) {
        String t = String.valueOf(s.progress.coins);
        float w = 62 + width(t, 22);
        float l = left0 ? x - w : x;
        obox(c, l, y - 21, l + w, y + 21, 20, 0xFF4A2F8F);
        coin(c, l + 23, y, 13);
        text(c, t, l + 44 + (w - 56) / 2, y, 22, 0xFFFFE9A8);
    }

    /** Level, coins and crowns in the corner of the menu; a tap opens the trophies. */
    boolean badge(Canvas c, float l, float t) {
        Progress p = s.progress;
        float w = 172;
        obox(c, l, t - 18, l + w, t + 74, 24, 0xFF4A2F8F);
        circ(c, l + 36, t + 28, 30, INK);
        gcirc(c, l + 36, t + 28, 26, 0xFFB98CFF, 0xFF6A3FD8);
        arc(c, l + 36, t + 28, 26, -90, 360 * p.along(), 6, GOLD);
        text(c, String.valueOf(p.level()), l + 36, t + 28, 25, WHITE);
        coin(c, l + 84, t + 9, 12);
        text(c, String.valueOf(p.coins), l + 132, t + 9, fit(String.valueOf(p.coins), 22, 68), 0xFFFFE9A8);
        wear(c, 1, l + 84, t + 57, 16);
        text(c, s.crowns() + "/" + Games.COUNT, l + 132, t + 47, 19, 0xFFE6D9FF);
        boolean fresh = false;
        for (int k = 0; k < 3; k++) fresh |= p.done[k] < p.goal(k);
        if (fresh) {
            float q = 1 + sin(time * 5) * 0.12f;
            circ(c, l + w - 4, t - 12, 14 * q, INK);
            circ(c, l + w - 4, t - 12, 11 * q, 0xFFFF4F6D);
            text(c, "!", l + w - 4, t - 12, 18, WHITE);
        }
        return ui.tap(l + w / 2, t + 28, w, 96, Sfx.OPEN);
    }

    void draw(Canvas c) {
        float W = s.W, H = 720;
        Progress p = s.progress;
        bg(c, W, H, 0xFF4A2F9A, 0xFF1C1140);
        rays(c, W / 2, 330, W * 0.8f, time * 3, 0x12FFFFFF);
        float top = 190;
        if (tab == 0) tasks(c, W, p);
        else if (tab == 1) shelf(c, W, p, top);
        else numbers(c, W, p, top);
        gbox(c, -80, -80, W + 80, 162, 0, 0xFF3B2470, 0xFF2A1854);
        rect(c, -80, 162, W + 80, 167, 0xFF1D1138);
        // level bar
        float bl = 330, br = W - 230;
        circ(c, bl - 26, 48, 34, INK);
        gcirc(c, bl - 26, 48, 30, 0xFFB98CFF, 0xFF6A3FD8);
        box(c, bl, 32, br, 64, 14, INK);
        if (p.along() > 0.01f) gbox(c, bl + 5, 37, bl + 5 + (br - bl - 10) * p.along(), 59, 10, 0xFFFFE27A, 0xFFFFA22E);
        text(c, String.valueOf(p.level()), bl - 26, 48, 29, WHITE);
        String xp = p.xp - Progress.need(p.level() - 1) + " / " + (Progress.need(p.level()) - Progress.need(p.level() - 1));
        text(c, xp, (bl + br) / 2, 48, 19, WHITE);
        text(c, "LEVEL", 186, 48, fit("LEVEL", 24, 150), 0xFFE6D9FF);
        purse(c, W - 30, 48, true);
        int was = tab;
        tab = ui.tabs(c, new String[]{"DAILY TASKS", Tr.f("TROPHIES # / #", p.trophyCount(), Progress.TROPHY.length), "NUMBERS"}, tab, 110, 122, W - 150, 50);
        if (was != tab) scroll = speed = 0;
        if (ui.round(c, Ui.BACK, 54, 50, 32, Ui.GREY)) s.go(Shell.MENU);
    }

    private void tasks(Canvas c, float W, Progress p) {
        float w = Math.min(900, W - 80), x = W / 2;
        for (int k = 0; k < 3; k++) {
            float y = 262 + k * 134;
            boolean ok = p.done[k] >= p.goal(k);
            obox(c, x - w / 2, y - 54, x + w / 2, y + 54, 26, ok ? 0xFF2F8A5A : 0xFF5A3FA8);
            circ(c, x - w / 2 + 58, y, 34, INK);
            circ(c, x - w / 2 + 58, y, 30, ok ? 0xFF7CF29A : 0xFF7F63D8);
            if (ok) {
                line(c, x - w / 2 + 44, y + 1, x - w / 2 + 55, y + 12, 8, WHITE);
                line(c, x - w / 2 + 55, y + 12, x - w / 2 + 74, y - 12, 8, WHITE);
            } else star(c, x - w / 2 + 58, y, 18, time + k, GOLD);
            String t = p.task(k);
            text(c, t, x, y - 20, fit(t, 27, w - 330), WHITE);
            float l = x - w / 2 + 120, r = x + w / 2 - 170;
            box(c, l, y + 10, r, y + 34, 11, INK);
            float q = p.done[k] / (float) p.goal(k);
            if (q > 0) gbox(c, l + 4, y + 14, l + 4 + (r - l - 8) * q, y + 30, 8, 0xFFBFFFD0, 0xFF4FD98F);
            text(c, p.done[k] + " / " + p.goal(k), (l + r) / 2, y + 22, 17, WHITE);
            coin(c, x + w / 2 - 118, y, 21);
            text(c, "+" + p.reward(k), x + w / 2 - 54, y, 30, GOLD);
        }
        text(c, "Three new tasks every day.", x, 640, 22, 0xFFBBA6E8);
    }

    private void shelf(Canvas c, float W, Progress p, float top) {
        int cols = W > 1300 ? 3 : 2, m = Progress.TROPHY.length;
        float gap = 16, w = (W - 60 - gap * (cols - 1)) / cols, h = 106;
        scroll = clamp(scroll, 0, Math.max(0, (m + cols - 1) / cols * (h + gap) - (720 - top) + 20));
        for (int k = 0; k < m; k++) {
            float l = 30 + k % cols * (w + gap), t = top + k / cols * (h + gap) - scroll;
            if (t > 720 || t + h < 150) continue;
            Object[] q = Progress.TROPHY[k];
            boolean ok = p.has(k);
            int have = Math.min(p.stat[(Integer) q[2]], (Integer) q[3]), want = (Integer) q[3];
            obox(c, l, t, l + w, t + h, 20, ok ? 0xFF7A52D8 : 0xFF3A2A62);
            cup(c, l + 50, t + 50, 25, ok);
            text(c, (String) q[0], l + 86 + (w - 96) / 2, t + 24, fit((String) q[0], 21, w - 108), ok ? 0xFFFFE9A8 : 0xFFCDB9F5);
            text(c, (String) q[1], l + 86 + (w - 96) / 2, t + 50, fit((String) q[1], 17, w - 108), ok ? WHITE : 0xFFA894D8);
            float bl = l + 92, br = l + w - 96;
            if (ok) text(c, "DONE!", (bl + br) / 2, t + 81, 18, 0xFF7CF29A);
            else {
                box(c, bl, t + 71, br, t + 91, 9, INK);
                if (have > 0) gbox(c, bl + 3, t + 74, bl + 3 + (br - bl - 6) * have / want, t + 88, 7, 0xFFFFE27A, 0xFFFFA22E);
                text(c, have + " / " + want, (bl + br) / 2, t + 81, 14, WHITE);
            }
            coin(c, l + w - 72, t + 81, 11);
            text(c, String.valueOf(q[4]), l + w - 36, t + 81, 18, GOLD);
        }
    }

    static void cup(Canvas c, float x, float y, float r, boolean gold) {
        int col = gold ? GOLD : 0xFF6A5A96;
        for (int e = -1; e <= 1; e += 2) arc(c, x + e * r * 0.72f, y - r * 0.38f, r * 0.42f, 0, 360, r * 0.18f, shade(col, 0.15f));
        obox(c, x - r * 0.62f, y + r * 0.78f, x + r * 0.62f, y + r * 1.12f, r * 0.12f, shade(col, 0.2f));
        obox(c, x - r * 0.16f, y + r * 0.2f, x + r * 0.16f, y + r * 0.8f, 2, shade(col, 0.1f));
        float[] p = {x - r * 0.8f, y - r, x + r * 0.8f, y - r, x + r * 0.6f, y, x + r * 0.2f, y + r * 0.42f, x - r * 0.2f, y + r * 0.42f, x - r * 0.6f, y};
        opoly(c, col, r * 0.2f, p, 6);
        star(c, x, y - r * 0.4f, r * 0.34f, 0, gold ? WHITE : 0xFF8A78B8);
    }

    private void numbers(Canvas c, float W, Progress p, float top) {
        int m = Progress.STATS, rows = (m + 1) / 2;
        float w = (W - 80) / 2, h = 50;
        scroll = clamp(scroll, 0, Math.max(0, rows * h - (720 - top) + 24));
        for (int k = 0; k < m; k++) {
            float l = 30 + k / rows * (w + 20), y = top + 22 + k % rows * h - scroll;
            if (y > 740 || y < 150) continue;
            box(c, l, y - 21, l + w, y + 21, 13, k % rows % 2 == 0 ? 0x44FFFFFF : 0x26FFFFFF);
            text(c, Progress.STAT[k], l + 16 + (w - 150) / 2, y, fit(Progress.STAT[k], 20, w - 160), 0xFFE6D9FF);
            text(c, String.valueOf(p.stat[k]), l + w - 66, y, 24, GOLD);
        }
    }
}
