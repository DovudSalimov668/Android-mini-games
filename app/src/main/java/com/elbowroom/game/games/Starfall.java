package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Co-operative space shooter: five sectors, five bosses, and then everything again, faster. */
public class Starfall extends BigGame {
    /** Enemies: 0 drone, 1 dart, 2 gunner, 3 spinner, 4 carrier, 5 asteroid, 6 mine, 7 boss. */
    static final int DRONE = 0, DART = 1, GUNNER = 2, SPINNER = 3, CARRIER = 4, ROCK = 5, MINE = 6, BOSS = 7;
    static final float[] HP = {16, 13, 34, 46, 190, 46, 22, 3000}, SIZE = {25, 23, 30, 31, 66, 40, 22, 120};
    static final int[] WORTH = {50, 60, 120, 160, 500, 40, 40, 5000};
    static final String[] SECTOR = {"ASTEROID BELT", "PINK NEBULA", "FROZEN FLEET", "BURNING SUN", "THE BLACK HEART"};
    static final String[] CHIEF = {"ROCK CRUSHER", "THE JELLY QUEEN", "ICE FORTRESS", "SUN SERPENT", "THE CORE"};
    static final int[] SKY0 = {0xFF0B0A24, 0xFF2A0A3A, 0xFF06182E, 0xFF2E0A10, 0xFF08060E}, SKY1 = {0xFF241C52, 0xFF7A2A6E, 0xFF1C4F7E, 0xFF9A3A1A, 0xFF2A1038}, HUE = {0xFFB9A07A, 0xFFFF7BD0, 0xFF7FD8FF, 0xFFFF8A2E, 0xFFFF3A5A};

    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], hp = new float[4], cool = new float[4], safe = new float[4], back = new float[4], tilt = new float[4], magnet = new float[4], botX = new float[4], botY = new float[4], bombCool = new float[4], pts = new float[4];
    final int[] power = new int[4], bombs = new int[4], pods = new int[4];
    int lives, sector, wave, combo;
    float gap = 2.5f, banner = 3, hard, shake, bossT, ending = -1, comboT;
    boolean bossOut;

    static final int E = 46;
    final boolean[] on = new boolean[E];
    final int[] ek = new int[E];
    final float[] ex = new float[E], ey = new float[E], evx = new float[E], evy = new float[E], ehp = new float[E], emax = new float[E], age = new float[E], act = new float[E], hit = new float[E], base = new float[E], rot = new float[E];
    static final int B = 220;
    final float[] bx = new float[B], by = new float[B], bvx = new float[B], bvy = new float[B], bd = new float[B];
    /** 0 free, 1 bolt, 2 seeking missile. */
    final int[] bk = new int[B], bo = new int[B];
    static final int S = 260;
    final float[] sx0 = new float[S], sy0 = new float[S], svx = new float[S], svy = new float[S];
    /** Enemy shots: 0 free, 1 ball, 2 needle, 3 big ball. */
    final int[] sk0 = new int[S];
    static final int P = 14;
    final float[] px = new float[P], py = new float[P], pvy = new float[P];
    /** 1 weapon, 2 life, 3 bomb, 4 pod, 5 star. */
    final int[] pk = new int[P];
    /** Warning and beam of the bosses. */
    float beamY, beamT = -1, beamA;
    float nova = -1, novaX, novaY;

    public Starfall() {
        coop = true;
        labelA = "FIRE";
        labelB = "NOVA";
    }

    protected void init() {
        theme = -1;
        hard = new float[]{0.75f, 1, 1.3f}[level];
        lives = stage == 2 ? 0 : 3 + n;
        // Boss rush: straight to the chiefs, with better guns.
        if (stage == 1) wave = 6;
        for (int i = 0; i < n; i++) {
            x[i] = 160 + i % 2 * 70;
            y[i] = H * (i + 1) / (n + 1);
            hp[i] = 3;
            power[i] = stage == 1 ? 3 : 1;
            bombs[i] = 2;
            safe[i] = 2.5f;
        }
        for (int k = 0; k < stars.length; k += 4) {
            stars[k] = rr(0, W);
            stars[k + 1] = rr(0, H);
        }
    }

    boolean flying(int i) {
        return hp[i] > 0;
    }

    protected float ready(int i, int k) {
        return k == 0 ? 1 : bombs[i] <= 0 ? 0.001f : 1 - clamp(bombCool[i], 0, 1);
    }

    protected void pressB(int i, boolean dn) {
        if (!dn || !flying(i) || bombs[i] <= 0 || bombCool[i] > 0) return;
        bombs[i]--;
        bombCool[i] = 1;
        nova = 0;
        novaX = x[i];
        novaY = y[i];
        shake = 20;
        fx.flash = 0.7f;
        snd(Sfx.EMP);
        snd(Sfx.BOOM);
        for (int k = 0; k < S; k++) sk0[k] = 0;
        beamT = -1;
        for (int k = 0; k < E; k++) if (on[k]) damage(k, ek[k] == BOSS ? 160 : 90, i);
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (!flying(i)) return;
        float mx = 0, my = 0;
        // feel the shots that will come close within half a second
        int close = 0;
        for (int k = 0; k < S; k++) if (sk0[k] > 0) {
            float dx = sx0[k] - x[i], dy = sy0[k] - y[i];
            if (Math.abs(dx) > 260 || Math.abs(dy) > 200) continue;
            float rx = svx[k] - vx[i] * 0.4f, ry = svy[k] - vy[i] * 0.4f, tt = clamp(-(dx * rx + dy * ry) / Math.max(1, rx * rx + ry * ry), 0, 0.7f), cx0 = dx + rx * tt, cy0 = dy + ry * tt, d = dist(0, 0, cx0, cy0);
            if (d < 74) {
                float q = (74 - d) / 74 * (1.3f - tt) * 3;
                mx -= cx0 / Math.max(6, d) * q;
                my -= (cy0 == 0 ? 0.1f : cy0) / Math.max(6, d) * q;
                close++;
            }
        }
        float goalY = H * (i + 1f) / (n + 1), goalX = W * 0.16f + i % 2 * 60, best = 1e9f;
        for (int k = 0; k < E; k++) if (on[k]) {
            float dx = ex[k] - x[i], dy = ey[k] - y[i], d = dist(0, 0, dx, dy), r = SIZE[ek[k]] + 74;
            if (d < r) {
                mx -= dx / d * (r - d) / 26;
                my -= dy / d * (r - d) / 26;
            }
            if (dx > 40 && ex[k] < W) {
                float v = Math.abs(dy) + dx * 0.15f + (k * 7 + i * 13) % 60;
                if (v < best) {
                    best = v;
                    goalY = ey[k];
                }
            }
        }
        if (beamT >= 0 && Math.abs(beamY - y[i]) < 110) my += y[i] > beamY ? 3 : -3;
        for (int k = 0; k < P; k++) if (pk[k] > 0 && dist(px[k], py[k], x[i], y[i]) < 330 && close < 2) {
            goalX = px[k];
            goalY = py[k];
        }
        mx += clamp((goalX - x[i]) / 90, -1, 1);
        my += clamp((goalY - y[i]) / 60, -1, 1);
        my += clamp((50 - y[i]) / 30, 0, 2) - clamp((y[i] - H + 50) / 30, 0, 2);
        botX[i] += (mx - botX[i]) * Math.min(1, dt * (6 + sk[i] * 10));
        botY[i] += (my - botY[i]) * Math.min(1, dt * (6 + sk[i] * 10));
        stick(i, botX[i], botY[i]);
        button(i, 0, true);
        if (close > 7 && hp[i] < 2 && chance(0.05f) || bossOut && hp[i] < 2 && chance(0.004f)) {
            button(i, 1, true);
            button(i, 1, false);
        }
    }

    // ---------------------------------------------------------------- waves

    int spawn(int k, float x0, float y0) {
        for (int q = 0; q < E; q++) if (!on[q]) {
            on[q] = true;
            ek[q] = k;
            ex[q] = x0;
            ey[q] = y0;
            evx[q] = -90;
            evy[q] = 0;
            float deep = (float) Math.pow(1.2, depth);
            emax[q] = ehp[q] = HP[k] * (k == BOSS ? hard * (0.45f + 0.55f * n) * (float) Math.pow(1.17, depth) : deep * (0.7f + 0.3f * n));
            age[q] = 0;
            act[q] = rr(0.8f, 2.2f);
            hit[q] = 0;
            base[q] = y0;
            rot[q] = rr(0, 6);
            return q;
        }
        return 0;
    }

    int round() {
        return 1 + depth / 5;
    }

    /** Sectors finished so far. */
    int depth;

    void nextWave() {
        wave++;
        int need = 6;
        if (stage == 2 && wave > need) {
            // Survival has no chiefs: the next sector simply begins.
            depth++;
            sector = depth % 5;
            wave = 1;
            banner = 2.4f;
            for (int i = 0; i < n; i++) if (human[i]) deeds[Progress.SECTOR] = Math.max(deeds[Progress.SECTOR], depth + 1);
        }
        if (wave > need) {
            if (!bossOut) {
                bossOut = true;
                bossT = 0;
                int q = spawn(BOSS, W + 200, H / 2);
                evx[q] = -170;
                banner = 3;
                snd(Sfx.ROAR);
            }
            return;
        }
        int kind = (wave * 3 + sector * 2 + ri(3)) % 6, m = 5 + Math.min(5, sector) + n;
        switch (kind) {
            case 0:
                for (int k = 0; k < m; k++) spawn(DRONE, W + 60 + k * 78, H * 0.5f + (wave % 2 == 0 ? 170 : -170));
                break;
            case 1:
                for (int k = 0; k < m - 1; k++) spawn(DART, W + 60 + k * 130, rr(80, H - 80));
                break;
            case 2:
                for (int k = 0; k < 2 + m / 3; k++) spawn(GUNNER, W + 60 + k % 2 * 90, H * (k + 1f) / (3 + m / 3));
                for (int k = 0; k < 3; k++) spawn(DRONE, W + 300 + k * 78, H / 2);
                break;
            case 3:
                for (int k = 0; k < m + 2; k++) spawn(ROCK, W + 60 + k * 90, rr(60, H - 60));
                break;
            case 4:
                for (int k = 0; k < 1 + m / 4; k++) spawn(SPINNER, W + 80 + k * 200, H * (0.25f + 0.5f * (k % 2)));
                for (int k = 0; k < 4; k++) spawn(MINE, W + 100 + k * 120, rr(90, H - 90));
                break;
            default:
                spawn(CARRIER, W + 120, H / 2 + rr(-120, 120));
                for (int k = 0; k < 4; k++) spawn(DRONE, W + 400 + k * 78, H * 0.25f);
        }
        gap = Math.max(3.4f, 6.4f - depth * 0.25f) / (0.75f + hard * 0.25f);
    }

    void shoot(int kind, float x0, float y0, float a0, float v) {
        for (int k = 0; k < S; k++) if (sk0[k] == 0) {
            sk0[k] = kind;
            sx0[k] = x0;
            sy0[k] = y0;
            v *= (0.8f + hard * 0.2f) * (1 + Math.min(0.6f, depth * 0.045f));
            svx[k] = cos(a0) * v;
            svy[k] = sin(a0) * v;
            return;
        }
    }

    int prey(float x0, float y0) {
        int b0 = -1;
        float best = 1e9f;
        for (int i = 0; i < n; i++) if (flying(i) && dist(x0, y0, x[i], y[i]) < best) {
            best = dist(x0, y0, x[i], y[i]);
            b0 = i;
        }
        return b0;
    }

    // ---------------------------------------------------------------- fight

    void bolt(int i, int kind, float x0, float y0, float a0, float d) {
        for (int k = 0; k < B; k++) if (bk[k] == 0) {
            bk[k] = kind;
            bo[k] = i;
            bx[k] = x0;
            by[k] = y0;
            float v = kind == 1 ? 1150 : 520;
            bvx[k] = cos(a0) * v;
            bvy[k] = sin(a0) * v;
            bd[k] = d;
            return;
        }
    }

    void fire(int i) {
        int p = power[i];
        cool[i] = p >= 5 ? 0.095f : 0.12f;
        float x0 = x[i] + 40, y0 = y[i];
        if (p == 1 || p == 3 || p >= 5) bolt(i, 1, x0, y0, 0, 9);
        if (p >= 2) for (int e = -1; e <= 1; e += 2) bolt(i, 1, x0 - 6, y0 + e * (p == 2 ? 9 : 16), p >= 3 ? e * 0.07f : 0, 8);
        if (p >= 4) for (int e = -1; e <= 1; e += 2) bolt(i, 1, x0 - 16, y0 + e * 22, e * 0.2f, 6);
        if (p >= 4 && ++shots % 6 == 0) bolt(i, 2, x[i], y[i], shots % 12 == 0 ? -1.2f : 1.2f, 22);
        for (int q = 0; q < pods[i]; q++) bolt(i, 1, podX(i, q) + 12, podY(i, q), 0, 5);
        if (human[i] || i == 0) sndSoft(Sfx.LASER, human[i] ? 0.3f : 0.15f, 1.5f);
    }

    int shots;

    void sndSoft(int id, float v, float p) {
        if (!mute) Sfx.play(id, v, p);
    }

    float podX(int i, int q) { return x[i] - 10 + cos(t * 3 + q * 3.14f) * 14; }

    float podY(int i, int q) { return y[i] + (q == 0 ? -1 : 1) * (48 + sin(t * 3) * 5); }

    void damage(int k, float d, int i) {
        ehp[k] -= d;
        hit[k] = 0.06f;
        if (ehp[k] > 0) return;
        on[k] = false;
        int e = ek[k];
        combo++;
        comboT = 2.4f;
        if (i >= 0 && e != ROCK && e != MINE) deed(i, Progress.SHIPS, 1);
        if (i >= 0) pts[i] += WORTH[e] * (1 + Math.min(4, combo / 12));
        fx.burst(ex[k], ey[k], e == ROCK ? 0xFFB9A07A : 0xFFFFA22E, e == BOSS ? 70 : e == CARRIER ? 34 : 13, e == BOSS ? 900 : 400);
        fx.wave(ex[k], ey[k], SIZE[e] * 2.2f, HUE[sector]);
        for (int q = 0; q < (e >= CARRIER && e != ROCK && e != MINE ? 8 : 2); q++) fx.smoke(ex[k] + rr(-1, 1) * SIZE[e], ey[k] + rr(-1, 1) * SIZE[e], 34, 0xAA5A4A6A);
        shake = Math.max(shake, e == BOSS ? 34 : e == CARRIER ? 14 : 3);
        sndSoft(Sfx.BOOM, e == BOSS ? 1 : 0.4f, e == BOSS ? 0.7f : 1.3f);
        if (e == MINE) for (int q = 0; q < 8; q++) shoot(1, ex[k], ey[k], q * 0.785f, 190);
        if (e == ROCK && emax[k] > 30) for (int q = -1; q <= 1; q += 2) {
            int r = spawn(ROCK, ex[k], ey[k] + q * 22);
            emax[r] = ehp[r] = 14;
            evy[r] = q * 90;
        }
        if (e == BOSS) {
            bossOut = false;
            beamT = -1;
            for (int q = 0; q < S; q++) sk0[q] = 0;
            for (int q = 0; q < E; q++) if (on[q]) damage(q, 999, -1);
            fx.flash = 1;
            fx.punch = 1;
            snd(Sfx.CRASH);
            snd(Sfx.APPLAUSE);
            for (int q = 0; q < 4; q++) gift(q == 0 ? 2 : q == 1 ? 3 : 1, ex[k] + rr(-90, 90), ey[k] + rr(-90, 90));
            depth++;
            sector = depth % 5;
            wave = stage == 1 ? 6 : 0;
            gap = 4.5f;
            for (int q = 0; q < n; q++) {
                deed(q, Progress.BOSSES, 1);
                if (human[q]) deeds[Progress.SECTOR] = Math.max(deeds[Progress.SECTOR], depth + 1);
            }
            banner = 3.6f;
            if (depth % 2 == 1) lives++;
            for (int i0 = 0; i0 < n; i0++) if (flying(i0)) hp[i0] = Math.min(4, hp[i0] + 1);
        } else if (e == CARRIER) gift(1 + ri(4), ex[k], ey[k]);
        else if (chance(e == SPINNER || e == GUNNER ? 0.2f : 0.055f)) gift(chance(0.5f) ? 1 : chance(0.35f) ? 2 : chance(0.5f) ? 3 : 4, ex[k], ey[k]);
        else if (chance(0.5f)) gift(5, ex[k], ey[k]);
    }

    void gift(int k, float x0, float y0) {
        for (int q = 0; q < P; q++) if (pk[q] == 0) {
            pk[q] = k;
            px[q] = Math.min(x0, W - 40);
            py[q] = clamp(y0, 50, H - 50);
            pvy[q] = rr(-50, 50);
            return;
        }
    }

    void wound(int i) {
        if (safe[i] > 0 || !flying(i)) return;
        hp[i]--;
        safe[i] = 1.6f;
        shake = Math.max(shake, 12);
        fx.burst(x[i], y[i], 0xFFFF5F6A, 14, 420);
        snd(Sfx.HIT);
        if (human[i] && !mute) Sfx.vibrate(60);
        if (hp[i] > 0) return;
        for (int q = 0; q < 3; q++) fx.burst(x[i], y[i], q == 0 ? COL[i] : q == 1 ? GOLD : WHITE, 18, 500 + q * 160);
        fx.wave(x[i], y[i], 160, COL[i]);
        snd(Sfx.CRASH);
        snd(Sfx.VOICE + i);
        power[i] = Math.max(1, power[i] - 1);
        pods[i] = Math.max(0, pods[i] - 1);
        gift(1, x[i], y[i]);
        back[i] = lives > 0 ? 2.2f : 1e9f;
        if (lives > 0) lives--;
    }

    protected void update(float dt) {
        clocks(dt);
        shake = Math.max(0, shake - dt * 45);
        banner -= dt;
        comboT -= dt;
        if (comboT < 0) combo = 0;
        if (nova >= 0) {
            nova += dt * 2.2f;
            if (nova > 1) nova = -1;
        }
        if (ending >= 0) {
            ending += dt;
            if (ending > 2.4f) finish();
        }
        int up0 = 0, living = 0;
        for (int i = 0; i < n; i++) {
            score[i] = pts[i];
            cool[i] -= dt;
            safe[i] -= dt;
            bombCool[i] -= dt;
            if (!flying(i)) {
                back[i] -= dt;
                if (back[i] < 1e8f) up0++;
                if (back[i] <= 0) {
                    hp[i] = 3;
                    bombs[i] = Math.max(1, bombs[i]);
                    x[i] = 120;
                    y[i] = H * (i + 1f) / (n + 1);
                    vx[i] = vy[i] = 0;
                    safe[i] = 3;
                }
                continue;
            }
            living++;
            up0++;
            float sp = 470, k = Math.min(1, dt * 13);
            vx[i] += (sx[i] * sp - vx[i]) * k;
            vy[i] += (sy[i] * sp - vy[i]) * k;
            x[i] = clamp(x[i] + vx[i] * dt, 46, W - 60);
            y[i] = clamp(y[i] + vy[i] * dt, 40, H - 40);
            tilt[i] += (vy[i] / 470 - tilt[i]) * Math.min(1, dt * 9);
            if (a[i] && cool[i] <= 0 && ending < 0) fire(i);
        }
        // Ships do not sit inside each other.
        for (int i = 0; i < n; i++) for (int j = 0; j < i; j++) if (flying(i) && flying(j)) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d < 54 && d > 0.1f) {
                float o = (54 - d) * dt * 5;
                y[i] += (y[i] - y[j]) / d * o;
                y[j] -= (y[i] - y[j]) / d * o;
            }
        }
        if (ending < 0 && up0 == 0) {
            ending = 0;
            snd(Sfx.LOSE);
        }
        gap -= dt;
        boolean any = false;
        for (int k = 0; k < E; k++) any |= on[k] && ek[k] != ROCK;
        if (ending < 0 && !bossOut && (gap <= 0 || !any && gap > 1.2f && wave > 0 && banner < 0)) {
            if (gap > 1.2f) gap = 1.2f;
            else nextWave();
        }
        for (int k = 0; k < E; k++) if (on[k]) enemy(k, dt);
        for (int k = 0; k < B; k++) if (bk[k] > 0) {
            if (bk[k] == 2) {
                int goal = -1;
                float best = 700;
                for (int e = 0; e < E; e++) if (on[e] && dist(ex[e], ey[e], bx[k], by[k]) < best) {
                    best = dist(ex[e], ey[e], bx[k], by[k]);
                    goal = e;
                }
                float a0 = ang(bvx[k], bvy[k]), to = goal >= 0 ? ang(ex[goal] - bx[k], ey[goal] - by[k]) : 0;
                a0 = turn(a0, to, dt * 6);
                bvx[k] = cos(a0) * 640;
                bvy[k] = sin(a0) * 640;
            }
            bx[k] += bvx[k] * dt;
            by[k] += bvy[k] * dt;
            if (bx[k] > W + 30 || bx[k] < -60 || by[k] < -30 || by[k] > H + 30) {
                bk[k] = 0;
                continue;
            }
            for (int e = 0; e < E; e++) if (on[e] && Math.abs(bx[k] - ex[e]) < SIZE[ek[e]] + 16 && dist(bx[k], by[k], ex[e], ey[e]) < SIZE[ek[e]] + 8) {
                if (hit[e] <= 0) fx.puff(bx[k], by[k], 0xCCFFF0A0);
                int owner = bo[k];
                bk[k] = 0;
                damage(e, bd[k], owner);
                break;
            }
        }
        for (int k = 0; k < S; k++) if (sk0[k] > 0) {
            sx0[k] += svx[k] * dt;
            sy0[k] += svy[k] * dt;
            if (sx0[k] < -30 || sx0[k] > W + 60 || sy0[k] < -40 || sy0[k] > H + 40) {
                sk0[k] = 0;
                continue;
            }
            float r = sk0[k] == 3 ? 30 : 19;
            for (int i = 0; i < n; i++) if (flying(i) && safe[i] <= 0 && Math.abs(sx0[k] - x[i]) < r && dist(sx0[k], sy0[k], x[i], y[i]) < r) {
                sk0[k] = 0;
                wound(i);
                break;
            }
        }
        for (int k = 0; k < P; k++) if (pk[k] > 0) {
            px[k] -= 95 * dt;
            py[k] += pvy[k] * dt;
            if (py[k] < 40 || py[k] > H - 40) pvy[k] = -pvy[k];
            if (px[k] < -40) pk[k] = 0;
            for (int i = 0; i < n && pk[k] > 0; i++) if (flying(i)) {
                float d = dist(px[k], py[k], x[i], y[i]);
                if (d < 130) {
                    px[k] += (x[i] - px[k]) / d * 380 * dt;
                    py[k] += (y[i] - py[k]) / d * 380 * dt;
                }
                if (d < 46) take(i, k);
            }
        }
        if (beamT >= 0) {
            beamT += dt;
            if (beamT > 0.95f && beamT < 1.75f) for (int i = 0; i < n; i++) if (flying(i) && Math.abs(y[i] - beamY) < 58) wound(i);
            if (beamT > 0.95f && beamT - dt <= 0.95f) {
                snd(Sfx.LASER);
                shake = 18;
            }
            if (beamT > 1.75f) beamT = -1;
        }
        for (int k = 0; k < stars.length; k += 4) {
            float v = 60 + k * 0.9f;
            stars[k] -= v * dt;
            if (stars[k] < -30) {
                stars[k] = W + 10;
                stars[k + 1] = rr(0, H);
            }
            stars[k + 2] = stars[k] + v * 0.05f;
            stars[k + 3] = stars[k + 1];
        }
    }

    void take(int i, int k) {
        int q = pk[k];
        pk[k] = 0;
        String s = "";
        switch (q) {
            case 1:
                if (power[i] < 5) {
                    power[i]++;
                    s = "POWER UP!";
                } else pts[i] += 500;
                break;
            case 2:
                if (hp[i] < 4) {
                    hp[i]++;
                    s = "REPAIRED!";
                } else pts[i] += 500;
                break;
            case 3:
                bombs[i] = Math.min(4, bombs[i] + 1);
                s = "NOVA +1";
                break;
            case 4:
                if (pods[i] < 2) {
                    pods[i]++;
                    s = "WINGMAN!";
                } else pts[i] += 500;
                break;
            default: pts[i] += 100;
        }
        if (s.length() > 0) fx.say(x[i], y[i] - 44, s, 24, GOLD);
        snd(q == 5 ? Sfx.COIN : q == 2 ? Sfx.HEAL : Sfx.POWER);
        fx.stars(x[i], y[i], GOLD, 4);
    }

    void enemy(int k, float dt) {
        int e = ek[k];
        age[k] += dt;
        act[k] -= dt * (1 + Math.min(0.9f, depth * 0.06f));
        hit[k] -= dt;
        rot[k] += dt;
        float speed = 1 + depth * 0.06f;
        int j = prey(ex[k], ey[k]);
        float to = j < 0 ? 3.14f : ang(x[j] - ex[k], y[j] - ey[k]);
        boolean near = ex[k] < W - 20;
        switch (e) {
            case DRONE:
                evx[k] = -170 * speed;
                ey[k] = clamp(base[k] + sin(age[k] * 2.1f) * 120, 40, H - 40);
                if (near && act[k] < 0 && chance(0.6f)) {
                    act[k] = rr(1.8f, 3.4f) / hard;
                    shoot(1, ex[k] - 20, ey[k], to, 230);
                } else if (act[k] < 0) act[k] = 1;
                break;
            case DART:
                // it takes aim, then darts
                if (age[k] < 0.9f || !near) evx[k] = -200;
                else if (act[k] > -50) {
                    act[k] = -100;
                    evx[k] = cos(to) * 660 * speed;
                    evy[k] = sin(to) * 420 * speed;
                }
                break;
            case GUNNER:
                evx[k] = ex[k] > W * 0.74f ? -190 : -14;
                evy[k] = sin(age[k] * 0.9f + k) * 74;
                if (near && act[k] < 0) {
                    act[k] = rr(1.7f, 2.4f) / hard;
                    for (int q = -1; q <= 1; q++) shoot(2, ex[k] - 26, ey[k], to + q * 0.17f, 330);
                }
                break;
            case SPINNER:
                evx[k] = ex[k] > W * 0.68f ? -150 : -30;
                evy[k] = cos(age[k]) * 50;
                if (near && act[k] < 0) {
                    act[k] = 0.24f / hard;
                    for (int q = 0; q < 3; q++) shoot(1, ex[k], ey[k], age[k] * 1.6f + q * 2.094f, 190);
                }
                break;
            case CARRIER:
                evx[k] = ex[k] > W * 0.78f ? -110 : 0;
                evy[k] = sin(age[k] * 0.6f) * 60;
                if (near && act[k] < 0) {
                    act[k] = 2.6f / hard;
                    if (chance(0.5f)) for (int q = 0; q < 2; q++) spawn(DART, ex[k] - 40, ey[k] + (q == 0 ? -44 : 44));
                    else for (int q = -3; q <= 3; q++) shoot(1, ex[k] - 60, ey[k], 3.14f + q * 0.2f, 250);
                }
                break;
            case ROCK:
                evx[k] = -(140 + k % 5 * 34) * speed;
                break;
            case MINE:
                evx[k] = -80;
                if (j >= 0 && dist(x[j], y[j], ex[k], ey[k]) < 110) {
                    damage(k, 999, -1);
                    return;
                }
                break;
            default: boss(k, dt, j, to);
        }
        ex[k] += evx[k] * dt;
        ey[k] += evy[k] * dt;
        if (e == GUNNER || e == CARRIER) ey[k] = clamp(ey[k], 50, H - 50);
        if (e == ROCK && (ey[k] < 30 || ey[k] > H - 30)) evy[k] = -evy[k];
        if (ex[k] < -90 || ey[k] < -200 || ey[k] > H + 200) {
            on[k] = false;
            return;
        }
        for (int i = 0; i < n; i++) if (flying(i) && safe[i] <= 0 && dist(x[i], y[i], ex[k], ey[k]) < SIZE[e] * 0.85f + 17) {
            wound(i);
            if (e != BOSS) damage(k, 60, i);
            if (!on[k]) return;
        }
    }

    void boss(int k, float dt, int j, float to) {
        bossT += dt;
        float left0 = ehp[k] / emax[k];
        if (ex[k] > W - 190) {
            evx[k] = -170;
            return;
        }
        evx[k] = sector == 3 ? cos(bossT * 0.7f) * 90 : 0;
        evy[k] = cos(bossT * (sector == 3 ? 1.3f : 0.7f)) * (sector == 2 ? 60 : 130);
        ey[k] = clamp(ey[k], 130, H - 130);
        if (act[k] > 0) return;
        boolean mad = left0 < 0.45f;
        int q = (int) (bossT / 5) % 3;
        switch (sector) {
            case 0:
                if (q == 0) {
                    act[k] = 0.9f / hard;
                    for (int z = -4; z <= 4; z++) shoot(1, ex[k] - 90, ey[k], 3.14f + z * 0.15f + rr(-0.04f, 0.04f), 260);
                } else if (q == 1) {
                    act[k] = 0.8f;
                    int r = spawn(ROCK, ex[k] - 60, ey[k] + rr(-60, 60));
                    evy[r] = rr(-140, 140);
                } else {
                    act[k] = 0.16f;
                    shoot(2, ex[k] - 80, ey[k] + rr(-60, 60), to, 420);
                }
                break;
            case 1:
                // rings that open like petals
                act[k] = (q == 1 ? 0.13f : mad ? 0.75f : 1.05f) / hard;
                if (q == 1) for (int z = 0; z < 2; z++) shoot(1, ex[k], ey[k], bossT * 2.3f + z * 3.14f, 220);
                else for (int z = 0; z < 20; z++) shoot(1, ex[k], ey[k], z * 0.314f + bossT, q == 0 ? 190 : 150 + z % 2 * 90);
                break;
            case 2:
                if (q == 0 && beamT < 0) {
                    beamT = 0;
                    beamY = j >= 0 ? y[j] : H / 2;
                    act[k] = mad ? 1.9f : 2.6f;
                    snd(Sfx.HURRY);
                } else {
                    act[k] = 0.6f / hard;
                    for (int e = -1; e <= 1; e += 2) for (int z = 0; z < 3; z++) shoot(2, ex[k] - 60, ey[k] + e * 90, to + (z - 1) * 0.22f, 340);
                }
                break;
            case 3:
                act[k] = (q == 2 ? 0.1f : 0.5f) / hard;
                if (q == 2) shoot(1, ex[k] - 60, ey[k], 3.14f + sin(bossT * 4) * 0.9f, 330);
                else for (int z = 0; z < (mad ? 7 : 5); z++) shoot(3, ex[k] - 60, ey[k], to + (z - (mad ? 3 : 2)) * 0.32f, 210);
                break;
            default:
                if (q == 0) {
                    act[k] = 0.11f / hard;
                    for (int z = 0; z < (mad ? 4 : 3); z++) shoot(1, ex[k], ey[k], bossT * 1.7f + z * 6.283f / (mad ? 4 : 3), 230);
                } else if (q == 1 && beamT < 0) {
                    beamT = 0;
                    beamY = j >= 0 ? y[j] : H / 2;
                    act[k] = 2;
                    snd(Sfx.HURRY);
                    for (int z = 0; z < 16; z++) shoot(1, ex[k], ey[k], z * 0.3927f, 160);
                } else {
                    act[k] = 0.7f / hard;
                    for (int z = -3; z <= 3; z++) shoot(z % 2 == 0 ? 3 : 2, ex[k] - 60, ey[k], to + z * 0.2f, 270);
                    if (chance(0.25f)) spawn(DART, ex[k] - 60, ey[k]);
                }
        }
    }

    // ---------------------------------------------------------------- picture

    private final float[] stars = new float[400];
    private static Bitmap sky;
    private static int skyOf = -1;
    private static final Bitmap[] SHOT = new Bitmap[4];

    private static Bitmap shotPic(int k) {
        if (SHOT[k] != null) return SHOT[k];
        SHOT[k] = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(SHOT[k]);
        float keep = res;
        res = 1;
        if (k == 0) {
            glow(c, 32, 32, 31, 0xDD5FD8FF);
            box(c, 6, 27, 60, 37, 5, 0xFFBFF4FF);
            box(c, 20, 29, 58, 35, 3, WHITE);
        } else {
            int col = k == 1 ? 0xFFFF5FA8 : k == 2 ? 0xFFFFB02E : 0xFFB05CFF;
            glow(c, 32, 32, 31, alpha(col, 0.8f));
            circ(c, 32, 32, 15, col);
            circ(c, 32, 32, 10.5f, light(col, 0.75f));
            circ(c, 32, 32, 6, WHITE);
        }
        res = keep;
        return SHOT[k];
    }

    private void paintSky() {
        if (skyOf == sector && sky != null) return;
        skyOf = sector;
        float z = fine ? 1.8f : 1;
        if (sky == null) sky = Bitmap.createBitmap(Math.round(1000 * z), Math.round(400 * z), Bitmap.Config.RGB_565);
        Canvas c = new Canvas(sky);
        c.scale(z, z);
        float keep = res;
        res = z;
        java.util.Random r = new java.util.Random(sector * 7 + 3);
        gbox(c, 0, 0, 1000, 400, 0, SKY0[sector], SKY1[sector]);
        for (int k = 0; k < 26; k++) {
            float x0 = r.nextFloat() * 1000, y0 = r.nextFloat() * 400, s = 90 + r.nextFloat() * 160;
            int col = alpha(k % 3 == 0 ? HUE[sector] : SKY1[sector], 0.3f);
            // twice, so that the picture can be repeated without a seam
            glow(c, x0, y0, s, col);
            glow(c, x0 - 1000, y0, s, col);
            glow(c, x0 + 1000, y0, s, col);
        }
        Scene.nebula(c, 1000, 400, HUE[sector]);
        for (int k = 0; k < 420; k++) circ(c, r.nextFloat() * 1000, r.nextFloat() * 400, 0.6f + r.nextFloat(), 0xCCFFFFFF);
        if (sector == 3) {
            glow(c, 720, 330, 330, 0xCCFF8A2E);
            circ(c, 720, 330, 150, 0xFFFFC04A);
            circ(c, 720, 330, 120, 0xFFFFE9A0);
        } else if (sector == 4) {
            glow(c, 660, 190, 250, 0xAAFF3A5A);
            oval(c, 660, 190, 190, 34, 0xFFFF7A4A);
            circ(c, 660, 190, 84, 0xFF050308);
            arc(c, 660, 190, 88, 200, 140, 9, 0xFFFFC08A);
        } else {
            Scene.planet(c, 690, 120, sector == 1 ? 74 : 96, sector == 0 ? 0xFFC98A5A : sector == 1 ? 0xFFE86FB8 : 0xFF9FD8F4);
            arc(c, 690, 120, sector == 1 ? 112 : 134, 155, 230, 9, alpha(light(HUE[sector], 0.3f), 0.8f));
            Scene.planet(c, 240, 300, 30, light(SKY1[sector], 0.3f));
        }
        rect(c, 0, 0, 1000, 400, 0x4A080614);
        res = keep;
    }

    @Override
    protected void world(Canvas c) {
        paintSky();
        float w = H * 2.5f, o = -(t * 14) % w;
        for (float x0 = o; x0 < W; x0 += w) if (x0 + w > 0) image(c, sky, x0, 0, x0 + w + 1, H);
        lines(c, stars, 0, 160, 2, 0x88FFFFFF);
        lines(c, stars, 160, 160, 3, 0xBBFFFFFF);
        lines(c, stars, 320, 80, 5, 0xDDE8F4FF);
        c.save();
        if (shake > 0) c.translate(rr(-1, 1) * Math.min(13, shake), rr(-1, 1) * Math.min(13, shake));
        for (int k = 0; k < P; k++) if (pk[k] > 0) prize(c, k);
        for (int k = 0; k < B; k++) if (bk[k] > 0) {
            if (bk[k] == 1) image(c, shotPic(0), bx[k] - 30, by[k] - 15, bx[k] + 30, by[k] + 15);
            else {
                float a0 = ang(bvx[k], bvy[k]);
                glow(c, bx[k] - cos(a0) * 15, by[k] - sin(a0) * 15, 24, 0xCCFF9A2E);
                line(c, bx[k] - cos(a0) * 11, by[k] - sin(a0) * 11, bx[k] + cos(a0) * 11, by[k] + sin(a0) * 11, 10, INK);
                line(c, bx[k] - cos(a0) * 9, by[k] - sin(a0) * 9, bx[k] + cos(a0) * 10, by[k] + sin(a0) * 10, 6, WHITE);
            }
        }
        for (int k = 0; k < E; k++) if (on[k] && ex[k] < W + 160) foe(c, k);
        if (beamT >= 0) {
            float r0 = W;
            for (int k = 0; k < E; k++) if (on[k] && ek[k] == BOSS) r0 = ex[k] - 60;
            if (beamT < 0.95f) rect(c, 0, beamY - 58, r0, beamY + 58, alpha(0xFFFF3A3A, 0.12f + 0.14f * Math.abs(sin(beamT * 16))));
            else {
                float q = 58 * Math.min(1, (1.8f - beamT) * 6);
                rect(c, 0, beamY - q, r0, beamY + q, 0x887FD8FF);
                rect(c, 0, beamY - q * 0.7f, r0, beamY + q * 0.7f, 0xCCBFF0FF);
                rect(c, 0, beamY - q * 0.4f, r0, beamY + q * 0.4f, WHITE);
            }
        }
        for (int i = 0; i < n; i++) if (flying(i)) ship(c, i);
        for (int k = 0; k < S; k++) if (sk0[k] > 0) {
            float r = sk0[k] == 3 ? 38 : 25;
            image(c, shotPic(sk0[k]), sx0[k] - r, sy0[k] - r, sx0[k] + r, sy0[k] + r);
        }
        if (nova >= 0) for (int q = 0; q < 3; q++) ring(c, novaX, novaY, 60 + nova * (900 - q * 160), 26 * (1 - nova) + 2, alpha(q == 0 ? WHITE : q == 1 ? 0xFF7FE8FF : 0xFFB98CFF, 1 - nova));
        fx.draw(c);
        c.restore();
        signs(c);
    }

    private void ship(Canvas c, int i) {
        if (safe[i] > 0 && (int) (safe[i] * 12) % 2 == 0) return;
        float x0 = x[i], y0 = y[i];
        int col = COL[i];
        float fl = 34 + rr(0, 22) + (vx[i] > 60 ? 18 : 0);
        glow(c, x0 - 44, y0, 34, 0xCC5FB4FF);
        poly(c, 0xFF5FB4FF, x0 - 34, y0 - 9, x0 - 34 - fl, y0, x0 - 34, y0 + 9);
        poly(c, WHITE, x0 - 34, y0 - 5, x0 - 34 - fl * 0.5f, y0, x0 - 34, y0 + 5);
        image(c, pic(i * 5 + (int) clamp(Math.round(tilt[i] * 2) + 2, 0, 4)), x0 - 60, y0 - 60, x0 + 60, y0 + 60);
        critter(c, i, x0 - 2, y0 - 9, 17, 1, tilt[i], hp[i] < 2 ? SCARED : a[i] ? ANGRY : HAPPY);
        arc(c, x0 - 1, y0 - 9, 22, 200, 150, 4, 0xAACFF4FF);
        for (int q = 0; q < pods[i]; q++) dot(c, podX(i, q), podY(i, q), 10, light(col, 0.3f));
        for (int q = 0; q < hp[i]; q++) circ(c, x0 - 14 + q * 11, y0 + 33, 4.2f, 0xFF7CF29A);
    }

    private void prize(Canvas c, int k) {
        float x0 = px[k], y0 = py[k], s = 1 + sin(t * 7 + k) * 0.06f;
        if (pk[k] == 5) {
            star(c, x0, y0, 15 * s, t * 2 + k, GOLD);
            return;
        }
        int col = pk[k] == 1 ? 0xFFFF5F4F : pk[k] == 2 ? 0xFF4FD07A : pk[k] == 3 ? 0xFFB05CFF : 0xFF4FA8FF;
        glow(c, x0, y0, 52, alpha(col, 0.8f));
        obox(c, x0 - 22 * s, y0 - 22 * s, x0 + 22 * s, y0 + 22 * s, 10, col);
        if (pk[k] == 1) for (int e = 0; e < 2; e++) arrow(c, x0, y0 - 5 + e * 11, 10, -1.571f, WHITE);
        else if (pk[k] == 2) heart(c, x0, y0, 12, WHITE);
        else if (pk[k] == 3) star(c, x0, y0, 15, 0, WHITE);
        else dot(c, x0, y0, 10, WHITE);
    }

    /** Ships and enemies as ready pictures, 120 x 120 units: shapes are slow to build every frame. */
    private final Bitmap[] pics = new Bitmap[34];
    private int picsOf = -1;

    private void sprite(Canvas c, int id, float x0, float y0, float a0, float s) {
        Bitmap b = pic(id);
        if (a0 == 0) image(c, b, x0 - 60 * s, y0 - 60 * s, x0 + 60 * s, y0 + 60 * s);
        else {
            c.save();
            c.rotate(a0 * 57.3f, x0, y0);
            image(c, b, x0 - 60 * s, y0 - 60 * s, x0 + 60 * s, y0 + 60 * s);
            c.restore();
        }
    }

    private Bitmap pic(int id) {
        if (picsOf != sector) {
            // Enemies wear the colours of the sector.
            picsOf = sector;
            for (int k = 20; k < pics.length; k++) pics[k] = null;
        }
        if (pics[id] != null) return pics[id];
        float z = Math.max(1, res);
        pics[id] = Bitmap.createBitmap(Math.round(120 * z), Math.round(120 * z), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(pics[id]);
        c.scale(z, z);
        c.translate(60, 60);
        boolean lit = id >= 20 && id % 2 == 1;
        int hue = HUE[sector], body = lit ? WHITE : shade(hue, 0.3f), dark = lit ? WHITE : 0xFF3A3558;
        if (id < 20) hull(c, COL[id / 5], (id % 5 - 2) * 4.5f);
        else if (id < 22) {
            for (int e = -1; e <= 1; e += 2) {
                float[] p = {6, e * 6, 26, e * 29, -10, e * 22};
                opoly(c, dark, 4, p, 3);
            }
            circ(c, 0, 0, 19, INK);
            circ(c, 0, 0, 16, body);
            circ(c, -6, 0, 8.5f, WHITE);
            circ(c, -9, 0, 4.5f, 0xFFE8283F);
        } else if (id < 24) {
            glow(c, -24, 0, 30, 0xCCFF7A2E);
            float[] p = {32, 0, -20, -19, -10, 0, -20, 19};
            opoly(c, lit ? WHITE : 0xFFFF5F4F, 5, p, 4);
            circ(c, 2, 0, 5, 0xFFFFE27A);
        } else if (id < 26) {
            obox(c, -14, -28, 24, 28, 10, dark);
            obox(c, -40, -7, -8, 7, 3, 0xFF8A93AE);
            dot(c, 3, 0, 16, body);
        } else if (id < 28) {
            c.scale(0.625f, 0.625f);
            float[] p = {-74, 0, -36, -46, 60, -54, 78, -18, 78, 18, 60, 54, -36, 46};
            opoly(c, dark, 7, p, 7);
            obox(c, -30, -26, 50, 26, 12, body);
            for (int e = 0; e < 4; e++) circ(c, -16 + e * 18, 0, 6, 0xFF4A2A3A);
            for (int e = -1; e <= 1; e += 2) glow(c, 82, e * 28, 30, 0xCCFF7A2E);
        } else {
            float[] p = new float[16];
            for (int e = 0; e < 8; e++) {
                float g = e * 0.785f, q = 32 + (e * 37 + id * 11) % 12;
                p[e * 2] = cos(g) * q;
                p[e * 2 + 1] = sin(g) * q;
            }
            opoly(c, lit ? WHITE : 0xFF9A8A7E, 6, p, 8);
            circ(c, 12, 5, 8, 0x44201020);
            circ(c, -14, 9, 5, 0x44201020);
            circ(c, -9, -12, 9, 0x33FFFFFF);
        }
        return pics[id];
    }

    private void hull(Canvas c, int col, float h) {
        float x0 = 0, y0 = 0;
        for (int e = -1; e <= 1; e += 2) {
            float s = e * (32 - Math.abs(h) * 0.6f) + h * 0.4f;
            float[] p = {x0 - 34, y0 + e * 8, x0 - 30, y0 + s, x0 - 6, y0 + s, x0 + 16, y0 + e * 9};
            opoly(c, shade(col, 0.15f), 5, p, 4);
            line(c, x0 - 16, y0 + s, x0 + 14, y0 + s, 6, 0xFFDDE4F2);
        }
        float[] b0 = {x0 - 36, y0 - 11, x0 + 14, y0 - 15, x0 + 46, y0 + h * 0.3f, x0 + 14, y0 + 15, x0 - 36, y0 + 11};
        opoly(c, light(col, 0.12f), 5, b0, 5);
        line(c, x0 - 26, y0 + 7, x0 + 18, y0 + 9, 4, 0x55000000);
    }

    private void foe(Canvas c, int k) {
        float x0 = ex[k], y0 = ey[k], r = SIZE[ek[k]];
        boolean lit = hit[k] > 0 && (ek[k] != BOSS || (int) (t * 22) % 5 == 0);
        int body = lit ? WHITE : shade(HUE[sector], 0.3f), dark = lit ? WHITE : 0xFF3A3558;
        switch (ek[k]) {
            case DRONE:
                sprite(c, 20 + (lit ? 1 : 0), x0, y0, 0, 1);
                break;
            case DART:
                sprite(c, 22 + (lit ? 1 : 0), x0, y0, act[k] < -50 ? ang(evx[k], evy[k]) : 3.14f, 1);
                break;
            case GUNNER:
                sprite(c, 24 + (lit ? 1 : 0), x0, y0, 0, 1);
                for (int e = -1; e <= 1; e += 2) circ(c, x0 + 10, y0 + e * 20, 4, (int) (t * 6) % 2 == 0 ? 0xFFFF4F4F : 0xFF6A2030);
                break;
            case SPINNER:
                for (int e = 0; e < 3; e++) {
                    float g = rot[k] * 1.6f + e * 2.094f;
                    line(c, x0, y0, x0 + cos(g) * 36, y0 + sin(g) * 36, 17, INK);
                    line(c, x0, y0, x0 + cos(g) * 34, y0 + sin(g) * 34, 11, body);
                    circ(c, x0 + cos(g) * 36, y0 + sin(g) * 36, 8, 0xFFFFB02E);
                }
                dot(c, x0, y0, 17, dark);
                break;
            case CARRIER:
                sprite(c, 26 + (lit ? 1 : 0), x0, y0, 0, 1.6f);
                circ(c, x0 - 16 + (int) (t * 5) % 4 * 18, y0, 6, 0xFFFFE27A);
                break;
            case ROCK:
                sprite(c, 28 + k % 3 * 2 + (lit ? 1 : 0), x0, y0, rot[k] * 0.6f, emax[k] > 30 ? 1 : 0.58f);
                break;
            case MINE:
                for (int e = 0; e < 8; e++) line(c, x0, y0, x0 + cos(e * 0.785f + rot[k]) * 28, y0 + sin(e * 0.785f + rot[k]) * 28, 7, INK);
                dot(c, x0, y0, 18, lit ? WHITE : 0xFF4A4668);
                circ(c, x0, y0, 7, (int) (t * 5 + k) % 2 == 0 ? 0xFFFF3A3A : 0xFF6A1A2A);
                break;
            default: chief(c, k, x0, y0, lit);
        }
        if (ek[k] == CARRIER) {
            rect(c, x0 - 50, y0 - 74, x0 + 50, y0 - 67, 0xAA140A20);
            rect(c, x0 - 50, y0 - 74, x0 - 50 + 100 * ehp[k] / emax[k], y0 - 67, 0xFFFF5F5F);
        }
    }

    private void chief(Canvas c, int k, float x0, float y0, boolean lit) {
        float q = ehp[k] / emax[k];
        int angry = q < 0.45f ? 0xFFFF3A3A : 0xFFFFE27A;
        switch (sector) {
            case 0: {
                // a stone skull with drills
                for (int e = -1; e <= 1; e += 2) {
                    float[] d = {x0 - 40, y0 + e * 60, x0 - 160 - sin(t * 30) * 5, y0 + e * 84, x0 - 30, y0 + e * 112};
                    opoly(c, 0xFFB9C3D6, 7, d, 3);
                    for (int z = 0; z < 3; z++) line(c, x0 - 60 - z * 26, y0 + e * (68 + z * 5) - 4, x0 - 60 - z * 26 - (t * 60 % 8), y0 + e * (96 - z * 3), 4, 0xFF6E7894);
                }
                float[] p = new float[20];
                for (int e = 0; e < 10; e++) {
                    float g = e * 0.6283f, r = 108 + e * 53 % 24;
                    p[e * 2] = x0 + 16 + cos(g) * r;
                    p[e * 2 + 1] = y0 + sin(g) * r;
                }
                opoly(c, lit ? 0xFFF0E4D0 : 0xFF9A8674, 9, p, 10);
                circ(c, x0 + 30, y0 - 50, 40, 0x22FFFFFF);
                for (int e = -1; e <= 1; e += 2) {
                    circ(c, x0 - 46, y0 + e * 34, 25, INK);
                    glow(c, x0 - 48, y0 + e * 34, 38, alpha(angry, 0.9f));
                    circ(c, x0 - 50, y0 + e * 34, 11, angry);
                }
                for (int e = -2; e <= 2; e++) line(c, x0 - 92, y0 + e * 11, x0 - 70, y0 + e * 11, 6, INK);
                break;
            }
            case 1: {
                // a queen made of jelly
                for (int e = -3; e <= 3; e++) {
                    float lx = x0 + 30, ly = y0 + e * 27;
                    for (int z = 1; z < 7; z++) {
                        float nx = x0 + 30 + z * 27, ny = y0 + e * 30 + sin(t * 4 + z * 0.8f + e) * 15;
                        line(c, lx, ly, nx, ny, 15 - z * 1.8f, z % 2 == 0 ? 0xFFFF9BE0 : 0xFFD85FC8);
                        lx = nx;
                        ly = ny;
                    }
                }
                float b0 = sin(t * 4) * 6;
                circ(c, x0, y0, 112 + b0, INK);
                circ(c, x0, y0, 106 + b0, lit ? WHITE : 0xFFE86FD0);
                lit(c, x0, y0, 106 + b0, 106 + b0);
                circ(c, x0 + 14, y0, 74, 0x55FFFFFF);
                for (int e = -1; e <= 1; e += 2) {
                    oval(c, x0 - 54, y0 + e * 34, 15, 23, INK);
                    circ(c, x0 - 58, y0 + e * 34 - 8, 6, WHITE);
                    if (q < 0.45f) line(c, x0 - 84, y0 + e * 22, x0 - 38, y0 + e * 58, 8, INK);
                }
                float[] p = {x0 + 66, y0 - 60, x0 + 134, y0 - 50, x0 + 96, y0 - 24, x0 + 140, y0, x0 + 96, y0 + 24, x0 + 134, y0 + 50, x0 + 66, y0 + 60};
                opoly(c, GOLD, 6, p, 7);
                break;
            }
            case 2: {
                // a castle of ice with two towers
                for (int e = -1; e <= 1; e += 2) {
                    obox(c, x0 - 70, y0 + e * 90 - 30, x0 + 80, y0 + e * 90 + 30, 9, lit ? WHITE : 0xFF6FA8D8);
                    obox(c, x0 - 112, y0 + e * 90 - 10, x0 - 60, y0 + e * 90 + 10, 4, 0xFF3A5A8A);
                    for (int z = 0; z < 3; z++) box(c, x0 - 40 + z * 36, y0 + e * 90 - 12, x0 - 20 + z * 36, y0 + e * 90 + 12, 4, 0xFFFFE9A0);
                }
                float[] p = {x0 - 96, y0 - 40, x0 - 30, y0 - 78, x0 + 96, y0 - 66, x0 + 120, y0, x0 + 96, y0 + 66, x0 - 30, y0 + 78, x0 - 96, y0 + 40};
                opoly(c, lit ? WHITE : 0xFFA8D8F4, 9, p, 7);
                for (int z = 0; z < 5; z++) line(c, x0 - 40 + z * 30, y0 - 60, x0 - 20 + z * 26, y0 + 56, 4, 0x66FFFFFF);
                circ(c, x0 - 40, y0, 37, INK);
                circ(c, x0 - 40, y0, 31, 0xFF1C3A6A);
                glow(c, x0 - 42, y0, 48, beamT >= 0 ? 0xFFFFFFFF : alpha(0xFF5FE8FF, 0.8f));
                circ(c, x0 - 44, y0, 14, angry);
                break;
            }
            case 3:
                // a serpent of fire: the body follows the head
                for (int z = 9; z > 0; z--) {
                    float sx1 = x0 + z * 36, sy1 = y0 + sin(bossT * 1.3f * 1.6f - z * 0.55f) * (14 + z * 9), r = 56 - z * 3.6f;
                    circ(c, sx1, sy1, r + 5, INK);
                    circ(c, sx1, sy1, r, z % 2 == 0 ? 0xFFFF7A1E : 0xFFFFB02E);
                    poly(c, 0xFFE8344F, sx1 - 10, sy1 - r + 4, sx1 + 6, sy1 - r - 20, sx1 + 18, sy1 - r + 6);
                }
                circ(c, x0, y0, 76, INK);
                circ(c, x0, y0, 70, lit ? WHITE : 0xFFFF8A2E);
                lit(c, x0, y0, 70, 70);
                for (int e = -1; e <= 1; e += 2) {
                    float[] p = {x0 + 10, y0 + e * 54, x0 + 66, y0 + e * 104, x0 + 46, y0 + e * 38};
                    opoly(c, 0xFFFFE0A0, 5, p, 3);
                    float[] j0 = {x0 - 30, y0 + e * 8, x0 - 116, y0 + e * (20 + sin(t * 6) * 10), x0 - 30, y0 + e * 56};
                    opoly(c, lit ? WHITE : 0xFFFF6A1E, 6, j0, 3);
                    circ(c, x0 - 14, y0 + e * 30, 13, WHITE);
                    circ(c, x0 - 19, y0 + e * 30, 7, q < 0.45f ? 0xFFE8283F : INK);
                }
                break;
            default: {
                // the core: rings around a burning eye
                for (int z = 0; z < 3; z++) {
                    float r = 128 - z * 24;
                    for (int e = 0; e < 4 + z; e++) arc(c, x0, y0, r, t * (z % 2 == 0 ? 60 : -90) + e * 360f / (4 + z), 230f / (4 + z), 17, INK);
                    for (int e = 0; e < 4 + z; e++) arc(c, x0, y0, r, t * (z % 2 == 0 ? 60 : -90) + e * 360f / (4 + z), 230f / (4 + z), 11, lit ? WHITE : z == 0 ? 0xFF5A4A80 : z == 1 ? 0xFF8A3A5E : 0xFFB9A8E8);
                }
                glow(c, x0, y0, 110, alpha(0xFFFF3A5A, 0.8f + 0.2f * sin(t * 6)));
                circ(c, x0, y0, 56, INK);
                circ(c, x0, y0, 50, lit ? WHITE : 0xFFFF5A5A);
                int j = prey(x0, y0);
                float a0 = j < 0 ? 3.14f : ang(x[j] - x0, y[j] - y0);
                circ(c, x0 + cos(a0) * 15, y0 + sin(a0) * 15, 27, 0xFFFFE9A0);
                oval(c, x0 + cos(a0) * 20, y0 + sin(a0) * 20, 8, 20, INK);
            }
        }
    }

    private void signs(Canvas c) {
        boolean four = views > 2;
        for (int k = 0; k < E; k++) if (on[k] && ek[k] == BOSS) {
            float w = Math.min(560, W * 0.4f), y0 = four ? H / 2 : 58;
            obox(c, W / 2 - w / 2 - 4, y0 - 11, W / 2 + w / 2 + 4, y0 + 11, 9, 0xFF2A1430);
            gbox(c, W / 2 - w / 2, y0 - 8, W / 2 - w / 2 + w * Math.max(0.02f, ehp[k] / emax[k]), y0 + 8, 7, 0xFFFF8A9A, 0xFFD81E4A);
            if (!four) text(c, CHIEF[sector], W / 2, y0, 15, WHITE);
        }
        if (combo > 9) otext(c, "x" + (1 + Math.min(4, combo / 12)) + "   " + combo, W * 0.5f, four ? H / 2 - 40 : 96, 28 + Math.min(12, combo / 8), GOLD);
        if (banner > 0) {
            float z = Math.min(1, banner * 2);
            if (bossOut) {
                if ((int) (banner * 5) % 2 == 0) rect(c, 0, H / 2 - 74, W, H / 2 + 74, 0x66C81E3A);
                otext(c, "WARNING!", W / 2, H / 2 - 24, 62, 0xFFFFD23F);
                otext(c, CHIEF[sector], W / 2, H / 2 + 38, 38, WHITE);
            } else {
                otext(c, Tr.f("SECTOR #", depth + 1), W / 2, H / 2 - 30, 58 * z + 6, WHITE);
                otext(c, SECTOR[sector], W / 2, H / 2 + 32, 34 * z + 4, HUE[sector]);
            }
        }
        if (ending >= 0) otext(c, "THE STARS HAVE FALLEN", W / 2, H / 2, fit("THE STARS HAVE FALLEN", 70, W - 100), 0xFFFF8A8A);
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        if (!human[i]) return;
        float g = grip(v), x0 = 18 * g, y0 = 24 * g;
        if (views > 1) {
            // near the owner's thumbs, not where the shots fly
            x0 = w * 0.36f;
            y0 = h - 22 * g;
        }
        for (int q = 0; q < 4; q++) heart(c, x0 + 10 * g + q * 25 * g, y0, 9 * g, q < hp[i] ? 0xFFFF5F7A : 0x66241A33);
        for (int q = 0; q < bombs[i]; q++) star(c, x0 + 124 * g + q * 23 * g, y0, 10.5f * g, 0, 0xFFC98CFF);
        if (views == 1) text(c, Tr.f("SPARE SHIPS: #", lives), x0 + 78 * g, y0 + 28 * g, 17 * g, 0xFFD8D0FF);
        if (views == 1) otext(c, String.valueOf((int) pts[i]), w - 110 * g, y0, 27 * g, WHITE);
        if (!flying(i)) otext(c, back[i] > 1e8f ? "OUT OF SHIPS" : Tr.f("BACK IN #", (int) Math.ceil(back[i])), w / 2, h * 0.5f, 30 * g, 0xFFFFB0B0);
    }

    @Override
    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) {
            for (int e = -1; e <= 1; e++) line(c, x0 - s * 0.6f, y0 + e * s * 0.5f, x0 + s * (0.7f - Math.abs(e) * 0.3f), y0 + e * s * 0.5f, s * 0.24f, col);
        } else star(c, x0, y0, s * 0.95f, t * 0.6f, col);
    }

    @Override
    public int result() {
        return depth + 1;
    }

    @Override
    public String summary() {
        float all = 0;
        for (int i = 0; i < n; i++) all += pts[i];
        return Tr.f("SECTOR #, # POINTS", depth + 1, Math.round(all));
    }

    @Override
    public String scoreText(int i) {
        return String.valueOf((int) pts[i]);
    }

    @Override
    public int poster() {
        return 22;
    }

    @Override
    public boolean posing() {
        for (int k = 0; k < E; k++) if (on[k] && ek[k] == BOSS && ex[k] < W - 170 && bossT > 6 && sector > 0) return true;
        return false;
    }
}
