package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Platform fighter: the more damage, the further you fly. Three lives, special moves by species. */
public class ClawClash extends BigGame {
    static final int LIVES = 3;
    static final float R = 36, GRAV = 2300;
    /** Moves. */
    static final int NONE = 0, JAB = 1, SIDE = 2, UPPER = 3, STOMP = 4, SMASH = 5, RISE = 6, SPECIAL = 7;
    static final float[] LONG = {0, 0.26f, 0.32f, 0.32f, 0.4f, 0.42f, 0.5f, 0.5f}, FROM = {0, 0.05f, 0.07f, 0.06f, 0.07f, 0.06f, 0.02f, 0.05f}, TILL = {0, 0.15f, 0.2f, 0.2f, 0.36f, 0.24f, 0.36f, 0.4f}, HURT = {0, 5, 9, 8, 11, 17, 9, 12}, PUSH = {0, 210, 330, 340, 300, 520, 330, 380};
    /** Kinds of specials: 0 fireball, 1 dash cut, 2 ground slam, 3 whirl, 4 tongue, 5 slide. */
    static final int[] KIND = {0, 1, 2, 3, 2, 3, 1, 1, 1, 5, 2, 4, 3, 5, 0, 0, 2, 3, 5, 4, 1, 2, 0, 0};
    static final String[] MOVE = {"FIREBALL", "SHADOW CUT", "EARTHQUAKE", "WHIRLWIND", "TONGUE GRAB", "ROCKET SLIDE"};

    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], dmg = new float[4], act = new float[4], stun = new float[4], safe = new float[4], charge = new float[4], cool = new float[4], gone = new float[4], star = new float[4], big = new float[4], lagV = new float[4], hold = new float[4], drop = new float[4],
            spinA = new float[4], squash = new float[4], shownDmg = new float[4], botX = new float[4], botY = new float[4], since = new float[4];
    final int[] move = new int[4], face = new int[4], jumps = new int[4], lives = new int[4], kos = new int[4], lastBy = new int[4], on = new int[4];
    final boolean[] air = new boolean[4], upWas = new boolean[4], rose = new boolean[4];
    final boolean[][] struck = new boolean[4][4];
    final int[] order = new int[4];
    int fallen;
    final int[] falls = new int[4];

    /** Platforms: left, top, right, solid (1) or thin (0), movement. */
    float[][] plat;
    float gravity = 1, clock = 180, hitStop, camX, camY, zoom = 1, lava = 1e9f, itemIn = 7, shake;
    static final int M = 12;
    /** Things: 0 none, 1 fireball, 2 bomb, 3 apple, 4 star, 5 mushroom, 6 shock wave. */
    final int[] mk = new int[M], mo = new int[M];
    final float[] mx = new float[M], my = new float[M], mvx = new float[M], mvy = new float[M], ml = new float[M];
    float ending = -1;

    public ClawClash() {
        labelA = "HIT";
        labelB = "SPECIAL";
    }

    protected void init() {
        theme = -1;
        float c0 = 0;
        // World: x = 0 is the middle of the stage, y = 0 the top of the main floor, up is negative.
        if (level == 0) plat = new float[][]{{-430, 0, 430, 1, 0}, {-330, -170, -90, 0, 0}, {90, -170, 330, 0, 0}, {-120, -330, 120, 0, 0}};
        else if (level == 1) plat = new float[][]{{-520, 0, -140, 1, 0}, {140, 0, 520, 1, 0}, {-140, 40, 140, 0, 0}, {-420, -190, -240, 0, 0}, {240, -190, 420, 0, 0}, {-110, -260, 110, 0, 0}};
        else if (level == 2) {
            plat = new float[][]{{-330, 0, 330, 1, 0}, {-560, -120, -390, 0, 1}, {390, -120, 560, 0, 2}, {-100, -240, 100, 0, 3}};
            gravity = 0.66f;
        } else if (level == 4) {
            // the deck, two yards and a crow's nest; everything heaves with the sea
            plat = new float[][]{{-470, 0, 470, 1, 4}, {-330, -190, -130, 0, 4}, {130, -190, 330, 0, 4}, {-80, -350, 80, 0, 4}};
        } else if (level == 5) {
            // floes of thin ice sink soon after somebody has stepped on them
            plat = new float[][]{{-340, 0, 340, 1, 0}, {-540, -90, -390, 0, 5}, {390, -90, 540, 0, 5}, {-250, -210, -70, 0, 5}, {70, -210, 250, 0, 5}, {-90, -350, 90, 0, 5}};
        } else {
            plat = new float[][]{{-360, 0, 360, 1, 0}, {-560, -110, -400, 0, 0}, {400, -110, 560, 0, 0}, {-260, -210, -60, 0, 0}, {60, -210, 260, 0, 0}, {-90, -370, 90, 0, 0}};
            lava = 420;
        }
        crack = new float[plat.length];
        if (stage == 1) clock = 120;
        for (int i = 0; i < n; i++) {
            lives[i] = LIVES;
            dmg[i] = first();
            x[i] = (i - (n - 1) / 2f) * (level == 1 ? 260 : 170);
            if (level == 1 && Math.abs(x[i]) < 150) x[i] = x[i] < 0 ? -200 : 200;
            y[i] = -R - 200;
            face[i] = x[i] < 0 ? 1 : -1;
            lastBy[i] = -1;
            safe[i] = 1.5f;
            air[i] = true;
        }
        camY = -140;
    }

    /** How long somebody has stood on a floe; below zero it is under water. */
    float[] crack;

    /** Damage at the start of a life. */
    float first() {
        return stage == 3 ? 130 : 0;
    }

    boolean mates(int i, int j) {
        return stage == 2 && i >= 0 && i % 2 == j % 2;
    }

    float px(int k) {
        float[] p = plat[k];
        return p[4] == 1 ? sin(t * 0.7f) * 70 : p[4] == 2 ? -sin(t * 0.7f) * 70 : 0;
    }

    float py(int k) {
        return plat[k][1] + (plat[k][4] == 3 ? sin(t * 0.9f) * 70 : plat[k][4] == 4 ? sin(t * 0.8f) * 20 : crack[k] < 0 ? 900 : crack[k] * 9);
    }

    boolean alive0(int i) {
        return lives[i] > 0 && gone[i] <= 0;
    }

    float size(int i) {
        return R * (big[i] > 0 ? 1.45f : 1);
    }

    // ---------------------------------------------------------------- moves

    void start(int i, int m) {
        move[i] = m;
        act[i] = 0;
        for (int j = 0; j < 4; j++) struck[i][j] = false;
    }

    protected void pressA(int i, boolean dn) {
        if (!alive0(i) || stun[i] > 0) return;
        if (dn) {
            if (move[i] == NONE) hold[i] = 0.001f;
            return;
        }
        if (hold[i] <= 0) return;
        float h = hold[i];
        hold[i] = 0;
        if (move[i] != NONE) return;
        if (Math.abs(sx[i]) > 0.35f) face[i] = sx[i] > 0 ? 1 : -1;
        charge[i] = clamp((h - 0.22f) / 0.8f, 0, 1);
        if (charge[i] > 0.05f && !air[i]) {
            start(i, SMASH);
            vx[i] = face[i] * 330;
        } else if (sy[i] < -0.45f) {
            start(i, UPPER);
            if (!air[i]) vy[i] = -330;
        } else if (sy[i] > 0.45f && air[i]) {
            start(i, STOMP);
            vy[i] = 900;
            vx[i] *= 0.3f;
        } else if (Math.abs(sx[i]) > 0.35f) {
            start(i, SIDE);
            vx[i] = face[i] * 520;
        } else start(i, JAB);
        snd(Sfx.WHOOSH);
    }

    protected void pressB(int i, boolean dn) {
        if (!dn || !alive0(i) || stun[i] > 0 || move[i] != NONE) return;
        hold[i] = 0;
        if (Math.abs(sx[i]) > 0.3f) face[i] = sx[i] > 0 ? 1 : -1;
        if (sy[i] < -0.4f) {
            // The rising move brings everybody back to the stage, once per flight.
            if (rose[i]) return;
            rose[i] = true;
            start(i, RISE);
            vy[i] = -1020 * (float) Math.sqrt(gravity);
            vx[i] = sx[i] * 420;
            snd(Sfx.JUMP);
            return;
        }
        if (cool[i] > 0) return;
        int k = KIND[Look.of[i].animal % KIND.length];
        cool[i] = k == 0 ? 0.75f : 1.1f;
        start(i, SPECIAL);
        switch (k) {
            case 0:
                put(1, x[i] + face[i] * 46, y[i] - 6, face[i] * 760, 0, i, 1.3f);
                snd(Sfx.ROCKET);
                break;
            case 1:
                vx[i] = face[i] * 1250;
                vy[i] = Math.min(vy[i], -60);
                safe[i] = Math.max(safe[i], 0.16f);
                snd(Sfx.SLASH);
                break;
            case 2:
                vy[i] = air[i] ? 1250 : -520;
                snd(Sfx.GROWL);
                break;
            case 3:
                vy[i] = Math.min(vy[i], -180);
                snd(Sfx.WHOOSH);
                break;
            case 4: snd(Sfx.BOING); break;
            default:
                vx[i] = face[i] * 900;
                snd(Sfx.DRIFT);
        }
    }

    protected float ready(int i, int k) {
        return k == 1 ? 1 - clamp(cool[i] / 1.1f, 0, 1) : hold[i] > 0 ? clamp((hold[i] - 0.22f) / 0.8f, 0.02f, 1) : 1;
    }

    void put(int k, float x0, float y0, float v0, float v1, int who, float life) {
        for (int q = 0; q < M; q++) if (mk[q] == 0) {
            mk[q] = k;
            mx[q] = x0;
            my[q] = y0;
            mvx[q] = v0;
            mvy[q] = v1;
            mo[q] = who;
            ml[q] = life;
            return;
        }
    }

    /** Hits j: damage first, then the flight, which grows with everything taken so far. */
    void strike(int i, int j, float d, float push, float dx, float dy) {
        if (safe[j] > 0 || star[j] > 0 || !alive0(j) || i != j && mates(i, j)) return;
        if (i >= 0) {
            d *= big[i] > 0 ? 1.4f : 1;
            push *= big[i] > 0 ? 1.25f : 1;
            lastBy[j] = i;
            since[j] = 0;
        }
        if (star[Math.max(0, i)] > 0 && i >= 0) d *= 1.5f;
        dmg[j] += d;
        float l = Math.max(0.01f, dist(0, 0, dx, dy)), kb = (push + dmg[j] * push * 0.0125f) * (big[j] > 0 ? 0.75f : 1);
        vx[j] = dx / l * kb;
        vy[j] = dy / l * kb - 60;
        stun[j] = clamp(kb / 1500, 0.12f, 0.75f);
        move[j] = NONE;
        hold[j] = 0;
        air[j] = true;
        rose[j] = false;
        if (jumps[j] < 1) jumps[j] = 1;
        hitStop = Math.min(0.13f, 0.03f + kb / 16000);
        shake = Math.max(shake, kb / 90);
        fx.burst(x[j], y[j], kb > 900 ? 0xFFFF8A2E : WHITE, 10, 300 + kb * 0.3f);
        if (kb > 900) {
            fx.wave(x[j], y[j], 130, 0xFFFFD23F);
            snd(Sfx.CRASH);
        }
        fx.say(x[j], y[j] - 66, Math.round(dmg[j]) + "%", 24 + Math.min(22, kb / 60), heat(dmg[j]));
        snd(Sfx.PUNCH);
        if (human[j] && !mute) Sfx.vibrate(kb > 900 ? 60 : 25);
    }

    static int heat(float d) {
        return d < 40 ? WHITE : d < 80 ? 0xFFFFE27A : d < 120 ? 0xFFFF9A3A : 0xFFFF4A4A;
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (!alive0(i)) return;
        int goal = -1;
        float best = 1e9f;
        for (int j = 0; j < n; j++) if (j != i && alive0(j) && !mates(i, j)) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d < best) {
                best = d;
                goal = j;
            }
        }
        float floor = under(x[i], y[i]), wx = 0, wy = 0;
        boolean outside = floor > 1e8f;
        if (outside) {
            // back to the stage
            wx = x[i] > 0 ? -1 : 1;
            if (vy[i] > 120 && y[i] > -140) {
                if (jumps[i] > 0) wy = (int) (t * 9) % 2 == 0 ? -1 : 0;
                else if (!rose[i] && y[i] > 40) {
                    stick(i, wx, -1);
                    button(i, 1, true);
                    button(i, 1, false);
                    return;
                }
            }
            if (level == 1 && Math.abs(x[i]) < 150) wx = x[i] < 0 ? -1 : 1;
        } else if (goal >= 0) {
            float dx = x[goal] - x[i], dy = y[goal] - y[i];
            boolean off = under(x[goal], y[goal]) > 1e8f;
            for (int k = 0; k < M; k++) if (mk[k] >= 3 && mk[k] <= 5 && Math.abs(mx[k] - x[i]) < 260 && Math.abs(my[k] - y[i]) < 90) dx = mx[k] - x[i];
            wx = Math.abs(dx) > 62 ? dx > 0 ? 1 : -1 : 0;
            if (off && Math.abs(x[i]) > 250 && x[i] * wx > 0) wx = 0;
            // do not run off the edge
            if (!air[i] && under(x[i] + wx * 60, y[i]) > 1e8f) wx = 0;
            if (dy < -90 && Math.abs(dx) < 230 && every(i, dt, 0.35f, 0)) wy = -1;
            if (dy > 110 && !air[i] && chance(0.05f)) wy = 1;
            if (stun[i] <= 0 && move[i] == NONE && Math.abs(dx) < 118 && Math.abs(dy) < 100 && every(i, dt, 0.24f + (1 - sk[i]) * 0.4f, 1)) {
                stick(i, dy < -46 ? 0 : dx > 0 ? 0.8f : -0.8f, dy < -46 ? -1 : dy > 50 && air[i] ? 1 : 0);
                if (dmg[goal] > 60 && !air[i] && chance(0.5f)) hold[i] = rr(0.4f, 1);
                else hold[i] = 0.05f;
                a[i] = false;
                pressA(i, false);
                return;
            }
            if (Math.abs(dy) < 70 && Math.abs(dx) > 120 && Math.abs(dx) < 480 && cool[i] <= 0 && chance(0.02f)) {
                stick(i, dx > 0 ? 1 : -1, 0);
                button(i, 1, true);
                button(i, 1, false);
                return;
            }
        }
        botX[i] += (wx - botX[i]) * Math.min(1, dt * 10);
        stick(i, botX[i], wy);
    }

    /** Height of the floor below a point, or far away. */
    float under(float x0, float y0) {
        float b0 = 1e9f;
        for (int k = 0; k < plat.length; k++) if (x0 > plat[k][0] + px(k) - 8 && x0 < plat[k][2] + px(k) + 8 && crack[k] >= 0 && py(k) > y0 - 20 && py(k) < b0) b0 = py(k);
        return b0;
    }

    protected void update(float dt) {
        clocks(dt);
        shake = Math.max(0, shake - dt * 60);
        if (ending >= 0) {
            ending += dt;
            if (ending > 2) finish();
        }
        if (hitStop > 0) {
            hitStop -= dt;
            return;
        }
        if (ending > 0) dt *= 0.45f;
        clock -= dt;
        if (level == 3) {
            // The lava breathes: every 24 seconds it covers the main floor.
            float q = t % 24;
            lava = q < 14 ? 330 : q < 17 ? 330 - (q - 14) / 3 * 385 : q < 21 ? -55 : -55 + (q - 21) / 3 * 385;
            if (q >= 13 && q - dt < 13) {
                snd(Sfx.HURRY);
                fx.say(0, -330, "THE LAVA RISES!", 44, 0xFFFF9A3A);
            }
        }
        for (int k = 0; k < plat.length; k++) if (plat[k][4] == 5) {
            boolean stood = false;
            for (int i = 0; i < n; i++) stood |= alive0(i) && !air[i] && on[i] == k;
            if (crack[k] < 0) crack[k] = Math.min(0, crack[k] + dt);
            else if (stood || crack[k] > 0.6f) {
                crack[k] += dt;
                if (crack[k] > 1.8f) {
                    crack[k] = -4;
                    snd(Sfx.SPLASH);
                    for (int i = 0; i < n; i++) if (on[i] == k) air[i] = true;
                }
            } else crack[k] = Math.max(0, crack[k] - dt);
        }
        itemIn -= dt;
        if (itemIn < 0) {
            itemIn = rr(6, 11);
            put(2 + ri(4), rr(-300, 300), -640, 0, 0, -1, 14);
        }
        for (int i = 0; i < n; i++) fighter(i, dt);
        for (int i = 0; i < n; i++) blows(i);
        for (int i = 0; i < n; i++) for (int j = 0; j < i; j++) if (alive0(i) && alive0(j)) {
            float d = dist(x[i], y[i], x[j], y[j]), m = (size(i) + size(j)) * 0.8f;
            if (d < m && d > 0.1f && move[i] != SPECIAL && move[j] != SPECIAL) {
                float o = (m - d) * dt * 9 * (x[i] > x[j] ? 1 : -1);
                x[i] += o;
                x[j] -= o;
            }
        }
        for (int k = 0; k < M; k++) if (mk[k] > 0) thing(k, dt);
        // the camera holds everybody
        float l = 1e9f, r = -1e9f, t0 = 1e9f, b0 = -1e9f;
        for (int i = 0; i < n; i++) if (alive0(i)) {
            l = Math.min(l, x[i]);
            r = Math.max(r, x[i]);
            t0 = Math.min(t0, y[i]);
            b0 = Math.max(b0, y[i]);
        }
        if (l < 1e8f) {
            float z = clamp(Math.min(W / (r - l + 560), H / (b0 - t0 + 400)), 0.62f, 1.25f);
            zoom += (z - zoom) * Math.min(1, dt * 3);
            camX += (clamp((l + r) / 2, -260, 260) - camX) * Math.min(1, dt * 4);
            camY += (clamp((t0 + b0) / 2 - 30, -320, 20) - camY) * Math.min(1, dt * 4);
        }
        int up0 = 0;
        if (stage == 2) {
            for (int k = 0; k < 2; k++) for (int i = k; i < n; i += 2) if (lives[i] > 0) {
                up0++;
                break;
            }
        } else for (int i = 0; i < n; i++) if (lives[i] > 0) up0++;
        if (ending < 0 && (up0 <= 1 || clock <= 0)) {
            ending = 0;
            snd(Sfx.GONG);
        }
        for (int i = 0; i < n; i++) score[i] = stage == 1 ? kos[i] - falls[i] : lives[i] * 1000 - (lives[i] > 0 ? dmg[i] : 300 - order[i] * 40) + kos[i] * 5;
        if (stage == 2) {
            float[] sum = new float[2];
            for (int i = 0; i < n; i++) sum[i % 2] += lives[i] * 1000 - (lives[i] > 0 ? dmg[i] : 0);
            for (int i = 0; i < n; i++) score[i] = sum[i % 2];
        }
    }

    void fighter(int i, float dt) {
        if (lives[i] <= 0) return;
        cool[i] -= dt;
        safe[i] -= dt;
        star[i] -= dt;
        big[i] -= dt;
        since[i] += dt;
        drop[i] -= dt;
        squash[i] += (0 - squash[i]) * Math.min(1, dt * 9);
        shownDmg[i] += (dmg[i] - shownDmg[i]) * Math.min(1, dt * 9);
        if (gone[i] > 0) {
            gone[i] -= dt;
            if (gone[i] <= 0) {
                x[i] = (i - 1.5f) * 90;
                y[i] = -430;
                vx[i] = vy[i] = 0;
                dmg[i] = first();
                safe[i] = 2.4f;
                stun[i] = 0;
                move[i] = NONE;
                jumps[i] = 2;
                rose[i] = false;
                air[i] = true;
            }
            return;
        }
        if (hold[i] > 0) hold[i] += dt;
        if (stun[i] > 0) {
            stun[i] -= dt;
            spinA[i] += dt * 900 * (vx[i] > 0 ? 1 : -1);
            if (stun[i] <= 0) spinA[i] = 0;
        }
        if (move[i] != NONE) {
            act[i] += dt;
            if (act[i] > LONG[move[i]] && !(move[i] == SPECIAL && KIND[Look.of[i].animal % KIND.length] == 2 && air[i])) move[i] = NONE;
        }
        boolean free = stun[i] <= 0, busy = move[i] != NONE;
        float want = free ? sx[i] * 430 * (hold[i] > 0.22f ? 0.35f : 1) : 0, k = air[i] ? free ? 5 : 0.8f : busy ? 5 : level == 5 && on[i] == 0 ? 2.6f : 14;
        if (free && !busy || !air[i]) vx[i] += (want - vx[i]) * Math.min(1, dt * k);
        else vx[i] -= vx[i] * Math.min(1, dt * 0.9f);
        if (free && !busy && Math.abs(sx[i]) > 0.3f && hold[i] <= 0) face[i] = sx[i] > 0 ? 1 : -1;
        // Stick up: jump, and once more in the air. Stick down: through thin platforms.
        boolean up = sy[i] < -0.55f;
        if (up && !upWas[i] && free && move[i] != RISE && jumps[i] > 0) {
            vy[i] = (air[i] ? -800 : -880) * (float) Math.sqrt(gravity);
            jumps[i]--;
            air[i] = true;
            squash[i] = -0.25f;
            fx.puff(x[i], y[i] + 30, 0xAAFFFFFF);
            snd(Sfx.JUMP);
        }
        upWas[i] = up;
        if (sy[i] > 0.7f && free) {
            if (!air[i] && on[i] >= 0 && plat[on[i]][3] == 0) {
                drop[i] = 0.25f;
                air[i] = true;
            } else if (air[i] && vy[i] > -100 && vy[i] < 900) vy[i] += 3000 * dt;
        }
        int sp = KIND[Look.of[i].animal % KIND.length];
        boolean glide = move[i] == SPECIAL && (sp == 1 && act[i] < 0.24f || sp == 3);
        vy[i] += GRAV * gravity * dt * (glide ? 0.25f : stun[i] > 0 ? 0.75f : 1);
        if (move[i] == SPECIAL && sp == 3) vx[i] = face[i] * 330 + sx[i] * 160;
        vy[i] = Math.min(vy[i], 1300);
        float old = y[i] + size(i);
        x[i] += vx[i] * dt;
        y[i] += vy[i] * dt;
        boolean was = air[i];
        air[i] = true;
        on[i] = -1;
        for (int p = 0; p < plat.length; p++) {
            if (crack[p] < 0) continue;
            float l = plat[p][0] + px(p), r = plat[p][2] + px(p), t0 = py(p);
            if (x[i] < l - 14 || x[i] > r + 14) continue;
            if (vy[i] >= 0 && old <= t0 + 14 && y[i] + size(i) >= t0 && (drop[i] <= 0 || plat[p][3] == 1)) {
                y[i] = t0 - size(i);
                if (stun[i] > 0.2f && vy[i] > 500) {
                    vy[i] *= -0.55f;
                    continue;
                }
                if (was && vy[i] > 300) {
                    squash[i] = 0.3f;
                    if (vy[i] > 700) snd(Sfx.LAND);
                }
                if (move[i] == SPECIAL && sp == 2 && was) quake(i);
                vy[i] = 0;
                air[i] = false;
                on[i] = p;
                jumps[i] = 2;
                rose[i] = false;
                if (move[i] == STOMP) move[i] = NONE;
            } else if (plat[p][3] == 1 && y[i] + size(i) * 0.5f > t0 && y[i] < t0 + 170) {
                // the sides of the big blocks
                if (x[i] < (l + r) / 2) x[i] = Math.min(x[i], l - 14);
                else x[i] = Math.max(x[i], r + 14);
            }
        }
        if (y[i] + size(i) > lava && level == 3) {
            y[i] = lava - size(i);
            vy[i] = -1050;
            air[i] = true;
            jumps[i] = 1;
            rose[i] = false;
            if (safe[i] <= 0) {
                dmg[i] += 14;
                stun[i] = 0.2f;
                snd(Sfx.ROCKET);
                fx.burst(x[i], y[i] + 30, 0xFFFF8A2E, 14, 420);
            }
        }
        if (Math.abs(x[i]) > 1010 || y[i] > 620 || y[i] < -1080) lose(i);
    }

    void quake(int i) {
        put(6, x[i] + 40, y[i] + 20, 640, 0, i, 0.5f);
        put(6, x[i] - 40, y[i] + 20, -640, 0, i, 0.5f);
        shake = 14;
        snd(Sfx.BOOM);
        for (int q = -3; q <= 3; q++) fx.smoke(x[i] + q * 26, y[i] + 30, 26, 0xCCB9A88E);
        move[i] = NONE;
    }

    void lose(int i) {
        float ex = clamp(x[i], camX - W / 2 / zoom, camX + W / 2 / zoom), ey = clamp(y[i], camY - H / 2 / zoom, camY + H / 2 / zoom);
        for (int k = 0; k < 3; k++) fx.burst(ex, ey, k == 0 ? COL[i] : k == 1 ? WHITE : GOLD, 22, 700 + k * 260);
        fx.wave(ex, ey, 260, COL[i]);
        fx.flash = Math.max(fx.flash, 0.5f);
        shake = 26;
        snd(Sfx.BOOM);
        snd(Sfx.VOICE + i);
        int k = since[i] < 6 ? lastBy[i] : -1;
        if (k >= 0 && k != i) {
            kos[k]++;
            deed(k, Progress.KOS, 1);
            fx.say(x[k], y[k] - 80, "K.O.!", 40, GOLD);
        }
        lastBy[i] = -1;
        falls[i]++;
        if (stage != 1) lives[i]--;
        gone[i] = 1.5f;
        star[i] = big[i] = 0;
        hold[i] = 0;
        if (human[i] && !mute) Sfx.vibrate(120);
        if (lives[i] <= 0) order[i] = fallen++;
    }

    /** Active part of the move of i against everybody. */
    void blows(int i) {
        int m = move[i];
        if (!alive0(i) || m == NONE || act[i] < FROM[m] || act[i] > TILL[m]) return;
        float s = size(i) / R, hx = x[i], hy = y[i], r = 0, dx = face[i], dy = -0.55f, d = HURT[m], p = PUSH[m];
        int sp = KIND[Look.of[i].animal % KIND.length];
        switch (m) {
            case JAB: hx += face[i] * 46 * s; r = 34; break;
            case SIDE: hx += face[i] * 52 * s; r = 40; break;
            case UPPER: hy -= 48 * s; r = 46; dx = face[i] * 0.25f; dy = -1; break;
            case STOMP: hy += 42 * s; r = 42; dx = face[i] * 0.3f; dy = air[i] && y[i] < -40 ? 1 : -1; break;
            case SMASH: hx += face[i] * 58 * s; r = 52; d *= 0.8f + charge[i] * 0.9f; p *= 0.8f + charge[i] * 0.7f; dy = -0.62f; break;
            case RISE: r = 50; dx = face[i] * 0.4f; dy = -1; break;
            default:
                if (sp == 0 || sp == 2 && !air[i]) return;
                if (sp == 4) {
                    // the tongue pulls
                    float reach = 250 * sin(clamp((act[i] - 0.05f) / 0.35f, 0, 1) * 3.14f);
                    hx += face[i] * reach;
                    r = 34;
                    dx = -face[i];
                    dy = -0.7f;
                    p = 420;
                } else if (sp == 3) {
                    r = 74;
                    dy = -0.9f;
                } else r = 50;
        }
        r *= s;
        for (int j = 0; j < n; j++) if (j != i && alive0(j) && !struck[i][j] && dist(hx, hy, x[j], y[j]) < r + size(j) * 0.85f) {
            struck[i][j] = true;
            if (sp == 3 && m == SPECIAL) dx = x[j] > x[i] ? 1 : -1;
            strike(i, j, d, p, dx, dy);
        }
    }

    void thing(int k, float dt) {
        ml[k] -= dt;
        if (ml[k] <= 0) {
            if (mk[k] == 2) blast(k);
            mk[k] = 0;
            return;
        }
        if (mk[k] >= 2 && mk[k] <= 5) mvy[k] += 1300 * dt;
        float old = my[k];
        mx[k] += mvx[k] * dt;
        my[k] += mvy[k] * dt;
        if (mk[k] == 2 || mk[k] >= 3 && mk[k] <= 5) for (int p = 0; p < plat.length; p++) if (mx[k] > plat[p][0] + px(p) && mx[k] < plat[p][2] + px(p) && old + 22 <= py(p) + 12 && my[k] + 22 >= py(p) && mvy[k] >= 0) {
            my[k] = py(p) - 22;
            mvy[k] = 0;
            mvx[k] *= 0.8f;
        }
        for (int j = 0; j < n; j++) if (alive0(j) && j != mo[k] && dist(mx[k], my[k], x[j], y[j]) < size(j) + (mk[k] == 6 ? 34 : 24)) {
            switch (mk[k]) {
                case 1:
                    if (star[j] > 0 || safe[j] > 0) continue;
                    strike(mo[k], j, 9, 290, mvx[k], -160);
                    break;
                case 6:
                    if (safe[j] > 0) continue;
                    strike(mo[k], j, 12, 380, mvx[k] * 0.5f, -500);
                    break;
                case 2:
                    // whoever touches the bomb kicks it away; it goes off on its own
                    if (mo[k] == j || ml[k] > 13.4f) continue;
                    mvx[k] = face[j] * 720 + vx[j] * 0.4f;
                    mvy[k] = -480;
                    mo[k] = j;
                    ml[k] = Math.min(ml[k], 1.1f);
                    snd(Sfx.PUNCH);
                    continue;
                case 3:
                    dmg[j] = Math.max(0, dmg[j] - 45);
                    fx.say(x[j], y[j] - 60, "-45%", 28, 0xFF7CF29A);
                    snd(Sfx.HEAL);
                    break;
                case 4:
                    star[j] = 7;
                    snd(Sfx.POWER);
                    break;
                default:
                    big[j] = 9;
                    y[j] -= 20;
                    snd(Sfx.POWER);
            }
            fx.stars(mx[k], my[k], GOLD, 6);
            mk[k] = 0;
            return;
        }
        if (my[k] > 620) mk[k] = 0;
    }

    void blast(int k) {
        fx.burst(mx[k], my[k], 0xFFFFA22E, 26, 640);
        fx.wave(mx[k], my[k], 170, 0xFFFFD23F);
        for (int q = 0; q < 6; q++) fx.smoke(mx[k] + rr(-60, 60), my[k] + rr(-60, 60), 60, 0xCC4A3A54);
        snd(Sfx.BOOM);
        shake = 20;
        for (int j = 0; j < n; j++) if (alive0(j) && dist(mx[k], my[k], x[j], y[j]) < 165) strike(mo[k], j, 22, 560, x[j] - mx[k], Math.min(-40, y[j] - my[k]) - 40);
    }

    // ---------------------------------------------------------------- picture

    private static final Bitmap[] BACK = new Bitmap[6];

    /** The view behind the stage, painted once per stage. */
    private static Bitmap back(int k) {
        if (BACK[k] != null) return BACK[k];
        for (int q = 0; q < BACK.length; q++) BACK[q] = null;
        float z = fine ? 1.7f : 1;
        Bitmap b = Bitmap.createBitmap(Math.round(1000 * z), Math.round(500 * z), Bitmap.Config.RGB_565);
        BACK[k] = b;
        Canvas c = new Canvas(b);
        float keep = res;
        c.scale(z, z);
        res = z;
        java.util.Random r = new java.util.Random(k + 2);
        if (k == 0) {
            gbox(c, 0, 0, 1000, 500, 0, 0xFF2A1A5E, 0xFFFF7A6A);
            for (int q = 0; q < 60; q++) circ(c, r.nextFloat() * 1000, r.nextFloat() * 200, 1.4f, 0xCCFFFFFF);
            Scene.haze(c, 1000, 330, 0x66FFA0B0);
            glow(c, 700, 330, 230, 0xAAFFD27A);
            circ(c, 700, 330, 62, 0xFFFFE9A8);
            for (int pass = 0; pass < 3; pass++) for (float x0 = -20; x0 < 1010; ) {
                float w = 40 + r.nextFloat() * 60, h = 130 + pass * -20 + r.nextFloat() * (190 - pass * 30);
                rect(c, x0, 500 - h, x0 + w - 3, 500, pass == 0 ? 0xFF8A4A8E : pass == 1 ? 0xFF5A2F78 : 0xFF33205A);
                for (float yy = 512 - h; yy < 494; yy += 13) for (float xx = x0 + 6; xx < x0 + w - 11; xx += 12) if (r.nextInt(5) < 2 + pass) rect(c, xx, yy, xx + 6, yy + 7, pass == 0 ? 0x66FFE9A8 : 0xFFFFD27A);
                rect(c, x0, 500 - h, x0 + 2.5f, 500, 0x55FFB0A0);
                rect(c, x0 - 2, 500 - h, x0 + w - 1, 503 - h, 0x33FFFFFF);
                if (r.nextInt(3) == 0) {
                    line(c, x0 + w / 2, 500 - h, x0 + w / 2, 482 - h, 1.6f, 0xFF33205A);
                    circ(c, x0 + w / 2, 481 - h, 2, 0xFFFF5F6D);
                }
                x0 += w;
            }
        } else if (k == 1) {
            gbox(c, 0, 0, 1000, 500, 0, 0xFF4FA8D8, 0xFFE8F4C8);
            Scene.cloud(c, 180, 90, 1, 0xEEFFFFFF);
            Scene.cloud(c, 800, 130, 1.3f, 0xEEFFFFFF);
            Scene.peaks(c, 1000, 400, 230, 0xFF7FB8A8, false, 3);
            // the great temple
            for (int e = 0; e < 5; e++) gbox(c, 300 + e * 38, 370 - e * 44, 700 - e * 38, 420 - e * 44, 2, 0xFFD8C48A, 0xFFA8905E);
            for (int e = 0; e < 4; e++) obox(c, 446 + e * 30, 130, 460 + e * 30, 196, 2, 0xFFE8D8A8);
            float[] p = {430, 130, 500, 84, 570, 130};
            opoly(c, 0xFFD8604A, 4, p, 3);
            for (int q = 0; q < 22; q++) Scene.tree(c, r.nextFloat() * 1000, 440 + r.nextFloat() * 60, 0.9f + r.nextFloat() * 0.5f, q % 2 == 0 ? 0xFF3F9A5A : 0xFF2F7F52);
        } else if (k == 2) {
            gbox(c, 0, 0, 1000, 500, 0, 0xFF080616, 0xFF1C1440);
            for (int q = 0; q < 260; q++) circ(c, r.nextFloat() * 1000, r.nextFloat() * 500, 0.6f + r.nextFloat() * 1.4f, 0xDDFFFFFF);
            for (int q = 0; q < 12; q++) glow(c, 150 + r.nextFloat() * 700, 60 + r.nextFloat() * 300, 130 + r.nextFloat() * 120, q % 2 == 0 ? 0x446A4BFF : 0x44FF5FA8);
            Scene.nebula(c, 1000, 500, 0xFF8A5FFF);
            Scene.planet(c, 760, 150, 96, 0xFF4F9BE8);
            for (int q = 0; q < 6; q++) oval(c, 700 + q * 24, 120 + q * 13 % 60, 26, 10, 0x8876D08A);
            Scene.planet(c, 210, 330, 44, 0xFFC98A5A);
            arc(c, 210, 330, 74, 150, 240, 7, 0xAAE8C89A);
        } else if (k == 4) {
            gbox(c, 0, 0, 1000, 340, 0, 0xFF3A6AC8, 0xFFFFD0A0);
            glow(c, 240, 300, 200, 0xCCFFF0B0);
            circ(c, 240, 300, 46, 0xFFFFF4C8);
            for (int q = 0; q < 6; q++) Scene.cloud(c, 90 + q * 170, 70 + q * 53 % 90, 0.7f + q % 3 * 0.25f, 0xEEFFF4E8);
            // an island with a skull rock
            float[] p = {690, 340, 730, 262, 790, 230, 850, 250, 900, 300, 940, 340};
            opoly(c, 0xFF7A8A7A, 5, p, 6);
            for (int e = -1; e <= 1; e += 2) circ(c, 802 + e * 24, 284, 13, 0xFF3A4440);
            Scene.palm(c, 880, 306, 0.6f);
            gbox(c, 0, 330, 1000, 500, 0, 0xFF3F8FC8, 0xFF1F5A98);
            for (int q = 0; q < 60; q++) {
                float x0 = r.nextFloat() * 1000, y0 = 340 + r.nextFloat() * 150;
                line(c, x0, y0, x0 + 24 + r.nextFloat() * 30, y0, 2.5f, 0x66D8F0FF);
            }
        } else if (k == 5) {
            gbox(c, 0, 0, 1000, 500, 0, 0xFF1A2A6A, 0xFF9FD8F0);
            for (int q = 0; q < 90; q++) circ(c, r.nextFloat() * 1000, r.nextFloat() * 260, 1.2f, 0xCCFFFFFF);
            // northern lights
            for (int q = 0; q < 46; q++) line(c, q * 24, 120 + sin(q * 0.3f) * 40, q * 24 + 20, 30 + sin(q * 0.3f) * 40, 24, q % 2 == 0 ? 0x3360FFC0 : 0x3360B0FF);
            Scene.peaks(c, 1000, 400, 190, 0xFF9FBCE4, true, 9);
            gbox(c, 0, 390, 1000, 500, 0, 0xFF5FA8D8, 0xFF2F6AA8);
            for (int q = 0; q < 14; q++) {
                float x0 = r.nextFloat() * 1000, y0 = 410 + r.nextFloat() * 80;
                oval(c, x0, y0, 30 + r.nextFloat() * 30, 8, 0xFFE8F6FF);
            }
        } else {
            gbox(c, 0, 0, 1000, 500, 0, 0xFF2A0E1A, 0xFFB83A1E);
            Scene.peaks(c, 1000, 420, 300, 0xFF4A1C26, false, 6);
            float[] p = {330, 500, 440, 190, 560, 190, 680, 500};
            gpoly(c, 0xFF6A2A2E, 0xFF2A1018, p, 4);
            glow(c, 500, 180, 170, 0xDDFF8A2E);
            oval(c, 500, 192, 60, 9, 0xFFFFD23F);
            line(c, 490, 194, 470, 300, 13, 0xFFFF7A1E);
            line(c, 470, 300, 500, 420, 13, 0xFFFF7A1E);
            for (int q = 0; q < 10; q++) glow(c, r.nextFloat() * 1000, 480, 120, 0x99FF6A1E);
        }
        res = keep;
        return b;
    }

    @Override
    protected void world(Canvas c) {
        float sx0 = shake > 0 ? rr(-1, 1) * Math.min(12, shake) : 0, sy0 = shake > 0 ? rr(-1, 1) * Math.min(12, shake) : 0, bz = 0.9f + zoom * 0.18f, bw = W * 1.12f * bz, bh = bw / 2;
        if (bh < H * 1.1f) {
            bh = H * 1.1f;
            bw = bh * 2;
        }
        image(c, back(level), W / 2 - bw / 2 - camX * 0.1f, H / 2 - bh / 2 - (camY + 140) * 0.1f, W / 2 + bw / 2 - camX * 0.1f, H / 2 + bh / 2 - (camY + 140) * 0.1f);
        c.save();
        c.translate(W / 2 + sx0, H / 2 + 20 + sy0);
        c.scale(zoom, zoom);
        c.translate(-camX, -camY);
        for (int k = 0; k < plat.length; k++) platform(c, k);
        for (int k = 0; k < M; k++) if (mk[k] > 0) drawThing(c, k);
        for (int i = 0; i < n; i++) if (alive0(i)) draw(c, i);
        if (level == 3 && lava < 500) {
            glow(c, 0, lava + 30, 900, 0x66FF6A1E);
            rect(c, -1600, lava + 8, 1600, 900, 0xFFE84A12);
            for (float x0 = -1200; x0 < 1200; x0 += 80) circ(c, x0 + sin(t * 2 + x0) * 14, lava + 26 + sin(t * 3 + x0 * 0.02f) * 6, 46, 0xFFFF8A1E);
            for (float x0 = -1160; x0 < 1200; x0 += 160) circ(c, x0 + sin(t * 1.4f + x0) * 20, lava + 34, 20, 0xFFFFD23F);
        }
        fx.draw(c);
        c.restore();
        // arrows for those outside the picture
        for (int i = 0; i < n; i++) if (alive0(i)) {
            float px0 = W / 2 + (x[i] - camX) * zoom, py0 = H / 2 + 20 + (y[i] - camY) * zoom;
            if (px0 > -10 && px0 < W + 10 && py0 > -10 && py0 < H + 10) continue;
            float ex = clamp(px0, 52, W - 52), ey = clamp(py0, 120, H - 60);
            circ(c, ex, ey, 40, INK);
            circ(c, ex, ey, 36, alpha(COL[i], 0.9f));
            critter(c, i, ex, ey, 21, 0, 0, SCARED);
            arrow(c, ex + cos(ang(px0 - ex, py0 - ey)) * 50, ey + sin(ang(px0 - ex, py0 - ey)) * 50, 13, ang(px0 - ex, py0 - ey), COL[i]);
        }
        cards(c);
    }

    private void platform(Canvas c, int k) {
        float l = plat[k][0] + px(k), r = plat[k][2] + px(k), t0 = py(k);
        boolean solid = plat[k][3] == 1;
        if (crack[k] < 0) return;
        if (level == 4 && solid) {
            ship(c, l, r, t0);
            return;
        }
        int[] top = {0xFF8A93B8, 0xFF7FC06A, 0xFFB9C6E4, 0xFF6A4A4E, 0xFFB07A44, 0xFFF4FBFF}, body = {0xFF4A4468, 0xFFB09A6A, 0xFF4A5478, 0xFF3A2228, 0xFF7A4A2C, 0xFF9FCCEC}, thin = {0xFFE0704A, 0xFFC8B07A, 0xFF7F8FD8, 0xFF7A4A44, 0xFFC08A50, 0xFFCDEBFA};
        if (!solid) {
            obox(c, l, t0, r, t0 + 18, 7, thin[level]);
            rect(c, l + 5, t0 + 3, r - 5, t0 + 7, 0x55FFFFFF);
            if (level == 5) {
                for (int e = 0; e < 4; e++) poly(c, 0xFFCDEBFA, l + 12 + e * (r - l - 24) / 4, t0 + 17, l + 30 + e * (r - l - 24) / 4, t0 + 17, l + 20 + e * (r - l - 24) / 4, t0 + 34 + e % 2 * 10);
                if (crack[k] > 0.4f) for (int e = 0; e < 3; e++) line(c, l + (e + 0.6f) * (r - l) / 3, t0 + 2, l + (e + 0.4f) * (r - l) / 3 + 8, t0 + 16, 3, 0xFF5A90C0);
            } else if (level == 4) line(c, (l + r) / 2, t0 + 18, (l + r) / 2, py(0), 13, 0xFF8A5A34);
            else if (level == 2) for (int e = -1; e <= 1; e += 2) glow(c, (l + r) / 2 + e * (r - l) * 0.3f, t0 + 28, 30, 0xCC5FD8FF);
            else for (int e = -1; e <= 1; e += 2) line(c, (l + r) / 2 + e * (r - l) * 0.34f, t0 + 18, (l + r) / 2 + e * (r - l) * 0.22f, t0 + 40, 8, shade(thin[level], 0.35f));
            return;
        }
        float h = level == 2 ? 90 : 300;
        obox(c, l, t0, r, t0 + h, 14, body[level]);
        if (level == 0) for (float yy = t0 + 48; yy < t0 + h - 20; yy += 42) for (float xx = l + 26; xx < r - 30; xx += 48) box(c, xx, yy, xx + 24, yy + 24, 3, ((int) (xx * 7 + yy) & 3) == 0 ? 0xFFFFD27A : 0xFF352F52);
        else if (level == 1) for (int e = 0; e < 5; e++) for (float xx = l + 6 + e % 2 * 38; xx < r - 40; xx += 76) box(c, xx, t0 + 34 + e * 52, Math.min(r - 6, xx + 70), t0 + 80 + e * 52, 5, e % 2 == 0 ? 0xFFC4AE7C : 0xFFA88F60);
        else if (level == 2) {
            for (float xx = l + 30; xx < r - 20; xx += 60) circ(c, xx, t0 + 54, 11, (int) (xx * 0.1f + t * 3) % 3 == 0 ? 0xFF5FE8FF : 0xFF2F3A5E);
            for (int e = -1; e <= 1; e += 2) glow(c, e * 200, t0 + 104, 90, 0xCC5F9BFF);
        } else for (int e = 0; e < 5; e++) line(c, l + 50 + e * (r - l - 100) / 4, t0 + 60 + e % 2 * 30, l + 80 + e * (r - l - 100) / 4, t0 + 200, 9, level == 5 ? 0xFFE4F6FF : 0xFFFF6A1E);
        obox(c, l - 8, t0, r + 8, t0 + 26, 9, top[level]);
        rect(c, l, t0 + 4, r, t0 + 9, 0x55FFFFFF);
        if (level == 1) for (float xx = l; xx < r; xx += 26) circ(c, xx + 10, t0 + 26, 9, top[1]);
    }

    /** Hull, mast and sails of the pirate ship. */
    private void ship(Canvas c, float l, float r, float t0) {
        line(c, 0, t0, 0, t0 - 470, 30, INK);
        line(c, 0, t0, 0, t0 - 468, 20, 0xFF9A6438);
        float w = 60 + sin(t * 0.9f) * 16;
        for (int e = -1; e <= 1; e += 2) {
            float[] p = {e * 18, t0 - 332, e * 150, t0 - 316, e * (150 + w * 0.4f), t0 - 236, e * 130, t0 - 196, e * 18, t0 - 206};
            opoly(c, e < 0 ? 0xFFF4ECDC : 0xFFE8DCC4, 5, p, 5);
        }
        float[] flag = {0, t0 - 470, 74, t0 - 462 + sin(t * 5) * 5, 70, t0 - 424 + sin(t * 5 + 1) * 5, 0, t0 - 428};
        opoly(c, 0xFF2A2438, 4, flag, 4);
        circ(c, 34, t0 - 448, 10, WHITE);
        for (int e = -1; e <= 1; e += 2) circ(c, 34 + e * 4, t0 - 449, 2.6f, 0xFF2A2438);
        float[] hull = {l - 60, t0 - 34, l - 6, t0 + 4, r + 6, t0 + 4, r + 70, t0 - 46, r + 20, t0 + 130, r - 70, t0 + 220, l + 90, t0 + 220, l + 4, t0 + 120};
        opoly(c, 0xFF8A5430, 9, hull, 8);
        for (int k = 0; k < 4; k++) line(c, l + 14 + k * 22, t0 + 44 + k * 44, r - 14 - k * 16, t0 + 44 + k * 44, 4, 0x55301808);
        for (int k = 0; k < 6; k++) {
            float gx = l + 110 + k * (r - l - 220) / 5;
            obox(c, gx - 19, t0 + 58, gx + 19, t0 + 92, 5, 0xFF3A2418);
            circ(c, gx, t0 + 75, 11, 0xFF1A1428);
        }
        obox(c, l - 4, t0, r + 4, t0 + 22, 6, 0xFFB07A44);
        for (int k = 0; k < 13; k++) line(c, l + 30 + k * (r - l - 60) / 12, t0 + 3, l + 30 + k * (r - l - 60) / 12, t0 + 19, 2.5f, 0x66502A10);
        for (int k = 0; k < 9; k++) circ(c, l - 60 + k * (r - l + 120) / 8 + sin(t * 2 + k) * 10, 236 + sin(t * 1.6f + k) * 6, 44, 0xFF2F78B4);
        rect(c, -1500, 238, 1500, 900, 0xFF2A6CA6);
    }

    private void draw(Canvas c, int i) {
        float s = size(i), k = s / R, x0 = x[i], y0 = y[i], run = !air[i] && Math.abs(vx[i]) > 60 ? t * 17 : 0;
        int fur = Look.of[i].coat(), dark = shade(fur, 0.35f), m = move[i];
        if (safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0 && m != SPECIAL) return;
        float fl = under(x0, y0);
        if (fl < 1e8f) shadow(c, x0, fl + 3, s * clamp(1 - (fl - y0) / 700, 0.3f, 1));
        if (star[i] > 0) glow(c, x0, y0, s * 2.4f, alpha(Look.PAINT[(int) (t * 12) % 8], 0.9f));
        if (hold[i] > 0.22f) {
            float q = clamp((hold[i] - 0.22f) / 0.8f, 0, 1);
            glow(c, x0, y0, s * (1.6f + q), alpha(q >= 1 ? 0xFFFF5F3A : GOLD, 0.5f + 0.4f * sin(t * 30)));
        }
        if (m == SPECIAL && KIND[Look.of[i].animal % KIND.length] == 1) for (int q = 1; q < 5; q++) circ(c, x0 - vx[i] * 0.018f * q, y0, s * (1 - q * 0.15f), alpha(COL[i], 0.4f - q * 0.08f));
        // feet
        for (int e = -1; e <= 1; e += 2) {
            float fx0 = x0 + e * 14 * k + (run != 0 ? cos(run + e * 1.57f) * 15 * k : 0), fy0 = y0 + s * 0.86f - (run != 0 ? Math.max(0, sin(run + e * 1.57f)) * 12 * k : air[i] ? 3 - e * face[i] * 5 : 0);
            oval(c, fx0, fy0, 13.5f * k, 9.5f * k, INK);
            oval(c, fx0, fy0, 10.5f * k, 6.8f * k, dark);
        }
        float rot = stun[i] > 0 ? spinA[i] : m == SPECIAL && KIND[Look.of[i].animal % KIND.length] == 3 ? act[i] * 1500 * face[i] : m == RISE ? act[i] * 720 * face[i] : clamp(vx[i] * 0.02f, -14, 14), sq = squash[i];
        critter(c, i, x0, y0 - 6 * k, s * 0.86f, face[i], 0, stun[i] > 0 ? DIZZY : m != NONE || hold[i] > 0 ? ANGRY : CALM, 1 + sq * 0.6f, 1 - sq * 0.6f, rot);
        if (views > 2) otext(c, Math.round(shownDmg[i]) + "%", x0, y0 - s * 1.75f, 19, heat(shownDmg[i]));
        if (stage == 2) poly(c, i % 2 == 0 ? 0xFFFF5A4F : 0xFF3F9BFF, x0 - 10, y0 - s * 2.1f, x0 + 10, y0 - s * 2.1f, x0, y0 - s * 1.8f);
        // paws: they reach out in a blow
        float reach = m == NONE ? 0 : sin(clamp(act[i] / LONG[m], 0, 1) * 3.14f);
        float hx = x0 + face[i] * (24 + reach * (m == SMASH ? 48 : m == JAB || m == SIDE ? 38 : 8)) * k, hy = y0 + (8 - (m == UPPER ? reach * 66 : m == STOMP ? -reach * 34 : 0)) * k;
        if (hold[i] > 0.1f) hx = x0 - face[i] * 34 * k;
        for (int e = 0; e < 2; e++) {
            float px0 = e == 0 ? x0 - face[i] * 24 * k : hx, py0 = e == 0 ? y0 + 12 * k : hy, pr = (e == 1 && m == SMASH ? 19 : 12) * k;
            circ(c, px0, py0, pr, INK);
            circ(c, px0, py0, pr - 3, fur);
        }
        if (m != NONE && act[i] >= FROM[m] && act[i] <= TILL[m]) {
            float q = (act[i] - FROM[m]) / (TILL[m] - FROM[m]), al = 1 - q * 0.7f;
            int col = alpha(m == SMASH ? 0xFFFFB02E : WHITE, al);
            if (m == JAB || m == SIDE || m == SMASH) arc(c, x0 + face[i] * 14 * k, y0, (m == SMASH ? 76 : 56) * k, face[i] > 0 ? -70 + q * 40 : 110 + q * 40, 100, (m == SMASH ? 20 : 11) * (1 - q * 0.6f), col);
            else if (m == UPPER) arc(c, x0, y0 - 8, 62 * k, -150 + q * 40, 100, 12 * (1 - q * 0.6f), col);
            else if (m == STOMP) for (int e = -1; e <= 1; e++) line(c, x0 + e * 22, y0 - 40, x0 + e * 14, y0 - 110, 7, alpha(WHITE, 0.6f));
            else if (m == RISE) for (int e = 0; e < 3; e++) arc(c, x0, y0 + e * 24, 50 * k, t * 900 + e * 120, 130, 8, alpha(light(COL[i], 0.5f), 0.8f));
            else special(c, i, q, k);
        }
    }

    private void special(Canvas c, int i, float q, float k) {
        switch (KIND[Look.of[i].animal % KIND.length]) {
            case 1:
                for (int e = -1; e <= 1; e++) line(c, x[i] - face[i] * 90, y[i] + e * 22, x[i] + face[i] * 60, y[i] + e * 22 - face[i] * 8, 8 - Math.abs(e) * 3, alpha(WHITE, 0.9f - q * 0.6f));
                break;
            case 3:
                for (int e = 0; e < 4; e++) arc(c, x[i], y[i] - 30 + e * 22, (50 + e * 8) * k, t * 1100 + e * 90, 170, 10, alpha(e % 2 == 0 ? 0xFFBFF0FF : WHITE, 0.75f));
                break;
            case 4: {
                float l = 250 * sin(clamp((act[i] - 0.05f) / 0.35f, 0, 1) * 3.14f);
                line(c, x[i] + face[i] * 14, y[i] + 6, x[i] + face[i] * l, y[i], 19, INK);
                line(c, x[i] + face[i] * 14, y[i] + 6, x[i] + face[i] * l, y[i], 13, 0xFFFF6F8F);
                dot(c, x[i] + face[i] * l, y[i], 18, 0xFFFF6F8F);
                break;
            }
            case 5:
                for (int e = 0; e < 5; e++) circ(c, x[i] - face[i] * (40 + e * 22), y[i] + 22 + rr(-8, 8), 14 - e * 2, alpha(0xFFCFEFFF, 0.7f));
                break;
            default:
        }
    }

    private void drawThing(Canvas c, int k) {
        float x0 = mx[k], y0 = my[k];
        switch (mk[k]) {
            case 1:
                glow(c, x0, y0, 66, 0xDDFF8A2E);
                for (int q = 1; q < 4; q++) circ(c, x0 - Math.signum(mvx[k]) * q * 17, y0 + sin(t * 30 + q) * 5, 19 - q * 4, 0xAAFF6A1E);
                circ(c, x0, y0, 20, 0xFFFF7A1E);
                circ(c, x0, y0, 12, 0xFFFFE27A);
                break;
            case 2: {
                boolean hot = ml[k] < 1.2f && (int) (ml[k] * 14) % 2 == 0;
                dot(c, x0, y0, 23, hot ? 0xFFFF4F4F : 0xFF3A3658);
                line(c, x0 + 10, y0 - 19, x0 + 18, y0 - 30, 5, 0xFFC8A878);
                star(c, x0 + 19, y0 - 32, 11 + sin(t * 30) * 4, t * 9, GOLD);
                break;
            }
            case 3:
                dot(c, x0, y0, 20, 0xFFFF4B55);
                line(c, x0, y0 - 17, x0 + 5, y0 - 28, 5, 0xFF7A4A28);
                oval(c, x0 + 13, y0 - 25, 9, 5, 0xFF4FB05A);
                break;
            case 4:
                glow(c, x0, y0, 60, 0xCCFFE27A);
                star(c, x0, y0, 27, sin(t * 4) * 0.4f, GOLD);
                break;
            case 5:
                obox(c, x0 - 10, y0, x0 + 10, y0 + 20, 6, 0xFFFFF0D8);
                arc(c, x0, y0 + 2, 18, 180, 180, 24, 0xFFE8344F);
                for (int e = -1; e <= 1; e++) circ(c, x0 + e * 13, y0 - 9 - (e == 0 ? 8 : 0), 5, WHITE);
                break;
            default:
                for (int q = 0; q < 3; q++) {
                    float[] p = {x0 - 26 + q * 14, y0 + 14, x0 - 12 + q * 14, y0 - 30 - q % 2 * 16, x0 + 4 + q * 14, y0 + 14};
                    opoly(c, 0xFFD8B07A, 4, p, 3);
                }
        }
    }

    /** Damage and lives of everybody along the edge. */
    private void cards(Canvas c) {
        boolean both = views > 1;
        if (views > 2) {
            // Everybody has their own card; the others wear their damage above the head.
        } else for (int side = 0; side < (both && table ? 2 : 1); side++) {
            c.save();
            if (side == 1) c.rotate(180, W / 2, H / 2);
            float cw = 158, x0 = W / 2 - (n - 1) * (cw + 8) / 2, y0 = both && table ? H - 34 : 38;
            for (int i = 0; i < n; i++) {
                // The pause key sits between the cards when somebody plays alone.
                float cx0 = x0 + i * (cw + 8) + (both ? 0 : i < (n + 1) / 2 ? -32 : 32) - (both || n % 2 == 0 ? 0 : (cw + 8) / 2);
                box(c, cx0 - cw / 2, y0 - 30, cx0 + cw / 2, y0 + 30, 13, 0x99140A24);
                box(c, cx0 - cw / 2, y0 + 24, cx0 + cw / 2, y0 + 30, 3, COL[i]);
                critter(c, i, cx0 - cw / 2 + 28, y0, 19, 0, 0, lives[i] <= 0 ? DIZZY : CALM);
                if (lives[i] <= 0) {
                    otext(c, "K.O.", cx0 + 26, y0, 26, 0xFF9A90B8);
                    continue;
                }
                otext(c, Math.round(shownDmg[i]) + "%", cx0 + 26, y0 - 7, 30, heat(shownDmg[i]));
                if (stage == 1) text(c, Tr.f("# K.O.", kos[i]), cx0 + 26, y0 + 15, 13, COL[i]);
                else for (int q = 0; q < LIVES; q++) circ(c, cx0 + 8 + q * 18, y0 + 15, 5.5f, q < lives[i] ? COL[i] : 0xFF4A3F68);
            }
            c.restore();
        }
        if (stage == 1) otext(c, (int) Math.max(0, clock) / 60 + ":" + (Math.max(0, clock) % 60 < 10 ? "0" : "") + (int) Math.max(0, clock) % 60, W / 2 + (both ? 90 : 0), both ? H / 2 : 88, 30, clock < 15 ? 0xFFFF8A8A : WHITE);
        else if (clock < 15) otext(c, String.valueOf((int) Math.ceil(Math.max(0, clock))), W / 2, both ? H / 2 - 60 : 110, 44, 0xFFFF8A8A);
        if (ending >= 0) banner(c, "GAME!", H / 2, 130, GOLD);
    }

    @Override
    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) {
            circ(c, x0, y0 + s * 0.15f, s * 0.62f, col);
            for (int e = -1; e <= 1; e++) circ(c, x0 + e * s * 0.48f, y0 - s * 0.45f, s * 0.26f, col);
        } else star(c, x0, y0, s * 0.95f, t, col);
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        if (views > 2) {
            float x0 = w * 0.44f, y0 = h - 32;
            box(c, x0 - 74, y0 - 26, x0 + 74, y0 + 26, 12, 0x99140A24);
            critter(c, i, x0 - 48, y0, 17, 0, 0, lives[i] <= 0 ? DIZZY : CALM);
            otext(c, lives[i] <= 0 ? "K.O." : Math.round(shownDmg[i]) + "%", x0 + 20, y0 - 5, 26, heat(shownDmg[i]));
            for (int q = 0; q < LIVES; q++) circ(c, x0 + 2 + q * 17, y0 + 15, 5, q < lives[i] ? COL[i] : 0xFF4A3F68);
        }
        if (human[i] && t < 7) {
            float g = grip(v);
            // between the stick and the buttons
            float l = 206 * g, r = w - 272 * g, m = (l + r) / 2;
            String sp = Tr.f("SPECIAL: #", Tr.t(MOVE[KIND[Look.of[i].animal % KIND.length]]));
            box(c, l, h - 146 * g, r, h - 66 * g, 14 * g, 0xAA140A24);
            text(c, sp, m, h - 128 * g, fit(sp, 19 * g, r - l - 16 * g), light(COL[i], 0.35f));
            para(c, "STICK UP: JUMP.  UP + SPECIAL: FLY BACK", m, h - 103 * g, 15 * g, r - l - 16 * g, WHITE);
        }
    }

    @Override
    public int result() {
        int b0 = 0;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) b0 = Math.max(b0, kos[i]);
        return b0;
    }

    @Override
    public String summary() {
        int b0 = 0;
        for (int i = 1; i < n; i++) if (kos[i] > kos[b0]) b0 = i;
        return Tr.f("MOST KNOCK-OUTS: # (#)", NAME[b0], kos[b0]);
    }

    @Override
    public String scoreText(int i) {
        return Tr.f("# K.O.", kos[i]);
    }

    @Override
    public int poster() {
        return 14;
    }
}
