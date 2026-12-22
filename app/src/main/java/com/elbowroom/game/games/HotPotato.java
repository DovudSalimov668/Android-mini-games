package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The potato ticks. Throw it when the pointer faces somebody, or fumble. */
public class HotPotato extends MiniGame {
    final float[] mx = new float[4], my = new float[4];
    int holder, target = -1, booms;
    float a, fuse, fuse0, fly = -1, fumble, held0, rest, dir = 1;

    protected void init() {
        hearts(2);
        limit = 80;
        for (int i = 0; i < n; i++) {
            mx[i] = spawnX(i, 0.62f);
            my[i] = spawnY(i, 0.62f);
        }
        light(ri(n));
    }

    void light(int who) {
        holder = who;
        while (out[holder]) holder = (holder + 1) % n;
        fuse = fuse0 = Math.max(3, rr(4.8f, 8.2f) - booms * 0.35f);
        fly = -1;
        held0 = 0;
        fumble = 0;
        a = rr(0, 6.28f);
    }

    int facing() {
        for (int j = 0; j < n; j++)
            if (j != holder && !out[j] && Math.abs(adiff(a, ang(mx[j] - mx[holder], my[j] - my[holder]))) < 0.36f) return j;
        return -1;
    }

    protected void press(int i) {
        if (i != holder || fly >= 0 || rest > 0 || fumble > 0) return;
        target = facing();
        if (target < 0) {
            fumble = 0.75f;
            snd(Sfx.BUZZ);
            fx.say(mx[i], my[i] - 70, "FUMBLE", 28, 0xFFFF8080);
        } else {
            fly = 0;
            snd(Sfx.WHOOSH);
        }
    }

    protected void bot(int i, float dt) {
        if (i != holder || fly >= 0 || rest > 0) return;
        bt[i] -= dt;
        if (bt[i] < 0 && facing() >= 0 && chance(0.08f + sk[i] * 0.3f)) {
            botTap(i);
            bt[i] = rr(0.1f, 0.6f);
        } else if (chance((1 - sk[i]) * 0.006f)) botTap(i);
    }

    protected void update(float dt) {
        if (rest > 0) {
            rest -= dt;
            if (rest <= 0) light(ri(n));
            return;
        }
        float before = fuse;
        fuse -= dt;
        float step = fuse < 1.5f ? 0.15f : fuse < 3.5f ? 0.3f : 0.6f;
        if ((int) (before / step) != (int) (fuse / step)) snd(Sfx.TICK);
        fumble -= dt;
        held0 += dt;
        if (fly >= 0) {
            fly += dt * 3.4f;
            if (fly >= 1) {
                holder = target;
                fly = -1;
                held0 = 0;
                dir = -dir;
                a = ang(cx - mx[holder], cy - my[holder]) - dir * 1.9f;
                snd(Sfx.TAP);
            }
        } else a += dir * (3.0f + t * 0.03f) * dt;
        if (fuse <= 0) {
            int v = fly >= 0 ? target : holder;
            snd(Sfx.BOOM);
            fx.burst(mx[v], my[v], 0xFFFFB02E, 40, 640);
            rest = 1.4f;
            booms++;
            fly = -1;
            holder = v;
            hurt(v, mx[v], my[v]);
            fx.shake = 22;
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF37618E);
        rays(c, cx, cy, W * 0.75f, 9, 0xFF3F6C9C);
        oval(c, cx, cy + 10, aw * 0.27f, ah * 0.25f, INK);
        oval(c, cx, cy, aw * 0.265f, ah * 0.24f, 0xFFC98A4B);
        oval(c, cx, cy, aw * 0.23f, ah * 0.2f, 0xFFD79B5C);
        for (int i = 0; i < n; i++) {
            shadow(c, mx[i], my[i] + 48, 46);
            boolean h = i == holder && rest <= 0 && fly < 0;
            if (h) ring(c, mx[i], my[i], 66, 8, 0x88FFFFFF);
            critter(c, i, mx[i], my[i], 46, h ? cos(a) : clamp((mx[holder] - mx[i]) / 200, -1, 1), h ? sin(a) : clamp((my[holder] - my[i]) / 200, -1, 1),
                    out[i] ? DIZZY : h ? SCARED : rest > 0 && i == holder ? DIZZY : CALM);
        }
        if (rest > 0) return;
        float x, y, z = 0;
        if (fly >= 0) {
            x = mx[holder] + (mx[target] - mx[holder]) * fly;
            y = my[holder] + (my[target] - my[holder]) * fly;
            z = sin(fly * 3.14f) * 90;
        } else {
            x = mx[holder] + cos(a) * 60;
            y = my[holder] + sin(a) * 60;
            int col = fumble > 0 ? 0xFFFF6B6B : facing() >= 0 ? 0xFF7CF29A : WHITE;
            for (int k = 2; k < 5; k++) circ(c, mx[holder] + cos(a) * (46 + k * 26), my[holder] + sin(a) * (46 + k * 26), 6, col);
            arrow(c, mx[holder] + cos(a) * 190, my[holder] + sin(a) * 190, 26, a, INK);
            arrow(c, mx[holder] + cos(a) * 190, my[holder] + sin(a) * 190, 17, a, col);
        }
        boolean hot = fuse < 3.5f && (int) (fuse * (fuse < 1.5f ? 12 : 6)) % 2 == 0;
        y -= z;
        oval(c, x, y, 34, 27, INK);
        oval(c, x, y, 30, 23, hot ? 0xFFFF5D3D : 0xFFD9A05B);
        circ(c, x - 9, y - 5, 4, 0xFF8D5F2E);
        circ(c, x + 11, y + 6, 4, 0xFF8D5F2E);
        circ(c, x + 6, y - 9, 3, 0xFF8D5F2E);
        line(c, x + 14, y - 20, x + 24, y - 34, 5, INK);
        circ(c, x + 25 + rnd.nextFloat() * 3, y - 37, 8, hot ? WHITE : 0xFFFFB02E);
    }
}
