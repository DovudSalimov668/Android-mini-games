package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Take turns pressing teeth. Each safe tooth is a point; one sore tooth ends the appointment. */
public class CrocDentist extends MiniGame {
    static final int M = 15;
    final boolean[] down = new boolean[M];
    int bad, cur, streak, bites, left;
    float idle, shut, think = 1;

    protected void init() {
        limit = 85;
        fresh();
        cur = ri(n);
    }

    void fresh() {
        bad = ri(M);
        left = M;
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
            fx.shake = 24;
            fx.burst(tx(k), ty(k), WHITE, 30, 560);
        } else {
            streak++;
            gain(cur, streak, tx(k), ty(k) - 40);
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
        int k = ri(M);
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

    public void draw(Canvas c) {
        bg(c, W, H, mix(COL[cur], 0xFF1E3A34, 0.62f));
        float g = shut > 0 ? Math.min(1, (1.7f - shut) * 12) * (shut < 0.35f ? shut / 0.35f : 1) : 0, rx = aw * 0.43f, ry = ah * 0.5f, my = cy - 66;
        // lower jaw
        c.save();
        c.clipRect(0, my, W, H + 40);
        oval(c, cx, my, rx + 14, ry + 14, INK);
        oval(c, cx, my, rx + 6, ry + 6, 0xFF55B05A);
        oval(c, cx, my, rx - 40, ry - 34, 0xFF7E1F3E);
        c.restore();
        oval(c, cx, cy - 30, 78, 62, INK);
        oval(c, cx, cy - 30, 73, 57, 0xFFFF7F9E);
        if (shut <= 0) {
            c.save();
            if (upsideDown(cur)) c.rotate(180, cx, cy - 30);
            otext(c, streak > 0 ? "PASS" : "PRESS 1", cx, cy - 30, streak > 0 ? 40 : 30, streak > 0 ? WHITE : 0xFFFFD0DA);
            c.restore();
        }
        for (int k = 0; k < M; k++) {
            float x = tx(k), y = ty(k);
            if (down[k]) {
                oval(c, x, y + 5, 25, 12, 0xFFB5426A);
                continue;
            }
            obox(c, x - 22, y - 28, x + 22, y + 18, 12, 0xFFFFFBEF);
            box(c, x - 14, y - 22, x - 6, y + 4, 4, 0xFFFFFFFF);
        }
        // upper jaw drops when it bites
        float top = my - 74 + g * (ah * 0.52f), hw = rx + 6;
        obox(c, cx - hw, -60, cx + hw, top + 40, 60, 0xFF55B05A);
        for (int k = 0; k < 11; k++) {
            float x = cx - hw + 46 + k * (hw * 2 - 92) / 10;
            float[] p = {x - 20, top + 38, x + 20, top + 38, x, top + 72};
            opoly(c, 0xFFFFFBEF, 6, p, 3);
        }
        for (int s = -1; s <= 1; s += 2) {
            dot(c, cx + s * hw * 0.42f, top - 14, 34, 0xFF6CC971);
            circ(c, cx + s * hw * 0.42f, top - 14, 24, WHITE);
            circ(c, cx + s * hw * 0.42f + (cur == 0 || cur == 3 ? -7 : 7), top - 14 + (cur == 0 || cur == 2 ? 7 : -5), 12, INK);
            circ(c, cx + s * 34, top + 14, 7, 0xFF2F7A3A);
        }
        banner(c, shut > 0 ? "CHOMP!" : NAME[cur] + "'S TURN", ay + (shut > 0 ? 110 : 32), shut > 0 ? 90 : 40, shut > 0 ? WHITE : COL[cur]);
        float bx = spawnX(cur, 0.97f), by = spawnY(cur, 0.62f);
        critter(c, cur, bx, by, 40 + sin(time * 6) * 2, clamp((cx - bx) / 100, -1, 1), 0, shut > 0 ? DIZZY : SCARED);
        if (idle > 2.5f && shut <= 0) arc(c, bx, by, 54, -90, 360 * (1 - idle / 6), 7, WHITE);
    }
}
