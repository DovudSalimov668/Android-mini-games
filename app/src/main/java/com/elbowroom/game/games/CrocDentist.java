package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Take turns pressing teeth. Each safe tooth is a point, the golden one pays three more; one sore tooth ends the appointment. */
public class CrocDentist extends MiniGame {
    static final int M = 15;
    final boolean[] down = new boolean[M];
    int bad, gold, cur, streak, bites, left;
    float idle, shut, think = 1;

    protected void init() {
        theme = Scene.JUNGLE;
        limit = 88;
        fresh();
        cur = ri(n);
    }

    void fresh() {
        bad = ri(M);
        left = M;
        do gold = ri(M); while (gold == bad);
        for (int k = 0; k < M; k++) down[k] = false;
        streak = 0;
        idle = 0;
    }

    @Override
    public int turn() {
        return cur;
    }

    float tx(int k) { return cx - cos((k + 0.5f) / M * 3.1416f) * aw * 0.37f; }

    float ty(int k) { return cy - 66 + sin((k + 0.5f) / M * 3.1416f) * ah * 0.42f; }

    void push(int k) {
        if (down[k] || shut > 0) return;
        down[k] = true;
        left--;
        idle = 0;
        if (k == bad) {
            shut = 1.7f;
            bites++;
            gain(cur, -4, cx, cy - 40);
            snd(Sfx.CHOMP);
            snd(Sfx.HIT);
            fx.shake = 24;
            fx.punch = 1;
            if (human[cur] && !mute) Sfx.vibrate(120);
            fx.burst(tx(k), ty(k), WHITE, 30, 560);
        } else {
            streak++;
            gain(cur, streak + (k == gold ? 3 : 0), tx(k), ty(k) - 40);
            snd(k == gold ? Sfx.POWER : Sfx.TAP);
            think = rr(0.5f, 1);
        }
    }

    void pass() {
        if (streak == 0 || shut > 0) return;
        streak = 0;
        idle = 0;
        cur = (cur + 1) % n;
        think = rr(0.6f, 1.2f);
        snd(Sfx.WHOOSH);
    }

    @Override
    protected void tap(float x, float y) {
        if (!human[cur] || shut > 0) return;
        if (dist(x, y, cx, cy - 30) < 74) {
            pass();
            return;
        }
        int b = -1;
        float bd = 62;
        for (int k = 0; k < M; k++) if (!down[k] && dist(x, y, tx(k), ty(k)) < bd) {
            bd = dist(x, y, tx(k), ty(k));
            b = k;
        }
        if (b >= 0) push(b);
    }

    void any() {
        int k = !down[gold] && chance(0.5f) ? gold : ri(M);
        while (down[k]) k = (k + 1) % M;
        push(k);
    }

    protected void bot(int i, float dt) {
        if (i != cur || shut > 0) return;
        think -= dt;
        if (think > 0) return;
        // The next tooth pays streak + 1 and costs four with chance 1 / left.
        if (streak > 0 && (streak >= 3 || 1f / left > 0.12f + rnd.nextFloat() * 0.2f)) pass();
        else any();
    }

    protected void update(float dt) {
        if (shut > 0) {
            shut -= dt;
            if (shut <= 0) {
                if (bites >= n + 1) finish();
                else {
                    fresh();
                    cur = (cur + 1) % n;
                }
            }
            return;
        }
        idle += dt;
        if (idle > 6) {
            if (streak > 0) pass();
            else any();
        } else if (streak >= 3) pass();
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        float rx = aw * 0.43f, ry = ah * 0.5f, my = cy - 66;
        // lower jaw
        c.save();
        c.clipRect(-20, my, W + 20, H + 40);
        oval(c, cx, my + 16, rx + 16, ry + 14, 0xFF1F4F2A);
        oval(c, cx, my, rx + 14, ry + 14, 0xFF1F4F2A);
        oval(c, cx, my, rx + 8, ry + 8, 0xFF5CBB62);
        oval(c, cx, my, rx - 6, ry - 6, 0xFF7ED67F);
        oval(c, cx, my, rx - 28, ry - 24, 0xFFFF9BB0);
        oval(c, cx, my, rx - 40, ry - 34, 0xFFE8708C);
        oval(c, cx, my, rx - 74, ry - 70, 0xFF6A1634);
        oval(c, cx, my, rx - 104, ry - 100, 0xFF3F0A20);
        for (int k = 0; k < 9; k++) {
            float a = 0.35f + k * 0.305f;
            circ(c, cx + cos(a) * (rx + 1), my + sin(a) * (ry + 1), 8, 0xFF3F9A4A);
        }
        c.restore();
    }

