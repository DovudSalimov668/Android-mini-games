package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

/** Buttons, sliders, tabs and icons for the screens around the games, and the fingers that press them. */
final class Ui {
    static final int PLAY = 0, GEAR = 1, HANGER = 2, GRID = 3, DICE = 4, PENCIL = 5, BACK = 6, LOCK = 7, CROWN = 8, NOTE = 9, SPEAKER = 10, GLOBE = 11, BUZZ = 12, PEOPLE = 13,
            ROBOT = 14, PLUS = 15, NEXT = 16, INFO = 17, PAUSE = 18, AGAIN = 19, HOME = 20, TABLE = 21, FLAG = 22, SPARK = 23, THUMB = 24, STICK = 25, PANEL = 26, TURNS = 27, BOOK = 28, CLOCK = 29, BOARD = 30, UNDO = 31, BRUSH = 32;

    static final int PINK = 0xFFFF6F8A, MINT = 0xFF4FD98F, BLUE = 0xFF5FB4FF, VIOLET = 0xFF9A7BFF, AMBER = 0xFFFFB93C, GREY = 0xFFB9A9DC;

    // ---------------------------------------------------------------- fingers

    static final int P = 16;
    final float[] x0 = new float[P], y0 = new float[P], qx = new float[P], qy = new float[P];
    final boolean[] live = new boolean[P];
    boolean clicked, dragged;
    float clickX, clickY;

    boolean hit(float x, float y, float w, float h) {
        return clicked && Math.abs(clickX - x) < w / 2 && Math.abs(clickY - y) < h / 2;
    }

    /** True once when the area was tapped; the tap is then used up. */
    boolean tap(float x, float y, float w, float h, int sound) {
        if (!hit(x, y, w, h)) return false;
        clicked = false;
        if (sound >= 0) Sfx.play(sound);
        return true;
    }

    private boolean over(float x, float y, float w, float h) {
        for (int i = 0; i < P; i++) if (live[i] && !dragged && Math.abs(qx[i] - x) < w / 2 && Math.abs(qy[i] - y) < h / 2) return true;
        return false;
    }

    // ---------------------------------------------------------------- widgets

    /** A thick key that goes down when pressed. */
    static void key(Canvas c, float x, float y, float w, float h, float rad, int col, float down) {
        float lip = Math.min(13, h * 0.15f), d = lip * down;
        glow(c, x - w * 0.24f, y + h * 0.5f + lip, w * 0.42f, 0x40100820);
        glow(c, x + w * 0.24f, y + h * 0.5f + lip, w * 0.42f, 0x40100820);
        box(c, x - w / 2 - 4, y - h / 2 - 4 + d, x + w / 2 + 4, y + h / 2 + lip + 4, rad + 4, edge(col));
        gbox(c, x - w / 2, y + h / 2 - rad, x + w / 2, y + h / 2 + lip, rad, shade(col, 0.3f), shade(col, 0.42f));
        gbox(c, x - w / 2, y - h / 2 + d, x + w / 2, y + h / 2 + d, rad, light(col, 0.3f - down * 0.2f), col);
        gbox(c, x - w / 2 + 7, y - h / 2 + 5 + d, x + w / 2 - 7, y - h / 2 + 5 + h * 0.34f + d, Math.min(rad, h * 0.17f), 0x77FFFFFF, 0x10FFFFFF);
    }

    boolean button(Canvas c, String s, float x, float y, float w, float h, int col) {
        return button(c, s, -1, x, y, w, h, col);
    }

    boolean button(Canvas c, String s, int icon, float x, float y, float w, float h, int col) {
        float down = over(x, y, w, h) ? 1 : 0, r = Math.min(26, h * 0.36f), d = down * Math.min(13, h * 0.15f);
        key(c, x, y, w, h, r, col, down);
        float is = icon < 0 ? 0 : h * 0.5f, size = fit(s, h * 0.44f, w - 34 - (icon < 0 ? 0 : is + 12)), tw = width(s, size);
        float left = x - (tw + (icon < 0 ? 0 : is + 12)) / 2;
        if (icon >= 0) {
            icon(c, icon, left + is / 2, y + d + 2, is * 0.52f, shade(col, 0.55f));
            icon(c, icon, left + is / 2, y + d, is * 0.52f, WHITE);
        }
        float tx = left + (icon < 0 ? 0 : is + 12) + tw / 2;
        text(c, s, tx, y + d + size * 0.07f, size, shade(col, 0.55f));
        text(c, s, tx, y + d, size, WHITE);
        return tap(x, y, w + 8, h + 14, Sfx.UI);
    }

