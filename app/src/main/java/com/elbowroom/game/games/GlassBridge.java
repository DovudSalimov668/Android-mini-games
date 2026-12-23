package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Of every two panes only one will hold. Somebody has to go first, and everybody watches. */
public class GlassBridge extends MiniGame {
    static final int ROWS = 9;
    final boolean[] left = new boolean[ROWS], gone = new boolean[ROWS * 2];
    final float[] know = new float[4];
    /** Row and side on which each player stands; row -1 is the start, ROWS the far bank. */
    final int[] row = new int[4], lane = new int[4], home = new int[4];
    int cur, bridge = 1, best;
    float hop = -1, fall = -1, fromX, fromY, toX, toY, think = 1, idle, cw, ch, crack = -1, party = -1;
    int target;
    boolean shown;

    protected void init() {
        theme = Scene.SPACE;
        limit = 150;
        cw = (aw - 250) / ROWS;
        ch = Math.min(118, ah * 0.2f);
        cur = ri(n);
        lay();
    }

    void lay() {
        for (int k = 0; k < ROWS; k++) {
            left[k] = chance(0.5f);
            gone[k * 2] = gone[k * 2 + 1] = false;
        }
        for (int i = 0; i < n; i++) row[i] = -1;
        best = 0;
    }

    @Override
    public int turn() {
        return cur;
    }

    float kx(int r) { return cx - (ROWS - 1) * cw / 2 + r * cw; }

    float ky(int s) { return cy + (s == 0 ? -1 : 1) * (ch / 2 + 17); }

    float sx1(int i) {
        if (row[i] < 0) return i == cur ? kx(0) - cw * 0.5f - 46 : kx(0) - cw * 0.5f - 74;
        if (row[i] >= ROWS) return kx(ROWS - 1) + cw * 0.5f + 60;
        return kx(row[i]);
    }

    float sy1(int i) {
        if (row[i] < 0 || row[i] >= ROWS) return i == cur ? cy : cy + (i - 1.5f) * 112;
        return ky(lane[i]);
    }

    void step(int s) {
        if (hop >= 0 || fall >= 0 || party >= 0) return;
        int r = row[cur] + 1;
        if (r < ROWS && gone[r * 2 + s]) {
            snd(Sfx.BUZZ);
            return;
        }
        fromX = sx1(cur);
        fromY = sy1(cur);
        target = s;
        toX = r >= ROWS ? kx(ROWS - 1) + cw * 0.5f + 60 : kx(r);
        toY = r >= ROWS ? cy : ky(s);
        hop = 0;
        idle = 0;
        snd(Sfx.JUMP);
    }

    void pass() {
        cur = (cur + 1) % n;
        think = rr(0.7f, 1.2f);
        idle = 0;
    }

    @Override
    protected void tap(float x, float y) {
        if (!human[cur]) return;
        // Anywhere on the upper or the lower half of the board.
        step(y < cy ? 0 : 1);
    }

    protected void bot(int i, float dt) {
        if (i != cur || hop >= 0 || fall >= 0 || party >= 0) return;
        think -= dt;
        if (think > 0) return;
        int r = row[i] + 1;
        think = r < best ? rr(0.15f, 0.35f) : rr(0.4f, 1);
        if (r >= ROWS) {
            step(0);
            return;
        }
        int safe = left[r] ? 0 : 1;
        if (gone[r * 2 + 1 - safe]) step(safe);
        // Rows that somebody crossed without breaking a pane have to be remembered.
        else if (r < best && chance(0.82f + sk[i] * 0.17f)) step(safe);
        else step(ri(2));
    }

