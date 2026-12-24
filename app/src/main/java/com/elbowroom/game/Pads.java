package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

/**
 * Game controllers over Bluetooth or USB. The first one belongs to player 1, the next to player 2;
 * SELECT hands it on. In menus, and in games made for fingers, a controller moves a pointer instead.
 */
public final class Pads {
    public static final int A = 0, B = 1, X = 2, Y = 3, L = 4, R = 5, START = 6, SELECT = 7;
    private static final int MAX = 4;
    private final Shell s;
    private final int[] device = {-1, -1, -1, -1}, who = {0, 1, 2, 3};
    private final float[] lx = new float[MAX], ly = new float[MAX], rx = new float[MAX], px = new float[MAX], py = new float[MAX], idle = new float[MAX], hello = new float[MAX];
    private final boolean[] held = new boolean[MAX], was = new boolean[MAX], moved = new boolean[MAX];
    private final int[] had = new int[MAX];

    Pads(Shell shell) {
        s = shell;
    }

    private int slot(int dev) {
        for (int k = 0; k < MAX; k++) if (device[k] == dev) return k;
        for (int k = 0; k < MAX; k++) if (device[k] < 0) {
            device[k] = dev;
            who[k] = k;
            px[k] = s.W / 2;
            py[k] = s.H / 2;
            hello[k] = 4;
            idle[k] = 0;
            Sfx.play(Sfx.POWER);
            return k;
        }
        return -1;
    }

    /** A controller was switched off. */
    public void gone(int dev) {
        for (int k = 0; k < MAX; k++) if (device[k] == dev) {
            boolean busy = was[k];
            letGo(k);
            device[k] = -1;
            // Its player needs a moment to find new batteries, or the glass.
            if (busy && s.screen == Shell.PLAY && !s.paused) s.setPaused(true);
        }
    }

    private int seat(int k) {
        return who[k] % Math.max(1, s.humans);
    }

    private int finger(int k) {
        return Ui.P - 1 - k;
    }

    /** The controller steers a character; otherwise it moves the pointer. */
    private boolean direct() {
        if (s.screen != Shell.PLAY || s.paused || s.game == null) return false;
        int kind = Games.KIND[s.gameId];
        return kind == MiniGame.STICK || kind == MiniGame.BTN || kind == MiniGame.FULL;
    }

    /** Position of the sticks, -1..1. */
    public void axes(int dev, float x, float y, float turn) {
        float d = MiniGame.dist(0, 0, x, y);
        if (d < 0.2f && Math.abs(turn) < 0.2f && !known(dev)) return;
        int k = slot(dev);
        if (k < 0) return;
        if (d < 0.2f) x = y = 0;
        else if (d > 1) {
            x /= d;
            y /= d;
        }
        lx[k] = x;
        ly[k] = y;
        rx[k] = Math.abs(turn) < 0.2f ? 0 : turn;
        if (d >= 0.2f) idle[k] = 0;
    }

    private boolean known(int dev) {
        for (int k = 0; k < MAX; k++) if (device[k] == dev) return true;
        return false;
    }

    public void key(int dev, int button, boolean down) {
        int k = slot(dev);
        if (k < 0) return;
        idle[k] = 0;
        int f = finger(k);
        if (!down && held[k] && button != B) {
            held[k] = false;
            s.up(f, px[k], py[k]);
        }
        if (button == START) {
            if (!down) return;
            if (s.screen == Shell.PLAY) s.setPaused(!s.paused);
            else if (s.screen == Shell.INTRO) s.readyUp(seat(k));
            return;
        }
        if (button == SELECT) {
            if (!down) return;
            letGo(k);
            who[k] = (seat(k) + 1) % Math.max(1, s.humans);
            hello[k] = 2.5f;
            Sfx.play(Sfx.UI);
            return;
        }
        if (direct()) {
            if (!s.playing()) return;
            int i = seat(k);
            if (s.game instanceof BigGame) ((BigGame) s.game).button(i, button == A || button == X || button == R ? 0 : 1, down);
            else if (down) s.press(f, i);
            else s.up(f, 0, 0);
            return;
        }
        if (!down) return;
        if (s.screen == Shell.INTRO && button != B) s.readyUp(seat(k));
        else if (button == B) {
            if (s.screen != Shell.MENU) s.back();
        } else {
            held[k] = true;
            s.down(f, px[k], py[k]);
        }
    }

    private void letGo(int k) {
        lx[k] = ly[k] = rx[k] = 0;
        int i = had[k];
        if (was[k] && s.game != null) {
            if (s.game instanceof BigGame) {
                ((BigGame) s.game).button(i, 0, false);
                ((BigGame) s.game).button(i, 1, false);
                ((BigGame) s.game).pad[i] = false;
            }
            if (Games.KIND[s.gameId] != MiniGame.BTN) s.game.stick(i, 0, 0);
        }
        s.up(finger(k), px[k], py[k]);
        was[k] = held[k] = moved[k] = false;
    }

    void step(float dt) {
        boolean direct = direct();
        for (int k = 0; k < MAX; k++) if (device[k] >= 0) {
            idle[k] += dt;
            hello[k] -= dt;
            if (!direct) {
                if (was[k]) {
                    float x = lx[k], y = ly[k];
                    letGo(k);
                    lx[k] = x;
                    ly[k] = y;
                }
                px[k] = MiniGame.clamp(px[k] + lx[k] * dt * 820, 8, s.W - 8);
                py[k] = MiniGame.clamp(py[k] + ly[k] * dt * 820, 8, s.H - 8);
                if (held[k]) s.move(finger(k), px[k], py[k]);
                continue;
            }
            int i = seat(k);
            was[k] = true;
            had[k] = i;
            if (!s.playing() || Games.KIND[s.gameId] == MiniGame.BTN) continue;
            boolean push = lx[k] != 0 || ly[k] != 0;
            if (push || moved[k]) s.game.stick(i, lx[k], ly[k]);
            moved[k] = push;
            if (s.game instanceof BigGame) {
                if (idle[k] < 0.2f) ((BigGame) s.game).pad[i] = true;
                if (rx[k] != 0) ((BigGame) s.game).swipe(i, rx[k] * dt * 520);
            }
        }
    }

    void draw(Canvas c) {
        boolean direct = direct();
        for (int k = 0; k < MAX; k++) if (device[k] >= 0) {
            int i = seat(k);
            if (!direct && s.screen != Shell.INTRO && idle[k] < 5) {
                float x = px[k], y = py[k], z = held[k] ? 0.85f : 1;
                float[] p = {x, y, x, y + 40 * z, x + 10 * z, y + 31 * z, x + 17 * z, y + 47 * z, x + 25 * z, y + 43 * z, x + 18 * z, y + 28 * z, x + 31 * z, y + 27 * z};
                opoly(c, light(COL[i], 0.15f), 5, p, 7);
            }
            if (hello[k] <= 0) continue;
            String t = Tr.f("GAMEPAD: #", NAME[i]);
            float w = Math.max(270, width(t, 24) + 90), y = 150 + k * 92 - Math.max(0, hello[k] < 0.3f ? (0.3f - hello[k]) * 900 : 0);
            obox(c, s.W / 2 - w / 2, y - 38, s.W / 2 + w / 2, y + 38, 24, shade(COL[i], 0.35f));
            text(c, t, s.W / 2, y - 12, 24, WHITE);
            text(c, "SELECT: the next player", s.W / 2, y + 17, 17, 0xFFE6D9FF);
        }
    }
}