    /** A round icon button. */
    boolean round(Canvas c, int icon, float x, float y, float r, int col) {
        float down = over(x, y, r * 2, r * 2) ? 1 : 0, d = down * r * 0.18f;
        key(c, x, y, r * 2, r * 1.86f, r * 0.78f, col, down);
        icon(c, icon, x, y + d + 2, r * 0.52f, shade(col, 0.55f));
        icon(c, icon, x, y + d, r * 0.52f, WHITE);
        return tap(x, y, r * 2.4f, r * 2.4f, Sfx.UI);
    }

    /** A row of choices with a label and an icon in front. Returns the index tapped, or the current one. */
    int choices(Canvas c, int icon, String label, String[] opt, int cur, float l, float y, float lw, float w) {
        icon(c, icon, l + 16, y, 14, 0xFFCDB9F5);
        float ls = fit(label, 23, lw - 48);
        text(c, label, l + 40 + width(label, ls) / 2, y, ls, CREAM);
        return tabs(c, opt, cur, l + lw, y, w, 50);
    }

    int tabs(Canvas c, String[] opt, int cur, float x, float y, float w, float h) {
        float bw = w / opt.length;
        box(c, x - 3, y - h / 2 - 3, x + w + 3, y + h / 2 + 4, 19, 0xFF1D1138);
        gbox(c, x, y - h / 2, x + w, y + h / 2, 16, 0xFF2C1D52, 0xFF3D2B6B);
        for (int k = 0; k < opt.length; k++) {
            float bx = x + bw * (k + 0.5f);
            if (k == cur) {
                box(c, bx - bw / 2 + 3, y - h / 2 + 3, bx + bw / 2 - 3, y + h / 2 - 2, 13, shade(AMBER, 0.35f));
                gbox(c, bx - bw / 2 + 3, y - h / 2 + 3, bx + bw / 2 - 3, y + h / 2 - 6, 13, 0xFFFFE58A, AMBER);
            }
            text(c, opt[k], bx, y - 1, fit(opt[k], 24, bw - 14), k == cur ? INK : 0xFFCBB8E8);
            if (k != cur && tap(bx, y, bw, h + 10, Sfx.TICK)) cur = k;
        }
        return cur;
    }

    /** Volume slider with ten steps. */
    int slider(Canvas c, int icon, String label, int v, float l, float y, float lw, float w) {
        icon(c, icon, l + 16, y, 14, 0xFFCDB9F5);
        float ls = fit(label, 23, lw - 48), x = l + lw + 14;
        w -= 28;
        text(c, label, l + 40 + width(label, ls) / 2, y, ls, CREAM);
        for (int i = 0; i < P; i++) if (live[i] && Math.abs(y0[i] - y) < 32 && x0[i] > x - 24 && x0[i] < x + w + 24) {
            int q = Math.round(MiniGame.clamp((qx[i] - x) / w, 0, 1) * 10);
            if (q != v) {
                v = q;
                Sfx.play(Sfx.TICK);
            }
        }
        if (hit(x + w / 2, y, w + 48, 60)) {
            clicked = false;
            v = Math.round(MiniGame.clamp((clickX - x) / w, 0, 1) * 10);
            Sfx.play(Sfx.TICK);
        }
        box(c, x - 15, y - 12, x + w + 15, y + 13, 13, 0xFF1D1138);
        box(c, x - 12, y - 9, x + w + 12, y + 9, 9, 0xFF3D2B6B);
        float at = x + w * v / 10f;
        if (v > 0) gbox(c, x - 12, y - 9, at, y + 9, 9, 0xFFFFE58A, AMBER);
        for (int k = 0; k <= 10; k++) circ(c, x + w * k / 10f, y, 2.2f, 0x55FFFFFF);
        shadow(c, at, y + 14, 20);
        dot(c, at, y, 18, v == 0 ? GREY : WHITE);
        text(c, String.valueOf(v), at, y, 17, INK);
        return v;
    }

    /** A dark glass panel with a light rim. */
    static void panel(Canvas c, float l, float t, float r, float b) {
        glow(c, (l + r) / 2, b, (r - l) * 0.55f, 0x55080418);
        box(c, l - 5, t - 5, r + 5, b + 9, 33, 0xFF1D1138);
        gbox(c, l, t, r, b, 28, 0xF25B429C, 0xF23A2670);
        frame(c, l + 4, t + 4, r - 4, b - 4, 25, 3, 0x33FFFFFF);
    }