    protected void update(float dt) {
        if (party >= 0) {
            party -= dt;
            if (party < 0) {
                if (bridge >= 2) finish();
                else {
                    bridge++;
                    lay();
                    pass();
                }
            }
            return;
        }
        if (fall >= 0) {
            fall += dt;
            if (fall > 1.1f) {
                fall = -1;
                row[cur] = -1;
                pass();
            }
            return;
        }
        if (hop >= 0) {
            hop += dt * 3.2f;
            if (hop < 1) return;
            hop = -1;
            int r = ++row[cur];
            lane[cur] = target;
            if (r >= ROWS) {
                home[cur]++;
                gain(cur, 5, toX, toY - 60);
                fx.party(toX, toY, 34);
                snd(Sfx.APPLAUSE);
                snd(Sfx.VOICE + cur);
                party = 2;
                return;
            }
            boolean ok = (target == 0) == left[r];
            if (ok) {
                snd(Sfx.N0 + r % 4);
                fx.wave(toX, toY, 60, 0xFF9FE8FF);
                if (r >= best) {
                    // The first one on a new pane is paid for the courage.
                    best = r + 1;
                    gain(cur, 1, toX, toY - 50);
                }
            } else {
                gone[r * 2 + target] = true;
                best = Math.max(best, r + 1);
                fall = 0;
                snd(Sfx.CRASH);
                snd(Sfx.VOICE + cur);
                fx.punch = 1;
                fx.shake = 14;
                for (int k = 0; k < 3; k++) fx.burst(toX + rr(-30, 30), toY, 0xFFBFF0FF, 14, 420);
                if (human[cur] && !mute) Sfx.vibrate(80);
            }
            return;
        }
        idle += dt;
        if (idle > 6) {
            int r = row[cur] + 1;
            step(r < ROWS && gone[r * 2] ? 1 : r < ROWS && gone[r * 2 + 1] ? 0 : ri(2));
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        float l = kx(0) - cw / 2, r = kx(ROWS - 1) + cw / 2;
        for (int e = 0; e < 2; e++) {
            float x0 = e == 0 ? l - 122 : r + 8, x1 = x0 + 114;
            slab(c, x0, cy - 236, x1, cy + 226, 26, 30, e == 0 ? 0xFF7A68C8 : 0xFF4FC98A);
            for (int k = 0; k < 5; k++) box(c, x0 + 12, cy - 214 + k * 88, x1 - 12, cy - 144 + k * 88, 9, 0x22FFFFFF);
        }
        for (int s = 0; s < 2; s++) for (int e = -1; e <= 1; e += 2) {
            float y = ky(s) + e * (ch / 2 + 5);
            line(c, l - 8, y + 8, r + 8, y + 8, 15, INK);
            line(c, l - 8, y + 5, r + 8, y + 5, 9, 0xFF8A84B8);
            line(c, l - 8, y + 2, r + 8, y + 2, 3, 0xFFCFC9F0);
        }
    }

    public void draw(Canvas c) {
        int next = row[cur] + 1;
        for (int r = 0; r < ROWS; r++) for (int s = 0; s < 2; s++) {
            float x = kx(r), y = ky(s), w = cw / 2 - 6, h = ch / 2 - 3;
            if (gone[r * 2 + s]) {
                for (int k = 0; k < 4; k++) {
                    float ex = x + (k % 2 == 0 ? -1 : 1) * w, ey = y + (k < 2 ? -1 : 1) * h;
                    poly(c, 0x88BFF0FF, ex, ey, ex + (k % 2 == 0 ? 22 : -22), ey, ex, ey + (k < 2 ? 20 : -20));
                }
                continue;
            }
            boolean can = r == next && hop < 0 && fall < 0 && party < 0;
            if (can) glow(c, x, y, 80, alpha(COL[cur], 0.5f + 0.3f * sin(time * 6)));
            gbox(c, x - w, y - h, x + w, y + h, 7, can ? 0xBBD8F6FF : 0x88BFE8FF, can ? 0x99A8E0FF : 0x5588C8F0);
            frame(c, x - w, y - h, x + w, y + h, 7, 3, can ? 0xFFFFFFFF : 0x88FFFFFF);
            line(c, x - w * 0.6f, y + h * 0.5f, x - w * 0.1f, y - h * 0.6f, 7, 0x55FFFFFF);
            line(c, x - w * 0.1f, y + h * 0.5f, x + w * 0.2f, y - h * 0.2f, 4, 0x44FFFFFF);
        }
        for (int i = 0; i < n; i++) if (i != cur) {
            float x = sx1(i), y = sy1(i);
            shadow(c, x, y + 26, 28);
            critter(c, i, x, y, 26, 0.8f, 0, home[i] > 0 ? HAPPY : CALM);
        }
        float x = sx1(cur), y = sy1(cur), z = 0, k = 1;
        if (hop >= 0) {
            x = fromX + (toX - fromX) * hop;
            y = fromY + (toY - fromY) * hop;
            z = sin(hop * 3.14f) * 56;
        }
        if (fall >= 0) {
            k = Math.max(0, 1 - fall * 1.1f);
            y += fall * fall * 60;
        }
        if (k > 0) {
            if (fall < 0) shadow(c, x, y + 30, 32 - z * 0.15f);
            critter(c, cur, x, y - z, 31 * k, 0.8f, 0, fall >= 0 ? SCARED : z > 0 ? HAPPY : party >= 0 ? HAPPY : SCARED, 1 - z * 0.002f, 1 + z * 0.002f, fall >= 0 ? fall * 400 : 0);
        }
        banner(c, party >= 0 ? Tr.f("# MADE IT!", NAME[cur]) : Tr.f("BRIDGE # OF 2", bridge), ay + 26, 40, party >= 0 ? COL[cur] : 0xFFD8D0FF);
        if (idle > 2.5f && hop < 0 && fall < 0 && party < 0) arc(c, x, y, 46, -90, 360 * (1 - idle / 6), 7, WHITE);
    }
}
