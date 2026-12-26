package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Co-operative tower defence against an army of geese. The builders fight as well. */
public class TowerSiege extends BigGame {
    /** Roads per map: how the geese walk, on a field of 1440 x 720. */
    static final float[][][] ROAD = {
            {{-60, 210, 300, 210, 300, 520, 610, 520, 610, 250, 930, 250, 930, 500, 1240, 500, 1240, 330, 1330, 330}},
            {{-60, 170, 420, 170, 420, 360, 760, 360, 760, 200, 1080, 200, 1080, 360, 1330, 360}, {-60, 560, 520, 560, 520, 360, 760, 360, 760, 200, 1080, 200, 1080, 360, 1330, 360}},
            {{-60, 360, 330, 360, 330, 180, 860, 180, 860, 360, 1330, 360}, {-60, 360, 330, 360, 330, 550, 860, 550, 860, 360, 1330, 360}}};
    static final float[][] PAD = {
            {210, 310, 390, 430, 400, 300, 520, 420, 520, 230, 700, 350, 700, 520, 830, 340, 1020, 380, 1020, 240, 1150, 400, 1160, 590},
            {250, 270, 250, 460, 340, 660, 510, 260, 620, 460, 660, 270, 850, 290, 850, 120, 960, 290, 1000, 460, 1180, 250, 1190, 460},
            {230, 260, 230, 460, 440, 280, 440, 450, 580, 90, 600, 280, 600, 450, 580, 640, 750, 280, 750, 450, 980, 260, 980, 460}};

    static final int ARROW = 0, CANNON = 1, FROST = 2, TESLA = 3, BELL = 4, KINDS = 5;
    static final String[] TOWER = {"ARROWS", "CANNON", "FROST", "LIGHTNING", "BELL"};
    static final String[] USE = {"fast, one target", "hits a whole group", "slows them down", "jumps from goose to goose", "stuns, and brings coins"};
    static final int[] COST = {50, 85, 70, 120, 90};
    static final float[] T_DMG = {11, 26, 5, 20, 4}, T_RATE = {0.42f, 1.5f, 0.7f, 1.15f, 3.2f}, T_RANGE = {215, 190, 165, 185, 150};
    static final int[] T_COL = {0xFF7CD06A, 0xFFFF8A4A, 0xFF7FD8FF, 0xFFB98CFF, 0xFFFFD23F};