    static void ribbon(Canvas c, String s, float x, float y, float size, int col, float max) {
        size = fit(s, size, max - 60);
        float w = width(s, size) / 2 + 34, h = size * 0.82f;
        for (int k = -1; k <= 1; k += 2) {
            float[] p = {x + k * (w - 14), y - h + 10, x + k * (w + 34), y - h + 10, x + k * (w + 18), y + 5, x + k * (w + 34), y + h + 10, x + k * (w - 14), y + h + 10};
            opoly(c, shade(col, 0.25f), 7, p, 5);
        }
        obox(c, x - w, y - h, x + w, y + h, 10, col);
        gbox(c, x - w + 2, y - h + 2, x + w - 2, y + h - 2, 9, light(col, 0.2f), col);
        otext(c, s, x, y, size, WHITE);
    }

    // ---------------------------------------------------------------- icons

    /** Symbols in a square of half-size s. */
    static void icon(Canvas c, int k, float x, float y, float s, int col) {
        float w = s * 0.26f;
        switch (k) {
            case PLAY: poly(c, col, x - s * 0.6f, y - s * 0.85f, x + s * 0.9f, y, x - s * 0.6f, y + s * 0.85f); break;
            case NEXT:
                poly(c, col, x - s * 0.8f, y - s * 0.75f, x + s * 0.4f, y, x - s * 0.8f, y + s * 0.75f);
                line(c, x + s * 0.7f, y - s * 0.6f, x + s * 0.7f, y + s * 0.6f, w, col);
                break;
            case GEAR:
                for (int q = 0; q < 8; q++) line(c, x + cos(q) * s * 0.55f, y + sin(q) * s * 0.55f, x + cos(q) * s * 0.9f, y + sin(q) * s * 0.9f, s * 0.34f, col);
                ring(c, x, y, s * 0.5f, s * 0.42f, col);
                break;
            case HANGER:
                arc(c, x, y - s * 0.62f, s * 0.26f, 150, 250, w * 0.8f, col);
                line(c, x, y - s * 0.32f, x, y - s * 0.05f, w * 0.8f, col);
                line(c, x, y - s * 0.05f, x - s * 0.95f, y + s * 0.6f, w, col);
                line(c, x, y - s * 0.05f, x + s * 0.95f, y + s * 0.6f, w, col);
                line(c, x - s * 0.95f, y + s * 0.6f, x + s * 0.95f, y + s * 0.6f, w, col);
                break;
            case GRID:
                for (int q = 0; q < 4; q++) box(c, x - s * 0.88f + q % 2 * s * 0.98f, y - s * 0.88f + q / 2 * s * 0.98f, x - s * 0.1f + q % 2 * s * 0.98f, y - s * 0.1f + q / 2 * s * 0.98f, s * 0.2f, col);
                break;
            case DICE:
                frame(c, x - s * 0.8f, y - s * 0.8f, x + s * 0.8f, y + s * 0.8f, s * 0.3f, w, col);
                for (int q = -1; q <= 1; q++) circ(c, x + q * s * 0.38f, y + q * s * 0.38f, s * 0.15f, col);
                circ(c, x + s * 0.38f, y - s * 0.38f, s * 0.15f, col);
                circ(c, x - s * 0.38f, y + s * 0.38f, s * 0.15f, col);
                break;
            case PENCIL:
                line(c, x - s * 0.4f, y + s * 0.4f, x + s * 0.62f, y - s * 0.62f, s * 0.44f, col);
                poly(c, col, x - s * 0.9f, y + s * 0.9f, x - s * 0.72f, y + s * 0.3f, x - s * 0.3f, y + s * 0.72f);
                break;
            case BACK:
                line(c, x + s * 0.8f, y, x - s * 0.6f, y, w * 1.15f, col);
                line(c, x - s * 0.7f, y, x - s * 0.05f, y - s * 0.65f, w * 1.15f, col);
                line(c, x - s * 0.7f, y, x - s * 0.05f, y + s * 0.65f, w * 1.15f, col);
                break;
            case LOCK:
                arc(c, x, y - s * 0.2f, s * 0.42f, 180, 180, w, col);
                box(c, x - s * 0.7f, y - s * 0.2f, x + s * 0.7f, y + s * 0.85f, s * 0.2f, col);
                break;
            case CROWN:
                poly(c, col, x - s * 0.9f, y + s * 0.6f, x - s * 0.9f, y - s * 0.5f, x - s * 0.42f, y, x, y - s * 0.8f, x + s * 0.42f, y, x + s * 0.9f, y - s * 0.5f, x + s * 0.9f, y + s * 0.6f);
                break;
            case NOTE:
                line(c, x - s * 0.35f, y + s * 0.5f, x - s * 0.35f, y - s * 0.75f, w * 0.8f, col);
                line(c, x + s * 0.65f, y + s * 0.3f, x + s * 0.65f, y - s * 0.9f, w * 0.8f, col);
                line(c, x - s * 0.35f, y - s * 0.7f, x + s * 0.65f, y - s * 0.88f, w * 1.3f, col);
                oval(c, x - s * 0.6f, y + s * 0.55f, s * 0.34f, s * 0.26f, col);
                oval(c, x + s * 0.4f, y + s * 0.35f, s * 0.34f, s * 0.26f, col);
                break;
            case SPEAKER:
                poly(c, col, x - s * 0.9f, y - s * 0.3f, x - s * 0.5f, y - s * 0.3f, x, y - s * 0.75f, x, y + s * 0.75f, x - s * 0.5f, y + s * 0.3f, x - s * 0.9f, y + s * 0.3f);
                arc(c, x + s * 0.05f, y, s * 0.42f, -50, 100, w * 0.8f, col);
                arc(c, x + s * 0.05f, y, s * 0.8f, -50, 100, w * 0.8f, col);
                break;
            case GLOBE:
                ring(c, x, y, s * 0.82f, w * 0.8f, col);
                line(c, x - s * 0.8f, y, x + s * 0.8f, y, w * 0.7f, col);
                arc(c, x + s * 0.72f, y, s * 1.1f, 132, 96, w * 0.7f, col);
                arc(c, x - s * 0.72f, y, s * 1.1f, -48, 96, w * 0.7f, col);
                break;
            case BUZZ:
                frame(c, x - s * 0.42f, y - s * 0.85f, x + s * 0.42f, y + s * 0.85f, s * 0.2f, w * 0.8f, col);
                for (int q = -1; q <= 1; q += 2) {
                    arc(c, x + q * s * 0.3f, y, s * 0.5f, q > 0 ? -40 : 140, 80, w * 0.7f, col);
                    arc(c, x + q * s * 0.3f, y, s * 0.82f, q > 0 ? -34 : 146, 68, w * 0.7f, col);
                }
                break;
            case PEOPLE:
                for (int q = -1; q <= 1; q += 2) {
                    circ(c, x + q * s * 0.45f, y - s * 0.4f, s * 0.34f, col);
                    pie(c, x + q * s * 0.45f, y + s * 0.75f, s * 0.52f, 180, 180, col);
                }
                break;
            case ROBOT:
                box(c, x - s * 0.75f, y - s * 0.4f, x + s * 0.75f, y + s * 0.8f, s * 0.24f, col);
                line(c, x, y - s * 0.4f, x, y - s * 0.75f, w * 0.7f, col);
                circ(c, x, y - s * 0.82f, s * 0.17f, col);
                for (int q = -1; q <= 1; q += 2) circ(c, x + q * s * 0.32f, y + s * 0.12f, s * 0.17f, 0xFF2C1D52);
                break;
            case PLUS:
                line(c, x - s * 0.7f, y, x + s * 0.7f, y, w * 1.3f, col);
                line(c, x, y - s * 0.7f, x, y + s * 0.7f, w * 1.3f, col);
                break;
            case INFO:
                circ(c, x, y - s * 0.7f, s * 0.2f, col);
                line(c, x, y - s * 0.2f, x, y + s * 0.75f, w * 1.3f, col);
                break;
            case PAUSE:
                for (int q = -1; q <= 1; q += 2) box(c, x + q * s * 0.4f - s * 0.2f, y - s * 0.75f, x + q * s * 0.4f + s * 0.2f, y + s * 0.75f, s * 0.1f, col);
                break;
            case AGAIN:
                arc(c, x, y, s * 0.68f, -40, 285, w, col);
                arrow(c, x + s * 0.6f, y - s * 0.5f, s * 0.44f, 0.9f, col);
                break;
            case HOME:
                poly(c, col, x - s, y, x, y - s * 0.9f, x + s, y);
                box(c, x - s * 0.62f, y - s * 0.1f, x + s * 0.62f, y + s * 0.85f, s * 0.1f, col);
                break;
            case TABLE:
                oval(c, x, y, s * 0.55f, s * 0.42f, col);
                for (int q = 0; q < 4; q++) circ(c, x + (q % 2 == 0 ? -1 : 1) * s * 0.78f, y + (q < 2 ? -1 : 1) * s * 0.62f, s * 0.22f, col);
                break;
            case FLAG:
                line(c, x - s * 0.6f, y - s * 0.85f, x - s * 0.6f, y + s * 0.9f, w * 0.8f, col);
                poly(c, col, x - s * 0.5f, y - s * 0.8f, x + s * 0.85f, y - s * 0.4f, x - s * 0.5f, y + s * 0.1f);
                break;
            case SPARK: star(c, x, y, s, 0, col); break;
            case BOOK:
                line(c, x, y - s * 0.5f, x, y + s * 0.75f, w * 0.7f, col);
                for (int q = -1; q <= 1; q += 2) {
                    line(c, x, y - s * 0.5f, x + q * s * 0.9f, y - s * 0.75f, w * 0.7f, col);
                    line(c, x + q * s * 0.9f, y - s * 0.75f, x + q * s * 0.9f, y + s * 0.5f, w * 0.7f, col);
                    line(c, x + q * s * 0.9f, y + s * 0.5f, x, y + s * 0.75f, w * 0.7f, col);
                    for (int z = 0; z < 2; z++) line(c, x + q * s * 0.28f, y - s * (0.2f - z * 0.38f), x + q * s * 0.62f, y - s * (0.3f - z * 0.38f), w * 0.45f, col);
                }
                break;
            case CLOCK:
                ring(c, x, y, s * 0.8f, w * 0.8f, col);
                line(c, x, y, x, y - s * 0.5f, w * 0.7f, col);
                line(c, x, y, x + s * 0.36f, y + s * 0.16f, w * 0.7f, col);
                break;
            case BOARD:
                frame(c, x - s * 0.85f, y - s * 0.85f, x + s * 0.85f, y + s * 0.85f, s * 0.12f, w * 0.6f, col);
                for (int q = 0; q < 9; q++) if (q % 2 == 0) rect(c, x + (q % 3 - 1.5f) * s * 0.52f, y + (q / 3 - 1.5f) * s * 0.52f, x + (q % 3 - 0.5f) * s * 0.52f, y + (q / 3 - 0.5f) * s * 0.52f, col);
                break;
            case UNDO:
                arc(c, x + s * 0.1f, y + s * 0.15f, s * 0.6f, 180, 230, w, col);
                poly(c, col, x - s * 0.95f, y + s * 0.02f, x - s * 0.02f, y + s * 0.02f, x - s * 0.5f, y + s * 0.62f);
                break;
            case BRUSH:
                line(c, x + s * 0.75f, y - s * 0.75f, x - s * 0.05f, y + s * 0.05f, w * 1.3f, col);
                circ(c, x - s * 0.36f, y + s * 0.38f, s * 0.34f, col);
                poly(c, col, x - s * 0.62f, y + s * 0.2f, x - s * 0.9f, y + s * 0.88f, x - s * 0.2f, y + s * 0.66f);
                break;
            case THUMB:
                circ(c, x, y + s * 0.1f, s * 0.42f, col);
                ring(c, x, y + s * 0.1f, s * 0.78f, w * 0.7f, col);
                break;
            case STICK:
                for (int q = 0; q < 4; q++) arrow(c, x + cos(q * 2) * s * 0.66f, y + sin(q * 2) * s * 0.66f, s * 0.36f, q * 1.5708f, col);
                circ(c, x, y, s * 0.26f, col);
                break;
            case PANEL:
                for (int q = 0; q < 4; q++) box(c, x - s * 0.9f + q % 2 * s * 0.96f, y - s * 0.7f + q / 2 * s * 0.76f, x - s * 0.06f + q % 2 * s * 0.96f, y - s * 0.06f + q / 2 * s * 0.76f, s * 0.12f, col);
                break;
            default:
                arc(c, x, y, s * 0.66f, 200, 130, w * 0.9f, col);
                arc(c, x, y, s * 0.66f, 20, 130, w * 0.9f, col);
                arrow(c, x + s * 0.6f, y - s * 0.2f, s * 0.34f, 1.3f, col);
                arrow(c, x - s * 0.6f, y + s * 0.2f, s * 0.34f, 4.4f, col);
        }
    }

    /** Eighth turns. */
    private static float cos(int q) {
        return (float) Math.cos(q * 0.7853982);
    }

    private static float sin(int q) {
        return (float) Math.sin(q * 0.7853982);
    }

    static int kindIcon(int kind) {
        return kind == MiniGame.BTN ? THUMB : kind == MiniGame.STICK ? STICK : kind == MiniGame.PAD ? PANEL : TURNS;
    }

    static int kindColour(int kind) {
        return kind == MiniGame.BTN ? PINK : kind == MiniGame.STICK ? MINT : kind == MiniGame.PAD ? BLUE : VIOLET;
    }
}
