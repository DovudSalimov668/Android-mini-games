package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Co-operative survival at night. Torches throw real light and shadow; between waves everybody picks an upgrade. */
public class Nightfall extends BigGame {
    static final float WW = 2080, WH = 1200;
    /** The dark ones. */
    static final int WALKER = 0, RUNNER = 1, SPITTER = 2, BURSTER = 3, BRUTE = 4, BAT = 5, BOSS = 6, GHOST = 7, HOPPER = 8, SHIELD0 = 9;
    static final float[] E_HP = {30, 20, 34, 26, 170, 14, 1500, 34, 40, 90}, E_SPEED = {74, 156, 66, 104, 58, 172, 80, 84, 60, 62}, E_R = {23, 19, 23, 23, 41, 15, 82, 23, 22, 27}, E_DMG = {10, 8, 9, 30, 24, 6, 30, 12, 16, 14};
    static final int[] E_COL = {0xFF3A3558, 0xFF54304E, 0xFF2F5548, 0xFF6A3A28, 0xFF2A3050, 0xFF3E2A5A, 0xFF281C40, 0xFF6A7AB0, 0xFF3A5A3A, 0xFF4A4A60};

    static final int U = 21, CHILL = 15, SHRAPNEL = 16, SPIKES = 17, WIND = 18, FORTUNE = 19, TURRET = 20, DAMAGE = 0, RAPID = 1, HEALTH = 2, SPEED = 3, PIERCE = 4, MULTI = 5, CRIT = 6, LEECH = 7, BLAST = 8, BLADES = 9, DRONE = 10, BOLT = 11, ARMOUR = 12, TORCH = 13, REGEN = 14;
    static final String[] UP = {"HEAVY BULLETS", "QUICK TRIGGER", "BIG HEART", "FAST PAWS", "PIERCING SHOTS", "SPLIT SHOT", "LUCKY HITS", "VAMPIRE", "DASH BLAST", "SPINNING BLADES", "DRONE", "CHAIN LIGHTNING", "THICK HIDE", "STRONG TORCH", "SELF-HEALING", "FROST BULLETS", "SHRAPNEL", "SPIKED COLLAR", "SECOND WIND", "FORTUNE", "SENTRY GUN"};
    static final String[] UP_TEXT = {"+20% damage", "+15% fire rate", "+30 health, full heal", "+10% speed", "bullets go through one more", "one more bullet per shot", "12% chance of triple damage", "kills give health", "dashing hurts everything near", "one more blade around you", "one more drone that shoots", "hits jump to the next one", "-12% damage taken", "you see further, more ammo", "health comes back by itself", "some hits freeze", "some hits explode", "whoever bites you gets hurt", "gets you up again once a night", "the fallen leave more behind", "a little gun stands where you stood"};
    static final int[] UP_COL = {0xFFFF6B5A, 0xFFFFB02E, 0xFFFF5F8A, 0xFF5FD98A, 0xFF9FE8FF, 0xFFFFD23F, 0xFFFFE27A, 0xFFD8304A, 0xFFFF8A2E, 0xFFC9D2E6, 0xFF5FB4FF, 0xFFB98CFF, 0xFF8A93AE, 0xFFFFF0A0, 0xFF7CF29A, 0xFF9FE8FF, 0xFFFF9A5A, 0xFFB9C04A, 0xFFFFC08A, 0xFF9BE86A, 0xFF8FA8D8};
    /** Every animal is born with one talent. */
    static final int[] TALENT = {SPEED, CRIT, REGEN, TORCH, HEALTH, RAPID, DAMAGE, DRONE, BLADES, BLAST, ARMOUR, MULTI, REGEN, PIERCE, TORCH, BOLT, DAMAGE, REGEN, SPIKES, SHRAPNEL, BLADES, CHILL, HEALTH, FORTUNE};

    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], aim = new float[4], hp = new float[4], max = new float[4], cool = new float[4], dash = new float[4], dashCool = new float[4],
            safe = new float[4], down = new float[4], help = new float[4], flash = new float[4], droneCool = new float[4], botDx = new float[4], botDy = new float[4];
    final int[] gun = new int[4], ammo = new int[4], kills = new int[4];
    final int[][] up = new int[4][U];

    static final int E = 84;
    final int[] ek = new int[E];
    final boolean[] on = new boolean[E];
    final float[] ex = new float[E], ey = new float[E], ehp = new float[E], emax = new float[E], hit = new float[E], act = new float[E], stun = new float[E], pushX = new float[E], pushY = new float[E], face = new float[E], charge = new float[E], bladeHit = new float[E];

    static final int B = 240;
    final float[] bx = new float[B], by = new float[B], bvx = new float[B], bvy = new float[B], bl = new float[B], bd = new float[B];
    final int[] bo = new int[B], bk = new int[B], bp = new int[B], bh = new int[B];

    static final int P = 12;
    final float[] px0 = new float[P], py0 = new float[P], pt = new float[P];
    /** 0..7 a gun, 8 medicine, 9 ammunition. */
    final int[] pk = new int[P];

    /** Round obstacles: position, radius, kind (0 pine, 1 rock, 2 car end, 3 lamp, 4 crate). */
    static final int O = 42;
    final float[] ox = new float[O], oy = new float[O], or = new float[O];
    final int[] ok = new int[O];
    int os;
    final float[] car = new float[12];
    int cars;

    int wave;
    float toSpawn, spawnIn, rest = 3, hard, camX, camY, zoom = 0.9f, supply = 12, banner;
    boolean choosing;
    final int[][] card = new int[4][3];
    final int[] pick = new int[4];
    final boolean[] chosen = new boolean[4];
    final float[] moved = new float[4];
    float gone = -1;
    int shotsHeard;
    final float[] ice = new float[E];
    final boolean[] winded = new boolean[4];
    /** Sentry guns: owner is the index / 3. */
    final float[] gx0 = new float[12], gy0 = new float[12], gt = new float[12], ga = new float[12], gc = new float[12];
    final float[] placeT = new float[4];
    int bossKind;

    public Nightfall() {
        coop = true;
        labelA = "FIRE";
        labelB = "DASH";
    }

    protected void init() {
        theme = -1;
        hard = new float[]{0.72f, 1, 1.35f, 1.8f}[level] * (0.4f + 0.6f * n);
        for (int i = 0; i < n; i++) {
            x[i] = WW / 2 + (i - (n - 1) / 2f) * 80;
            y[i] = WH / 2 + 30;
            max[i] = hp[i] = 100;
            aim[i] = -1.57f;
            up[i][TALENT[Look.of[i].animal % TALENT.length]] = 1;
            if (up[i][HEALTH] > 0) max[i] = hp[i] = 130;
        }
        if (stage == 0) {
            // three wrecked cars, lamps along the road, a wood around it
            for (int k = 0; k < 3; k++) {
                float x0 = 420 + k * 620 + rr(-60, 60), y0 = WH / 2 + (k % 2 == 0 ? -96 : 100), a0 = rr(-0.4f, 0.4f);
                car[cars * 3] = x0;
                car[cars * 3 + 1] = y0;
                car[cars++ * 3 + 2] = a0;
                for (int q = -1; q <= 1; q += 2) stand(x0 + cos(a0) * q * 34, y0 + sin(a0) * q * 34, 36, 2);
            }
            for (int k = 0; k < 4; k++) stand(240 + k * 530, WH / 2 + (k % 2 == 0 ? 165 : -165), 10, 3);
        } else if (stage == 1) {
            // rows of graves around a crypt
            stand(WW / 2, 210, 84, 8);
            for (int k = 0; k < 4; k++) stand(WW * (k % 2 == 0 ? 0.3f : 0.7f), WH * (k < 2 ? 0.34f : 0.72f), 10, 3);
            for (int row = 0; row < 3; row++) for (int k = 0; k < 6; k++) if ((k + row) % 5 != 2) stand(230 + k * 320 + rr(-20, 20), 420 + row * 260 + rr(-20, 20), 21, 5);
        } else {
            // a square between four houses
            float[][] h = {{520, 330}, {1560, 330}, {480, 940}, {1590, 930}};
            for (float[] q : h) {
                stand(q[0] - 48, q[1], 62, 7);
                stand(q[0] + 48, q[1], 62, 9);
            }
            for (int k = 0; k < 4; k++) stand(WW * (k % 2 == 0 ? 0.37f : 0.63f), WH * (k < 2 ? 0.38f : 0.66f), 10, 3);
            stand(WW / 2, WH * 0.27f, 30, 10);
            stand(WW * 0.2f, WH * 0.5f, 26, 10);
        }
        for (int tries = 0; os < O && tries < 900; tries++) {
            float x0 = rr(70, WW - 70), y0 = rr(90, WH - 60), r0 = tries % 3 == 0 ? rr(26, 38) : 22;
            if (stage == 0 && Math.abs(y0 - WH / 2) < 150 || dist(x0, y0, WW / 2, WH / 2) < 260) continue;
            boolean free = true;
            for (int q = 0; q < os; q++) free &= dist(x0, y0, ox[q], oy[q]) > or[q] + r0 + 74;
            if (free) stand(x0, y0, r0, tries % 3 == 0 ? 1 : tries % 7 == 0 ? 4 : stage == 1 ? 6 : 0);
        }
        camX = WW / 2;
        camY = WH / 2;
    }

    void stand(float x0, float y0, float r0, int k) {
        if (os >= O) return;
        ox[os] = x0;
        oy[os] = y0;
        or[os] = r0;
        ok[os++] = k;
    }

    // ---------------------------------------------------------------- players

    boolean alive(int i) {
        return down[i] <= 0 && !out[i];
    }

    protected void pressB(int i, boolean dn) {
        if (!dn || dashCool[i] > 0 || !alive(i) || choosing) return;
        float l = dist(0, 0, sx[i], sy[i]), dx = l > 0.2f ? sx[i] / l : cos(aim[i]), dy = l > 0.2f ? sy[i] / l : sin(aim[i]);
        dash[i] = 0.2f;
        dashCool[i] = 1.5f;
        safe[i] = Math.max(safe[i], 0.32f);
        vx[i] = dx * 880;
        vy[i] = dy * 880;
        snd(Sfx.WHOOSH);
        if (up[i][BLAST] > 0) boom(i, x[i], y[i], 120 + up[i][BLAST] * 20, 30 + 30 * up[i][BLAST], COL[i]);
    }

    protected void pressA(int i, boolean dn) {
        if (choosing && dn) choose(i);
    }

    protected float ready(int i, int k) {
        return k == 1 ? 1 - clamp(dashCool[i] / 1.5f, 0, 1) : gun[i] == 0 || choosing ? 1 : ammo[i] / (float) full(i, gun[i]);
    }

    int full(int i, int g) {
        return (int) (Guns.AMMO[g] * (1 + 0.35f * up[i][TORCH]));
    }

    int target(float x0, float y0, float a0, float range, boolean cone) {
        int b0 = -1;
        float best = 1e9f;
        for (int k = 0; k < E; k++) if (on[k]) {
            float d = dist(x0, y0, ex[k], ey[k]) - E_R[ek[k]];
            if (d > range) continue;
            if (cone) d *= 1 + 0.55f * Math.abs(adiff(ang(ex[k] - x0, ey[k] - y0), a0));
            if (d < best) {
                best = d;
                b0 = k;
            }
        }
        return b0;
    }

    void fire(int i) {
        int g = gun[i];
        cool[i] = Guns.RATE[g] / (1 + 0.15f * up[i][RAPID]);
        int shots = Guns.PELLETS[g] + up[i][MULTI];
        for (int k = 0; k < shots; k++) {
            float fan = g == Guns.SHOTGUN ? 0 : (k - (shots - 1) / 2f) * 0.11f;
            bullet(i, g, x[i] + cos(aim[i]) * 34, y[i] - 8 + sin(aim[i]) * 34, aim[i] + fan + rr(-1, 1) * Guns.SPREAD[g], Guns.DMG[g] * (1 + 0.2f * up[i][DAMAGE]));
        }
        flash[i] = 0.07f;
        vx[i] -= cos(aim[i]) * (g == Guns.SHOTGUN || g == Guns.ROCKET ? 150 : 14);
        vy[i] -= sin(aim[i]) * (g == Guns.SHOTGUN || g == Guns.ROCKET ? 150 : 14);
        if (g == Guns.SHOTGUN || g == Guns.ROCKET) fx.shake = Math.max(fx.shake, 5);
        if (!mute) Guns.sound(g, human[i] ? 0.8f : 0.45f);
        if (g > 0 && --ammo[i] <= 0) {
            gun[i] = 0;
            fx.say(x[i], y[i] - 60, "EMPTY!", 22, 0xFFFFB0A0);
            snd(Sfx.RELOAD);
        }
    }

    void bullet(int owner, int kind, float x0, float y0, float a0, float dmg) {
        for (int k = 0; k < B; k++) if (bl[k] <= 0) {
            bx[k] = x0;
            by[k] = y0;
            float v = kind >= 20 ? kind == 21 ? 330 : 270 : Guns.SPEED[kind];
            bvx[k] = cos(a0) * v;
            bvy[k] = sin(a0) * v;
            bl[k] = kind >= 20 ? 3.4f : Guns.RANGE[kind] / v;
            bd[k] = dmg;
            bo[k] = owner;
            bk[k] = kind;
            bp[k] = owner < 0 ? 0 : up[owner][PIERCE] + (kind == Guns.LASER ? 5 : kind == Guns.RIFLE ? 1 : kind == Guns.FLAMER ? 3 : 0);
            bh[k] = -1;
            return;
        }
    }

    void hurtPlayer(int i, float dmg, float fromX, float fromY) {
        if (safe[i] > 0 || !alive(i)) return;
        hp[i] -= dmg * (1 + wave * 0.06f) * (float) Math.pow(0.88, up[i][ARMOUR]) * new float[]{0.7f, 1, 1.2f, 1.45f}[level];
        safe[i] = 0.45f;
        float l = Math.max(1, dist(x[i], y[i], fromX, fromY));
        vx[i] += (x[i] - fromX) / l * 260;
        vy[i] += (y[i] - fromY) / l * 260;
        fx.burst(x[i], y[i], 0xFFFF4F5D, 8, 260);
        fx.shake = Math.max(fx.shake, 6);
        snd(Sfx.HIT);
        if (human[i] && !mute) Sfx.vibrate(30);
        if (hp[i] > 0) return;
        if (up[i][WIND] > 0 && !winded[i]) {
            winded[i] = true;
            hp[i] = max[i] * (0.35f + 0.15f * up[i][WIND]);
            safe[i] = 2;
            fx.wave(x[i], y[i], 180, 0xFFFFC08A);
            fx.say(x[i], y[i] - 60, "SECOND WIND!", 32, 0xFFFFC08A);
            snd(Sfx.POWER);
            return;
        }
        hp[i] = 0;
        down[i] = 1;
        help[i] = 0;
        fx.punch = 1;
        fx.say(x[i], y[i] - 60, "HELP!", 34, 0xFFFF6B6B);
        snd(Sfx.LOSE);
        if (human[i] && !mute) Sfx.vibrate(120);
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (choosing) {
            if (!chosen[i] && every(i, dt, 0.6f, 2)) {
                pick[i] = ri(3);
                choose(i);
            }
            return;
        }
        if (!alive(i)) return;
        int near0 = target(x[i], y[i], 0, 900, false);
        float want = Guns.RANGE[gun[i]] * 0.62f, mx = 0, my = 0;
        for (int k = 0; k < E; k++) if (on[k]) {
            float d = Math.max(1, dist(x[i], y[i], ex[k], ey[k]) - E_R[ek[k]]);
            if (d < 230) {
                float q = (230 - d) / 90;
                mx += (x[i] - ex[k]) / d * q;
                my += (y[i] - ey[k]) / d * q;
            }
        }
        for (int j = 0; j < n; j++) if (j != i && alive(j)) {
            float d = Math.max(1, dist(x[i], y[i], x[j], y[j]));
            if (d < 170) {
                mx += (x[i] - x[j]) / d * (170 - d) / 90;
                my += (y[i] - y[j]) / d * (170 - d) / 90;
            }
        }
        for (int k = 0; k < B; k++) if (bl[k] > 0 && bo[k] < 0 && dist(bx[k], by[k], x[i], y[i]) < 110) {
            mx += -bvy[k] / 300;
            my += bvx[k] / 300;
        }
        float gx = WW / 2, gy = WH / 2, pull = 0.25f;
        if (human[0]) {
            // Stay near the people.
            gx = x[0];
            gy = y[0];
            pull = dist(x[i], y[i], x[0], y[0]) > 380 ? 1.2f : 0.1f;
        }
        if (near0 >= 0 && dist(x[i], y[i], ex[near0], ey[near0]) > want) {
            gx = ex[near0];
            gy = ey[near0];
            pull = 0.5f;
        }
        for (int j = 0; j < n; j++) if (j != i && down[j] > 0) {
            gx = x[j];
            gy = y[j];
            pull = 1.6f;
        }
        for (int k = 0; k < P; k++) if (pt[k] > 0 && dist(x[i], y[i], px0[k], py0[k]) < 520 && (pk[k] == 8 ? hp[i] < max[i] * 0.6f : pk[k] == 9 ? gun[i] > 0 && ammo[i] < full(i, gun[i]) / 3 : Guns.RARE[pk[k]] >= Guns.RARE[gun[i]] && (gun[i] == 0 || ammo[i] < full(i, gun[i]) / 3))) {
            gx = px0[k];
            gy = py0[k];
            pull = 1.1f;
        }
        float l = Math.max(60, dist(gx, gy, x[i], y[i]));
        mx += (gx - x[i]) / l * pull;
        my += (gy - y[i]) / l * pull;
        for (int k = 0; k < os; k++) {
            float d = dist(x[i], y[i], ox[k], oy[k]) - or[k];
            if (d < 50) {
                mx += (x[i] - ox[k]) / (d + or[k]) * (50 - d) / 26;
                my += (y[i] - oy[k]) / (d + or[k]) * (50 - d) / 26;
            }
        }
        mx += clamp((160 - x[i]) / 60, 0, 2) - clamp((x[i] - WW + 160) / 60, 0, 2);
        my += clamp((160 - y[i]) / 60, 0, 2) - clamp((y[i] - WH + 160) / 60, 0, 2);
        botDx[i] += (mx - botDx[i]) * Math.min(1, dt * 7);
        botDy[i] += (my - botDy[i]) * Math.min(1, dt * 7);
        stick(i, botDx[i], botDy[i]);
        button(i, 0, near0 >= 0 && dist(x[i], y[i], ex[near0], ey[near0]) - E_R[ek[near0]] < Guns.RANGE[gun[i]] * 0.95f);
        if (near0 >= 0 && dist(x[i], y[i], ex[near0], ey[near0]) - E_R[ek[near0]] < 70 && chance(sk[i] * 0.2f)) {
            button(i, 1, true);
            button(i, 1, false);
        }
    }

    // ---------------------------------------------------------------- waves and upgrades

    void startWave() {
        wave++;
        banner = 2.6f;
        choosing = false;
        toSpawn = Math.min(150, (7 + wave * 4.5f) * hard);
        spawnIn = 0.6f;
        snd(Sfx.GONG);
        if (wave % 5 == 0) {
            bossKind = (wave / 5 - 1 + stage) % 3;
            spawn(BOSS);
            snd(Sfx.ROAR);
            toSpawn *= 0.55f;
        }
        for (int i = 0; i < n; i++) {
            a[i] = false;
            winded[i] = false;
            if (human[i]) deeds[Progress.WAVE] = Math.max(deeds[Progress.WAVE], wave);
        }
    }

    void deal() {
        choosing = true;
        rest = 13;
        for (int i = 0; i < n; i++) {
            chosen[i] = false;
            pick[i] = 1;
            if (down[i] > 0) {
                down[i] = 0;
                hp[i] = max[i] * 0.5f;
            }
            hp[i] = Math.min(max[i], hp[i] + max[i] * 0.2f);
            for (int k = 0; k < 3; k++) {
                boolean twin;
                do {
                    card[i][k] = ri(U);
                    twin = up[i][card[i][k]] >= 5 || (card[i][k] == DRONE || card[i][k] == TURRET || card[i][k] == WIND) && up[i][card[i][k]] >= 3;
                    for (int q = 0; q < k; q++) twin |= card[i][q] == card[i][k];
                } while (twin);
            }
        }
        snd(Sfx.WIN);
        for (int k = 0; k < 2 + n / 2; k++) item(k == 0 ? 8 : pickGun(), WW / 2 + rr(-420, 420), WH / 2 + rr(-240, 240));
    }

    int pickGun() {
        int g = 1 + ri(7);
        return Guns.RARE[g] > 1 + wave / 3 ? 1 + ri(3) : g;
    }

    void choose(int i) {
        if (chosen[i]) return;
        chosen[i] = true;
        int u = card[i][pick[i]];
        up[i][u]++;
        if (u == HEALTH) {
            max[i] += 30;
            hp[i] = max[i];
        }
        fx.say(x[i], y[i] - 66, UP[u], 26, UP_COL[u]);
        fx.stars(x[i], y[i], UP_COL[u], 9);
        snd(Sfx.POWER);
    }

    void item(int k, float x0, float y0) {
        for (int q = 0; q < P; q++) if (pt[q] <= 0) {
            pk[q] = k;
            pt[q] = 32;
            px0[q] = clamp(x0, 60, WW - 60);
            py0[q] = clamp(y0, 80, WH - 60);
            for (int z = 0; z < os; z++) if (dist(px0[q], py0[q], ox[z], oy[z]) < or[z] + 34) px0[q] = clamp(ox[z] + (px0[q] >= ox[z] ? 1 : -1) * (or[z] + 40), 60, WW - 60);
            fx.wave(px0[q], py0[q], 60, WHITE);
            return;
        }
    }

    void spawn(int kind) {
        for (int k = 0; k < E; k++) if (!on[k]) {
            on[k] = true;
            ek[k] = kind;
            // Out of the light: at the rim of the world, away from everybody.
            for (int tries = 0; tries < 20; tries++) {
                int s = ri(4);
                ex[k] = s == 0 ? -40 : s == 1 ? WW + 40 : rr(0, WW);
                ey[k] = s == 2 ? -40 : s == 3 ? WH + 40 : rr(0, WH);
                float d = 1e9f;
                for (int i = 0; i < n; i++) d = Math.min(d, dist(ex[k], ey[k], x[i], y[i]));
                if (d > 520) break;
            }
            ehp[k] = emax[k] = E_HP[kind] * (kind == BOSS ? hard * 0.75f * (float) Math.pow(1.1, wave - 1) : (0.8f + 0.2f * n) * (float) Math.pow(1.12, wave - 1));
            hit[k] = stun[k] = pushX[k] = pushY[k] = ice[k] = 0;
            act[k] = rr(1, 3);
            charge[k] = -1;
            return;
        }
    }

    // ---------------------------------------------------------------- fights

    void strike(int k, float dmg, int i, float fromX, float fromY, float push) {
        if (!on[k]) return;
        boolean crit = i >= 0 && chance(0.12f * up[i][CRIT]);
        if (crit) dmg *= 3;
        if (i >= 0) {
            if (chance(0.12f * up[i][CHILL])) ice[k] = ek[k] == BOSS ? 0.5f : 1.6f;
            // A shield only stops what comes from the front.
            if (ek[k] == SHIELD0 && ice[k] <= 0 && Math.abs(adiff(ang(fromX - ex[k], fromY - ey[k]), face[k])) < 1) dmg *= 0.25f;
            if (chance(0.07f * up[i][SHRAPNEL])) {
                fx.wave(ex[k], ey[k], 80, 0xFFFF9A5A);
                for (int e = 0; e < E; e++) if (e != k && on[e] && dist(ex[k], ey[k], ex[e], ey[e]) < 80 + E_R[ek[e]]) {
                    ehp[e] -= dmg * 0.7f + 10;
                    hit[e] = 0.12f;
                    if (ehp[e] <= 0) ehp[e] = 0.1f;
                }
            }
        }
        ehp[k] -= dmg;
        hit[k] = 0.12f;
        float l = Math.max(1, dist(fromX, fromY, ex[k], ey[k])), m = ek[k] == BOSS ? 0.04f : ek[k] == BRUTE ? 0.25f : 1;
        pushX[k] += (ex[k] - fromX) / l * push * m;
        pushY[k] += (ey[k] - fromY) / l * push * m;
        if (crit) fx.say(ex[k], ey[k] - 40, String.valueOf(Math.round(dmg)), 26, GOLD);
        if (i >= 0) score[i] += Math.min(dmg, Math.max(0, ehp[k] + dmg)) * 0.1f;
        if (ehp[k] > 0) return;
        on[k] = false;
        int t0 = ek[k];
        fx.burst(ex[k], ey[k], 0xFF8A5CFF, t0 == BOSS ? 60 : 12, t0 == BOSS ? 700 : 320);
        for (int q = 0; q < (t0 == BOSS ? 14 : 3); q++) fx.smoke(ex[k] + rr(-20, 20) * (t0 == BOSS ? 4 : 1), ey[k] + rr(-20, 20), 34, 0xAA2A1C44);
        if (t0 == BURSTER) boom(-1, ex[k], ey[k], 120, 34, 0xFFFF8A2E);
        if (t0 == BOSS) {
            snd(Sfx.ROAR);
            snd(Sfx.CRASH);
            fx.punch = 1;
            fx.flash = 1;
            fx.shake = 24;
            for (int q = 0; q < n; q++) deed(q, Progress.BOSSES, 1);
            for (int q = 0; q < 3; q++) item(q == 0 ? 8 : 4 + ri(4), ex[k] + rr(-120, 120), ey[k] + rr(-80, 80));
        } else snd(Sfx.SPLASH);
        if (i >= 0) {
            kills[i]++;
            deed(i, Progress.MONSTERS, 1);
            if (up[i][LEECH] > 0) hp[i] = Math.min(max[i], hp[i] + 2.5f * up[i][LEECH]);
        }
        if (chance((t0 == BRUTE ? 0.3f : 0.028f) * (i >= 0 ? 1 + 0.6f * up[i][FORTUNE] : 1))) item(chance(0.35f) ? 8 : chance(0.5f) ? 9 : pickGun(), ex[k], ey[k]);
    }

    void boom(int i, float x0, float y0, float r, float dmg, int col) {
        snd(Sfx.BOOM);
        fx.burst(x0, y0, 0xFFFFB04F, 16, r * 3.4f);
        fx.wave(x0, y0, r, col);
        fx.shake = Math.max(fx.shake, 10);
        for (int q = 0; q < 5; q++) fx.smoke(x0 + rr(-r, r) * 0.5f, y0 + rr(-r, r) * 0.5f, r * 0.45f, 0xCC3A2E4A);
        flare(x0, y0, r * 2.6f, 1.2f);
        for (int k = 0; k < E; k++) if (on[k] && dist(x0, y0, ex[k], ey[k]) < r + E_R[ek[k]]) strike(k, dmg, i, x0, y0, 420);
        if (i < 0) for (int j = 0; j < n; j++) if (dist(x0, y0, x[j], y[j]) < r) hurtPlayer(j, dmg, x0, y0);
    }

    /** Keeps a disc out of the obstacles; the result lands in q. */
    final float[] q2 = new float[2];

    void slide(float x0, float y0, float r) {
        for (int k = 0; k < os; k++) {
            float d = dist(x0, y0, ox[k], oy[k]), m = or[k] + r;
            if (d < m && d > 0.01f) {
                x0 = ox[k] + (x0 - ox[k]) / d * m;
                y0 = oy[k] + (y0 - oy[k]) / d * m;
            }
        }
        q2[0] = x0;
        q2[1] = y0;
    }

    protected void update(float dt) {
        clocks(dt);
        banner -= dt;
        shotsHeard = 0;
        for (int q = 0; q < L; q++) lt[q] -= dt;
        if (gone >= 0) {
            gone += dt;
            if (gone > 1.6f) finish();
        }
        players(dt);
        if (choosing) {
            rest -= dt;
            boolean all = true;
            for (int i = 0; i < n; i++) {
                all &= chosen[i];
                // The stick browses the cards, one step per push.
                moved[i] -= dt;
                if (human[i] && !chosen[i]) {
                    if (Math.abs(sx[i]) < 0.3f) moved[i] = 0;
                    else if (Math.abs(sx[i]) > 0.55f && moved[i] <= 0) {
                        float m = turned[i] && !split ? -1 : 1;
                        pick[i] = (int) clamp(pick[i] + (sx[i] * m > 0 ? 1 : -1), 0, 2);
                        moved[i] = 0.32f;
                        snd(Sfx.TICK);
                    }
                }
            }
            if (rest <= 0) for (int i = 0; i < n; i++) choose(i);
            if (all && rest > 1.4f) rest = 1.4f;
            if (rest <= 0) startWave();
        } else if (wave == 0) {
            rest -= dt;
            if (rest <= 0) startWave();
        } else {
            spawnIn -= dt;
            if (toSpawn > 0 && spawnIn <= 0) {
                spawnIn = Math.max(0.1f, 0.8f - wave * 0.045f) / (0.5f + hard * 0.5f) * rr(0.5f, 1.4f);
                int k = wave > 1 && chance(0.28f) ? RUNNER : wave > 2 && chance(0.16f) ? SPITTER : wave > 3 && chance(0.14f) ? BURSTER : wave > 4 && chance(0.1f) ? BRUTE : wave > 5 && chance(0.2f) ? BAT : wave > (stage == 1 ? 1 : 6) && chance(stage == 1 ? 0.24f : 0.12f) ? GHOST : wave > 4 && chance(0.14f) ? HOPPER : wave > 7 && chance(0.13f) ? SHIELD0 : WALKER;
                spawn(k);
                toSpawn -= k == BRUTE ? 4 : 1;
                if (chance(0.12f)) snd(Sfx.GROWL);
            }
            supply -= dt;
            if (supply < 0) {
                supply = rr(16, 24);
                item(chance(0.3f) ? 8 : pickGun(), rr(300, WW - 300), rr(200, WH - 200));
            }
            boolean any = toSpawn > 0;
            for (int k = 0; k < E; k++) any |= on[k];
            if (!any && gone < 0) deal();
        }
        enemies(dt);
        bullets(dt);
        for (int k = 0; k < P; k++) if (pt[k] > 0) {
            pt[k] -= dt;
            for (int i = 0; i < n; i++) if (alive(i) && dist(x[i], y[i], px0[k], py0[k]) < 48) {
                if (pk[k] == 8) {
                    if (hp[i] >= max[i]) continue;
                    hp[i] = Math.min(max[i], hp[i] + 45);
                    fx.say(x[i], y[i] - 60, "+45", 26, 0xFF7CF29A);
                    snd(Sfx.HEAL);
                } else if (pk[k] == 9) {
                    if (gun[i] == 0) continue;
                    ammo[i] = full(i, gun[i]);
                    snd(Sfx.RELOAD);
                } else {
                    gun[i] = pk[k];
                    ammo[i] = full(i, gun[i]);
                    fx.say(x[i], y[i] - 60, Guns.NAME[gun[i]], 26, Guns.TINT[gun[i]]);
                    snd(Sfx.RELOAD);
                }
                pt[k] = 0;
                fx.stars(px0[k], py0[k], WHITE, 5);
                break;
            }
        }
        // The camera holds all people; robots have to keep up.
        float l = 1e9f, r = -1e9f, t0 = 1e9f, b0 = -1e9f;
        boolean people = human[0];
        for (int i = 0; i < n; i++) if (human[i] == people) {
            l = Math.min(l, x[i]);
            r = Math.max(r, x[i]);
            t0 = Math.min(t0, y[i]);
            b0 = Math.max(b0, y[i]);
        }
        float z = clamp(Math.min(W / (r - l + 700), H / (b0 - t0 + 430)), people ? 0.74f : 0.8f, views > 1 ? 0.92f : 1.06f);
        zoom += (z - zoom) * Math.min(1, dt * 2.5f);
        float hw = W / 2 / zoom, hh = H / 2 / zoom;
        camX += (clamp((l + r) / 2, Math.min(hw, WW / 2) - 60, Math.max(WW - hw, WW / 2) + 60) - camX) * Math.min(1, dt * 4);
        camY += (clamp((t0 + b0) / 2, Math.min(hh, WH / 2) - 60, Math.max(WH - hh, WH / 2) + 60) - camY) * Math.min(1, dt * 4);
        // Nobody can run out of the picture.
        if (people) for (int i = 0; i < n; i++) if (human[i]) {
            x[i] = clamp(x[i], camX - hw + 44, camX + hw - 44);
            y[i] = clamp(y[i], camY - hh + 60, camY + hh - 44);
        }
    }

    void players(float dt) {
        int up0 = 0;
        for (int i = 0; i < n; i++) if (alive(i)) up0++;
        for (int i = 0; i < n; i++) {
            cool[i] -= dt;
            dash[i] -= dt;
            dashCool[i] -= dt;
            safe[i] -= dt;
            flash[i] -= dt;
            if (down[i] > 0) {
                boolean by0 = false;
                for (int j = 0; j < n; j++) by0 |= j != i && alive(j) && dist(x[i], y[i], x[j], y[j]) < 86;
                help[i] = clamp(help[i] + (by0 ? dt / 2.4f : -dt * 0.2f), 0, 1);
                if (help[i] >= 1) {
                    down[i] = 0;
                    hp[i] = max[i] * 0.45f;
                    safe[i] = 2;
                    fx.say(x[i], y[i] - 60, "BACK!", 30, 0xFF7CF29A);
                    snd(Sfx.HEAL);
                }
                continue;
            }
            if (up[i][REGEN] > 0) hp[i] = Math.min(max[i], hp[i] + 1.3f * up[i][REGEN] * dt);
            float sp = 215 * (1 + 0.1f * up[i][SPEED]) * (a[i] && !choosing ? 0.8f : 1), k = Math.min(1, dt * (dash[i] > 0 ? 2 : 11));
            boolean browse = choosing && human[i] && !chosen[i];
            vx[i] += ((browse ? 0 : sx[i]) * sp - vx[i]) * k;
            vy[i] += ((browse ? 0 : sy[i]) * sp - vy[i]) * k;
            slide(x[i] + vx[i] * dt, y[i] + vy[i] * dt, 22);
            x[i] = clamp(q2[0], 40, WW - 40);
            y[i] = clamp(q2[1], 60, WH - 40);
            if (dash[i] > 0) fx.puff(x[i], y[i] + 14, alpha(LIGHT[i], 0.7f));
            float m = dist(0, 0, sx[i], sy[i]);
            if (!choosing) {
                int e = a[i] ? target(x[i], y[i], m > 0.3f ? ang(sx[i], sy[i]) : aim[i], Guns.RANGE[gun[i]] + 60, true) : -1;
                float to = e >= 0 ? ang(ex[e] - x[i], ey[e] - y[i] + 6) : m > 0.25f ? ang(sx[i], sy[i]) : aim[i];
                aim[i] = turn(aim[i], to, dt * (e >= 0 ? 16 : 9));
                if (a[i] && cool[i] <= 0 && (e < 0 || Math.abs(adiff(aim[i], to)) < 0.35f)) fire(i);
            }
            if (up[i][TURRET] > 0 && !choosing && wave > 0) {
                placeT[i] -= dt;
                if (placeT[i] <= 0) {
                    placeT[i] = 11;
                    int slot = i * 3, oldest = slot;
                    for (int q = 0; q < Math.min(3, up[i][TURRET]); q++) if (gt[slot + q] < gt[oldest]) oldest = slot + q;
                    gx0[oldest] = x[i];
                    gy0[oldest] = y[i] + 10;
                    gt[oldest] = 32;
                    fx.puff(x[i], y[i], WHITE);
                    snd(Sfx.BUILD);
                }
            }
            for (int q = i * 3; q < i * 3 + 3; q++) if (gt[q] > 0) {
                gt[q] -= dt;
                gc[q] -= dt;
                int e = target(gx0[q], gy0[q], 0, 430, false);
                if (e < 0) continue;
                float to0 = ang(ex[e] - gx0[q], ey[e] - gy0[q]);
                ga[q] = turn(ga[q], to0, dt * 9);
                if (gc[q] <= 0 && Math.abs(adiff(ga[q], to0)) < 0.3f) {
                    gc[q] = 0.3f;
                    bullet(i, Guns.PISTOL, gx0[q] + cos(ga[q]) * 24, gy0[q] - 12 + sin(ga[q]) * 24, ga[q], 9 * (1 + 0.2f * up[i][DAMAGE]));
                }
            }
            // Drones float beside their owner and shoot by themselves.
            droneCool[i] -= dt;
            if (up[i][DRONE] > 0 && droneCool[i] <= 0) for (int q = 0; q < up[i][DRONE]; q++) {
                float dx = droneX(i, q), dy = droneY(i, q);
                int e = target(dx, dy, 0, 420, false);
                if (e < 0) continue;
                bullet(i, Guns.PISTOL, dx, dy, ang(ex[e] - dx, ey[e] - dy), 8 * (1 + 0.2f * up[i][DAMAGE]));
                droneCool[i] = 0.5f;
            }
            if (up[i][BLADES] > 0) for (int q = 0; q < up[i][BLADES]; q++) for (int e = 0; e < E; e++) {
                if (!on[e] || t < bladeHit[e] || dist(bladeX(i, q), bladeY(i, q), ex[e], ey[e]) > E_R[ek[e]] + 16) continue;
                bladeHit[e] = t + 0.3f;
                strike(e, 14 * (1 + 0.2f * up[i][DAMAGE]), i, x[i], y[i], 190);
                snd(Sfx.SLASH);
            }
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < i; j++) if (alive(i) && alive(j)) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d >= 46 || d < 0.1f) continue;
            float o = (46 - d) / 2;
            x[i] += (x[i] - x[j]) / d * o;
            y[i] += (y[i] - y[j]) / d * o;
            x[j] -= (x[i] - x[j]) / d * o;
            y[j] -= (y[i] - y[j]) / d * o;
        }
        if (up0 == 0 && gone < 0) {
            gone = 0;
            snd(Sfx.LOSE);
            fx.say(camX, camY, "THE NIGHT WINS", 80, 0xFFFF6B6B);
        }
    }

    float bladeX(int i, int q) { return x[i] + cos(t * 3.4f + q * 6.283f / up[i][BLADES]) * 82; }

    float bladeY(int i, int q) { return y[i] + sin(t * 3.4f + q * 6.283f / up[i][BLADES]) * 74; }

    float droneX(int i, int q) { return x[i] + cos(t * 0.9f + q * 2.1f + i) * 56; }

    float droneY(int i, int q) { return y[i] - 48 + sin(t * 1.7f + q * 2) * 12; }

    void enemies(float dt) {
        for (int k = 0; k < E; k++) if (on[k]) {
            int kind = ek[k], j = -1;
            float best = 1e9f;
            for (int i = 0; i < n; i++) if (alive(i)) {
                float d = dist(ex[k], ey[k], x[i], y[i]);
                if (d < best) {
                    best = d;
                    j = i;
                }
            }
            hit[k] -= dt;
            stun[k] -= dt;
            ice[k] -= dt;
            if (ice[k] <= 0) act[k] -= dt;
            float f = (float) Math.exp(-7 * dt);
            pushX[k] *= f;
            pushY[k] *= f;
            float sp = E_SPEED[kind] * (1 + Math.min(0.75f, wave * 0.03f)) * new float[]{0.86f, 1, 1.08f, 1.18f}[level], mx = 0, my = 0;
            if (j >= 0) {
                float a0 = ang(x[j] - ex[k], y[j] - ey[k]);
                if (kind == BAT) a0 += sin(t * 5 + k) * 0.8f;
                if (kind == RUNNER) a0 += sin(t * 2.2f + k * 2) * 0.45f;
                if (kind == SPITTER && best < 330) a0 += best < 240 ? 3.14f : 1.571f;
                face[k] = turn(face[k], a0, dt * (kind == SHIELD0 ? 2.4f : 7));
                if (kind == HOPPER) {
                    // crouches, then jumps a long way
                    if (act[k] < 0) act[k] = 1.5f;
                    sp = act[k] < 0.5f ? 430 : 0;
                    if (act[k] > 0.5f) face[k] = a0;
                }
                mx = cos(face[k]) * sp;
                my = sin(face[k]) * sp;
                if (kind == SPITTER && act[k] < 0 && best < 620) {
                    act[k] = rr(1.9f, 3);
                    bullet(-1, 20, ex[k], ey[k] - 10, ang(x[j] + vx[j] * 0.4f - ex[k], y[j] + vy[j] * 0.4f - ey[k]), E_DMG[kind]);
                    snd(Sfx.BUBBLE);
                }
                if (kind == BURSTER && best < 74) {
                    strike(k, 999, -1, ex[k], ey[k], 0);
                    continue;
                }
                if (kind == BOSS && bossKind == 1 && act[k] < 0 && charge[k] < 0) {
                    spider(k, j);
                } else if (kind == BOSS && bossKind == 2 && act[k] < 0 && charge[k] < 0) {
                    reaper(k, j);
                } else if (kind == BOSS) {
                    if (charge[k] >= 0) {
                        charge[k] += dt;
                        // 0.8 s of warning, then a rush in a straight line
                        if (charge[k] < 0.8f) mx = my = 0;
                        else {
                            mx = cos(stunA) * 760;
                            my = sin(stunA) * 760;
                            face[k] = stunA;
                            fx.smoke(ex[k], ey[k] + 50, 40, 0x883A2E4A);
                            if (charge[k] > 1.5f) {
                                charge[k] = -1;
                                fx.shake = 16;
                                snd(Sfx.BOOM);
                            }
                        }
                    } else if (act[k] < 0) {
                        act[k] = Math.max(1.3f, 3.3f - wave * 0.08f);
                        int q = ri(3);
                        if (q == 0) {
                            charge[k] = 0;
                            stunA = ang(x[j] - ex[k], y[j] - ey[k]);
                            snd(Sfx.ROAR);
                        } else if (q == 1) {
                            float s0 = rr(0, 1);
                            for (int z = 0; z < 14 + wave / 2; z++) bullet(-1, 20, ex[k], ey[k], s0 + z * 6.283f / (14 + wave / 2), 14);
                            snd(Sfx.LASER);
                        } else {
                            for (int z = 0; z < 3 + n; z++) {
                                spawn(RUNNER);
                                for (int e = E - 1; e >= 0; e--) if (on[e] && ek[e] == RUNNER && (ex[e] < 0 || ex[e] > WW || ey[e] < 0 || ey[e] > WH) && emax[e] == ehp[e]) {
                                    ex[e] = ex[k] + rr(-110, 110);
                                    ey[e] = ey[k] + rr(-90, 90);
                                    break;
                                }
                            }
                            snd(Sfx.GROWL);
                        }
                    }
                }
                if (best < E_R[kind] + 24) {
                    if (up[j][SPIKES] > 0 && safe[j] <= 0) strike(k, 22 * up[j][SPIKES], j, x[j], y[j], 200);
                    hurtPlayer(j, E_DMG[kind], ex[k], ey[k]);
                    if (!on[k]) continue;
                    pushX[k] -= cos(a0) * 130;
                    pushY[k] -= sin(a0) * 130;
                }
            }
            if (stun[k] > 0 || ice[k] > 0) mx = my = 0;
            // They jostle, but do not stand inside each other.
            for (int e = k + 1; e < E; e++) if (on[e]) {
                float dx = ex[k] - ex[e], dy = ey[k] - ey[e], m = (E_R[kind] + E_R[ek[e]]) * 0.85f;
                if (Math.abs(dx) > m || Math.abs(dy) > m) continue;
                float d = dist(0, 0, dx, dy);
                if (d > m || d < 0.1f) continue;
                float o = (m - d) * 0.25f, wa = kind == BOSS ? 0.05f : 1, wb = ek[e] == BOSS ? 0.05f : 1;
                ex[k] += dx / d * o * wa;
                ey[k] += dy / d * o * wa;
                ex[e] -= dx / d * o * wb;
                ey[e] -= dy / d * o * wb;
            }
            float nx = ex[k] + (mx + pushX[k]) * dt, ny = ey[k] + (my + pushY[k]) * dt;
            if (kind == BAT || kind == BOSS || kind == GHOST || kind == HOPPER) {
                ex[k] = nx;
                ey[k] = ny;
            } else {
                slide(nx, ny, E_R[kind] * 0.7f);
                ex[k] = q2[0];
                ey[k] = q2[1];
            }
            if (kind == BOSS) {
                ex[k] = clamp(ex[k], 60, WW - 60);
                ey[k] = clamp(ey[k], 80, WH - 60);
            }
        }
    }

    float stunA;

    /** The spider: webs that spread in fans, and a brood. */
    void spider(int k, int j) {
        act[k] = Math.max(1.1f, 2.6f - wave * 0.05f);
        float to = ang(x[j] - ex[k], y[j] - ey[k]);
        int q = ri(3);
        if (q == 0) for (int z = -4; z <= 4; z++) bullet(-1, 21, ex[k], ey[k], to + z * 0.16f, 12);
        else if (q == 1) {
            for (int z = 0; z < 4 + n; z++) spawnAt(RUNNER, ex[k] + rr(-120, 120), ey[k] + rr(-90, 90));
            snd(Sfx.GROWL);
        } else {
            // a leap onto somebody's head
            charge[k] = 0.35f;
            stunA = to;
        }
        if (q != 1) snd(Sfx.WHOOSH);
    }

    /** The reaper: is suddenly somewhere else, and throws rings of cold fire. */
    void reaper(int k, int j) {
        act[k] = Math.max(1.2f, 2.8f - wave * 0.05f);
        for (int q = 0; q < 6; q++) fx.smoke(ex[k] + rr(-50, 50), ey[k] + rr(-50, 50), 50, 0xCC2A1C44);
        float a0 = rr(0, 6.28f), d = rr(230, 330);
        ex[k] = clamp(x[j] + cos(a0) * d, 90, WW - 90);
        ey[k] = clamp(y[j] + sin(a0) * d, 110, WH - 90);
        for (int q = 0; q < 6; q++) fx.smoke(ex[k] + rr(-50, 50), ey[k] + rr(-50, 50), 50, 0xCC2A1C44);
        flare(ex[k], ey[k], 300, 0.8f);
        int m = 10 + wave / 2;
        for (int z = 0; z < m; z++) bullet(-1, 20, ex[k], ey[k], z * 6.283f / m + a0, 13);
        if (chance(0.4f)) for (int z = 0; z < 2 + n / 2; z++) spawnAt(GHOST, ex[k] + rr(-90, 90), ey[k] + rr(-90, 90));
        snd(Sfx.MAGIC);
    }

    void spawnAt(int kind, float x0, float y0) {
        for (int k = 0; k < E; k++) if (!on[k]) {
            spawn(kind);
            if (!on[k]) return;
            ex[k] = clamp(x0, 40, WW - 40);
            ey[k] = clamp(y0, 60, WH - 40);
            return;
        }
    }

    void bullets(float dt) {
        for (int k = 0; k < B; k++) if (bl[k] > 0) {
            bl[k] -= dt;
            float steps = bk[k] == Guns.LASER ? 3 : bk[k] == Guns.RIFLE ? 2 : 1;
            for (int s = 0; s < steps && bl[k] > 0; s++) {
                bx[k] += bvx[k] * dt / steps;
                by[k] += bvy[k] * dt / steps;
                boolean wall = false;
                if (bk[k] != Guns.LASER) for (int q = 0; q < os; q++) if (ok[q] != 3 && dist(bx[k], by[k], ox[q], oy[q]) < or[q] * 0.8f) wall = true;
                if (bo[k] >= 0) {
                    float reach = bk[k] == Guns.FLAMER ? 24 : 7;
                    for (int e = 0; e < E && bl[k] > 0; e++) {
                        if (!on[e] || bh[k] == e || dist(bx[k], by[k], ex[e], ey[e] - 6) > E_R[ek[e]] + reach) continue;
                        if (bk[k] == Guns.ROCKET) {
                            wall = true;
                            break;
                        }
                        bh[k] = e;
                        strike(e, bd[k], bo[k], bx[k] - bvx[k] * 0.05f, by[k] - bvy[k] * 0.05f, bk[k] == Guns.SHOTGUN ? 120 : 60);
                        fx.puff(bx[k], by[k], 0xCCB98CFF);
                        if (up[bo[k]][BOLT] > 0 && chance(0.18f * up[bo[k]][BOLT])) bolt(e, bo[k], bd[k] * 0.7f + 6);
                        if (bp[k]-- <= 0) bl[k] = 0;
                    }
                } else for (int i = 0; i < n; i++) if (alive(i) && dist(bx[k], by[k], x[i], y[i]) < 28) {
                    hurtPlayer(i, bd[k], bx[k], by[k]);
                    bl[k] = 0;
                }
                if (wall) {
                    bl[k] = 0;
                    if (bk[k] == Guns.ROCKET) boom(bo[k], bx[k], by[k], 130, bd[k], 0xFFFFB04F);
                    else fx.puff(bx[k], by[k], 0xCCFFFFFF);
                }
            }
            if (bl[k] <= 0 && bk[k] == Guns.ROCKET && bo[k] >= 0) bl[k] = 0;
        }
    }

    /** Lightning that jumps between three of them. */
    void bolt(int from, int i, float dmg) {
        float x0 = ex[from], y0 = ey[from];
        int last = from;
        for (int j = 0; j < 3; j++) {
            int b0 = -1;
            float best = 240;
            for (int e = 0; e < E; e++) if (on[e] && e != last && e != from && dist(x0, y0, ex[e], ey[e]) < best) {
                best = dist(x0, y0, ex[e], ey[e]);
                b0 = e;
            }
            if (b0 < 0) return;
            zap(x0, y0, ex[b0], ey[b0]);
            x0 = ex[b0];
            y0 = ey[b0];
            last = b0;
            strike(b0, dmg, i, x0, y0, 0);
        }
        snd(Sfx.ZAP);
    }

    static final int Z = 12;
    final float[] zx = new float[Z], zy = new float[Z], zu = new float[Z], zv = new float[Z], zt = new float[Z];
    int zn;

    void zap(float x0, float y0, float x1, float y1) {
        zn = (zn + 1) % Z;
        zx[zn] = x0;
        zy[zn] = y0;
        zu[zn] = x1;
        zv[zn] = y1;
        zt[zn] = t + 0.16f;
    }

    // ---------------------------------------------------------------- light

    static final int LW = 160, LH = 80, L = 10, RAYS = 41;
    private static Bitmap dark;
    private final int[] shade0 = new int[LW * LH];
    private final float[] bright = new float[LW * LH];
    /** Short flashes: explosions. */
    private final float[] lx = new float[L], ly = new float[L], lr = new float[L], lp = new float[L], lt = new float[L];
    private int ln;
    private final float[] depth = new float[RAYS];

    void flare(float x0, float y0, float r, float power) {
        ln = (ln + 1) % L;
        lx[ln] = x0;
        ly[ln] = y0;
        lr[ln] = r;
        lp[ln] = power;
        lt[ln] = 0.32f;
    }

    /** Adds a round light, in world units. */
    private void lamp(float x0, float y0, float r, float power) {
        float sx0 = W / zoom / LW, sy0 = H / zoom / LH, ox0 = camX - W / 2 / zoom, oy0 = camY - H / 2 / zoom;
        int a0 = Math.max(0, (int) ((x0 - r - ox0) / sx0)), a1 = Math.min(LW - 1, (int) ((x0 + r - ox0) / sx0)), b0 = Math.max(0, (int) ((y0 - r - oy0) / sy0)), b1 = Math.min(LH - 1, (int) ((y0 + r - oy0) / sy0));
        float k = 1 / (r * r);
        for (int j = b0; j <= b1; j++) {
            float dy = oy0 + (j + 0.5f) * sy0 - y0;
            for (int i = a0; i <= a1; i++) {
                float dx = ox0 + (i + 0.5f) * sx0 - x0, d = 1 - (dx * dx + dy * dy) * k;
                if (d > 0) bright[i + j * LW] += d * d * power;
            }
        }
    }

    /** Adds a torch beam that stops at trees and cars. */
    private void torch(int i, float reach) {
        float ca = cos(aim[i]), sa = sin(aim[i]), tan = 0.56f;
        for (int q = 0; q < RAYS; q++) {
            float s = (q / (RAYS - 1f) * 2 - 1) * tan, l = (float) Math.sqrt(1 + s * s), dx = (ca - sa * s) / l, dy = (sa + ca * s) / l, d = reach;
            for (int k = 0; k < os; k++) {
                if (ok[k] == 3) continue;
                float ax0 = ox[k] - x[i], ay0 = oy[k] - y[i], along = ax0 * dx + ay0 * dy;
                if (along < 0 || along > d + or[k]) continue;
                float off = ax0 * dy - ay0 * dx, r0 = or[k] * 0.8f;
                if (Math.abs(off) < r0) d = Math.min(d, along - (float) Math.sqrt(r0 * r0 - off * off) + 26);
            }
            depth[q] = d;
        }
        float sx0 = W / zoom / LW, sy0 = H / zoom / LH, ox0 = camX - W / 2 / zoom, oy0 = camY - H / 2 / zoom;
        int a0 = Math.max(0, (int) ((x[i] - reach - ox0) / sx0)), a1 = Math.min(LW - 1, (int) ((x[i] + reach - ox0) / sx0)), b0 = Math.max(0, (int) ((y[i] - reach - oy0) / sy0)), b1 = Math.min(LH - 1, (int) ((y[i] + reach - oy0) / sy0));
        for (int j = b0; j <= b1; j++) {
            float dy = oy0 + (j + 0.5f) * sy0 - y[i];
            for (int k = a0; k <= a1; k++) {
                float dx = ox0 + (k + 0.5f) * sx0 - x[i], f = dx * ca + dy * sa;
                if (f < 4) continue;
                float s = (dy * ca - dx * sa) / f;
                if (s < -tan || s > tan) continue;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                if (d > depth[(int) ((s / tan + 1) * 0.5f * (RAYS - 1) + 0.5f)]) continue;
                float e = 1 - Math.abs(s) / tan;
                bright[k + j * LW] += (1 - d / reach) * Math.min(1, e * 2.6f) * 1.25f;
            }
        }
    }

    private void darkness(Canvas c) {
        java.util.Arrays.fill(bright, choosing || wave == 0 ? 0.34f : 0.13f);
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            lamp(x[i], y[i], down[i] > 0 ? 130 : 190, 0.75f);
            if (down[i] <= 0) torch(i, 560 * (1 + 0.16f * up[i][TORCH]));
            if (flash[i] > 0) lamp(x[i] + cos(aim[i]) * 60, y[i] + sin(aim[i]) * 60, 260, 0.7f);
        }
        for (int k = 0; k < os; k++) if (ok[k] == 3) lamp(ox[k], oy[k] + 20, 300, (int) (t * 9 + k * 3) % 37 == 0 ? 0.2f : 0.8f);
        for (int k = 0; k < L; k++) if (lt[k] > 0) lamp(lx[k], ly[k], lr[k], lp[k] * lt[k] * 3.1f);
        for (int k = 0; k < P; k++) if (pt[k] > 0) lamp(px0[k], py0[k], 110, 0.4f);
        for (int k = 0; k < B; k++) if (bl[k] > 0 && (bk[k] == Guns.ROCKET || bk[k] == Guns.FLAMER && k % 3 == 0)) lamp(bx[k], by[k], 150, 0.4f);
        for (int k = 0; k < bright.length; k++) {
            float v = Math.min(1, bright[k]);
            shade0[k] = (int) ((1 - v) * 236) << 24 | 0x070416;
        }
        if (dark == null) dark = Bitmap.createBitmap(LW, LH, Bitmap.Config.ARGB_8888);
        dark.setPixels(shade0, 0, LW, 0, 0, LW, LH);
        image(c, dark, 0, 0, W, H);
    }

    // ---------------------------------------------------------------- picture

    /** The ground, painted once per game at a reduced size. */
    private Bitmap ground0;
    /** Pixels per unit of the painted ground. */
    private static float gs0() {
        return fine ? 1 : 0.6f;
    }

    private void paintGround() {
        ground0 = Bitmap.createBitmap((int) (WW * gs0()), (int) (WH * gs0()), Bitmap.Config.RGB_565);
        Canvas c = new Canvas(ground0);
        float keep = res;
        res = gs0();
        c.scale(gs0(), gs0());
        java.util.Random r = new java.util.Random(5);
        if (stage == 0) {
            gbox(c, 0, 0, WW, WH, 0, 0xFF4F7A55, 0xFF3F6650);
            for (int k = 0; k < 70; k++) glow(c, r.nextFloat() * WW, r.nextFloat() * WH, 90 + r.nextFloat() * 180, k % 2 == 0 ? 0x336FA060 : 0x3320382E);
            for (int k = 0; k < 900; k++) {
                float x0 = r.nextFloat() * WW, y0 = r.nextFloat() * WH;
                for (int q = -1; q <= 1; q++) line(c, x0, y0, x0 + q * 5, y0 - 12, 3, k % 3 == 0 ? 0xFF7FB06A : 0xFF35593F);
            }
            Scene.skin(c, Scene.GRASS, 0, 0, WW, WH, 0, 1.4f);
            Scene.grass(c, 0, 0, WW, WH, 260, 0xFF4A7552, r);
            // the road
            gbox(c, 0, WH / 2 - 96, WW, WH / 2 + 96, 0, 0xFF565B70, 0xFF474B60);
            Scene.skin(c, Scene.STONE, 0, WH / 2 - 96, WW, WH / 2 + 96, 0);
            for (int k = 0; k < 160; k++) circ(c, r.nextFloat() * WW, WH / 2 - 90 + r.nextFloat() * 180, 2 + r.nextFloat() * 4, 0x33202338);
            for (float x0 = 0; x0 < WW; x0 += 110) box(c, x0, WH / 2 - 5, x0 + 62, WH / 2 + 5, 2, 0xFFD8C878);
            for (int e = -1; e <= 1; e += 2) line(c, 0, WH / 2 + e * 96, WW, WH / 2 + e * 96, 8, 0xFF8A8FA8);
            for (int k = 0; k < 14; k++) {
                float x0 = r.nextFloat() * WW, y0 = WH / 2 + (r.nextFloat() - 0.5f) * 150;
                for (int q = 0; q < 4; q++) line(c, x0 + q * 14, y0 + q % 2 * 10, x0 + q * 14 + 14, y0 + (q + 1) % 2 * 10, 3, 0x66202338);
            }
            for (int k = 0; k < 26; k++) Scene.flower(c, r.nextFloat() * WW, r.nextFloat() * WH, 1, 0xFFB9A8E8);
        } else if (stage == 1) {
            gbox(c, 0, 0, WW, WH, 0, 0xFF4A5A5E, 0xFF38484A);
            for (int k = 0; k < 70; k++) glow(c, r.nextFloat() * WW, r.nextFloat() * WH, 90 + r.nextFloat() * 180, k % 2 == 0 ? 0x335F7A6A : 0x33202A30);
            for (int k = 0; k < 700; k++) {
                float x0 = r.nextFloat() * WW, y0 = r.nextFloat() * WH;
                for (int q = -1; q <= 1; q++) line(c, x0, y0, x0 + q * 5, y0 - 11, 3, k % 3 == 0 ? 0xFF6F8A74 : 0xFF33443E);
            }
            Scene.skin(c, Scene.GRASS, 0, 0, WW, WH, 0, 1.4f);
            Scene.grass(c, 0, 0, WW, WH, 220, 0xFF455A54, r);
            // gravel paths that cross in the middle
            for (int pass = 0; pass < 2; pass++) {
                int col = pass == 0 ? 0xFF6A6874 : 0xFF7E7B88;
                line(c, 0, WH / 2, WW, WH / 2, pass == 0 ? 104 : 84, col);
                line(c, WW / 2, 260, WW / 2, WH, pass == 0 ? 104 : 84, col);
                circ(c, WW / 2, WH / 2, pass == 0 ? 176 : 164, col);
            }
            for (int k = 0; k < 420; k++) {
                float x0 = r.nextFloat() * WW, y0 = WH / 2 - 40 + r.nextFloat() * 80;
                oval(c, x0, y0, 4, 3, k % 2 == 0 ? 0x44FFFFFF : 0x33000000);
            }
            ring(c, WW / 2, WH / 2, 120, 7, 0x55201830);
            for (int k = 0; k < 24; k++) circ(c, WW / 2 + cos(k * 0.262f) * 140, WH / 2 + sin(k * 0.262f) * 140, 9, 0x55201830);
            for (int row = 0; row < 3; row++) for (int k = 0; k < 6; k++) if ((k + row) % 5 != 2) box(c, 200 + k * 320, 430 + row * 260, 262 + k * 320, 520 + row * 260, 10, 0xFF4A4038);
        } else {
            gbox(c, 0, 0, WW, WH, 0, 0xFFB8C8E4, 0xFF9FB2D4);
            for (int k = 0; k < 80; k++) glow(c, r.nextFloat() * WW, r.nextFloat() * WH, 80 + r.nextFloat() * 170, k % 2 == 0 ? 0x66FFFFFF : 0x336A82B0);
            Scene.skin(c, Scene.SNOWY, 0, 0, WW, WH, 0, 1.8f);
            for (int pass = 0; pass < 2; pass++) {
                int col = pass == 0 ? 0xFF8A98B8 : 0xFF9CA9C6;
                line(c, 0, WH / 2, WW, WH / 2, pass == 0 ? 130 : 110, col);
                line(c, WW / 2, 0, WW / 2, WH, pass == 0 ? 130 : 110, col);
            }
            for (int k = 0; k < 60; k++) for (int q = 0; q < 6; q++) oval(c, k * 37 + 10, WH / 2 - 44 + q * 17, 13, 6, 0x33506080);
            for (int k = 0; k < 220; k++) oval(c, r.nextFloat() * WW, r.nextFloat() * WH, 9, 4, 0x55FFFFFF);
            for (int k = 0; k < 40; k++) {
                float x0 = r.nextFloat() * WW, y0 = r.nextFloat() * WH;
                for (int q = 0; q < 5; q++) oval(c, x0 + q * 22, y0 + (q % 2) * 10, 5, 4, 0x55607098);
            }
        }
        for (float x0 = 0; x0 < WW; x0 += 60) {
            for (int e = 0; e < 2; e++) glow(c, x0, e * WH, 120, 0xAA101828);
        }
        res = keep;
    }

    private static final Bitmap[] PROP = new Bitmap[12];

    /** Trees, rocks and cars as ready pictures. */
    private static void prop(Canvas c, int k, float x0, float y0, float r) {
        if (k == 9) return;
        if (k == 7) {
            Scene.house(c, x0 + 48, y0 + 52, 1.75f, 0xFFD8B48A, 0xFF7A5A8A, true);
            return;
        }
        if (k == 8) {
            // the crypt
            obox(c, x0 - 88, y0 - 96, x0 + 88, y0 + 62, 8, 0xFF7A8098);
            float[] p = {x0 - 104, y0 - 92, x0, y0 - 160, x0 + 104, y0 - 92};
            opoly(c, 0xFF8E94AE, 6, p, 3);
            gbox(c, x0 - 32, y0 - 40, x0 + 32, y0 + 62, 22, 0xFF1A1428, 0xFF0A0814);
            for (int e = -1; e <= 1; e += 2) obox(c, x0 + e * 58 - 12, y0 - 88, x0 + e * 58 + 12, y0 + 62, 4, 0xFFA4AAC2);
            line(c, x0, y0 - 134, x0, y0 - 106, 7, 0xFF5A6078);
            line(c, x0 - 10, y0 - 124, x0 + 10, y0 - 124, 7, 0xFF5A6078);
            return;
        }
        if (PROP[k] == null) {
            PROP[k] = Bitmap.createBitmap(200, 240, Bitmap.Config.ARGB_8888);
            Canvas m = new Canvas(PROP[k]);
            m.translate(100, 190);
            if (k == 0) Scene.pine(m, 0, 24, 1.55f, 0xFF3F9A6A, false);
            else if (k == 1) Scene.rock(m, 0, 0, 1.35f, 0xFF8A8FA8);
            else if (k == 4) Scene.crate(m, 0, -14, 34);
            else if (k == 3) {
                obox(m, -6, -150, 6, 12, 3, 0xFF4A4F68);
                obox(m, -6, -158, 44, -146, 4, 0xFF4A4F68);
                obox(m, 22, -148, 50, -136, 5, 0xFFFFF0A0);
                oval(m, 0, 14, 18, 7, 0xFF3A3E54);
            } else if (k == 5) {
                obox(m, -20, -56, 20, 10, 16, 0xFF9AA0B4);
                line(m, 0, -44, 0, -18, 6, 0xFF6A7088);
                line(m, -9, -35, 9, -35, 6, 0xFF6A7088);
                oval(m, 0, 12, 30, 8, 0xFF4A5A4E);
            } else if (k == 6) {
                // a dead tree
                for (int pass = 0; pass < 2; pass++) {
                    int col = pass == 0 ? INK : 0xFF5A4A54;
                    float w = pass == 0 ? 6 : 0;
                    line(m, 0, 12, 0, -80, 17 + w, col);
                    line(m, 0, -60, -44, -122, 10 + w, col);
                    line(m, 0, -74, 40, -138, 10 + w, col);
                    line(m, -26, -96, -58, -98, 6 + w, col);
                    line(m, 24, -112, 58, -110, 6 + w, col);
                    line(m, 0, -80, -4, -150, 8 + w, col);
                }
            } else if (k == 10) {
                for (int q = 0; q < 3; q++) dot(m, 0, 2 - q * 34, 28 - q * 7, 0xFFF4F8FF);
                poly(m, 0xFFFF8A2E, 0, -70, 22, -64, 0, -60);
                circ(m, -6, -74, 2.6f, INK);
                circ(m, 6, -74, 2.6f, INK);
                obox(m, -13, -108, 13, -84, 3, 0xFF3A3658);
                obox(m, -20, -88, 20, -82, 3, 0xFF3A3658);
            }
        }
        float s = k == 1 ? r / 36 : 1;
        image(c, PROP[k], x0 - 100 * s, y0 - 190 * s, x0 + 100 * s, y0 + 50 * s);
    }

    private void wreck(Canvas c, int k) {
        float x0 = car[k * 3], y0 = car[k * 3 + 1];
        int col = k == 0 ? 0xFFB8453F : k == 1 ? 0xFF4A78B8 : 0xFFC9A03A;
        glow(c, x0, y0 + 26, 110, 0x88000000);
        c.save();
        c.rotate(car[k * 3 + 2] * 57.3f, x0, y0);
        for (int e = -1; e <= 1; e += 2) for (int f = -1; f <= 1; f += 2) obox(c, x0 + e * 42 - 13, y0 + f * 34 - 7, x0 + e * 42 + 13, y0 + f * 34 + 7, 4, 0xFF2A2838);
        obox(c, x0 - 72, y0 - 34, x0 + 72, y0 + 34, 18, col);
        obox(c, x0 - 40, y0 - 28, x0 + 30, y0 + 28, 12, shade(col, 0.2f));
        gbox(c, x0 + 30, y0 - 25, x0 + 42, y0 + 25, 4, 0xFF9FD0E8, 0xFF4A6A8A);
        gbox(c, x0 - 50, y0 - 24, x0 - 41, y0 + 24, 4, 0xFF9FD0E8, 0xFF4A6A8A);
        for (int f = -1; f <= 1; f += 2) circ(c, x0 + 68, y0 + f * 24, 6, 0xFFFFF0B0);
        c.restore();
    }

    @Override
    protected void world(Canvas c) {
        if (ground0 == null) paintGround();
        rect(c, 0, 0, W, H, 0xFF0A0818);
        c.save();
        c.translate(W / 2, H / 2);
        c.scale(zoom, zoom);
        c.translate(-camX, -camY);
        image(c, ground0, 0, 0, WW, WH);
        for (int k = 0; k < P; k++) if (pt[k] > 0 && (pt[k] > 5 || (int) (pt[k] * 6) % 2 == 0)) {
            if (pk[k] < 8) Guns.drop(c, pk[k], px0[k], py0[k], 32);
            else {
                glow(c, px0[k], py0[k], 60, pk[k] == 8 ? 0x997CF29A : 0x99FFD23F);
                obox(c, px0[k] - 22, py0[k] - 18, px0[k] + 22, py0[k] + 16, 6, pk[k] == 8 ? WHITE : 0xFF7A8A4A);
                if (pk[k] == 8) {
                    line(c, px0[k] - 9, py0[k] - 1, px0[k] + 9, py0[k] - 1, 7, 0xFFE8344F);
                    line(c, px0[k], py0[k] - 10, px0[k], py0[k] + 8, 7, 0xFFE8344F);
                } else for (int q = -1; q <= 1; q++) box(c, px0[k] + q * 10 - 3, py0[k] - 10, px0[k] + q * 10 + 3, py0[k] + 8, 3, GOLD);
            }
        }
        for (int k = 0; k < cars; k++) wreck(c, k);
        for (int k = 0; k < 12; k++) if (gt[k] > 0 && k / 3 < n) {
            for (int e = -1; e <= 1; e++) line(c, gx0[k], gy0[k] - 8, gx0[k] + e * 17, gy0[k] + 13, 6, INK);
            dot(c, gx0[k], gy0[k] - 12, 12, light(COL[k / 3], 0.1f));
            line(c, gx0[k], gy0[k] - 12, gx0[k] + cos(ga[k]) * 24, gy0[k] - 12 + sin(ga[k]) * 24, 9, INK);
            line(c, gx0[k], gy0[k] - 12, gx0[k] + cos(ga[k]) * 23, gy0[k] - 12 + sin(ga[k]) * 23, 5, 0xFFB9C3D6);
        }
        // Everything that stands is drawn from back to front in bands.
        float top = camY - H / 2 / zoom - 120, bot = camY + H / 2 / zoom + 160, step = 46;
        for (float y0 = top; y0 < bot; y0 += step) {
            for (int k = 0; k < os; k++) if (ok[k] != 2 && oy[k] >= y0 && oy[k] < y0 + step) prop(c, ok[k], ox[k], oy[k], or[k]);
            for (int k = 0; k < E; k++) if (on[k] && ey[k] >= y0 && ey[k] < y0 + step) enemy(c, k);
            for (int i = 0; i < n; i++) if (!out[i] && y[i] >= y0 && y[i] < y0 + step) hero(c, i);
        }
        c.restore();
        darkness(c);
        c.save();
        c.translate(W / 2, H / 2);
        c.scale(zoom, zoom);
        c.translate(-camX, -camY);
        glowing(c);
        c.restore();
        if (wave > 0) {
            int left = Math.round(toSpawn);
            for (int k = 0; k < E; k++) if (on[k]) left++;
            sign(c, choosing ? Tr.f("WAVE # IN #", wave + 1, (int) Math.ceil(rest)) : Tr.f("WAVE #", wave) + "   \u2620 " + left);
        }
        if (banner > 0) {
            float z = Math.min(1, (2.6f - banner) * 4);
            banner(c, wave % 5 == 0 ? new String[]{"THE BEAST IS HERE", "THE SPIDER IS HERE", "THE REAPER IS HERE"}[bossKind] : Tr.f("WAVE #", wave), H / 2 - 150, 60 + 40 * z, wave % 5 == 0 ? 0xFFFF5F5F : WHITE);
        }
        for (int k = 0; k < E; k++) if (on[k] && ek[k] == BOSS) {
            obox(c, W / 2 - 300, 66, W / 2 + 300, 84, 8, 0xFF2A1430);
            gbox(c, W / 2 - 297, 69, W / 2 - 297 + 594 * Math.max(0.02f, ehp[k] / emax[k]), 81, 6, 0xFFFF7A8A, 0xFFB81E4A);
        }
    }

    private void sign(Canvas c, String s0) {
        if (views < 2) {
            otext(c, s0, W / 2, wave % 5 == 0 ? 108 : 84, 26, 0xFFD8D0FF);
            return;
        }
        otext(c, s0, W / 2 + 210, H / 2, 20, 0xFFD8D0FF);
    }

    private void hero(Canvas c, int i) {
        if (down[i] > 0) {
            shadow(c, x[i], y[i] + 20, 34);
            critter(c, i, x[i], y[i] + 6, 26, 0, 0, DIZZY, 1.1f, 0.85f, 74);
            return;
        }
        if (safe[i] > 0.05f && dash[i] <= 0 && (int) (safe[i] * 18) % 2 == 0) return;
        float run = dist(0, 0, vx[i], vy[i]) > 60 ? Math.abs(sin(t * 15 + i)) * 6 : 0;
        boolean behind = sin(aim[i]) < -0.2f;
        shadow(c, x[i], y[i] + 27, 28);
        float gx = x[i] + cos(aim[i]) * (25 - (flash[i] > 0 ? 6 : 0)), gy = y[i] + 6 + sin(aim[i]) * 18 - run;
        if (behind) Guns.draw(c, gun[i], gx, gy, aim[i], 22);
        critter(c, i, x[i], y[i] - run, 27, cos(aim[i]), sin(aim[i]), a[i] ? ANGRY : hp[i] < max[i] * 0.3f ? SCARED : CALM, 1, 1, clamp(vx[i] * 0.05f, -12, 12));
        if (!behind) Guns.draw(c, gun[i], gx, gy, aim[i], 22);
        for (int q = 0; q < up[i][DRONE]; q++) {
            float dx = droneX(i, q), dy = droneY(i, q);
            dot(c, dx, dy, 11, 0xFF6E7FA8);
            circ(c, dx + cos(aim[i]) * 4, dy + 1, 4.5f, light(COL[i], 0.3f));
            line(c, dx - 15, dy - 9, dx + 15, dy - 9, 3, 0x99FFFFFF);
        }
        for (int q = 0; q < up[i][BLADES]; q++) star(c, bladeX(i, q), bladeY(i, q), 19, t * 14, 0xFFDDE6F4);
    }

    /** A thing of darkness: a ragged body; its eyes are drawn later, on top of the night. */
    private void enemy(Canvas c, int k) {
        int kind = ek[k], col = hit[k] > 0 ? WHITE : E_COL[kind];
        float r = E_R[kind], w = t * (kind == RUNNER ? 14 : 8) + k, x0 = ex[k], y0 = ey[k] - (kind == BAT ? 26 : 0) - Math.abs(sin(w)) * r * 0.16f;
        shadow(c, ex[k], ey[k] + r * 0.9f, r);
        if (kind == BAT) {
            float f = sin(t * 24 + k) * 16;
            for (int e = -1; e <= 1; e += 2) {
                float[] p = {x0 + e * 6, y0 - 4, x0 + e * 30, y0 - 16 - f, x0 + e * 44, y0 - f * 0.4f, x0 + e * 26, y0 + 4, x0 + e * 8, y0 + 8};
                opoly(c, col, 5, p, 5);
            }
            circ(c, x0, y0, r + 2.5f, INK);
            circ(c, x0, y0, r, col);
            return;
        }
        if (kind == GHOST) {
            float[] p = {x0 - r, y0 + 22, x0 - r, y0 - 8, x0 - r * 0.5f, y0 - 26, x0 + r * 0.5f, y0 - 26, x0 + r, y0 - 8, x0 + r, y0 + 22, x0 + r * 0.45f, y0 + 12 + sin(w) * 5, x0, y0 + 23, x0 - r * 0.45f, y0 + 12 - sin(w) * 5};
            gpoly(c, hit[k] > 0 ? WHITE : 0xCCA8B8E8, 0x55606FB0, p, 9);
            return;
        }
        if (kind == HOPPER) y0 -= act[k] < 0.5f ? sin(act[k] * 6.28f) * 46 : 0;
        if (kind == BOSS && bossKind == 1) {
            // eight legs and a round back
            for (int e = -1; e <= 1; e += 2) for (int q = 0; q < 4; q++) {
                float lift = sin(t * 9 + q * 1.6f + e) * 11, kx = x0 + e * (r * 0.9f + q * 6), ky = y0 - 50 + q * 20 - lift, fx1 = x0 + e * (r * 1.7f), fy1 = y0 - 30 + q * 38;
                for (int pass = 0; pass < 2; pass++) {
                    line(c, x0 + e * 30, y0 + q * 8 - 10, kx, ky, pass == 0 ? 19 : 11, pass == 0 ? INK : 0xFF4A3A5E);
                    line(c, kx, ky, fx1, fy1, pass == 0 ? 16 : 9, pass == 0 ? INK : 0xFF5A4870);
                }
            }
            circ(c, x0 - cos(face[k]) * 40, y0 - 14 - sin(face[k]) * 30, r * 0.95f + 4, INK);
            circ(c, x0 - cos(face[k]) * 40, y0 - 14 - sin(face[k]) * 30, r * 0.95f, col);
            for (int q = 0; q < 3; q++) circ(c, x0 - cos(face[k]) * 40 + (q - 1) * 24, y0 - 22 - sin(face[k]) * 30, 9, 0xFFB03A5A);
        } else if (kind == BOSS && bossKind == 2) {
            float[] p = {x0 - r * 0.95f, y0 + 84 + sin(w * 0.5f) * 5, x0 - r * 0.7f, y0 - 60, x0, y0 - 104, x0 + r * 0.7f, y0 - 60, x0 + r * 0.95f, y0 + 84 - sin(w * 0.5f) * 5, x0 + 26, y0 + 66, x0, y0 + 88, x0 - 26, y0 + 66};
            opoly(c, col, 9, p, 8);
            float sx1 = x0 + 78, sy1 = y0 - 118;
            line(c, x0 + 58, y0 + 74, sx1, sy1, 14, INK);
            line(c, x0 + 58, y0 + 74, sx1, sy1, 8, 0xFF8A6A4A);
            arc(c, sx1 - 34, sy1 + 40, 54, 220, 105, 24, INK);
            arc(c, sx1 - 34, sy1 + 40, 54, 222, 100, 15, 0xFFD5DEEA);
            circ(c, x0, y0 - 40, 34, 0xFF0C0814);
            return;
        }
        if (kind == BOSS && bossKind == 0) {
            if (charge[k] >= 0 && charge[k] < 0.8f) line(c, x0, y0, x0 + cos(stunA) * 700, y0 + sin(stunA) * 700, 130, alpha(0xFFFF3A3A, 0.16f + 0.2f * charge[k]));
            for (int q = 0; q < 8; q++) {
                float a0 = q * 0.785f + t * 0.5f, m = r * (1.2f + 0.12f * sin(t * 6 + q));
                line(c, x0, y0, x0 + cos(a0) * m, y0 + sin(a0) * m * 0.8f, 26, INK);
                line(c, x0, y0, x0 + cos(a0) * m, y0 + sin(a0) * m * 0.8f, 17, col);
            }
            for (int e = -1; e <= 1; e += 2) {
                line(c, x0 + e * 34, y0 - 60, x0 + e * 74, y0 - 112, 15, 0xFF6A5A80);
                line(c, x0 + e * 58, y0 - 90, x0 + e * 100, y0 - 96, 11, 0xFF6A5A80);
                line(c, x0 + e * 66, y0 - 102, x0 + e * 58, y0 - 134, 9, 0xFF6A5A80);
            }
        }
        circ(c, x0, y0, r + 3, INK);
        circ(c, x0, y0, r, col);
        lit(c, x0, y0, r, r);
        for (int e = -1; e <= 1; e += 2) {
            float s = sin(w + e) * r * 0.24f;
            line(c, x0 + e * r * 0.7f, y0 + r * 0.1f, x0 + e * r * 0.7f + cos(face[k]) * r * 0.9f, y0 + r * 0.1f + sin(face[k]) * r * 0.7f + s, r * 0.36f, INK);
            line(c, x0 + e * r * 0.7f, y0 + r * 0.1f, x0 + e * r * 0.7f + cos(face[k]) * r * 0.9f, y0 + r * 0.1f + sin(face[k]) * r * 0.7f + s, r * 0.22f, col);
        }
        if (kind == BURSTER) glow(c, x0, y0, r * 1.5f, alpha(0xFFFF7A2E, 0.6f + 0.3f * sin(t * 12 + k)));
        if (kind == HOPPER) for (int e = -1; e <= 1; e += 2) line(c, x0 + e * r * 0.5f, y0 - r * 0.7f, x0 + e * r * 0.7f, y0 - r * 1.5f, 8, 0xFF5A7A4A);
        if (kind == SHIELD0) {
            c.save();
            c.translate(x0 + cos(face[k]) * 27, y0 + 4 + sin(face[k]) * 22);
            c.rotate(face[k] * 57.3f);
            obox(c, -6, -30, 8, 30, 6, 0xFF8A93B4);
            circ(c, 1, 0, 7, 0xFFFF6B5A);
            c.restore();
        }
        if (kind == BRUTE) for (int q = -1; q <= 1; q++) poly(c, 0xFF9A90B8, x0 + q * 18 - 8, y0 - r * 0.8f, x0 + q * 18 + 8, y0 - r * 0.8f, x0 + q * 22, y0 - r * 1.25f);
    }

    /** Eyes, shots and signs shine through the dark. */
    private void glowing(Canvas c) {
        for (int k = 0; k < E; k++) if (on[k]) {
            int kind = ek[k];
            float r = E_R[kind], x0 = ex[k] + cos(face[k]) * r * 0.3f, y0 = ey[k] - (kind == BAT ? 26 : 0) - r * 0.18f + sin(face[k]) * r * 0.2f, s = r * (kind == BOSS ? 0.17f : 0.2f);
            int col = kind == SPITTER ? 0xFF7CFF8A : kind == BURSTER ? 0xFFFFB02E : kind == BOSS ? 0xFFFF3A3A : 0xFFFF5F5F;
            for (int e = -1; e <= 1; e += 2) {
                glow(c, x0 + e * r * 0.34f, y0, s * 3.4f, alpha(col, 0.8f));
                circ(c, x0 + e * r * 0.34f, y0, s, light(col, 0.4f));
            }
            if (ice[k] > 0) circ(c, ex[k], ey[k], r * 1.15f, 0x887FD8FF);
            if (ehp[k] < emax[k] && kind != BOSS) {
                rect(c, ex[k] - r, ey[k] - r - 14, ex[k] + r, ey[k] - r - 9, 0xAA140A20);
                rect(c, ex[k] - r, ey[k] - r - 14, ex[k] - r + r * 2 * ehp[k] / emax[k], ey[k] - r - 9, 0xFFFF5F5F);
            }
        }
        for (int k = 0; k < B; k++) if (bl[k] > 0) {
            int g = bk[k];
            float vx0 = bvx[k], vy0 = bvy[k], l = dist(0, 0, vx0, vy0), len = g == Guns.LASER ? 110 : g == Guns.RIFLE ? 60 : 26;
            if (g == 21) {
                for (int q = 0; q < 3; q++) line(c, bx[k] + cos(q * 1.047f) * 13, by[k] + sin(q * 1.047f) * 13, bx[k] - cos(q * 1.047f) * 13, by[k] - sin(q * 1.047f) * 13, 3, 0xEEF0F4FF);
                ring(c, bx[k], by[k], 9, 2.5f, 0xEEF0F4FF);
            } else if (g == 20) {
                glow(c, bx[k], by[k], 30, 0xAA7CFF8A);
                circ(c, bx[k], by[k], 9, 0xFFD8FFB0);
            } else if (g == Guns.FLAMER) {
                float q = 1 - bl[k] * Guns.SPEED[g] / Guns.RANGE[g];
                circ(c, bx[k], by[k], 9 + q * 19, alpha(q < 0.4f ? 0xFFFFF0A0 : q < 0.7f ? 0xFFFFA22E : 0xFFFF4A1E, 0.7f - q * 0.5f));
            } else {
                int col = g == Guns.PISTOL ? 0xFFFFF0B0 : Guns.TINT[g];
                line(c, bx[k] - vx0 / l * len, by[k] - vy0 / l * len, bx[k], by[k], g == Guns.LASER ? 9 : g == Guns.ROCKET ? 12 : 5.5f, alpha(col, 0.55f));
                line(c, bx[k] - vx0 / l * len * 0.6f, by[k] - vy0 / l * len * 0.6f, bx[k], by[k], g == Guns.LASER ? 4 : 2.8f, WHITE);
                if (g == Guns.ROCKET) glow(c, bx[k] - vx0 / l * 20, by[k] - vy0 / l * 20, 44, 0xCCFF9A2E);
            }
        }
        for (int k = 0; k < Z; k++) if (zt[k] > t) {
            float x0 = zx[k], y0 = zy[k];
            for (int q = 1; q <= 5; q++) {
                float x1 = zx[k] + (zu[k] - zx[k]) * q / 5 + (q < 5 ? rr(-16, 16) : 0), y1 = zy[k] + (zv[k] - zy[k]) * q / 5 + (q < 5 ? rr(-16, 16) : 0);
                line(c, x0, y0, x1, y1, 6, 0x99B98CFF);
                line(c, x0, y0, x1, y1, 2.5f, WHITE);
                x0 = x1;
                y0 = y1;
            }
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            if (flash[i] > 0) star(c, x[i] + cos(aim[i]) * 52, y[i] + 4 + sin(aim[i]) * 46, 17 + rr(0, 9), rr(0, 3), 0xFFFFF0A0);
            if (down[i] > 0) {
                ring(c, x[i], y[i], 44, 8, 0x88200A18);
                arc(c, x[i], y[i], 44, -90, 360 * help[i], 8, 0xFF7CF29A);
                otext(c, "HELP!", x[i], y[i] - 62, 22, (int) (t * 4) % 2 == 0 ? 0xFFFF6B6B : WHITE);
                continue;
            }
            float w = 25, k = hp[i] / max[i];
            box(c, x[i] - w - 2, y[i] - 56, x[i] + w + 2, y[i] - 47, 4, 0xCC140A20);
            box(c, x[i] - w, y[i] - 54, x[i] - w + w * 2 * k, y[i] - 49, 2.5f, k < 0.3f ? 0xFFFF4F4F : COL[i]);
        }
        fx.draw(c);
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        float g = grip(v);
        if (choosing && human[i]) {
            cards(c, i, w, h, g);
            return;
        }
        if (!human[i]) return;
        float y0 = 26 * g + 6, x0 = 16 * g;
        box(c, x0 - 6, y0 - 17 * g, x0 + 236 * g, y0 + 43 * g, 12 * g, 0x77140A24);
        gbox(c, x0 + 2, y0 - 9 * g, x0 + 2 + 226 * g * Math.max(0.02f, hp[i] / max[i]), y0 + 9 * g, 6 * g, light(COL[i], 0.3f), COL[i]);
        text(c, Math.round(hp[i]) + " / " + Math.round(max[i]), x0 + 114 * g, y0, 16 * g, WHITE);
        Guns.draw(c, gun[i], x0 + 28 * g, y0 + 27 * g, 0, 20 * g);
        String s0 = Tr.t(Guns.NAME[gun[i]]) + (gun[i] == 0 ? "" : "  " + ammo[i]);
        text(c, s0, x0 + 142 * g, y0 + 27 * g, fit(s0, 17 * g, 160 * g), Guns.TINT[gun[i]]);
        int q = 0;
        for (int u = 0; u < U; u++) if (up[i][u] > 0) {
            float ux = x0 + 12 * g + q % 10 * 24 * g, uy = y0 + 60 * g + q / 10 * 25 * g;
            circ(c, ux, uy, 10.5f * g, 0xAA140A24);
            circ(c, ux, uy, 8.5f * g, UP_COL[u]);
            text(c, String.valueOf(up[i][u]), ux, uy, 11 * g, INK);
            q++;
        }
    }

    private void cards(Canvas c, int i, float w, float h, float g) {
        rect(c, 0, 0, w, h, 0x55100820);
        otext(c, chosen[i] ? "GET READY..." : "CHOOSE AN UPGRADE", w / 2, 34 * g + 8, 28 * g, GOLD);
        float cw = Math.min(200, w * 0.24f), ch = Math.min(h * 0.62f, cw * 1.25f), y0 = h * 0.5f - 6;
        for (int k = 0; k < 3; k++) {
            int u = card[i][k];
            boolean on0 = k == pick[i];
            if (chosen[i] && !on0) continue;
            float x0 = w / 2 + (k - 1) * (cw + 18), up0 = on0 ? 8 + sin(t * 5) * 3 : 0, l = x0 - cw / 2, t0 = y0 - ch / 2 - up0;
            if (on0) glow(c, x0, y0 - up0, cw * 0.95f, alpha(UP_COL[u], 0.9f));
            obox(c, l, t0, l + cw, t0 + ch, 14, on0 ? 0xFF4A3A80 : 0xFF2E2450);
            if (on0) frame(c, l, t0, l + cw, t0 + ch, 14, 5, UP_COL[u]);
            dot(c, x0, t0 + ch * 0.3f, cw * 0.18f, UP_COL[u]);
            symbol(c, u, x0, t0 + ch * 0.3f, cw * 0.1f);
            text(c, UP[u], x0, t0 + ch * 0.6f, fit(UP[u], cw * 0.12f, cw - 16), WHITE);
            para(c, UP_TEXT[u], x0, t0 + ch * 0.75f, cw * 0.085f, cw - 18, 0xFFCDBDF0);
        }
        if (!chosen[i]) text(c, "STICK: BROWSE   FIRE: TAKE", w / 2, y0 + ch / 2 + 24 * g, 17 * g, 0xFFCDBDF0);
    }

    private void symbol(Canvas c, int u, float x0, float y0, float s) {
        int d = 0xFF241A33;
        switch (u) {
            case HEALTH: heart(c, x0, y0, s, d); break;
            case REGEN:
                line(c, x0 - s, y0, x0 + s, y0, s * 0.6f, d);
                line(c, x0, y0 - s, x0, y0 + s, s * 0.6f, d);
                break;
            case SPEED: for (int k = -1; k <= 1; k++) arrow(c, x0 + k * s * 0.8f, y0, s * 0.7f, 0, d); break;
            case PIERCE: arrow(c, x0 + s * 0.6f, y0, s, 0, d); line(c, x0 - s * 1.2f, y0, x0 + s * 0.4f, y0, s * 0.35f, d); break;
            case MULTI: for (int k = -1; k <= 1; k++) arrow(c, x0 + s * 0.2f, y0 + k * s * 0.8f, s * 0.6f, k * 0.35f, d); break;
            case ARMOUR: goodIcon(c, SHIELD, x0, y0, s * 1.1f); break;
            case BOLT: goodIcon(c, FAST, x0, y0, s * 1.2f); break;
            case BLADES: star(c, x0, y0, s * 1.2f, 0.4f, d); break;
            case CRIT: text(c, "x3", x0, y0, s * 1.6f, d); break;
            case TORCH: circ(c, x0 - s * 0.5f, y0, s * 0.5f, d); poly(c, d, x0 - s * 0.3f, y0 - s * 0.3f, x0 + s * 1.2f, y0 - s, x0 + s * 1.2f, y0 + s, x0 - s * 0.3f, y0 + s * 0.3f); break;
            case DRONE: circ(c, x0, y0 + s * 0.2f, s * 0.7f, d); line(c, x0 - s, y0 - s * 0.7f, x0 + s, y0 - s * 0.7f, s * 0.25f, d); break;
            case LEECH: heart(c, x0, y0 - s * 0.2f, s * 0.8f, d); poly(c, WHITE, x0 - s * 0.5f, y0, x0 - s * 0.1f, y0, x0 - s * 0.3f, y0 + s * 0.8f); poly(c, WHITE, x0 + s * 0.1f, y0, x0 + s * 0.5f, y0, x0 + s * 0.3f, y0 + s * 0.8f); break;
            case BLAST: star(c, x0, y0, s * 1.3f, 0, d); star(c, x0, y0, s * 0.7f, 0.6f, GOLD); break;
            case RAPID: for (int k = 0; k < 3; k++) line(c, x0 - s + k * s * 0.8f, y0 + s * 0.7f, x0 - s * 0.4f + k * s * 0.8f, y0 - s * 0.7f, s * 0.35f, d); break;
            case CHILL: for (int k = 0; k < 3; k++) line(c, x0 - cos(k * 1.047f) * s, y0 - sin(k * 1.047f) * s, x0 + cos(k * 1.047f) * s, y0 + sin(k * 1.047f) * s, s * 0.24f, d); break;
            case SHRAPNEL: for (int k = 0; k < 8; k++) line(c, x0 + cos(k * 0.785f) * s * 0.4f, y0 + sin(k * 0.785f) * s * 0.4f, x0 + cos(k * 0.785f) * s * 1.1f, y0 + sin(k * 0.785f) * s * 1.1f, s * 0.25f, d); break;
            case SPIKES: ring(c, x0, y0, s * 0.6f, s * 0.3f, d); for (int k = 0; k < 6; k++) circ(c, x0 + cos(k * 1.047f) * s, y0 + sin(k * 1.047f) * s, s * 0.2f, d); break;
            case WIND: for (int k = -1; k <= 1; k++) line(c, x0 - s, y0 + k * s * 0.55f, x0 + s * (0.8f - Math.abs(k) * 0.3f), y0 + k * s * 0.55f, s * 0.26f, d); break;
            case FORTUNE: for (int k = 0; k < 4; k++) circ(c, x0 + cos(k * 1.571f + 0.785f) * s * 0.5f, y0 + sin(k * 1.571f + 0.785f) * s * 0.5f, s * 0.45f, d); break;
            case TURRET: circ(c, x0 - s * 0.2f, y0, s * 0.55f, d); line(c, x0, y0, x0 + s, y0 - s * 0.3f, s * 0.3f, d); for (int k = -1; k <= 1; k++) line(c, x0 - s * 0.2f, y0, x0 - s * 0.2f + k * s * 0.7f, y0 + s, s * 0.2f, d); break;
            default: circ(c, x0, y0, s * 0.8f, d); circ(c, x0, y0, s * 0.35f, GOLD);
        }
    }

    @Override
    public int result() {
        return wave;
    }

    @Override
    public String summary() {
        int k = 0;
        for (int i = 0; i < n; i++) k += kills[i];
        return Tr.f("WAVE #, # MONSTERS", wave, k);
    }

    @Override
    public String scoreText(int i) {
        return String.valueOf(kills[i]);
    }

    @Override
    public boolean posing() {
        int m = 0;
        for (int k = 0; k < E; k++) if (on[k] && Math.abs(ex[k] - camX) < 560 && Math.abs(ey[k] - camY) < 270) m += ek[k] == BOSS ? 8 : 1;
        return m > 14 && banner < 0 && !choosing;
    }
}
