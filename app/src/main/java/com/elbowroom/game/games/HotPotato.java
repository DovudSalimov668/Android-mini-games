package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The potato ticks. Throw it when the pointer faces somebody, or fumble. */
public class HotPotato extends MiniGame {
    final float[] mx = new float[4], my = new float[4];
    int holder, target = -1, booms;
    boolean bull;
    final float[] scorch = new float[4];
    float a, fuse, fuse0, fly = -1, fumble, held0, rest, dir = 1;

    protected void init() {
        theme = Scene.ROOM;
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
            // A dead-centre throw is a fast one: it burns a second off the fuse.
            bull = Math.abs(adiff(a, ang(mx[target] - mx[i], my[target] - my[i]))) < 0.1f;
            if (bull && fuse > 1.6f) {
                fuse -= 1;
                fx.say(mx[i], my[i] - 74, "HOT THROW!", 28, 0xFFFFA23F);
            }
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
        for (int i = 0; i < n; i++) scorch[i] = Math.max(0, scorch[i] - dt * 3);
        held0 += dt;
        if (fly >= 0) {
            fly += dt * (bull ? 5 : 3.4f);
            if (chance(0.6f)) fx.puff(mx[holder] + (mx[target] - mx[holder]) * fly, my[holder] + (my[target] - my[holder]) * fly - sin(fly * 3.14f) * 90, 0xCCFFB04F);
            if (fly >= 1) {
                holder = target;
                fly = -1;
                held0 = 0;
                dir = -dir;
                a = ang(cx - mx[holder], cy - my[holder]) - dir * 1.9f;
                snd(Sfx.CHOMP);
                scorch[holder] = 1;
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
            fx.shake = 24;
            fx.flash = 0.8f;
            for (int k = 0; k < 9; k++) fx.smoke(mx[v] + rr(-50, 50), my[v] + rr(-40, 30), 44, 0xCC4A3A55);
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        Scene.floor(c, Scene.CARPET, ax + 20, ay + 10, ax + aw - 20, ay + ah - 14, 60, 8, 3);
        glow(c, cx, cy + 60, aw * 0.36f, 0x66000000);
        oval(c, cx, cy + 34, aw * 0.275f, ah * 0.25f, 0xFF5A3218);
        oval(c, cx, cy + 26, aw * 0.27f, ah * 0.245f, 0xFF8F5A30);
        oval(c, cx, cy, aw * 0.275f, ah * 0.25f, 0xFF5A3218);
        oval(c, cx, cy - 2, aw * 0.265f, ah * 0.24f, 0xFFCB8B4F);
        oval(c, cx, cy - 4, aw * 0.235f, ah * 0.205f, 0xFFDDA066);
        java.util.Random r = new java.util.Random(3);
        for (int k = 0; k < 170; k++) {
            // fibres of the table
            float y = r.nextFloat() * 2 - 1, w = (float) Math.sqrt(1 - y * y) * aw * 0.25f, x = cx + (r.nextFloat() * 2 - 1) * w * 0.8f, l = Math.min(w, 20 + r.nextFloat() * 90);
            line(c, Math.max(cx - w, x - l), cy - 4 + y * ah * 0.22f, Math.min(cx + w, x + l), cy - 4 + y * ah * 0.22f + 1, 1.7f, k % 3 == 0 ? 0x55FFE6B8 : 0x33702F08);
        }
        for (int k = 0; k < 6; k++) arc(c, cx + (k - 2.5f) * 60, cy + 40, 90 + k * 12, 230, 50, 3, 0x33502A10);
        for (int k = 0; k < 4; k++) {
            float q = k * 1.571f + 0.785f;
            oval(c, cx + cos(q) * aw * 0.16f, cy + sin(q) * ah * 0.13f, 34, 16, 0xFFB9C3D6);
            oval(c, cx + cos(q) * aw * 0.16f, cy + sin(q) * ah * 0.13f - 2, 30, 12, WHITE);
        }
        for (int i = 0; i < n; i++) oval(c, mx[i], my[i] + 48, 76, 26, alpha(COL[i], 0.6f));
    }

    public void draw(Canvas c) {
        boolean hot = fuse < 3.5f && (int) (fuse * (fuse < 1.5f ? 12 : 6)) % 2 == 0;
        for (int i = 0; i < n; i++) {
            boolean h = i == holder && rest <= 0 && fly < 0;
            if (h) glow(c, mx[i], my[i], 120, hot ? 0xCCFF6B3D : 0x88FFE27A);
            shadow(c, mx[i], my[i] + 48, 50);
            float tr = h && fuse < 3 ? rnd.nextFloat() * 5 - 2.5f : 0;
            critter(c, i, mx[i] + tr, my[i], 48, h ? cos(a) : clamp((mx[holder] - mx[i]) / 200, -1, 1), h ? sin(a) : clamp((my[holder] - my[i]) / 200, -1, 1),
                    out[i] ? DIZZY : h ? SCARED : rest > 0 && i == holder ? DIZZY : CALM, 1 + scorch[i] * 0.16f, 1 - scorch[i] * 0.16f, 0);
        }
        if (rest > 0) return;
        float x, y, z = 0;
        if (fly >= 0) {
            x = mx[holder] + (mx[target] - mx[holder]) * fly;
            y = my[holder] + (my[target] - my[holder]) * fly;
            z = sin(fly * 3.14f) * 90;
            shadow(c, x, y + 20, 30);
        } else {
            x = mx[holder] + cos(a) * 62;
            y = my[holder] + sin(a) * 62;
            int f = facing();
            boolean dead = f >= 0 && Math.abs(adiff(a, ang(mx[f] - mx[holder], my[f] - my[holder]))) < 0.1f;
            int col = fumble > 0 ? 0xFFFF6B6B : dead ? GOLD : f >= 0 ? 0xFF7CF29A : WHITE;
            for (int k = 2; k < 5; k++) dot(c, mx[holder] + cos(a) * (46 + k * 26), my[holder] + sin(a) * (46 + k * 26), 6, col);
            arrow(c, mx[holder] + cos(a) * 192, my[holder] + sin(a) * 192, 29, a, INK);
            arrow(c, mx[holder] + cos(a) * 192, my[holder] + sin(a) * 192, 19, a, col);
        }
        y -= z;
        glow(c, x, y, hot ? 80 : 54, hot ? 0xEEFF7A2E : 0x88FFB04F);
        c.save();
        c.rotate(fly >= 0 ? fly * 540 : sin(time * 9) * 8, x, y);
        oval(c, x, y, 37, 30, edge(0xFFD9A05B));
        oval(c, x, y, 33, 26, hot ? 0xFFFF6B3D : 0xFFDDA562);
        lit(c, x, y, 33, 26);
        circ(c, x - 12, y - 4, 4, 0xFF8D5F2E);
        circ(c, x + 12, y + 8, 4, 0xFF8D5F2E);
        circ(c, x + 4, y - 11, 3, 0xFF8D5F2E);
        for (int s = -1; s <= 1; s += 2) circ(c, x + s * 8, y + 1, 4.6f, INK);
        arc(c, x, y + 8, 6, 200, 140, 3, INK);
        line(c, x + 14, y - 22, x + 25, y - 38, 6, INK);
        c.restore();
        glow(c, x + 26, y - 42, 30, 0xFFFFE27A);
        star(c, x + 26 + rnd.nextFloat() * 3, y - 42, 11, time * 9, hot ? WHITE : 0xFFFFB02E);
        if (fuse > 0 && fly < 0) arc(c, x, y, 46, -90, 360 * fuse / fuse0, 5, hot ? 0xFFFF6B3D : 0xAAFFFFFF);
    }
}