    public void draw(Canvas c) {
        glow(c, spawnX(cur, 0.9f), spawnY(cur, 0.6f), 330, alpha(COL[cur], 0.5f));
        float g = shut > 0 ? Math.min(1, (1.7f - shut) * 12) * (shut < 0.35f ? shut / 0.35f : 1) : 0, rx = aw * 0.43f, my = cy - 66;
        // the tongue is the button to stop
        float puls = streak > 0 && shut <= 0 ? sin(time * 7) * 3 : 0;
        oval(c, cx, cy - 26, 98 + puls, 70 + puls, edge(0xFFFF7F9E));
        oval(c, cx, cy - 26, 94 + puls, 66 + puls, 0xFFFF7F9E);
        lit(c, cx, cy - 26, 94, 66);
        line(c, cx, cy - 78, cx, cy - 56, 5, 0xFFD85A7C);
        if (shut <= 0) {
            c.save();
            if (upsideDown(cur)) c.rotate(180, cx, cy - 26);
            otext(c, streak > 0 ? "PASS" : "PRESS 1", cx, cy - 26, streak > 0 ? 44 : 32, streak > 0 ? WHITE : 0xFFFFD0DA);
            c.restore();
        }
        for (int k = 0; k < M; k++) {
            float x = tx(k), y = ty(k);
            if (down[k]) {
                oval(c, x, y + 6, 25, 13, 0xFFA83A5C);
                oval(c, x, y + 3, 20, 8, 0xFFFFF6E0);
                continue;
            }
            int col = k == gold ? 0xFFFFD04A : 0xFFFFFBEF;
            if (k == gold) glow(c, x, y - 6, 54, 0xAAFFE27A);
            oval(c, x, y + 17, 27, 10, 0xFFC84F70);
            obox(c, x - 22, y - 30, x + 22, y + 17, 13, col);
            gbox(c, x - 22, y + 2, x + 22, y + 17, 9, alpha(shade(col, 0.2f), 0), shade(col, 0.2f));
            box(c, x - 14, y - 23, x - 7, y - 2, 4, WHITE);
            if (k == gold && sin(time * 4) > 0.6f) star(c, x + 9, y - 20, 8, time, WHITE);
        }
        // upper jaw drops when it bites
        float top = my - 74 + g * (ah * 0.52f), hw = rx + 6;
        if (g > 0) glow(c, cx, top + 80, hw * 1.2f, alpha(0xFF200010, g * 0.8f));
        obox(c, cx - hw, -60, cx + hw, top + 40, 60, 0xFF5CBB62);
        for (int k = 0; k < 9; k++) for (int q = 0; q < 2; q++) circ(c, cx - hw + 70 + k * (hw * 2 - 140) / 8 + q * 22, top - 66 - q * 26, 11, 0xFF4AA654);
        gbox(c, cx - hw + 8, top + 14, cx + hw - 8, top + 38, 11, 0xFFFF9BB0, 0xFFE8708C);
        for (int k = 0; k < 11; k++) {
            float x = cx - hw + 46 + k * (hw * 2 - 92) / 10;
            float[] p = {x - 20, top + 36, x + 20, top + 36, x, top + 74};
            opoly(c, 0xFFFFFBEF, 7, p, 3);
            gpoly(c, WHITE, 0xFFE8DCC0, p, 3);
        }
        for (int s = -1; s <= 1; s += 2) {
            float ex = cx + s * hw * 0.42f;
            dot(c, ex, top - 20, 40, 0xFF6CC971);
            dot(c, ex, top - 20, 28, 0xFFFFFBE0);
            circ(c, ex + (cur == 0 || cur == 3 ? -8 : 8), top - 20 + (cur == 0 || cur == 2 ? 8 : -6), 14, INK);
            circ(c, ex + (cur == 0 || cur == 3 ? -12 : 4), top - 24 + (cur == 0 || cur == 2 ? 8 : -6), 5, WHITE);
            if (g > 0.1f) line(c, ex - s * 34, top - 40, ex + s * 34, top - 58, 14, 0xFF2F7A3A);
            oval(c, cx + s * 34, top + 2, 10, 7, 0xFF2F7A3A);
        }
        banner(c, shut > 0 ? "CHOMP!" : Tr.f("#'S TURN", NAME[cur]), ay + (shut > 0 ? 110 : 30), shut > 0 ? 100 : 42, shut > 0 ? WHITE : COL[cur]);
        float bx = spawnX(cur, 0.97f), by = spawnY(cur, 0.62f);
        shadow(c, bx, by + 42, 46);
        critter(c, cur, bx, by, 42 + sin(time * 6) * 2, clamp((cx - bx) / 100, -1, 1), 0, shut > 0 ? DIZZY : SCARED, 1, 1, sin(time * 5) * 4);
        if (idle > 2.5f && shut <= 0) arc(c, bx, by, 58, -90, 360 * (1 - idle / 6), 8, WHITE);
    }
}