    /** Geese: plain, gosling, knight, flyer, nurse, bomber, giant. */
    static final int PLAIN = 0, SMALL = 1, HELMET = 2, WINGS = 3, NURSE = 4, BOOM = 5, GIANT = 6, SORTS = 7;
    static final float[] G_HP = {36, 17, 95, 34, 60, 46, 950}, G_SPEED = {62, 108, 44, 80, 56, 70, 34}, G_R = {17, 12, 20, 16, 17, 17, 46};
    static final int[] G_GOLD = {5, 3, 9, 7, 9, 8, 90}, G_BITE = {1, 1, 2, 1, 1, 2, 8};

    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], aim = new float[4], hp = new float[4], cool = new float[4], art = new float[4], swing = new float[4], back = new float[4], safe = new float[4], botX = new float[4], botY = new float[4], want = new float[4];
    final int[] kills = new int[4], built = new int[4], menu = new int[4], errand = new int[4];

    static final int PADS = 12;
    final float[] px = new float[PADS], py = new float[PADS], tc = new float[PADS], ta = new float[PADS], grow = new float[PADS], shoot = new float[PADS];
    final int[] tk = new int[PADS], tl = new int[PADS], tOwner = new int[PADS];

    static final int E = 80;
    final boolean[] on = new boolean[E];
    final int[] ek = new int[E], road = new int[E], leg = new int[E];
    final float[] ex = new float[E], ey = new float[E], ehp = new float[E], emax = new float[E], cold = new float[E], stun = new float[E], hit = new float[E], act = new float[E], along = new float[E], face = new float[E];

    static final int B = 90;
    final float[] bx = new float[B], by = new float[B], bt = new float[B], bs = new float[B], bd = new float[B], b0x = new float[B], b0y = new float[B];
    final int[] bk = new int[B], bg = new int[B], bo = new int[B];
    static final int Z = 14;
    final float[] zx = new float[Z], zy = new float[Z], zu = new float[Z], zv = new float[Z], zt = new float[Z];
    int zn;

    float[][] way;
    int gold = 150, gate = 20, gateMax = 20, wave, toCome, kindLeft;
    float comeIn, rest = 14, hard, banner = 3, gone = -1, gateHit;
    int[] queue = new int[90];
    int queued;

    public TowerSiege() {
        coop = true;
        labelA = "HIT";
        labelB = "BUILD";
    }

    protected void init() {
        theme = -1;
        hard = new float[]{0.6f, 1, 1.75f}[stage] * (0.7f + 0.3f * n);
        float k0 = W / 1440;
        way = new float[ROAD[level].length][];
        for (int k = 0; k < way.length; k++) {
            way[k] = ROAD[level][k].clone();
            for (int q = 0; q < way[k].length; q += 2) way[k][q] *= k0;
        }
        for (int k = 0; k < PADS; k++) {
            px[k] = PAD[level][k * 2] * k0;
            py[k] = PAD[level][k * 2 + 1];
            tk[k] = -1;
        }
        gold = 110 + n * 30;
        for (int i = 0; i < n; i++) {
            x[i] = W * 0.55f + (i - (n - 1) / 2f) * 70;
            y[i] = 400;
            hp[i] = 100;
            errand[i] = -1;
            menu[i] = i % 3;
        }
        paintField();
    }

    // ---------------------------------------------------------------- waves

    void startWave() {
        wave++;
        banner = 2.6f;
        snd(Sfx.GONG);
        queued = 0;
        float budget = (9 + wave * 5.5f + wave * wave * 0.45f) * hard;
        if (wave % 5 == 0) {
            for (int k = 0; k < 1 + wave / 12; k++) queue[queued++] = GIANT;
            budget *= 0.55f;
            snd(Sfx.ROAR);
        }
        while (budget > 0 && queued < queue.length - 8) {
            int k = wave > 1 && chance(0.28f) ? SMALL : wave > 2 && chance(0.2f) ? HELMET : wave > 3 && chance(0.2f) ? WINGS : wave > 5 && chance(0.12f) ? NURSE : wave > 4 && chance(0.14f) ? BOOM : PLAIN;
            int m = k == SMALL ? 4 : 1;
            for (int q = 0; q < m; q++) queue[queued++] = k;
            budget -= k == SMALL ? 2.2f : k == HELMET ? 2.4f : k == NURSE ? 2 : k == WINGS || k == BOOM ? 1.5f : 1;
        }
        toCome = 0;
        comeIn = 0.5f;
    }

    void come(int kind) {
        for (int k = 0; k < E; k++) if (!on[k]) {
            on[k] = true;
            ek[k] = kind;
            road[k] = ri(way.length);
            leg[k] = 1;
            ex[k] = way[road[k]][0];
            ey[k] = kind == WINGS ? rr(140, H - 140) : way[road[k]][1] + rr(-14, 14);
            emax[k] = ehp[k] = G_HP[kind] * (0.6f + 0.4f * hard) * 1.15f * (float) Math.pow(1.165 + stage * 0.028, wave - 1);
            cold[k] = stun[k] = hit[k] = along[k] = 0;
            act[k] = rr(1, 3);
            return;
        }
    }

    int living() {
        int k = 0;
        for (boolean q : on) if (q) k++;
        return k;
    }

    // ---------------------------------------------------------------- builders

    boolean up(int i) {
        return back[i] <= 0;
    }

    /** The building place somebody stands on, or -1. */
    int pad(int i) {
        for (int k = 0; k < PADS; k++) if (dist(x[i], y[i], px[k], py[k]) < 56) return k;
        return -1;
    }

    int cost(int k, int kind) {
        return tk[k] < 0 ? COST[kind] : tl[k] >= 4 ? 0 : Math.round(COST[tk[k]] * (0.75f + 0.65f * tl[k]));
    }

    protected void pressA(int i, boolean dn) {
        if (!dn || !up(i)) return;
        int k = pad(i);
        if (k >= 0 && tk[k] < 0) {
            menu[i] = (menu[i] + 1) % KINDS;
            snd(Sfx.CARD);
        }
    }

    protected void pressB(int i, boolean dn) {
        if (!dn || !up(i)) return;
        int k = pad(i);
        if (k >= 0) {
            build(i, k);
            return;
        }
        if (art[i] > 0) return;
        art[i] = 7;
        snd(Sfx.EMP);
        fx.wave(x[i], y[i], 170, COL[i]);
        fx.shake = Math.max(fx.shake, 8);
        for (int e = 0; e < E; e++) if (on[e] && dist(x[i], y[i], ex[e], ey[e]) < 170 + G_R[ek[e]]) {
            stun[e] = Math.max(stun[e], ek[e] == GIANT ? 0.7f : 1.6f);
            strike(e, power() * 2.2f, i);
        }
    }

    float power() {
        return 8 * (float) Math.pow(1.075, wave);
    }

    void build(int i, int k) {
        int c0 = cost(k, menu[i]);
        if (c0 == 0) return;
        if (gold < c0) {
            fx.say(x[i], y[i] - 60, "NOT ENOUGH COINS", 20, 0xFFFF9A9A);
            if (human[i]) snd(Sfx.BUZZ);
            return;
        }
        gold -= c0;
        if (tk[k] < 0) {
            tk[k] = menu[i];
            tl[k] = 1;
            tOwner[k] = i;
        } else tl[k]++;
        tc[k] = 0.5f;
        grow[k] = 1;
        built[i]++;
        score[i] += 6;
        deed(i, Progress.TOWERS, 1);
        fx.stars(px[k], py[k] - 20, T_COL[tk[k]], 9);
        fx.say(px[k], py[k] - 90, tl[k] == 1 ? TOWER[tk[k]] : Tr.f("LEVEL #", tl[k]), 24, T_COL[tk[k]]);
        snd(Sfx.BUILD);
    }

    protected float ready(int i, int k) {
        int p = pad(i);
        return k == 0 ? 1 : p >= 0 ? cost(p, menu[i]) == 0 ? 0.02f : clamp(gold / (float) cost(p, menu[i]), 0.02f, 1) : 1 - clamp(art[i] / 7, 0, 1);
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (!up(i)) return;
        want[i] -= dt;
        if (want[i] < 0) {
            want[i] = rr(0.8f, 1.6f);
            errand[i] = -1;
            // Robots leave a reserve to the people and share the work.
            int people = 0;
            for (int j = 0; j < n; j++) if (human[j]) people++;
            int spare = gold - (people > 0 ? 60 : 0) - i * 15;
            float best = 0;
            for (int k = 0; k < PADS; k++) {
                boolean taken = false;
                for (int j = 0; j < n; j++) taken |= j != i && errand[j] == k;
                if (taken) continue;
                int kind = tk[k] < 0 ? new int[]{ARROW, CANNON, FROST, ARROW, TESLA, CANNON, BELL, TESLA}[(k * 5 + towers() * 3) % 8] : tk[k], c0 = cost(k, kind);
                if (c0 == 0 || c0 > spare) continue;
                float v = (tk[k] < 0 ? 1.5f : 1.1f / tl[k]) * near(k) / (1 + dist(x[i], y[i], px[k], py[k]) / 700) + rr(0, 0.2f);
                if (v > best) {
                    best = v;
                    errand[i] = k;
                    menu[i] = kind;
                }
            }
        }
        float gx, gy;
        // Each robot guards its own stretch of the road.
        float post = W * (0.24f + 0.19f * i);
        int e = nearest(x[i], y[i], 1e9f), k = errand[i];
        if (e >= 0 && Math.abs(ex[e] - post) > W * 0.2f && human[0] == human[i]) e = nearest(post, y[i], W * 0.22f);
        if (k >= 0) {
            gx = px[k];
            gy = py[k] + 30;
            if (pad(i) == k) {
                button(i, 1, true);
                button(i, 1, false);
                errand[i] = -1;
            }
        } else if (e >= 0) {
            float a0 = ang(x[i] - ex[e], y[i] - ey[e]);
            gx = ex[e] + cos(a0) * 80;
            gy = ey[e] + sin(a0) * 80;
        } else {
            gx = post;
            gy = 380 + i % 2 * 60;
        }
        float dx = gx - x[i], dy = gy - y[i], l = Math.max(1, dist(0, 0, dx, dy)), q = l < 18 ? 0 : 1;
        botX[i] += (dx / l * q - botX[i]) * Math.min(1, dt * 8);
        botY[i] += (dy / l * q - botY[i]) * Math.min(1, dt * 8);
        stick(i, botX[i], botY[i]);
        boolean close = e >= 0 && dist(x[i], y[i], ex[e], ey[e]) < 150;
        if (pad(i) < 0) {
            button(i, 0, close);
            if (close && art[i] <= 0 && chance(0.03f)) {
                button(i, 1, true);
                button(i, 1, false);
            }
        }
    }

    int towers() {
        int k = 0;
        for (int q : tk) if (q >= 0) k++;
        return k;
    }

    /** How much road can be reached from a place. */
    float near(int k) {
        float s = 0;
        for (float[] r : way) for (int q = 2; q < r.length; q += 2) for (int z = 0; z < 8; z++) {
            float u = z / 8f, qx = r[q - 2] + (r[q] - r[q - 2]) * u, qy = r[q - 1] + (r[q + 1] - r[q - 1]) * u;
            if (dist(qx, qy, px[k], py[k]) < 190) s += 0.12f;
        }
        return 0.3f + s;
    }

    int nearest(float x0, float y0, float range) {
        int b0 = -1;
        float best = range;
        for (int e = 0; e < E; e++) if (on[e]) {
            float d = dist(x0, y0, ex[e], ey[e]);
            if (d < best) {
                best = d;
                b0 = e;
            }
        }
        return b0;
    }

    /** The goose that has come furthest within reach. */
    int first(float x0, float y0, float range) {
        int b0 = -1;
        float best = -1;
        for (int e = 0; e < E; e++) if (on[e] && ex[e] > 0 && along[e] > best && dist(x0, y0, ex[e], ey[e]) < range + G_R[ek[e]]) {
            best = along[e];
            b0 = e;
        }
        return b0;
    }

    // ---------------------------------------------------------------- time

    protected void update(float dt) {
        clocks(dt);
        banner -= dt;
        gateHit -= dt;
        if (gone >= 0) {
            gone += dt;
            if (gone > 2) finish();
        }
        boolean quiet = queued == toCome && living() == 0;
        if (quiet) {
            float was = rest;
            rest -= dt;
            if (wave > 0 && was > 9.99f && rest <= 9.99f) {
                int gift = 20 + wave * 5;
                gold += gift;
                fx.say(W / 2, H / 2 - 90, Tr.f("WAVE # HELD! +#", wave, gift), 44, GOLD);
                snd(Sfx.WIN);
                for (int i = 0; i < n; i++) if (human[i]) deeds[Progress.SIEGE] = Math.max(deeds[Progress.SIEGE], wave);
            }
            if (rest <= 0 && gone < 0) startWave();
        } else {
            rest = 10;
            comeIn -= dt;
            if (toCome < queued && comeIn <= 0) {
                int k = queue[toCome++];
                come(k);
                comeIn = (k == SMALL ? 0.22f : k == GIANT ? 2 : Math.max(0.28f, 0.95f - wave * 0.025f)) * rr(0.7f, 1.3f);
                if (chance(0.15f)) snd(Sfx.HONK);
            }
        }
        for (int i = 0; i < n; i++) builder(i, dt);
        for (int k = 0; k < PADS; k++) if (tk[k] >= 0) tower(k, dt);
        for (int e = 0; e < E; e++) if (on[e]) march(e, dt);
        for (int k = 0; k < B; k++) if (bt[k] > 0) flight(k, dt);
    }

    void builder(int i, float dt) {
        cool[i] -= dt;
        art[i] -= dt;
        swing[i] -= dt;
        safe[i] -= dt;
        if (back[i] > 0) {
            back[i] -= dt;
            if (back[i] <= 0) {
                hp[i] = 100;
                x[i] = W - 170;
                y[i] = way[0][way[0].length - 1] + 70;
                safe[i] = 2;
            }
            return;
        }
        hp[i] = Math.min(100, hp[i] + dt * 4);
        vx[i] += (sx[i] * 250 - vx[i]) * Math.min(1, dt * 12);
        vy[i] += (sy[i] * 250 - vy[i]) * Math.min(1, dt * 12);
        x[i] = clamp(x[i] + vx[i] * dt, 118, W - 70);
        y[i] = clamp(y[i] + vy[i] * dt, 70, H - 34);
        for (int j = 0; j < i; j++) if (up(j)) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d < 42 && d > 0.1f) {
                float o = (42 - d) / 2 / d;
                x[i] += (x[i] - x[j]) * o;
                y[i] += (y[i] - y[j]) * o;
            }
        }
        for (int k = 0; k < PADS; k++) if (tk[k] >= 0) {
            float d = dist(x[i], y[i], px[k], py[k] - 6);
            if (d < 32 && d > 0.1f) {
                x[i] = px[k] + (x[i] - px[k]) / d * 32;
                y[i] = py[k] - 6 + (y[i] - py[k] + 6) / d * 32;
            }
        }
        float m = dist(0, 0, sx[i], sy[i]);
        int p = pad(i), e = nearest(x[i], y[i], 150);
        if (m > 0.25f) aim[i] = turn(aim[i], ang(sx[i], sy[i]), dt * 11);
        if (a[i] && cool[i] <= 0 && (p < 0 || tk[p] >= 0)) {
            cool[i] = 0.34f;
            swing[i] = 0.18f;
            if (e >= 0) aim[i] = ang(ex[e] - x[i], ey[e] - y[i]);
            for (int q = 0; q < E; q++) if (on[q] && dist(x[i], y[i], ex[q], ey[q]) < 92 + G_R[ek[q]] && (Math.abs(adiff(ang(ex[q] - x[i], ey[q] - y[i]), aim[i])) < 1.1f || dist(x[i], y[i], ex[q], ey[q]) < 40)) {
                strike(q, power(), i);
                if (ek[q] != GIANT) stun[q] = Math.max(stun[q], 0.12f);
            }
            if (!mute) Sfx.play(Sfx.SWORD, human[i] ? 0.55f : 0.25f, rr(0.9f, 1.1f));
        }
    }

    void tower(int k, float dt) {
        grow[k] = Math.max(0, grow[k] - dt * 3);
        shoot[k] = Math.max(0, shoot[k] - dt * 5);
        tc[k] -= dt;
        int kind = tk[k], lv = tl[k];
        float range = T_RANGE[kind] * (1 + 0.09f * (lv - 1)), dmg = T_DMG[kind] * (float) Math.pow(1.62, lv - 1);
        int e = first(px[k], py[k] - 30, range);
        if (e >= 0) ta[k] = turn(ta[k], ang(ex[e] - px[k], ey[e] - py[k] + 40), dt * 12);
        if (e < 0 || tc[k] > 0) return;
        tc[k] = T_RATE[kind] * (float) Math.pow(0.92, lv - 1);
        shoot[k] = 1;
        switch (kind) {
            case ARROW: shot(k, e, 0.16f, dmg); soft(Sfx.ARROW, 0.3f); break;
            case CANNON: shot(k, e, 0.45f, dmg); soft(Sfx.SHOTGUN, 0.35f); break;
            case FROST: shot(k, e, 0.22f, dmg); soft(Sfx.MAGIC, 0.25f); break;
            case TESLA: {
                float x0 = px[k], y0 = py[k] - 78;
                int last = -1;
                for (int q = 0; q < 2 + lv && e >= 0; q++) {
                    zap(x0, y0, ex[e], ey[e]);
                    x0 = ex[e];
                    y0 = ey[e];
                    last = e;
                    strike(e, dmg * (1 - q * 0.12f), tOwner[k]);
                    e = -1;
                    float best = 150;
                    for (int w = 0; w < E; w++) if (on[w] && w != last && dist(x0, y0, ex[w], ey[w]) < best && hit[w] <= 0) {
                        best = dist(x0, y0, ex[w], ey[w]);
                        e = w;
                    }
                }
                soft(Sfx.ZAP, 0.4f);
                break;
            }
            default:
                fx.wave(px[k], py[k] - 30, range, GOLD);
                for (int w = 0; w < E; w++) if (on[w] && dist(px[k], py[k], ex[w], ey[w]) < range) {
                    if (ek[w] != GIANT) stun[w] = Math.max(stun[w], 0.45f + lv * 0.12f);
                    strike(w, dmg, tOwner[k]);
                }
                gold += lv;
                soft(Sfx.BELL, 0.4f);
        }
    }

    void soft(int id, float v) {
        if (!mute) Sfx.play(id, v, rr(0.9f, 1.12f));
    }

    void shot(int k, int e, float time0, float dmg) {
        for (int q = 0; q < B; q++) if (bt[q] <= 0) {
            bk[q] = tk[k];
            bg[q] = e;
            bo[q] = k;
            bs[q] = bt[q] = time0 + dist(px[k], py[k], ex[e], ey[e]) / 1400;
            b0x[q] = px[k];
            b0y[q] = py[k] - 62;
            bx[q] = ex[e];
            by[q] = ey[e];
            bd[q] = dmg;
            return;
        }
    }

    void flight(int k, float dt) {
        bt[k] -= dt;
        int e = bg[k];
        if (on[e] && bk[k] != CANNON) {
            bx[k] = ex[e];
            by[k] = ey[e] - 8;
        }
        if (bt[k] > 0) return;
        int who = tOwner[bo[k]];
        if (bk[k] == CANNON) {
            float r = 62 + tl[bo[k]] * 9;
            fx.burst(bx[k], by[k], 0xFFFFB04F, 9, 260);
            fx.wave(bx[k], by[k], r, 0xFFFFD23F);
            soft(Sfx.BOOM, 0.3f);
            for (int q = 0; q < E; q++) if (on[q] && ek[q] != WINGS && dist(bx[k], by[k], ex[q], ey[q]) < r + G_R[ek[q]]) strike(q, bd[k], who);
        } else if (on[e]) {
            if (bk[k] == FROST) {
                float r = 40 + tl[bo[k]] * 10;
                fx.puff(bx[k], by[k], 0xCCBFF0FF);
                for (int q = 0; q < E; q++) if (on[q] && dist(bx[k], by[k], ex[q], ey[q]) < r) {
                    cold[q] = 1.6f + tl[bo[k]] * 0.3f;
                    strike(q, bd[k], who);
                }
            } else strike(e, bd[k], who);
        }
    }

    void zap(float x0, float y0, float x1, float y1) {
        zn = (zn + 1) % Z;
        zx[zn] = x0;
        zy[zn] = y0;
        zu[zn] = x1;
        zv[zn] = y1;
        zt[zn] = t + 0.16f;
    }

    void strike(int e, float d, int i) {
        if (!on[e] || ex[e] < 40) return;
        if (ek[e] == HELMET) d = Math.max(d * 0.35f, d - 7 * (float) Math.pow(1.1, wave));
        ehp[e] -= d;
        hit[e] = 0.09f;
        if (ehp[e] > 0) return;
        on[e] = false;
        int k = ek[e];
        gold += G_GOLD[k];
        kills[i]++;
        score[i] += k == GIANT ? 20 : 1;
        deed(i, Progress.MONSTERS, 1);
        fx.burst(ex[e], ey[e], WHITE, k == GIANT ? 40 : 8, k == GIANT ? 560 : 240);
        fx.say(ex[e], ey[e] - 24, "+" + G_GOLD[k], k == GIANT ? 34 : 17, GOLD);
        soft(k == GIANT ? Sfx.CRASH : Sfx.HONK, k == GIANT ? 1 : 0.3f);
        if (k == GIANT) {
            fx.shake = 18;
            for (int q = 0; q < n; q++) deed(q, Progress.BOSSES, 1);
        }
        if (k == BOOM) {
            // it goes off and takes its friends along
            fx.wave(ex[e], ey[e], 100, 0xFFFF8A2E);
            soft(Sfx.BOOM, 0.7f);
            for (int q = 0; q < E; q++) if (on[q] && dist(ex[e], ey[e], ex[q], ey[q]) < 100) strike(q, 40 * (float) Math.pow(1.1, wave), i);
        }
    }

    void march(int e, float dt) {
        int k = ek[e];
        hit[e] -= dt;
        cold[e] -= dt;
        stun[e] -= dt;
        act[e] -= dt;
        if (k == NURSE && act[e] < 0) {
            act[e] = 3;
            fx.wave(ex[e], ey[e], 110, 0xFF7CF29A);
            for (int q = 0; q < E; q++) if (on[q] && dist(ex[e], ey[e], ex[q], ey[q]) < 120) ehp[q] = Math.min(emax[q], ehp[q] + emax[q] * 0.16f);
        }
        if (stun[e] > 0) return;
        float sp = G_SPEED[k] * (cold[e] > 0 ? 0.5f : 1) * (1 + Math.min(0.35f, wave * 0.012f)), gx, gy;
        float[] r = way[road[e]];
        if (k == WINGS) {
            gx = r[r.length - 2];
            gy = r[r.length - 1] + sin(t * 1.4f + e) * 60;
        } else {
            gx = r[leg[e] * 2];
            gy = r[leg[e] * 2 + 1];
        }
        float dx = gx - ex[e], dy = gy - ey[e], l = dist(0, 0, dx, dy);
        if (l < 14 && k != WINGS && leg[e] < r.length / 2 - 1) leg[e]++;
        l = Math.max(1, l);
        ex[e] += dx / l * sp * dt;
        ey[e] += dy / l * sp * dt;
        along[e] += sp * dt;
        if (Math.abs(dx) > 8) face[e] = dx > 0 ? 1 : -1;
        // They bite whoever stands in the way.
        for (int i = 0; i < n; i++) if (up(i) && safe[i] <= 0 && k != WINGS && dist(x[i], y[i], ex[e], ey[e]) < G_R[k] + 24) {
            hp[i] -= k == GIANT ? 35 : 9;
            safe[i] = 0.6f;
            float q = Math.max(1, dist(x[i], y[i], ex[e], ey[e]));
            vx[i] = (x[i] - ex[e]) / q * 330;
            vy[i] = (y[i] - ey[e]) / q * 330;
            if (human[i]) {
                snd(Sfx.CHOMP);
                if (!mute) Sfx.vibrate(25);
            }
            if (hp[i] <= 0) {
                back[i] = 5;
                fx.say(x[i], y[i] - 50, "HONKED!", 30, 0xFFFF8A8A);
                fx.burst(x[i], y[i], COL[i], 16, 400);
                snd(Sfx.LOSE);
            }
        }
        if (ex[e] > r[r.length - 2] - 20) {
            on[e] = false;
            gate -= G_BITE[k];
            gateHit = 0.5f;
            fx.shake = 12;
            snd(Sfx.CRASH);
            snd(Sfx.HONK);
            if (!mute) Sfx.vibrate(60);
            if (gate <= 0 && gone < 0) {
                gate = 0;
                gone = 0;
                snd(Sfx.LOSE);
                fx.flash = 1;
            }
        }
    }

    // ---------------------------------------------------------------- picture

    private Bitmap plate;
    /** Pixels per unit of the painted ground. */
    private static float ps0() {
        return fine ? 1.3f : 0.75f;
    }

    private void paintField() {
        plate = Bitmap.createBitmap(Math.round(W * ps0()), Math.round(H * ps0()), Bitmap.Config.RGB_565);
        Canvas c = new Canvas(plate);
        c.scale(ps0(), ps0());
        float keep = res;
        res = ps0();
        java.util.Random r = new java.util.Random(level + 6);
        int[] g0 = {0xFF7CC85C, 0xFFF0CE86, 0xFFE6F2FC}, g1 = {0xFF58A848, 0xFFDDB066, 0xFFBCD6F0}, rd = {0xFFD8B078, 0xFFC8904E, 0xFF9FB6CE}, rim = {0xFFB08A54, 0xFFA06E38, 0xFF7F98B4};
        gbox(c, 0, 0, W, H, 0, g0[level], g1[level]);
        for (int k = 0; k < 40; k++) glow(c, r.nextFloat() * W, r.nextFloat() * H, 70 + r.nextFloat() * 130, k % 2 == 0 ? 0x33FFFFFF : 0x22205020);
        Scene.skin(c, level == 0 ? Scene.GRASS : level == 1 ? Scene.SAND : Scene.SNOWY, 0, 0, W, H, 0);
        if (level == 0) Scene.grass(c, 0, 0, W, H, 120, 0xFF6AB850, r);
        if (level == 2) {
            // the river under the bridges
            gbox(c, W * 0.42f, 0, W * 0.5f, H, 0, 0xFF6FB8E8, 0xFF4F98D8);
            for (int k = 0; k < 22; k++) line(c, W * 0.43f + r.nextFloat() * 70, r.nextFloat() * H, W * 0.44f + r.nextFloat() * 70, r.nextFloat() * H, 3, 0x55FFFFFF);
        }
        for (int pass = 0; pass < 3; pass++) for (float[] w : way) for (int q = 2; q < w.length; q += 2) line(c, w[q - 2], w[q - 1], w[q], w[q + 1], new float[]{84, 72, 40}[pass], pass == 0 ? rim[level] : pass == 1 ? rd[level] : light(rd[level], 0.12f));
        // pebbles, and ruts of the carts
        for (float[] w : way) for (int q = 2; q < w.length; q += 2) {
            float ux = w[q] - w[q - 2], uy = w[q + 1] - w[q - 1], ul = Math.max(1, dist(0, 0, ux, uy));
            for (int e = -1; e <= 1; e += 2) line(c, w[q - 2] - uy / ul * e * 13, w[q - 1] + ux / ul * e * 13, w[q] - uy / ul * e * 13, w[q + 1] + ux / ul * e * 13, 5, 0x22402008);
            for (int z = 0; z < ul / 3; z++) {
                float u = r.nextFloat(), o = r.nextFloat() * 70 - 35, z0 = 1 + r.nextFloat() * 2.4f, x0 = w[q - 2] + ux * u - uy / ul * o, y0 = w[q - 1] + uy * u + ux / ul * o;
                circ(c, x0, y0, z0, z % 3 == 0 ? 0x66FFFFFF : 0x44402008);
            }
        }
        for (float[] w : way) for (int q = 2; q < w.length; q += 2) for (int z = 0; z < 7; z++) {
            float u = r.nextFloat(), x0 = w[q - 2] + (w[q] - w[q - 2]) * u + (r.nextFloat() - 0.5f) * 50, y0 = w[q - 1] + (w[q + 1] - w[q - 1]) * u + (r.nextFloat() - 0.5f) * 50;
            oval(c, x0, y0, 6, 4, shade(rd[level], 0.16f));
        }
        if (level == 2) for (float[] w : way) for (int e = -1; e <= 1; e += 2) {
            float y0 = w[7] + e * 42;
            line(c, W * 0.41f, y0, W * 0.51f, y0, 9, 0xFF8A5A34);
            for (int z = 0; z < 5; z++) obox(c, W * 0.412f + z * W * 0.022f, y0 - 9, W * 0.412f + z * W * 0.022f + 8, y0 + 9, 2, 0xFFA8703C);
        }
        for (int k = 0; k < PADS; k++) {
            oval(c, px[k], py[k] + 6, 50, 33, 0x55201020);
            oval(c, px[k], py[k], 47, 30, INK);
            oval(c, px[k], py[k] - 2, 43, 27, 0xFFB9BCCB);
            oval(c, px[k], py[k] - 4, 34, 20, 0xFFD0D3E0);
            for (int z = 0; z < 10; z++) line(c, px[k] + cos(z * 0.628f) * 35, py[k] - 3 + sin(z * 0.628f) * 21, px[k] + cos(z * 0.628f) * 43, py[k] - 2 + sin(z * 0.628f) * 27, 2, 0x66403A58);
            for (int z = 0; z < 9; z++) circ(c, px[k] + r.nextFloat() * 50 - 25, py[k] - 4 + r.nextFloat() * 24 - 12, 1 + r.nextFloat() * 1.6f, 0x44403A58);
        }
        // decoration where nothing else is
        for (int tries = 0, put = 0; tries < 500 && put < 46; tries++) {
            float x0 = 30 + r.nextFloat() * (W - 60), y0 = 60 + r.nextFloat() * (H - 80);
            boolean free = x0 < W - 200 || y0 < 200 || y0 > 520;
            for (float[] w : way) for (int q = 2; q < w.length; q += 2) free &= seg(x0, y0, w[q - 2], w[q - 1], w[q], w[q + 1]) > 66;
            for (int k = 0; k < PADS; k++) free &= dist(x0, y0, px[k], py[k]) > 84;
            if (level == 2) free &= x0 < W * 0.39f || x0 > W * 0.53f;
            if (!free) continue;
            put++;
            float s = 0.5f + r.nextFloat() * 0.4f;
            if (put % 4 == 0) Scene.rock(c, x0, y0, s, level == 1 ? 0xFFC09060 : 0xFF9AA0B8);
            else if (level == 0) {
                if (put % 3 == 0) Scene.flower(c, x0, y0, 1, put % 2 == 0 ? 0xFFFF9BD2 : WHITE);
                else Scene.tree(c, x0, y0, s, put % 5 == 0 ? 0xFF6FC05A : 0xFF4F9F4A);
            } else if (level == 1) {
                if (put % 2 == 0) Scene.cactus(c, x0, y0, s);
                else Scene.palm(c, x0, y0, s * 0.9f);
            } else Scene.pine(c, x0, y0, s, 0xFF3F8F70, true);
        }
        res = keep;
    }

    /** Distance from a point to a stretch of road. */
    static float seg(float px0, float py0, float ax0, float ay0, float bx0, float by0) {
        float dx = bx0 - ax0, dy = by0 - ay0, u = clamp(((px0 - ax0) * dx + (py0 - ay0) * dy) / Math.max(1, dx * dx + dy * dy), 0, 1);
        return dist(px0, py0, ax0 + dx * u, ay0 + dy * u);
    }

    /** Geese as ready pictures: sort, step of the walk, hit or not. */
    private final Bitmap[] bird = new Bitmap[SORTS * 4];

    private Bitmap bird(int k, int step, boolean lit) {
        int id = k * 4 + step * 2 + (lit ? 1 : 0);
        if (bird[id] != null) return bird[id];
        Bitmap b = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
        bird[id] = b;
        Canvas c = new Canvas(b);
        float keep = res;
        res = 1.4f;
        c.translate(76, 96);
        c.rotate(step == 0 ? -4 : 4);
        goose(c, 0, 0, 40, 1, step == 1);
        if (k == HELMET || k == GIANT) {
            // iron pot and a shield
            float hx = 34, hy = -58;
            arc(c, hx, hy + 6, 17, 180, 180, 14, INK);
            arc(c, hx, hy + 6, 17, 180, 180, 9, k == GIANT ? GOLD : 0xFFAEB8D0);
            if (k == GIANT) for (int e = -1; e <= 1; e++) circ(c, hx + e * 14, hy - 16, 5, 0xFFFF5F6D);
            else obox(c, -8, -14, 18, 22, 8, 0xFFC98A3A);
        } else if (k == NURSE) {
            obox(c, -16, -12, 14, 14, 5, WHITE);
            line(c, -9, 1, 7, 1, 6, 0xFFE8344F);
            line(c, -1, -7, -1, 9, 6, 0xFFE8344F);
        } else if (k == BOOM) {
            circ(c, -6, 0, 17, INK);
            circ(c, -6, 0, 14, 0xFF4A4668);
            star(c, 6, -15, 9, step, GOLD);
        } else if (k == WINGS) for (int e = -1; e <= 1; e += 2) {
            float up0 = step == 0 ? -34 : 16;
            float[] p = {-8, -8, -34, up0 - 8, -58, up0, -36, up0 + 16, -4, 8};
            if (e > 0) for (int q = 0; q < p.length; q += 2) p[q] = -p[q] * 0.8f + 4;
            opoly(c, 0xFFF2F4FA, 5, p, 5);
        }
        if (lit) {
            Bitmap w = b.extractAlpha();
            android.graphics.Paint q = new android.graphics.Paint();
            q.setColor(0xCCFFFFFF);
            Canvas m = new Canvas(b);
            m.drawBitmap(w, 0, 0, q);
            w.recycle();
        }
        res = keep;
        return b;
    }

    @Override
    protected void world(Canvas c) {
        image(c, plate, 0, 0, W, H);
        float gx = way[0][way[0].length - 2], gy = way[0][way[0].length - 1];
        for (int i = 0; i < n; i++) if (up(i)) {
            int k = pad(i);
            if (k >= 0 && (human[i] || tk[k] >= 0)) {
                int kind = tk[k] < 0 ? menu[i] : tk[k];
                circ(c, px[k], py[k] - 20, T_RANGE[kind] * (1 + 0.09f * Math.max(0, tl[k] - 1)), alpha(T_COL[kind], 0.13f));
                ring(c, px[k], py[k] - 20, T_RANGE[kind] * (1 + 0.09f * Math.max(0, tl[k] - 1)), 3, alpha(T_COL[kind], 0.5f));
            }
        }
        fort(c, gx, gy);
        for (float y0 = 40; y0 < H + 40; y0 += 40) {
            for (int k = 0; k < PADS; k++) if (tk[k] >= 0 && py[k] >= y0 && py[k] < y0 + 40) tower(c, k);
            for (int e = 0; e < E; e++) if (on[e] && ek[e] != WINGS && ey[e] >= y0 && ey[e] < y0 + 40) honker(c, e);
            for (int i = 0; i < n; i++) if (up(i) && y[i] >= y0 && y[i] < y0 + 40) hero(c, i);
        }
        for (int e = 0; e < E; e++) if (on[e] && ek[e] == WINGS) honker(c, e);
        for (int k = 0; k < B; k++) if (bt[k] > 0) {
            float u = 1 - bt[k] / bs[k], qx = b0x[k] + (bx[k] - b0x[k]) * u, qy = b0y[k] + (by[k] - b0y[k]) * u - (bk[k] == CANNON ? sin(u * 3.14f) * 70 : 0);
            if (bk[k] == ARROW) {
                float a0 = ang(bx[k] - b0x[k], by[k] - b0y[k]);
                line(c, qx - cos(a0) * 15, qy - sin(a0) * 15, qx + cos(a0) * 8, qy + sin(a0) * 8, 6, INK);
                line(c, qx - cos(a0) * 14, qy - sin(a0) * 14, qx + cos(a0) * 7, qy + sin(a0) * 7, 3, 0xFFF4E8B8);
            } else if (bk[k] == CANNON) dot(c, qx, qy, 9, 0xFF3A3658);
            else {
                glow(c, qx, qy, 24, 0xCC7FD8FF);
                circ(c, qx, qy, 7, WHITE);
            }
        }
        for (int k = 0; k < Z; k++) if (zt[k] > t) {
            float x0 = zx[k], y0 = zy[k];
            for (int q = 1; q <= 4; q++) {
                float x1 = zx[k] + (zu[k] - zx[k]) * q / 4 + (q < 4 ? rr(-14, 14) : 0), y1 = zy[k] + (zv[k] - zy[k]) * q / 4 + (q < 4 ? rr(-14, 14) : 0);
                line(c, x0, y0, x1, y1, 7, 0xAA9A6CFF);
                line(c, x0, y0, x1, y1, 3, WHITE);
                x0 = x1;
                y0 = y1;
            }
        }
        for (int i = 0; i < n; i++) if (up(i)) plan(c, i);
        fx.draw(c);
        signs(c, gx, gy);
    }

    private void fort(Canvas c, float gx, float gy) {
        float s = gateHit > 0 ? rr(-3, 3) : 0;
        for (int e = -1; e <= 1; e += 2) {
            float y0 = gy + e * 86 + s;
            shadow(c, gx + 40, y0 + 44, 52);
            obox(c, gx, y0 - 60, gx + 84, y0 + 44, 8, 0xFFAEB4C8);
            for (int k = 0; k < 3; k++) obox(c, gx - 4 + k * 32, y0 - 78, gx + 20 + k * 32, y0 - 54, 3, 0xFFC4CADC);
            gbox(c, gx + 28, y0 - 34, gx + 56, y0 + 4, 12, 0xFF4A3A5E, 0xFF2A2038);
            line(c, gx + 42, y0 - 78, gx + 42, y0 - 122, 5, 0xFF7A5A3C);
            float w = sin(t * 5 + e) * 5;
            float[] p = {gx + 44, y0 - 120, gx + 84, y0 - 112 + w, gx + 44, y0 - 98};
            opoly(c, COL[(e + 1) / 2 * (n - 1)], 3, p, 3);
        }
        obox(c, gx + 18, gy - 48 + s, gx + 70, gy + 46 + s, 5, gateHit > 0 ? 0xFFFF8A6A : 0xFF9A6434);
        for (int k = 0; k < 4; k++) line(c, gx + 22, gy - 32 + k * 22 + s, gx + 66, gy - 32 + k * 22 + s, 3, 0xFF6A4020);
    }

    private void tower(Canvas c, int k) {
        int kind = tk[k], lv = tl[k], col = T_COL[kind];
        float x0 = px[k], y0 = py[k], g = 1 + grow[k] * 0.25f, w = 21 + lv * 2, h0 = (44 + lv * 5) * g;
        gbox(c, x0 - w - 5, y0 - h0 - 2, x0 + w + 5, y0 + 13, 9, INK, INK);
        gbox(c, x0 - w - 1, y0 - h0 + 2, x0 + w + 1, y0 + 9, 7, 0xFFD4D8E6, 0xFF8A90AA);
        for (int q = 0; q < 2; q++) rect(c, x0 - w, y0 - h0 * (0.3f + q * 0.33f), x0 + w, y0 - h0 * (0.3f + q * 0.33f) + 3, 0x44302840);
        for (int q = 0; q < lv; q++) star(c, x0 + (q - (lv - 1) / 2f) * 12, y0 + 3, 6.5f, 0, GOLD);
        float ty = y0 - h0 - 8, ca = cos(ta[k]), sa = sin(ta[k]), kick0 = shoot[k] * 7;
        switch (kind) {
            case ARROW:
                obox(c, x0 - w - 3, ty - 4, x0 + w + 3, ty + 9, 4, 0xFF9A6A3C);
                c.save();
                c.translate(x0 - ca * kick0, ty - 13 - sa * kick0);
                c.rotate(ta[k] * 57.3f);
                line(c, -14, 0, 20, 0, 9, INK);
                line(c, -13, 0, 19, 0, 5, 0xFFB07A44);
                arc(c, 4, 0, 19, -72, 144, 7, INK);
                arc(c, 4, 0, 19, -72, 144, 3.6f, col);
                c.restore();
                break;
            case CANNON:
                obox(c, x0 - w - 3, ty - 4, x0 + w + 3, ty + 9, 4, 0xFF6A6480);
                line(c, x0, ty - 10, x0 + ca * (30 - kick0), ty - 10 + sa * (30 - kick0), 25, INK);
                line(c, x0, ty - 10, x0 + ca * (29 - kick0), ty - 10 + sa * (29 - kick0), 18, 0xFF5A5478);
                dot(c, x0, ty - 10, 15, 0xFF7A749A);
                circ(c, x0, ty - 10, 6, col);
                break;
            case FROST:
                glow(c, x0, ty - 16, 44 + shoot[k] * 20, 0xAA7FD8FF);
                float z = sin(t * 2.5f + k) * 3;
                float[] p = {x0, ty - 44 + z, x0 + 15, ty - 18 + z, x0, ty + 4 + z, x0 - 15, ty - 18 + z};
                opoly(c, 0xFFBFF0FF, 5, p, 4);
                gpoly(c, 0xFFF4FDFF, 0xFF6FC0F0, p, 4);
                break;
            case TESLA:
                for (int q = 0; q < 3; q++) obox(c, x0 - 15 + q * 3, ty - 2 - q * 11, x0 + 15 - q * 3, ty + 7 - q * 11, 4, q % 2 == 0 ? 0xFFC98A4A : 0xFFA86A34);
                glow(c, x0, ty - 34, 34 + shoot[k] * 26, 0xCCB98CFF);
                dot(c, x0, ty - 34, 13, 0xFFE4D4FF);
                break;
            default:
                line(c, x0 - w, ty + 4, x0 - w, ty - 34, 6, 0xFF8A5A34);
                line(c, x0 + w, ty + 4, x0 + w, ty - 34, 6, 0xFF8A5A34);
                line(c, x0 - w - 5, ty - 36, x0 + w + 5, ty - 36, 8, 0xFFA8703C);
                c.save();
                c.rotate(sin(t * 18) * 26 * shoot[k], x0, ty - 34);
                float[] q = {x0 - 6, ty - 32, x0 + 6, ty - 32, x0 + 15, ty - 4, x0 - 15, ty - 4};
                opoly(c, GOLD, 4, q, 4);
                circ(c, x0, ty - 1, 5, 0xFFB07A1E);
                c.restore();
        }
    }

    private void honker(Canvas c, int e) {
        int k = ek[e], step = stun[e] > 0 ? 0 : (int) (t * (k == WINGS ? 7 : 5) + e * 0.7f) % 2;
        float r = G_R[k], s = r / 40, fly = k == WINGS ? 34 + sin(t * 4 + e) * 5 : 0, y0 = ey[e] - fly - (step == 1 && k != WINGS ? 3 : 0);
        shadow(c, ex[e], ey[e] + r * 0.8f, r * 0.9f);
        c.save();
        c.translate(ex[e], y0);
        c.scale(face[e] < 0 ? -s : s, s);
        image(c, bird(k, step, hit[e] > 0), -76, -96, 84, 64);
        c.restore();
        if (cold[e] > 0) circ(c, ex[e], y0, r * 1.2f, 0x667FD8FF);
        if (stun[e] > 0.15f) for (int q = 0; q < 3; q++) star(c, ex[e] + cos(t * 6 + q * 2.1f) * r, y0 - r * 1.7f + sin(t * 6 + q * 2.1f) * 5, 6, t * 5, GOLD);
        if (ehp[e] < emax[e]) {
            float w = k == GIANT ? 48 : 17;
            rect(c, ex[e] - w, y0 - r * 2.1f - 8, ex[e] + w, y0 - r * 2.1f - 3, 0xAA140A20);
            rect(c, ex[e] - w, y0 - r * 2.1f - 8, ex[e] - w + w * 2 * ehp[e] / emax[e], y0 - r * 2.1f - 3, 0xFFFF5F5F);
        }
    }

    private void hero(Canvas c, int i) {
        if (safe[i] > 0 && (int) (safe[i] * 16) % 2 == 0) return;
        float run = dist(0, 0, vx[i], vy[i]) > 60 ? Math.abs(sin(t * 15 + i)) * 6 : 0, sw = swing[i] > 0 ? swing[i] / 0.18f : 0, a0 = aim[i] + (sw > 0 ? 1.2f - 2.4f * (1 - sw) : 0.7f);
        shadow(c, x[i], y[i] + 25, 26);
        boolean behind = sin(aim[i]) < -0.2f;
        if (behind) hammer(c, x[i] + cos(aim[i]) * 19, y[i] + 6 - run + sin(aim[i]) * 13, a0);
        critter(c, i, x[i], y[i] - run, 25, cos(aim[i]), sin(aim[i]), a[i] ? ANGRY : HAPPY, 1, 1, clamp(vx[i] * 0.05f, -12, 12));
        if (!behind) hammer(c, x[i] + cos(aim[i]) * 19, y[i] + 6 - run + sin(aim[i]) * 13, a0);
        if (sw > 0) arc(c, x[i], y[i], 82, aim[i] * 57.3f - 55 + (1 - sw) * 30, 86, 14 * sw, alpha(WHITE, 0.75f * sw));
        if (hp[i] < 99) {
            box(c, x[i] - 25, y[i] - 54, x[i] + 25, y[i] - 46, 4, 0xCC140A20);
            box(c, x[i] - 23, y[i] - 52, x[i] - 23 + 46 * clamp(hp[i] / 100, 0.03f, 1), y[i] - 48, 2, COL[i]);
        }
    }

    private static void hammer(Canvas c, float x0, float y0, float a0) {
        c.save();
        c.translate(x0, y0);
        c.rotate(a0 * 57.3f);
        line(c, 0, 0, 34, 0, 8, INK);
        line(c, 1, 0, 33, 0, 4.5f, 0xFFB07A44);
        obox(c, 28, -14, 46, 14, 4, 0xFF9AA2BC);
        c.restore();
    }

    /** What the builder would put on this place. */
    private void plan(Canvas c, int i) {
        int k = pad(i);
        if (k < 0 || !human[i]) return;
        boolean flip = views > 1 && upsideDown(i);
        int kind = tk[k] < 0 ? menu[i] : tk[k], c0 = cost(k, kind);
        float x0 = clamp(px[k], 130, W - 130), y0 = clamp(py[k] + (flip ? 92 : -148), 60, H - 60);
        c.save();
        if (flip) c.rotate(180, x0, y0);
        obox(c, x0 - 122, y0 - 44, x0 + 122, y0 + 44, 14, 0xFF2E2450);
        frame(c, x0 - 122, y0 - 44, x0 + 122, y0 + 44, 14, 4, T_COL[kind]);
        String nm = tk[k] < 0 ? Tr.t(TOWER[kind]) : c0 == 0 ? Tr.t(TOWER[kind]) + "  " + Tr.t("MAX") : Tr.t(TOWER[kind]) + "  " + tl[k] + " > " + (tl[k] + 1);
        text(c, nm, x0 - 22, y0 - 23, fit(nm, 21, 180), T_COL[kind]);
        text(c, USE[kind], x0 - 6, y0 + 1, fit(USE[kind], 16, 210), 0xFFE6D9FF);
        if (c0 > 0) {
            circ(c, x0 + 82, y0 - 23, 9, GOLD);
            text(c, String.valueOf(c0), x0 + 103, y0 - 23, 19, gold >= c0 ? GOLD : 0xFFFF7A7A);
        }
        String how = tk[k] < 0 ? "HIT: OTHER TOWER   BUILD: OK" : c0 > 0 ? "BUILD: IMPROVE" : "THE BEST THERE IS";
        text(c, how, x0, y0 + 25, fit(how, 15, 220), WHITE);
        c.restore();
    }

    private void signs(Canvas c, float gx, float gy) {
        float w = 96;
        obox(c, gx - 36, gy - 158, gx - 36 + w + 8, gy - 132, 9, 0xFF2A1430);
        gbox(c, gx - 32, gy - 154, gx - 32 + w * Math.max(0.01f, gate / (float) gateMax), gy - 136, 6, 0xFFFF8A92, 0xFFE8344F);
        text(c, String.valueOf(gate), gx - 32 + w / 2, gy - 145, 16, WHITE);
        for (int side = 0; side < (views > 1 && table ? 2 : 1); side++) {
            c.save();
            if (side == 1) c.rotate(180, W / 2, H / 2);
            float y0 = views > 1 ? H - 24 : 26, x0 = W / 2 + (views > 1 ? 0 : -210);
            box(c, x0 - 150, y0 - 20, x0 + 150, y0 + 20, 13, 0x99140A24);
            boolean quiet = queued == toCome && living() == 0;
            text(c, quiet ? Tr.f("WAVE # IN #", wave + 1, (int) Math.ceil(rest)) : Tr.f("WAVE #", wave), x0 - 52, y0, 20, WHITE);
            circ(c, x0 + 68, y0, 10, INK);
            circ(c, x0 + 68, y0, 8, GOLD);
            text(c, String.valueOf(gold), x0 + 108, y0, 22, GOLD);
            c.restore();
        }
        if (banner > 0 && wave > 0) banner(c, wave % 5 == 0 ? "THE GIANT GOOSE!" : Tr.f("WAVE #", wave), H / 2 - 130, 78, wave % 5 == 0 ? 0xFFFF6B5A : WHITE);
        if (gone >= 0) otext(c, "THE GEESE ARE IN!", W / 2, H / 2, fit("THE GEESE ARE IN!", 76, W - 120), 0xFFFF8A6A);
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        float g = grip(v);
        if (human[i] && back[i] > 0) otext(c, Tr.f("BACK IN #", (int) Math.ceil(back[i])), w / 2, h * 0.5f, 28 * g, 0xFFFFB0B0);
        if (human[i] && t < 12) text(c, "STAND ON A STONE CIRCLE TO BUILD", w / 2, h - (views > 1 ? 58 : 16) * g, fit("STAND ON A STONE CIRCLE TO BUILD", 17 * g, w * 0.5f), WHITE);
    }

    @Override
    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) {
            int p = pad(i);
            if (p >= 0 && tk[p] < 0) {
                arc(c, x0, y0, s * 0.8f, 20, 280, s * 0.24f, col);
                arrow(c, x0 + s * 0.72f, y0 + s * 0.05f, s * 0.42f, 1.9f, col);
                return;
            }
            line(c, x0 - s * 0.7f, y0 + s * 0.8f, x0 + s * 0.3f, y0 - s * 0.3f, s * 0.28f, col);
            line(c, x0 - s * 0.15f, y0 - s * 0.75f, x0 + s * 0.8f, y0 + s * 0.2f, s * 0.55f, col);
        } else if (pad(i) >= 0) {
            box(c, x0 - s * 0.6f, y0 - s * 0.3f, x0 + s * 0.6f, y0 + s * 0.9f, 3, col);
            for (int e = -1; e <= 1; e++) box(c, x0 + e * s * 0.55f - s * 0.2f, y0 - s * 0.85f, x0 + e * s * 0.55f + s * 0.2f, y0 - s * 0.3f, 2, col);
        } else for (int q = 0; q < 2; q++) ring(c, x0, y0, s * (0.4f + q * 0.45f), s * 0.2f, col);
    }

    @Override
    public int result() {
        return wave;
    }

    @Override
    public String summary() {
        int k = 0;
        for (int i = 0; i < n; i++) k += kills[i];
        return Tr.f("WAVE #, # GEESE", wave, k);
    }

    @Override
    public String scoreText(int i) {
        return Tr.f("GEESE: #, TOWERS: #", kills[i], built[i]);
    }

    @Override
    public int poster() {
        return 60;
    }

    @Override
    public boolean posing() {
        int m = 0;
        for (int e = 0; e < E; e++) if (on[e] && ex[e] > 60) m += ek[e] == GIANT ? 8 : 1;
        return m > 17 && banner < 0 && towers() > 6;
    }
}
