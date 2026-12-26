package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Co-operative dungeon: room after room, doors to choose from, relics, and a guardian on every floor. */
public class Depths extends BigGame {
    // ---------------------------------------------------------------- heroes
    static final int KNIGHT = 0, ARCHER = 1, MAGE = 2, ROGUE = 3, BERSERKER = 4, PRIEST = 5, BOMBER = 6, DRUID = 7;
    static final String[] HERO = {"KNIGHT", "ARCHER", "MAGE", "ROGUE", "BERSERKER", "PRIEST", "BOMBER", "DRUID"};
    static final String[] ART = {"SHIELD BASH", "ARROW RAIN", "FROST RING", "SHADOW STEP", "WHIRL OF AXES", "CIRCLE OF LIFE", "MEGA BOMB", "SWARM OF BEES"};
    /** Class of every animal. */
    static final int[] CLASS = {ROGUE, MAGE, PRIEST, BOMBER, BERSERKER, ARCHER, KNIGHT, KNIGHT, ROGUE, ARCHER, BERSERKER, DRUID, PRIEST, BOMBER, MAGE, MAGE, KNIGHT, DRUID, BOMBER, BERSERKER, ROGUE, PRIEST, KNIGHT, ARCHER};
    static final float[] C_HP = {130, 90, 85, 95, 140, 105, 105, 95}, C_DMG = {22, 17, 25, 13, 38, 14, 40, 9}, C_RATE = {0.42f, 0.38f, 0.6f, 0.2f, 0.78f, 0.38f, 0.85f, 0.42f}, C_REACH = {96, 720, 640, 78, 116, 600, 360, 560}, C_COOL = {4.5f, 6, 6, 3.2f, 6, 9, 7, 7};
    static final int[] C_COL = {0xFFB9C8E8, 0xFF7CD06A, 0xFFFF8A3A, 0xFFB98CFF, 0xFFFF5F5F, 0xFFFFE27A, 0xFFFFB02E, 0xFFBFE04A};

    // ---------------------------------------------------------------- relics
    static final int R = 18, FANG = 0, BOOTS = 1, DRUM = 2, STONE = 3, LEECH = 4, ECHO = 5, EMBER = 6, FROST = 7, THORNS = 8, BELT = 9, CLOVER = 10, PHOENIX = 11, GLASS = 12, GREED = 13, STORM = 14, ORB = 15, SKIN = 16, SPLIT = 17;
    static final String[] RELIC = {"SHARP FANG", "SWIFT BOOTS", "WAR DRUM", "HEART STONE", "LEECH", "ECHO", "EMBER", "ICE CRYSTAL", "THORNS", "GIANT'S BELT", "CLOVER", "PHOENIX FEATHER", "HOURGLASS", "GOLDEN HAND", "STORM RING", "GUARDIAN ORB", "STONE SKIN", "FIRECRACKER"};
    static final String[] RELIC_TEXT = {"+20% damage", "+10% speed", "+15% attack speed", "+30 health, full heal", "kills give health", "every fourth attack comes twice", "attacks set enemies on fire", "attacks sometimes freeze", "whoever touches you gets hurt", "+15% reach",
            "12% chance of triple damage", "gets you up again once", "special attack is ready sooner", "twice as much gold", "lightning strikes by itself", "one more orb around you", "-12% damage taken", "the fallen explode"};
    static final int[] RELIC_COL = {0xFFFF6B5A, 0xFF5FD98A, 0xFFFFB02E, 0xFFFF5F8A, 0xFFD8304A, 0xFF9FE8FF, 0xFFFF8A2E, 0xFF7FD8FF, 0xFF9BC04A, 0xFFC98A5A, 0xFF7CF29A, 0xFFFFA24F, 0xFFFFE27A, 0xFFFFC93C, 0xFFB98CFF, 0xFFBFE8FF, 0xFF8A93AE, 0xFFFF5F4F};

    // ---------------------------------------------------------------- monsters
    static final int SLIME = 0, BONES = 1, BAT = 2, SHROOM = 3, GUARD = 4, GHOST = 5, IMP = 6, BEETLE = 7, TOTEM = 8, CHIEF = 9;
    static final float[] M_HP = {34, 28, 14, 40, 74, 30, 30, 26, 60, 900}, M_SPEED = {86, 84, 170, 0, 66, 92, 104, 140, 0, 74}, M_R = {24, 22, 16, 26, 29, 23, 21, 21, 28, 78}, M_HURT = {9, 8, 6, 8, 16, 10, 8, 24, 0, 24};
    /** Which ones live on which kind of floor. */
    static final int[][] LIVES = {{BONES, BAT, GUARD, GHOST, SLIME}, {SHROOM, SLIME, BAT, BEETLE, TOTEM}, {IMP, BEETLE, GUARD, TOTEM, BAT}};
    static final String[] FLOOR_NAME = {"CRYPT", "MUSHROOM CAVES", "FORGE"}, BOSS_NAME = {"KING OF BONES", "MOTHER OF SPORES", "THE FORGE GOLEM"};

    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], aim = new float[4], hp = new float[4], max = new float[4], cool = new float[4], art = new float[4], safe = new float[4], dash = new float[4], swing = new float[4], down = new float[4], help = new float[4], spin = new float[4], stormT = new float[4],
            botX = new float[4], botY = new float[4];
    final int[] job = new int[4], count = new int[4], kills = new int[4], gems = new int[4];
    final int[][] relic = new int[4][R];
    final boolean[] took = new boolean[4], phoenix = new boolean[4];

    static final int E = 44;
    final boolean[] on = new boolean[E];
    final int[] ek = new int[E];
    final float[] ex = new float[E], ey = new float[E], ehp = new float[E], emax = new float[E], hit = new float[E], act = new float[E], ice = new float[E], burn = new float[E], pushX = new float[E], pushY = new float[E], face = new float[E], born = new float[E], orbHit = new float[E], size = new float[E];
    final int[] burner = new int[E];

    static final int B = 170;
    final float[] bx = new float[B], by = new float[B], bvx = new float[B], bvy = new float[B], bl = new float[B], bd = new float[B];
    /** Owner (-1 monsters); kind: 0 arrow, 1 fire orb, 2 light, 3 bee, 4 bomb in the air, 5 bone, 6 spore, 7 fireball, 8 big bomb. */
    final int[] bo = new int[B], bk = new int[B], bp = new int[B];

    static final int P = 26;
    /** Things on the floor: 1 coin, 2 heart, 3 relic on a stand, 4 goods of the shop. */
    final int[] pk = new int[P], pr = new int[P], cost = new int[P];
    final float[] px = new float[P], py = new float[P], pvx = new float[P], pvy = new float[P];

    static final int O = 10;
    final float[] ox = new float[O], oy = new float[O];
    int os;
    /** Spikes that come out of the floor: position; they share one clock. */
    final float[] tx = new float[8], ty = new float[8];
    int traps;

    static final int GOLD_ROOM = 0, RELIC_ROOM = 1, HEAL_ROOM = 2, ELITE_ROOM = 3, SHOP_ROOM = 4, BOSS_ROOM = 5;
    final int[] door = new int[3];
    final float[] doorHold = new float[3];
    int doors, room = RELIC_ROOM, inFloor, floor = 1, rooms, gold;
    /** 0 fight, 1 cleared, 2 on the way to the next room. */
    int state;
    int toCome;
    float comeIn, fade = 1, stateT, hard, banner = 3, gone = -1, chargeT = -1, chargeA, bossCool;
    int next;

    public Depths() {
        coop = true;
        labelA = "ATTACK";
        labelB = "SPECIAL";
    }

    float L() { return 74; }

    float RR() { return W - 74; }

    static final float T = 96, D = 650;

    int biome() {
        return (floor - 1 + stage) % 3;
    }

    protected void init() {
        theme = -1;
        hard = new float[]{0.7f, 1, 1.4f}[level] * (0.45f + 0.55f * n);
        for (int i = 0; i < n; i++) {
            job[i] = CLASS[Look.of[i].animal % CLASS.length];
            max[i] = hp[i] = C_HP[job[i]];
        }
        enterRoom();
    }

    // ---------------------------------------------------------------- rooms

    void enterRoom() {
        state = 0;
        stateT = 0;
        fade = 1;
        for (int k = 0; k < E; k++) on[k] = false;
        for (int k = 0; k < B; k++) bl[k] = 0;
        for (int k = 0; k < P; k++) pk[k] = 0;
        for (int i = 0; i < n; i++) {
            x[i] = W / 2 + (i - (n - 1) / 2f) * 74;
            y[i] = D - 60;
            vx[i] = vy[i] = 0;
            aim[i] = -1.57f;
            safe[i] = 1.2f;
            took[i] = false;
            if (down[i] > 0) {
                down[i] = 0;
                hp[i] = max[i] * 0.4f;
            }
        }
        os = traps = 0;
        if (room != SHOP_ROOM && room != BOSS_ROOM) {
            int pattern = ri(4);
            if (pattern == 0) for (int k = 0; k < 4; k++) pillar(W * (k % 2 == 0 ? 0.3f : 0.7f), k < 2 ? 260 : 500);
            else if (pattern == 1) for (int k = 0; k < 3; k++) pillar(W * (0.3f + k * 0.2f), 370);
            else if (pattern == 2) {
                pillar(W * 0.5f, 270);
                pillar(W * 0.5f, 470);
                pillar(W * 0.24f, 370);
                pillar(W * 0.76f, 370);
            } else for (int k = 0; k < 5; k++) pillar(W * (0.2f + k * 0.15f), k % 2 == 0 ? 280 : 480);
            if (rooms > 2 && chance(0.55f)) for (int k = 0; k < 6; k++) {
                tx[traps] = W * (0.25f + 0.1f * k);
                ty[traps++] = k % 2 == 0 ? 370 : chance(0.5f) ? 230 : 540;
            }
        } else if (room == BOSS_ROOM) {
            pillar(W * 0.2f, 270);
            pillar(W * 0.8f, 270);
            pillar(W * 0.2f, 500);
            pillar(W * 0.8f, 500);
        }
        toCome = 0;
        comeIn = 0.8f;
        if (room == SHOP_ROOM) {
            for (int k = 0; k < 4; k++) put(4, W * (0.29f + k * 0.14f), 330, k == 0 ? -1 : anyRelic(), k == 0 ? 15 + floor * 5 : 30 + floor * 12);
            clear();
        } else if (room == BOSS_ROOM) {
            int k = spawn(CHIEF, W / 2, 210);
            if (k >= 0) emax[k] = ehp[k] = M_HP[CHIEF] * hard * (float) Math.pow(1.5, floor - 1);
            banner = 3;
            bossCool = 2.4f;
            snd(Sfx.ROAR);
        } else {
            toCome = Math.round((4 + rooms * 0.7f) * (0.6f + hard * 0.5f) * (room == ELITE_ROOM ? 1.5f : 1));
            toCome = Math.min(toCome, 46);
        }
        paintFloor();
    }

    void pillar(float x0, float y0) {
        if (os >= O) return;
        ox[os] = x0;
        oy[os++] = y0;
    }

    int anyRelic() {
        return ri(R);
    }

    int spawn(int kind, float x0, float y0) {
        for (int k = 0; k < E; k++) if (!on[k]) {
            on[k] = true;
            ek[k] = kind;
            ex[k] = x0;
            ey[k] = y0;
            size[k] = M_R[kind];
            emax[k] = ehp[k] = M_HP[kind] * (0.75f + 0.25f * n) * (float) Math.pow(1.11, rooms) * (0.8f + 0.2f * new float[]{0.7f, 1, 1.5f}[level]);
            hit[k] = ice[k] = burn[k] = pushX[k] = pushY[k] = 0;
            act[k] = rr(0.8f, 2.2f);
            born[k] = kind == CHIEF ? 0 : 0.7f;
            return k;
        }
        return -1;
    }

    void clear() {
        state = 1;
        stateT = 0;
        if (room != SHOP_ROOM) {
            snd(Sfx.WIN);
            rooms++;
            for (int i = 0; i < n; i++) deed(i, Progress.ROOMS, 1);
            if (room == GOLD_ROOM) for (int k = 0; k < 9 + floor * 2; k++) drop(1, W / 2, 330, 0);
            if (room == HEAL_ROOM) for (int k = 0; k < n + 1; k++) drop(2, W / 2, 330, 0);
            if (room == RELIC_ROOM || room == ELITE_ROOM || room == BOSS_ROOM) {
                int m = n + 1;
                for (int k = 0; k < m; k++) {
                    int q;
                    boolean twin;
                    do {
                        q = anyRelic();
                        twin = false;
                        for (int e = 0; e < P; e++) twin |= pk[e] == 3 && pr[e] == q;
                    } while (twin);
                    put(3, W / 2 + (k - (m - 1) / 2f) * 150, 350, q, 0);
                }
                if (room == ELITE_ROOM) for (int k = 0; k < 6; k++) drop(1, W / 2, 330, 0);
                if (room == BOSS_ROOM) {
                    for (int k = 0; k < 14; k++) drop(1, W / 2, 250, 0);
                    for (int k = 0; k < n; k++) drop(2, W / 2, 250, 0);
                }
            }
        }
        inFloor++;
        if (room == BOSS_ROOM) {
            floor++;
            inFloor = 0;
            for (int i = 0; i < n; i++) if (human[i]) deeds[Progress.FLOOR] = Math.max(deeds[Progress.FLOOR], floor);
        }
        // What waits behind the doors is written above them.
        if (inFloor == 5) {
            doors = 1;
            door[0] = BOSS_ROOM;
        } else if (inFloor == 4) {
            doors = 2;
            door[0] = SHOP_ROOM;
            door[1] = HEAL_ROOM;
        } else {
            doors = rooms < 2 ? 2 : 3;
            for (int k = 0; k < doors; k++) {
                boolean twin;
                do {
                    int q = ri(10);
                    door[k] = q < 4 ? RELIC_ROOM : q < 6 ? GOLD_ROOM : q < 8 ? ELITE_ROOM : HEAL_ROOM;
                    twin = false;
                    for (int e = 0; e < k; e++) twin |= door[e] == door[k];
                } while (twin);
            }
        }
        for (int k = 0; k < 3; k++) doorHold[k] = 0;
    }

    float doorX(int k) {
        return W / 2 + (k - (doors - 1) / 2f) * 300;
    }

    void drop(int kind, float x0, float y0, int r) {
        for (int k = 0; k < P; k++) if (pk[k] == 0) {
            pk[k] = kind;
            px[k] = x0;
            py[k] = y0;
            float a0 = rr(0, 6.28f), v = rr(90, 330);
            pvx[k] = cos(a0) * v;
            pvy[k] = sin(a0) * v;
            return;
        }
        if (kind == 1) gold++;
    }

    void put(int kind, float x0, float y0, int r, int price) {
        for (int k = 0; k < P; k++) if (pk[k] == 0) {
            pk[k] = kind;
            pr[k] = r;
            cost[k] = price;
            px[k] = x0;
            py[k] = y0;
            pvx[k] = pvy[k] = 0;
            return;
        }
    }

    // ---------------------------------------------------------------- heroes at work

    boolean up(int i) {
        return down[i] <= 0;
    }

    protected float ready(int i, int k) {
        return k == 0 ? 1 : 1 - clamp(art[i] / coolOf(i), 0, 1);
    }

    float coolOf(int i) {
        return C_COOL[job[i]] * (float) Math.pow(0.8, relic[i][GLASS]);
    }

    float reach(int i) {
        return C_REACH[job[i]] * (1 + 0.15f * relic[i][BELT]);
    }

    float power(int i) {
        return C_DMG[job[i]] * (1 + 0.2f * relic[i][FANG]);
    }

    int nearest(float x0, float y0, float range, float a0, boolean cone) {
        int b0 = -1;
        float best = 1e9f;
        for (int k = 0; k < E; k++) if (on[k] && born[k] <= 0) {
            float d = dist(x0, y0, ex[k], ey[k]) - size[k];
            if (d > range) continue;
            if (cone) d *= 1 + 0.5f * Math.abs(adiff(ang(ex[k] - x0, ey[k] - y0), a0));
            if (d < best) {
                best = d;
                b0 = k;
            }
        }
        return b0;
    }

    void attack(int i) {
        cool[i] = C_RATE[job[i]] / (1 + 0.15f * relic[i][DRUM]);
        swing[i] = 0.18f;
        int times = relic[i][ECHO] > 0 && ++count[i] % 4 == 0 ? 1 + relic[i][ECHO] : 1;
        for (int q = 0; q < times; q++) {
            float a0 = aim[i] + (q == 0 ? 0 : q % 2 == 0 ? -0.16f * q : 0.16f * q);
            switch (job[i]) {
                case KNIGHT:
                case ROGUE:
                case BERSERKER:
                    slash(i, a0, reach(i), job[i] == ROGUE ? 0.8f : 1.05f, power(i), job[i] == BERSERKER ? 330 : 170);
                    break;
                case MAGE: shot(i, 1, a0, 540, power(i), reach(i)); break;
                case ARCHER: shot(i, 0, a0, 940, power(i), reach(i)); break;
                case PRIEST: shot(i, 2, a0, 620, power(i), reach(i)); break;
                case BOMBER: shot(i, 4, a0, 430, power(i), reach(i)); break;
                default:
                    for (int e = -1; e <= 1; e += 2) shot(i, 3, a0 + e * 0.5f, 380, power(i), reach(i));
            }
        }
        boolean melee = job[i] == KNIGHT || job[i] == ROGUE || job[i] == BERSERKER;
        if (!mute) Sfx.play(melee ? Sfx.SWORD : job[i] == ARCHER ? Sfx.ARROW : job[i] == BOMBER ? Sfx.WHOOSH : Sfx.MAGIC, human[i] ? 0.6f : 0.3f, job[i] == BERSERKER ? 0.75f : job[i] == ROGUE ? 1.35f : 1);
    }

    void slash(int i, float a0, float r, float half, float dmg, float push) {
        for (int k = 0; k < E; k++) if (on[k] && born[k] <= 0) {
            float d = dist(x[i], y[i], ex[k], ey[k]);
            if (d > r + size[k] || d > size[k] + 20 && Math.abs(adiff(ang(ex[k] - x[i], ey[k] - y[i]), a0)) > half) continue;
            strike(k, dmg, i, x[i], y[i], push);
        }
        // Steel also cuts bones and spores out of the air.
        for (int k = 0; k < B; k++) if (bl[k] > 0 && bo[k] < 0 && dist(x[i], y[i], bx[k], by[k]) < r && Math.abs(adiff(ang(bx[k] - x[i], by[k] - y[i]), a0)) < half) {
            bl[k] = 0;
            fx.puff(bx[k], by[k], WHITE);
        }
    }

    void shot(int i, int kind, float a0, float v, float dmg, float range) {
        for (int k = 0; k < B; k++) if (bl[k] <= 0) {
            bo[k] = i;
            bk[k] = kind;
            bx[k] = i < 0 ? sx0 : x[i] + cos(a0) * 26;
            by[k] = i < 0 ? sy0 : y[i] - 8 + sin(a0) * 26;
            bvx[k] = cos(a0) * v;
            bvy[k] = sin(a0) * v;
            bl[k] = range / v;
            bd[k] = dmg;
            bp[k] = kind == 0 ? 1 : 0;
            return;
        }
    }

    /** Where monsters shoot from. */
    private float sx0, sy0;

    void from(int e, int kind, float a0, float v, float dmg) {
        sx0 = ex[e];
        sy0 = ey[e] - 6;
        shot(-1, kind, a0, v * (0.85f + 0.15f * hard / (0.45f + 0.55f * n)), dmg, 1100);
    }

    protected void pressB(int i, boolean dn) {
        if (!dn || art[i] > 0 || !up(i) || state == 2) return;
        art[i] = coolOf(i);
        float p = power(i), l = dist(0, 0, sx[i], sy[i]), a0 = l > 0.25f ? ang(sx[i], sy[i]) : aim[i];
        switch (job[i]) {
            case KNIGHT:
                dash[i] = 0.26f;
                safe[i] = Math.max(safe[i], 0.5f);
                vx[i] = cos(a0) * 840;
                vy[i] = sin(a0) * 840;
                ram(i, p * 1.6f);
                snd(Sfx.METAL);
                break;
            case ARCHER:
                for (int k = 0; k < 14; k++) shot(i, 0, a0 + (k - 6.5f) * 0.1f, 820, p, 700);
                snd(Sfx.ARROW);
                break;
            case MAGE:
                fx.wave(x[i], y[i], 230, 0xFF9FE8FF);
                for (int k = 0; k < E; k++) if (on[k] && dist(x[i], y[i], ex[k], ey[k]) < 230 + size[k]) {
                    ice[k] = Math.max(ice[k], ek[k] == CHIEF ? 0.8f : 2.6f);
                    strike(k, p * 0.8f, i, x[i], y[i], 0);
                }
                snd(Sfx.EMP);
                break;
            case ROGUE: {
                // steps behind the nearest enemy
                int e = nearest(x[i], y[i], 460, a0, true);
                fx.smoke(x[i], y[i], 50, 0xCC4A3A6A);
                if (e >= 0) {
                    float b0 = ang(ex[e] - x[i], ey[e] - y[i]);
                    x[i] = ex[e] + cos(b0) * (size[e] + 34);
                    y[i] = ey[e] + sin(b0) * (size[e] + 34);
                    aim[i] = b0 + 3.1416f;
                    strike(e, p * 4, i, x[i], y[i], 60);
                } else {
                    x[i] += cos(a0) * 210;
                    y[i] += sin(a0) * 210;
                }
                fx.smoke(x[i], y[i], 50, 0xCC4A3A6A);
                safe[i] = Math.max(safe[i], 0.6f);
                snd(Sfx.SLASH);
                break;
            }
            case BERSERKER:
                spin[i] = 1.6f;
                snd(Sfx.GROWL);
                break;
            case PRIEST:
                fx.wave(x[i], y[i], 240, 0xFF7CF29A);
                for (int j = 0; j < n; j++) if (dist(x[i], y[i], x[j], y[j]) < 260) {
                    if (down[j] > 0) help[j] = 1;
                    else {
                        hp[j] = Math.min(max[j], hp[j] + 26 + max[j] * 0.12f);
                        fx.stars(x[j], y[j], 0xFF7CF29A, 5);
                    }
                }
                snd(Sfx.HEAL);
                break;
            case BOMBER: shot(i, 8, a0, 300, p * 2.6f, 230); snd(Sfx.WHOOSH); break;
            default:
                for (int k = 0; k < 9; k++) shot(i, 3, k * 0.698f, 330, p * 1.3f, 900);
                snd(Sfx.BUZZ);
        }
    }

    void ram(int i, float dmg) {
        for (int k = 0; k < E; k++) if (on[k] && dist(x[i] + vx[i] * 0.1f, y[i] + vy[i] * 0.1f, ex[k], ey[k]) < 100 + size[k]) {
            strike(k, dmg, i, x[i], y[i], 520);
            act[k] = Math.max(act[k], 1.2f);
        }
    }

    void strike(int k, float dmg, int i, float fromX, float fromY, float push) {
        if (!on[k] || born[k] > 0) return;
        if (i >= 0) {
            if (chance(0.12f * relic[i][CLOVER])) {
                dmg *= 3;
                fx.say(ex[k], ey[k] - 40, String.valueOf(Math.round(dmg)), 26, GOLD);
            }
            if (relic[i][EMBER] > 0) {
                burn[k] = 2.5f;
                burner[k] = i;
            }
            if (chance(0.15f * relic[i][FROST])) ice[k] = Math.max(ice[k], ek[k] == CHIEF ? 0.5f : 1.6f);
            // Shields stop what comes from the front.
            if (ek[k] == GUARD && ice[k] <= 0 && Math.abs(adiff(ang(fromX - ex[k], fromY - ey[k]), face[k])) < 0.9f) {
                dmg *= 0.3f;
                fx.puff(ex[k] + cos(face[k]) * 26, ey[k] + sin(face[k]) * 26, WHITE);
            }
            score[i] += Math.min(dmg, Math.max(0, ehp[k])) * 0.1f;
        }
        ehp[k] -= dmg;
        hit[k] = 0.11f;
        float l = Math.max(1, dist(fromX, fromY, ex[k], ey[k])), m = ek[k] == CHIEF || ek[k] == TOTEM || ek[k] == SHROOM ? 0 : ek[k] == GUARD ? 0.4f : 1;
        pushX[k] += (ex[k] - fromX) / l * push * m;
        pushY[k] += (ey[k] - fromY) / l * push * m;
        if (ehp[k] > 0) return;
        on[k] = false;
        int e = ek[k];
        fx.burst(ex[k], ey[k], e == SLIME ? 0xFF7CD06A : e == IMP || e == BEETLE ? 0xFFFF8A2E : 0xFFD8D0E8, e == CHIEF ? 60 : 11, e == CHIEF ? 720 : 300);
        fx.smoke(ex[k], ey[k], 34, 0xAA5A4A6A);
        if (i >= 0) {
            kills[i]++;
            deed(i, Progress.MONSTERS, 1);
            if (relic[i][LEECH] > 0) hp[i] = Math.min(max[i], hp[i] + 2 * relic[i][LEECH]);
            if (relic[i][SPLIT] > 0) boom(i, ex[k], ey[k], 82, power(i) * 0.7f * relic[i][SPLIT]);
        }
        if (e == SLIME && size[k] > 17) for (int q = -1; q <= 1; q += 2) {
            int s = spawn(SLIME, ex[k] + q * 18, ey[k]);
            if (s >= 0) {
                size[s] = 15;
                emax[s] = ehp[s] = emax[k] * 0.35f;
                born[s] = 0;
                pushX[s] = q * 240;
            }
        }
        if (e == BEETLE) boom(-1, ex[k], ey[k], 105, 22);
        if (e == CHIEF) {
            snd(Sfx.CRASH);
            snd(Sfx.APPLAUSE);
            fx.flash = 1;
            fx.shake = 26;
            for (int q = 0; q < n; q++) deed(q, Progress.BOSSES, 1);
            for (int q = 0; q < E; q++) if (on[q]) strike(q, 9999, -1, ex[q], ey[q], 0);
        } else {
            if (chance(0.3f)) drop(1, ex[k], ey[k], 0);
            if (chance(0.045f)) drop(2, ex[k], ey[k], 0);
            sndSoft(Sfx.POP, 0.5f);
        }
    }

    void sndSoft(int id, float v) {
        if (!mute) Sfx.play(id, v, rr(0.85f, 1.15f));
    }

    void boom(int i, float x0, float y0, float r, float dmg) {
        snd(Sfx.BOOM);
        fx.burst(x0, y0, 0xFFFFB04F, 14, r * 3.4f);
        fx.wave(x0, y0, r, 0xFFFFD23F);
        fx.shake = Math.max(fx.shake, 8);
        for (int k = 0; k < E; k++) if (on[k] && dist(x0, y0, ex[k], ey[k]) < r + size[k]) strike(k, dmg, i, x0, y0, 330);
        if (i < 0) for (int j = 0; j < n; j++) if (dist(x0, y0, x[j], y[j]) < r) wound(j, dmg, x0, y0);
    }

    void wound(int i, float dmg, float fromX, float fromY) {
        if (safe[i] > 0 || !up(i) || gone >= 0) return;
        hp[i] -= dmg * (1 + rooms * 0.045f) * new float[]{0.65f, 1, 1.3f}[level] * (float) Math.pow(0.88, relic[i][SKIN]);
        safe[i] = 0.55f;
        float l = Math.max(1, dist(x[i], y[i], fromX, fromY));
        vx[i] += (x[i] - fromX) / l * 300;
        vy[i] += (y[i] - fromY) / l * 300;
        fx.burst(x[i], y[i], 0xFFFF4F5D, 8, 260);
        fx.shake = Math.max(fx.shake, 6);
        snd(Sfx.HIT);
        if (human[i] && !mute) Sfx.vibrate(30);
        if (hp[i] > 0) return;
        hp[i] = 0;
        if (relic[i][PHOENIX] > 0 && !phoenix[i]) {
            phoenix[i] = true;
            hp[i] = max[i] * 0.6f;
            safe[i] = 2.5f;
            fx.wave(x[i], y[i], 200, 0xFFFFA24F);
            fx.say(x[i], y[i] - 60, "PHOENIX!", 34, 0xFFFFA24F);
            snd(Sfx.POWER);
            return;
        }
        down[i] = 1;
        help[i] = 0;
        fx.punch = 1;
        fx.say(x[i], y[i] - 60, "HELP!", 34, 0xFFFF6B6B);
        snd(Sfx.LOSE);
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (!up(i) || state == 2) return;
        float mx = 0, my = 0, gx, gy, pull = 0.3f;
        boolean melee = job[i] == KNIGHT || job[i] == ROGUE || job[i] == BERSERKER;
        int e = nearest(x[i], y[i], 1500, 0, false);
        gx = W / 2;
        gy = 400;
        for (int k = 0; k < E; k++) if (on[k]) {
            float d = Math.max(1, dist(x[i], y[i], ex[k], ey[k]) - size[k]), keep = melee ? ek[k] == BEETLE ? 120 : ek[k] == CHIEF ? 44 : 26 : 170;
            if (d < keep) {
                mx += (x[i] - ex[k]) / d * (keep - d) / 50;
                my += (y[i] - ey[k]) / d * (keep - d) / 50;
            }
        }
        for (int k = 0; k < B; k++) if (bl[k] > 0 && bo[k] < 0 && dist(bx[k], by[k], x[i], y[i]) < 120) {
            float s = (bvx[k] * (y[i] - by[k]) - bvy[k] * (x[i] - bx[k])) > 0 ? 1 : -1;
            mx += -bvy[k] / 260 * s;
            my += bvx[k] / 260 * s;
        }
        for (int k = 0; k < traps; k++) if (dist(tx[k], ty[k], x[i], y[i]) < 70 && spikes() > 0.55f) {
            mx += (x[i] - tx[k]) / 30;
            my += (y[i] - ty[k]) / 30;
        }
        if (chargeT >= 0 && e >= 0) {
            float side = (x[i] - ex[e]) * -sin(chargeA) + (y[i] - ey[e]) * cos(chargeA);
            if (Math.abs(side) < 110) {
                mx += -sin(chargeA) * (side > 0 ? 2 : -2);
                my += cos(chargeA) * (side > 0 ? 2 : -2);
            }
        }
        if (e >= 0 && dist(x[i], y[i], ex[e], ey[e]) - size[e] > reach(i) * (melee ? 0.55f : 0.6f)) {
            gx = ex[e];
            gy = ey[e];
            pull = 1.1f;
        } else if (e >= 0) pull = 0;
        for (int j = 0; j < n; j++) if (j != i && down[j] > 0) {
            gx = x[j];
            gy = y[j];
            pull = 1.7f;
        }
        if (state == 1) {
            boolean busy = false;
            for (int k = 0; k < P; k++) if (pk[k] == 1 || pk[k] == 2 && hp[i] < max[i] * 0.8f || pk[k] == 3 && !took[i] && pick(i) == k || pk[k] == 4 && stateT > 1 && gold >= cost[k] && (k + i) % 2 == 0) {
                gx = px[k];
                gy = py[k];
                pull = 1.3f;
                busy = true;
                break;
            }
            if (!busy) {
                // People choose the door; robots wait beside it.
                int lead = human[0] ? 0 : -1;
                gx = lead >= 0 ? x[0] + (i - 1.5f) * 80 : doorX((floor + rooms) % doors);
                gy = lead >= 0 ? y[0] + 60 : T - 6;
                pull = lead >= 0 && dist(gx, gy, x[i], y[i]) < 90 ? 0 : 1.2f;
            }
        }
        float l = Math.max(30, dist(gx, gy, x[i], y[i]));
        mx += (gx - x[i]) / l * pull;
        my += (gy - y[i]) / l * pull;
        for (int k = 0; k < os; k++) {
            float d = Math.max(1, dist(x[i], y[i], ox[k], oy[k]) - 40);
            if (d < 40) {
                mx += (x[i] - ox[k]) / (d + 40) * (40 - d) / 20;
                my += (y[i] - oy[k]) / (d + 40) * (40 - d) / 20;
            }
        }
        botX[i] += (mx - botX[i]) * Math.min(1, dt * 8);
        botY[i] += (my - botY[i]) * Math.min(1, dt * 8);
        stick(i, botX[i], botY[i]);
        button(i, 0, e >= 0 && dist(x[i], y[i], ex[e], ey[e]) - size[e] < reach(i) * 0.95f);
        if (art[i] <= 0 && chance(0.03f)) {
            int near = 0;
            for (int k = 0; k < E; k++) if (on[k] && dist(x[i], y[i], ex[k], ey[k]) < 260) near += ek[k] == CHIEF ? 4 : 1;
            boolean want = job[i] == PRIEST ? hurtFriend() : near > 2;
            if (want) {
                button(i, 1, true);
                button(i, 1, false);
            }
        }
    }

    boolean hurtFriend() {
        for (int j = 0; j < n; j++) if (down[j] > 0 || hp[j] < max[j] * 0.45f) return true;
        return false;
    }

    /** The stand a robot goes to: the i-th one that is left. */
    int pick(int i) {
        int q = 0, last = -1;
        for (int k = 0; k < P; k++) if (pk[k] == 3) {
            last = k;
            if (q++ == i % 3) return k;
        }
        return last;
    }

    // ---------------------------------------------------------------- time

    /** 0 hidden, 1 out. */
    float spikes() {
        float q = t % 3.2f;
        return q < 1.7f ? 0 : q < 2.1f ? 0.55f : q < 2.9f ? 1 : 0.4f;
    }

    protected void update(float dt) {
        clocks(dt);
        stateT += dt;
        banner -= dt;
        if (gone >= 0) {
            gone += dt;
            if (gone > 1.8f) finish();
        }
        if (state == 2) {
            fade += dt * 2.6f;
            if (fade >= 1) {
                room = next;
                enterRoom();
                snd(Sfx.DOOR);
            }
            return;
        }
        fade = Math.max(0, fade - dt * 2.2f);
        heroes(dt);
        if (state == 0) {
            comeIn -= dt;
            int living = 0;
            for (int k = 0; k < E; k++) if (on[k]) living++;
            if (toCome > 0 && (comeIn <= 0 || living < 2) && living < 10 + n * 3) {
                comeIn = Math.max(0.25f, 1.1f - rooms * 0.03f) / (0.6f + 0.4f * hard);
                int[] who = LIVES[biome()];
                int m = Math.min(who.length, 2 + rooms / 2), kind = who[ri(m)];
                for (int tries = 0; tries < 30; tries++) {
                    float x0 = rr(L() + 40, RR() - 40), y0 = rr(T + 50, D - 90), d = 1e9f;
                    for (int i = 0; i < n; i++) d = Math.min(d, dist(x0, y0, x[i], y[i]));
                    if (d < 210) continue;
                    int k = spawn(kind, x0, y0);
                    if (k >= 0 && room == ELITE_ROOM && chance(0.3f)) {
                        size[k] *= 1.4f;
                        emax[k] = ehp[k] = emax[k] * 2.4f;
                    }
                    toCome--;
                    break;
                }
            }
            if (toCome <= 0 && living == 0 && gone < 0) clear();
        } else {
            boolean people = false;
            for (int i = 0; i < n; i++) people |= human[i] && up(i);
            for (int k = 0; k < doors; k++) {
                boolean at0 = false;
                for (int i = 0; i < n; i++) if (up(i) && (human[i] || !people) && Math.abs(x[i] - doorX(k)) < 62 && y[i] < T + 46) at0 = true;
                doorHold[k] = at0 && stateT > 0.8f ? doorHold[k] + dt : 0;
                if (doorHold[k] > 0.55f) {
                    next = door[k];
                    state = 2;
                    fade = 0;
                    if (next == SHOP_ROOM) snd(Sfx.COIN);
                    return;
                }
            }
        }
        monsters(dt);
        shots(dt);
        things(dt);
    }

    void heroes(float dt) {
        int standing = 0;
        for (int i = 0; i < n; i++) if (up(i)) standing++;
        for (int i = 0; i < n; i++) {
            cool[i] -= dt;
            art[i] -= dt;
            safe[i] -= dt;
            dash[i] -= dt;
            swing[i] -= dt;
            if (down[i] > 0) {
                boolean by0 = false;
                for (int j = 0; j < n; j++) by0 |= j != i && up(j) && dist(x[i], y[i], x[j], y[j]) < 86;
                help[i] = clamp(help[i] + (by0 ? dt / 2.2f : -dt * 0.2f), 0, 1);
                if (help[i] >= 1) {
                    down[i] = 0;
                    hp[i] = max[i] * 0.45f;
                    safe[i] = 2;
                    fx.say(x[i], y[i] - 60, "BACK!", 30, 0xFF7CF29A);
                    snd(Sfx.HEAL);
                }
                continue;
            }
            float m = dist(0, 0, sx[i], sy[i]), sp = 228 * (1 + 0.1f * relic[i][BOOTS]) * (a[i] ? 0.82f : 1) * (spin[i] > 0 ? 1.25f : 1), k = Math.min(1, dt * (dash[i] > 0 ? 2 : 12));
            vx[i] += (sx[i] * sp - vx[i]) * k;
            vy[i] += (sy[i] * sp - vy[i]) * k;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            for (int q = 0; q < os; q++) {
                float d = dist(x[i], y[i], ox[q], oy[q]);
                if (d < 56 && d > 0.1f) {
                    x[i] = ox[q] + (x[i] - ox[q]) / d * 56;
                    y[i] = oy[q] + (y[i] - oy[q]) / d * 56;
                }
            }
            for (int j = 0; j < i; j++) if (up(j)) {
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < 44 && d > 0.1f) {
                    float o = (44 - d) / 2 / d;
                    x[i] += (x[i] - x[j]) * o;
                    y[i] += (y[i] - y[j]) * o;
                }
            }
            boolean way = false;
            if (state == 1) for (int q = 0; q < doors; q++) way |= Math.abs(x[i] - doorX(q)) < 46;
            x[i] = clamp(x[i], L() + 24, RR() - 24);
            y[i] = clamp(y[i], way ? T - 30 : T + 26, D - 22);
            if (dash[i] > 0) fx.puff(x[i], y[i] + 14, alpha(LIGHT[i], 0.7f));
            if (spin[i] > 0) {
                spin[i] -= dt;
                if (cool[i] <= 0) {
                    cool[i] = 0.17f;
                    slash(i, 0, reach(i) * 1.15f, 7, power(i) * 0.55f, 150);
                    sndSoft(Sfx.SWORD, 0.5f);
                }
                continue;
            }
            int e = a[i] ? nearest(x[i], y[i], reach(i) + 60, m > 0.3f ? ang(sx[i], sy[i]) : aim[i], true) : -1;
            float to = e >= 0 ? ang(ex[e] - x[i], ey[e] - y[i]) : m > 0.25f ? ang(sx[i], sy[i]) : aim[i];
            aim[i] = turn(aim[i], to, dt * (e >= 0 ? 18 : 10));
            if (a[i] && cool[i] <= 0 && (e < 0 || Math.abs(adiff(aim[i], to)) < 0.5f)) attack(i);
            if (relic[i][STORM] > 0 && state == 0) {
                stormT[i] -= dt;
                if (stormT[i] <= 0) {
                    stormT[i] = 3f / relic[i][STORM];
                    int q = ri(E);
                    for (int z = 0; z < E; z++) {
                        int w = (q + z) % E;
                        if (!on[w] || born[w] > 0) continue;
                        zapX = ex[w];
                        zapY = ey[w];
                        zapT = 0.18f;
                        strike(w, 34, i, ex[w], ey[w], 0);
                        snd(Sfx.ZAP);
                        break;
                    }
                }
            }
            for (int q = 0; q < relic[i][ORB]; q++) for (int w = 0; w < E; w++) if (on[w] && t > orbHit[w] && dist(orbX(i, q), orbY(i, q), ex[w], ey[w]) < size[w] + 15) {
                orbHit[w] = t + 0.35f;
                strike(w, 12, i, x[i], y[i], 150);
            }
            if (spikes() >= 1) for (int q = 0; q < traps; q++) if (dist(x[i], y[i] + 12, tx[q], ty[q]) < 44) wound(i, 14, tx[q], ty[q]);
        }
        zapT -= dt;
        if (standing == 0 && gone < 0) {
            gone = 0;
            snd(Sfx.LOSE);
        }
    }

    float zapX, zapY, zapT;

    float orbX(int i, int q) { return x[i] + cos(t * 3 + q * 6.283f / relic[i][ORB]) * 74; }

    float orbY(int i, int q) { return y[i] + sin(t * 3 + q * 6.283f / relic[i][ORB]) * 64; }

    int prey(float x0, float y0) {
        int j = -1;
        float best = 1e9f;
        for (int i = 0; i < n; i++) if (up(i) && dist(x0, y0, x[i], y[i]) < best) {
            best = dist(x0, y0, x[i], y[i]);
            j = i;
        }
        return j;
    }

    void monsters(float dt) {
        float f = (float) Math.exp(-7 * dt), quick = 1 + Math.min(0.6f, rooms * 0.02f);
        for (int k = 0; k < E; k++) if (on[k]) {
            if (born[k] > 0) {
                born[k] -= dt;
                continue;
            }
            hit[k] -= dt;
            ice[k] -= dt;
            if (burn[k] > 0) {
                burn[k] -= dt;
                if (chance(dt * 5)) {
                    fx.puff(ex[k] + rr(-12, 12), ey[k] - 10, 0xCCFF8A2E);
                    strike(k, 4 + rooms * 0.4f, burner[k], ex[k], ey[k], 0);
                    if (!on[k]) continue;
                }
            }
            pushX[k] *= f;
            pushY[k] *= f;
            int e = ek[k], j = prey(ex[k], ey[k]);
            float mx = 0, my = 0, d = j < 0 ? 1e9f : dist(ex[k], ey[k], x[j], y[j]), to = j < 0 ? face[k] : ang(x[j] - ex[k], y[j] - ey[k]);
            if (ice[k] <= 0 && j >= 0) {
                act[k] -= dt;
                face[k] = turn(face[k], to, dt * (e == GUARD ? 2.6f : 8));
                float sp = M_SPEED[e] * quick, w = to;
                switch (e) {
                    case BONES:
                        if (d < 250) w += d < 160 ? 3.14f : 1.57f;
                        if (act[k] < 0 && d < 620) {
                            act[k] = rr(1.6f, 2.6f);
                            from(k, 5, to, 330, M_HURT[e]);
                        }
                        break;
                    case BAT: w += sin(t * 5 + k) * 0.9f; break;
                    case SHROOM:
                        if (act[k] < 0) {
                            act[k] = 2.6f;
                            for (int q = 0; q < 6; q++) from(k, 6, q * 1.047f + t, 130, M_HURT[e]);
                            sndSoft(Sfx.BUBBLE, 0.4f);
                        }
                        break;
                    case IMP:
                        w += sin(t * 2 + k) > 0 ? 1.3f : -1.3f;
                        if (d > 380) w = to;
                        if (act[k] < 0) {
                            act[k] = rr(1.8f, 2.8f);
                            for (int q = -1; q <= 1; q++) from(k, 7, to + q * 0.26f, 280, M_HURT[e]);
                        }
                        break;
                    case TOTEM:
                        if (act[k] < 0) {
                            act[k] = 4.2f;
                            fx.wave(ex[k], ey[k], 190, 0xFF7CF29A);
                            for (int q = 0; q < E; q++) if (on[q] && ek[q] != CHIEF && dist(ex[k], ey[k], ex[q], ey[q]) < 260) ehp[q] = Math.min(emax[q], ehp[q] + emax[q] * 0.3f);
                        }
                        break;
                    case BEETLE:
                        if (d < 62) {
                            strike(k, 9999, -1, ex[k], ey[k], 0);
                            continue;
                        }
                        break;
                    case CHIEF:
                        chief(k, dt, j, to);
                        w = bossW;
                        sp = bossS;
                        break;
                    default:
                }
                mx = cos(w) * sp;
                my = sin(w) * sp;
                if (d < size[k] + 23 && M_HURT[e] > 0) {
                    if (relic[j][THORNS] > 0 && safe[j] <= 0) strike(k, 20 * relic[j][THORNS], j, x[j], y[j], 260);
                    wound(j, M_HURT[e], ex[k], ey[k]);
                }
            }
            if (!on[k]) continue;
            for (int q = k + 1; q < E; q++) if (on[q] && born[q] <= 0) {
                float dx = ex[k] - ex[q], dy = ey[k] - ey[q], m = (size[k] + size[q]) * 0.85f;
                if (Math.abs(dx) > m || Math.abs(dy) > m) continue;
                float dd = dist(0, 0, dx, dy);
                if (dd > m || dd < 0.1f) continue;
                float o = (m - dd) * 0.25f, wa = e == CHIEF ? 0 : 1, wb = ek[q] == CHIEF ? 0 : 1;
                ex[k] += dx / dd * o * wa;
                ey[k] += dy / dd * o * wa;
                ex[q] -= dx / dd * o * wb;
                ey[q] -= dy / dd * o * wb;
            }
            ex[k] += (mx + pushX[k]) * dt;
            ey[k] += (my + pushY[k]) * dt;
            if (e != GHOST && e != BAT && e != CHIEF) for (int q = 0; q < os; q++) {
                float dd = dist(ex[k], ey[k], ox[q], oy[q]), m = 34 + size[k] * 0.8f;
                if (dd < m && dd > 0.1f) {
                    ex[k] = ox[q] + (ex[k] - ox[q]) / dd * m;
                    ey[k] = oy[q] + (ey[k] - oy[q]) / dd * m;
                }
            }
            ex[k] = clamp(ex[k], L() + size[k], RR() - size[k]);
            ey[k] = clamp(ey[k], T + size[k], D - size[k]);
        }
    }

    private float bossW, bossS;

    void chief(int k, float dt, int j, float to) {
        boolean mad = ehp[k] < emax[k] * 0.45f;
        int kind = biome();
        bossW = to;
        bossS = M_SPEED[CHIEF] * (mad ? 1.35f : 1);
        if (chargeT >= 0) {
            chargeT += dt;
            bossW = chargeA;
            bossS = chargeT < 0.75f ? 0 : 780;
            if (chargeT >= 0.75f) fx.smoke(ex[k], ey[k] + 40, 36, 0x885A4A6A);
            if (chargeT > 1.5f) {
                chargeT = -1;
                fx.shake = 18;
                snd(Sfx.BOOM);
                if (kind == 2) for (int q = 0; q < 12; q++) from(k, 7, q * 0.5236f, 260, 12);
            }
            return;
        }
        bossCool -= dt;
        if (bossCool > 0) return;
        bossCool = mad ? 1.5f : 2.3f;
        int q = ri(4);
        if (q == 0) {
            chargeT = 0;
            chargeA = to;
            snd(Sfx.ROAR);
        } else if (q == 1) {
            float s0 = rr(0, 1);
            int m = (mad ? 20 : 14) + floor;
            for (int z = 0; z < m; z++) from(k, kind == 0 ? 5 : kind == 1 ? 6 : 7, s0 + z * 6.283f / m, kind == 1 ? 170 : 250, 12);
            snd(Sfx.MAGIC);
        } else if (q == 2) {
            int m = 2 + n;
            for (int z = 0; z < m; z++) spawn(kind == 0 ? BONES : kind == 1 ? SLIME : IMP, clamp(ex[k] + rr(-190, 190), L() + 50, RR() - 50), clamp(ey[k] + rr(-120, 160), T + 50, D - 60));
            snd(Sfx.GROWL);
        } else for (int z = -3; z <= 3; z++) from(k, kind == 0 ? 5 : kind == 1 ? 6 : 7, to + z * 0.17f, 380, 13);
    }

    void shots(float dt) {
        for (int k = 0; k < B; k++) if (bl[k] > 0) {
            bl[k] -= dt;
            int e = bk[k];
            if (e == 3) {
                int g = nearest(bx[k], by[k], 420, 0, false);
                if (g >= 0) {
                    float a0 = turn(ang(bvx[k], bvy[k]), ang(ex[g] - bx[k], ey[g] - by[k]), dt * 7);
                    bvx[k] = cos(a0) * 380;
                    bvy[k] = sin(a0) * 380;
                }
            }
            bx[k] += bvx[k] * dt;
            by[k] += bvy[k] * dt;
            boolean wall = bx[k] < L() || bx[k] > RR() || by[k] < T - 6 || by[k] > D + 6;
            if (e != 4 && e != 8) for (int q = 0; q < os; q++) wall |= dist(bx[k], by[k], ox[q], oy[q]) < 32;
            if (bo[k] >= 0) {
                if (e == 4 || e == 8) {
                    if (bl[k] <= 0 || wall) {
                        bl[k] = 0;
                        boom(bo[k], clamp(bx[k], L(), RR()), clamp(by[k], T, D), (e == 8 ? 190 : 92) * (1 + 0.15f * relic[bo[k]][BELT]), bd[k]);
                    }
                    continue;
                }
                for (int q = 0; q < E && bl[k] > 0; q++) if (on[q] && born[q] <= 0 && dist(bx[k], by[k], ex[q], ey[q] - 6) < size[q] + 9) {
                    if (e == 1) {
                        fx.wave(bx[k], by[k], 62, 0xFFFF8A2E);
                        for (int z = 0; z < E; z++) if (on[z] && z != q && dist(bx[k], by[k], ex[z], ey[z]) < 62 + size[z]) strike(z, bd[k] * 0.6f, bo[k], bx[k], by[k], 60);
                    }
                    strike(q, bd[k], bo[k], bx[k] - bvx[k] * 0.05f, by[k] - bvy[k] * 0.05f, 80);
                    if (bp[k]-- <= 0) bl[k] = 0;
                }
            } else for (int i = 0; i < n; i++) if (up(i) && dist(bx[k], by[k], x[i], y[i]) < 27) {
                wound(i, bd[k], bx[k], by[k]);
                bl[k] = 0;
            }
            if (wall && bl[k] > 0) {
                bl[k] = 0;
                fx.puff(bx[k], by[k], 0xCCFFFFFF);
            }
        }
    }

    void things(float dt) {
        for (int k = 0; k < P; k++) if (pk[k] > 0) {
            px[k] += pvx[k] * dt;
            py[k] += pvy[k] * dt;
            pvx[k] *= (float) Math.exp(-3 * dt);
            pvy[k] *= (float) Math.exp(-3 * dt);
            px[k] = clamp(px[k], L() + 24, RR() - 24);
            py[k] = clamp(py[k], T + 30, D - 24);
            for (int i = 0; i < n && pk[k] > 0; i++) if (up(i)) {
                float d = dist(px[k], py[k], x[i], y[i]);
                if (pk[k] == 1 && d < 170 && d > 1) {
                    px[k] += (x[i] - px[k]) / d * 420 * dt;
                    py[k] += (y[i] - py[k]) / d * 420 * dt;
                }
                if (d > 40) continue;
                if (pk[k] == 1) {
                    gold += 1 + relic[i][GREED];
                    sndSoft(Sfx.COIN, 0.45f);
                    pk[k] = 0;
                } else if (pk[k] == 2) {
                    if (hp[i] >= max[i]) continue;
                    hp[i] = Math.min(max[i], hp[i] + 30);
                    fx.say(x[i], y[i] - 56, "+30", 24, 0xFF7CF29A);
                    snd(Sfx.HEAL);
                    pk[k] = 0;
                } else if (pk[k] == 3) {
                    if (took[i]) continue;
                    took[i] = true;
                    give(i, pr[k]);
                    pk[k] = 0;
                } else if (stateT > 0.6f && gold >= cost[k]) {
                    gold -= cost[k];
                    if (pr[k] < 0) for (int j = 0; j < n; j++) hp[j] = max[j];
                    else give(i, pr[k]);
                    snd(Sfx.COIN);
                    pk[k] = 0;
                }
            }
        }
    }

    void give(int i, int r) {
        relic[i][r]++;
        if (r == STONE) {
            max[i] += 30;
            hp[i] = max[i];
        }
        if (r == PHOENIX) phoenix[i] = false;
        fx.say(x[i], y[i] - 66, RELIC[r], 26, RELIC_COL[r]);
        fx.stars(x[i], y[i], RELIC_COL[r], 9);
        snd(Sfx.CHEST);
    }

    // ---------------------------------------------------------------- picture

    private Bitmap plate;
    private int plateOf = -1;
    private Lights lights;
    /** Pixels per unit of the painted ground. */
    private static float ps0() {
        return fine ? 1.2f : 0.66f;
    }
    static final int[][] STONE_COL = {{0xFF5E6488, 0xFF4F5576, 0xFF343A58, 0xFF8088B0}, {0xFF4F7A68, 0xFF44695C, 0xFF2A463E, 0xFF7FB894}, {0xFF6E4C48, 0xFF5E403E, 0xFF3A2628, 0xFFB07A5E}};

    /** Floor and walls of the room; each room of a floor looks a little different. */
    private void paintFloor() {
        plateOf = -1;
    }

    private void plate() {
        int id = floor * 100 + rooms;
        if (plateOf == id && plate != null) return;
        plateOf = id;
        if (plate == null) plate = Bitmap.createBitmap(Math.round(W * ps0()), Math.round(H * ps0()), Bitmap.Config.RGB_565);
        Canvas c = new Canvas(plate);
        c.scale(ps0(), ps0());
        float keep = res;
        res = ps0();
        int b0 = biome();
        int[] s = STONE_COL[b0];
        java.util.Random r = new java.util.Random(id);
        rect(c, 0, 0, W, H, s[2]);
        // brick wall at the back
        for (int j = 0; j < 4; j++) for (float x0 = -40 + j % 2 * 34; x0 < W; x0 += 68) gbox(c, x0 + 2, j * 25 + 1, x0 + 65, j * 25 + 23, 4, light(s[2], 0.12f + r.nextFloat() * 0.08f), s[2]);
        for (float y0 = T; y0 < D; y0 += 62) for (float x0 = L() - 10; x0 < RR(); x0 += 62) {
            int col = r.nextInt(3) == 0 ? s[1] : s[0];
            gbox(c, x0 + 1, y0 + 1, x0 + 60, y0 + 60, 5, light(col, r.nextFloat() * 0.07f), shade(col, 0.08f));
            if (r.nextInt(7) == 0) for (int q = 0; q < 3; q++) line(c, x0 + 12 + q * 12, y0 + 14 + q % 2 * 12, x0 + 24 + q * 12, y0 + 26 - q % 2 * 12, 2.5f, 0x55000000);
        }
        Scene.skin(c, Scene.STONE, 0, 0, W, H, 0, 0.9f);
        for (int k = 0; k < 46; k++) {
            float x0 = L() + r.nextFloat() * (RR() - L()), y0 = T + 20 + r.nextFloat() * (D - T - 40);
            if (b0 == 0) {
                if (k % 3 == 0) {
                    line(c, x0, y0, x0 + 20, y0 + 8, 5, 0xFFD8D4C4);
                    circ(c, x0, y0, 4, 0xFFD8D4C4);
                    circ(c, x0 + 20, y0 + 8, 4, 0xFFD8D4C4);
                }
            } else if (b0 == 1) {
                circ(c, x0, y0, 5 + r.nextFloat() * 9, 0x5574C46A);
                if (k % 4 == 0) {
                    line(c, x0, y0, x0, y0 + 12, 5, 0xFFF0E8D0);
                    oval(c, x0, y0, 12, 7, k % 8 == 0 ? 0xFF5FE0D8 : 0xFFD86AB8);
                }
            } else if (k % 3 == 0) {
                line(c, x0, y0, x0 + 34, y0 + 12, 6, 0xFF2A1618);
                line(c, x0, y0, x0 + 34, y0 + 12, 2.5f, 0xFFFF8A2E);
            }
        }
        // shade along the walls
        gbox(c, 0, T, W, T + 60, 0, 0x99100818, 0x00100818);
        rect(c, 0, T - 5, W, T + 3, shade(s[2], 0.4f));
        rect(c, 0, 0, L(), H, shade(s[2], 0.35f));
        rect(c, RR(), 0, W, H, shade(s[2], 0.35f));
        rect(c, 0, D, W, H, shade(s[2], 0.45f));
        rect(c, L() - 7, T, L(), D, shade(s[2], 0.6f));
        rect(c, RR(), T, RR() + 7, D, shade(s[2], 0.6f));
        res = keep;
    }

    static final String[] ROOM = {"GOLD", "RELIC", "HEALTH", "ELITE", "SHOP", "GUARDIAN"};
    static final int[] ROOM_COL = {0xFFFFC93C, 0xFFB98CFF, 0xFF7CF29A, 0xFFFF6B5A, 0xFF5FD4FF, 0xFFFF3A4A};

    private void sign(Canvas c, int k, float x0, float y0, float s) {
        int d = 0xFF241A33;
        circ(c, x0, y0, s + 4, INK);
        circ(c, x0, y0, s, ROOM_COL[k]);
        if (k == GOLD_ROOM || k == SHOP_ROOM) {
            circ(c, x0, y0, s * 0.55f, d);
            circ(c, x0, y0, s * 0.38f, GOLD);
        } else if (k == RELIC_ROOM) star(c, x0, y0, s * 0.62f, 0, d);
        else if (k == HEAL_ROOM) heart(c, x0, y0, s * 0.5f, d);
        else {
            for (int e = -1; e <= 1; e += 2) circ(c, x0 + e * s * 0.27f, y0 - s * 0.05f, s * 0.17f, d);
            line(c, x0 - s * 0.3f, y0 + s * 0.42f, x0 + s * 0.3f, y0 + s * 0.42f, s * 0.14f, d);
            if (k == BOSS_ROOM) for (int e = -1; e <= 1; e += 2) poly(c, ROOM_COL[k], x0 + e * s * 0.4f, y0 - s * 0.8f, x0 + e * s * 0.95f, y0 - s * 1.35f, x0 + e * s * 0.8f, y0 - s * 0.5f);
        }
    }

    @Override
    protected void world(Canvas c) {
        plate();
        image(c, plate, 0, 0, W, H);
        int b0 = biome();
        int flame = b0 == 0 ? 0xFFFF9A3A : b0 == 1 ? 0xFF5FF0C0 : 0xFFFF6A2E;
        for (int k = 0; k < 4; k++) {
            float x0 = W * (0.14f + k * 0.24f), y0 = 46;
            obox(c, x0 - 5, y0, x0 + 5, y0 + 26, 2, 0xFF3A2A30);
            float q = sin(t * 13 + k * 2) * 3;
            glow(c, x0, y0 - 6, 52, alpha(flame, 0.8f));
            circ(c, x0 + q * 0.4f, y0 - 6, 11, flame);
            circ(c, x0 + q * 0.6f, y0 - 10, 6, 0xFFFFF0B0);
        }
        if (state >= 1) for (int k = 0; k < doors; k++) {
            float x0 = doorX(k), open = Math.min(1, stateT * 2), h0 = 82 * open;
            obox(c, x0 - 52, T - 92, x0 + 52, T + 4, 12, 0xFF6A5040);
            gbox(c, x0 - 42, T - 2 - h0, x0 + 42, T + 3, 8, 0xFF120A1C, alpha(ROOM_COL[door[k]], 0.75f));
            glow(c, x0, T + 10, 70, alpha(ROOM_COL[door[k]], 0.5f * open));
            sign(c, door[k], x0, T - 40, 21);
            if (doorHold[k] > 0) arc(c, x0, T - 40, 32, -90, 360 * doorHold[k] / 0.55f, 6, WHITE);
        }
        float sp = spikes();
        for (int k = 0; k < traps; k++) {
            box(c, tx[k] - 34, ty[k] - 26, tx[k] + 34, ty[k] + 26, 6, 0x88100818);
            for (int e = 0; e < 6; e++) {
                float x0 = tx[k] - 22 + e % 3 * 22, y0 = ty[k] - 8 + e / 3 * 22;
                circ(c, x0, y0, 5, 0xFF1A1020);
                if (sp > 0) poly(c, 0xFFD5DEEA, x0 - 6, y0 + 2, x0, y0 + 2 - 27 * sp, x0 + 6, y0 + 2);
            }
        }
        for (int k = 0; k < P; k++) if (pk[k] > 0) thing(c, k);
        for (float y0 = T - 60; y0 < D + 60; y0 += 40) {
            for (int k = 0; k < os; k++) if (oy[k] >= y0 && oy[k] < y0 + 40) column(c, ox[k], oy[k], STONE_COL[b0]);
            for (int k = 0; k < E; k++) if (on[k] && ey[k] >= y0 && ey[k] < y0 + 40) monster(c, k);
            for (int i = 0; i < n; i++) if (y[i] >= y0 && y[i] < y0 + 40) hero(c, i);
        }
        for (int k = 0; k < B; k++) if (bl[k] > 0) missile(c, k);
        if (lights == null) lights = new Lights(96, 48, 0x0A0416);
        lights.begin(W, H, room == SHOP_ROOM ? 0.6f : 0.42f);
        for (int k = 0; k < 4; k++) lights.lamp(W * (0.14f + k * 0.24f), 60, 300 + sin(t * 9 + k) * 12, 0.75f);
        for (int i = 0; i < n; i++) lights.lamp(x[i], y[i], 250, 0.75f);
        for (int k = 0; k < B; k++) if (bl[k] > 0 && (bk[k] == 1 || bk[k] == 2 || bk[k] == 7)) lights.lamp(bx[k], by[k], 120, 0.4f);
        for (int k = 0; k < E; k++) if (on[k] && ek[k] == CHIEF) lights.lamp(ex[k], ey[k], 330, 0.6f);
        if (state == 1) lights.lamp(W / 2, 340, 420, 0.6f);
        lights.draw(c, W, H, 215);
        for (int k = 0; k < E; k++) if (on[k] && born[k] <= 0 && ek[k] != CHIEF && ehp[k] < emax[k]) {
            rect(c, ex[k] - size[k], ey[k] - size[k] - 16, ex[k] + size[k], ey[k] - size[k] - 11, 0xAA140A20);
            rect(c, ex[k] - size[k], ey[k] - size[k] - 16, ex[k] - size[k] + size[k] * 2 * ehp[k] / emax[k], ey[k] - size[k] - 11, 0xFFFF5F5F);
        }
        if (zapT > 0) for (int q = 0; q < 6; q++) {
            float y0 = zapY * q / 6, y1 = zapY * (q + 1) / 6;
            line(c, zapX + (q == 0 ? 60 : rr(-18, 18)), y0, zapX + (q == 5 ? 0 : rr(-18, 18)), y1, 8, 0xAAB98CFF);
            line(c, zapX + rr(-9, 9), y0, zapX + rr(-9, 9), y1, 3, WHITE);
        }
        for (int i = 0; i < n; i++) bars(c, i);
        fx.draw(c);
        signs(c);
        if (fade > 0) rect(c, 0, 0, W, H, alpha(0xFF07030E, Math.min(1, fade)));
    }

    private void column(Canvas c, float x0, float y0, int[] s) {
        shadow(c, x0, y0 + 22, 42);
        obox(c, x0 - 32, y0 - 8, x0 + 32, y0 + 24, 6, s[3]);
        gbox(c, x0 - 25, y0 - 74, x0 + 25, y0 + 2, 7, s[3], s[2]);
        rect(c, x0 - 14, y0 - 70, x0 - 6, y0 - 2, 0x33FFFFFF);
        obox(c, x0 - 32, y0 - 92, x0 + 32, y0 - 70, 6, light(s[3], 0.12f));
    }

    private void thing(Canvas c, int k) {
        float x0 = px[k], y0 = py[k], z = sin(t * 4 + k) * 4;
        if (pk[k] == 1) {
            circ(c, x0, y0, 9.5f, INK);
            circ(c, x0, y0, 7.5f, GOLD);
            circ(c, x0 - 2, y0 - 2, 2.5f, 0xFFFFF3C0);
        } else if (pk[k] == 2) {
            glow(c, x0, y0 + z, 36, 0x88FF5F7A);
            heart(c, x0, y0 + z, 15, INK);
            heart(c, x0, y0 + z, 12, 0xFFFF5F7A);
        } else {
            int r = pr[k], col = r < 0 ? 0xFFFF5F7A : RELIC_COL[r];
            obox(c, x0 - 28, y0 + 10, x0 + 28, y0 + 34, 6, 0xFF8A86A8);
            glow(c, x0, y0 - 18 + z, 64, alpha(col, 0.75f));
            dot(c, x0, y0 - 18 + z, 23, col);
            if (r < 0) heart(c, x0, y0 - 18 + z, 11, WHITE);
            else relicIcon(c, r, x0, y0 - 18 + z, 12);
            String nm = r < 0 ? "FULL HEAL" : RELIC[r];
            otext(c, nm, x0, y0 + 50, fit(nm, 17, 140), col);
            if (pk[k] == 4) {
                otext(c, String.valueOf(cost[k]), x0 + 9, y0 + 74, 22, gold >= cost[k] ? GOLD : 0xFFFF6B6B);
                circ(c, x0 - 18, y0 + 74, 8, GOLD);
            }
            // somebody is standing close: say what it does
            boolean near = false;
            for (int i = 0; i < n; i++) near |= human[i] && dist(x0, y0, x[i], y[i]) < 120;
            if (near && r >= 0) {
                float w = Math.min(330, width(Tr.t(RELIC_TEXT[r]), 18) + 30);
                box(c, x0 - w / 2, y0 - 92, x0 + w / 2, y0 - 60, 10, 0xDD140A24);
                text(c, RELIC_TEXT[r], x0, y0 - 76, fit(RELIC_TEXT[r], 18, w - 16), WHITE);
            }
        }
    }

    void relicIcon(Canvas c, int r, float x0, float y0, float s) {
        int d = 0xFF241A33;
        switch (r) {
            case FANG: poly(c, d, x0 - s * 0.6f, y0 - s, x0 + s * 0.6f, y0 - s, x0, y0 + s); break;
            case BOOTS: for (int k = 0; k < 2; k++) arrow(c, x0 - s * 0.4f + k * s * 0.8f, y0, s * 0.7f, 0, d); break;
            case DRUM: box(c, x0 - s * 0.8f, y0 - s * 0.5f, x0 + s * 0.8f, y0 + s * 0.7f, 4, d); line(c, x0 - s, y0 - s, x0, y0 - s * 0.4f, 3, d); break;
            case STONE:
            case LEECH: heart(c, x0, y0, s * 0.95f, d); break;
            case ECHO: for (int k = 0; k < 3; k++) ring(c, x0, y0, s * (0.3f + k * 0.35f), 2.5f, d); break;
            case EMBER:
            case SPLIT: star(c, x0, y0, s * 1.15f, 0.3f, d); break;
            case FROST: for (int k = 0; k < 3; k++) line(c, x0 - cos(k * 1.047f) * s, y0 - sin(k * 1.047f) * s, x0 + cos(k * 1.047f) * s, y0 + sin(k * 1.047f) * s, 3, d); break;
            case THORNS: for (int k = 0; k < 6; k++) line(c, x0, y0, x0 + cos(k * 1.047f) * s, y0 + sin(k * 1.047f) * s, 4, d); break;
            case BELT: ring(c, x0, y0, s * 0.8f, 4, d); break;
            case CLOVER: for (int k = 0; k < 4; k++) circ(c, x0 + cos(k * 1.571f + 0.785f) * s * 0.5f, y0 + sin(k * 1.571f + 0.785f) * s * 0.5f, s * 0.45f, d); break;
            case PHOENIX: poly(c, d, x0, y0 - s, x0 + s * 0.6f, y0 + s * 0.2f, x0, y0 + s, x0 - s * 0.6f, y0 + s * 0.2f); break;
            case GLASS: poly(c, d, x0 - s * 0.7f, y0 - s, x0 + s * 0.7f, y0 - s, x0 - s * 0.7f, y0 + s, x0 + s * 0.7f, y0 + s); break;
            case GREED: circ(c, x0, y0, s * 0.9f, d); circ(c, x0, y0, s * 0.5f, GOLD); break;
            case STORM: poly(c, d, x0 + s * 0.3f, y0 - s, x0 - s * 0.6f, y0 + s * 0.15f, x0, y0 + s * 0.15f, x0 - s * 0.3f, y0 + s, x0 + s * 0.6f, y0 - s * 0.15f, x0, y0 - s * 0.15f); break;
            case ORB: circ(c, x0, y0, s * 0.6f, d); ring(c, x0, y0, s, 2.5f, d); break;
            default: goodIcon(c, SHIELD, x0, y0, s * 1.1f);
        }
    }

    private void hero(Canvas c, int i) {
        if (down[i] > 0) {
            shadow(c, x[i], y[i] + 20, 32);
            critter(c, i, x[i], y[i] + 6, 25, 0, 0, DIZZY, 1.1f, 0.85f, 74);
            return;
        }
        if (safe[i] > 0.05f && dash[i] <= 0 && stateT > 1.3f && (int) (safe[i] * 18) % 2 == 0) return;
        float run = dist(0, 0, vx[i], vy[i]) > 60 ? Math.abs(sin(t * 15 + i)) * 6 : 0, sw = swing[i] > 0 ? swing[i] / 0.18f : 0;
        boolean behind = sin(aim[i]) < -0.2f;
        shadow(c, x[i], y[i] + 26, 27);
        float a0 = spin[i] > 0 ? t * 22 : aim[i] + (job[i] == KNIGHT || job[i] == ROGUE || job[i] == BERSERKER ? (sw > 0 ? 1.2f - 2.2f * (1 - sw) : 0.7f) : 0);
        if (behind) weapon(c, job[i], x[i] + cos(aim[i]) * 20, y[i] + 6 - run + sin(aim[i]) * 14, a0, sw);
        critter(c, i, x[i], y[i] - run, 26, cos(aim[i]), sin(aim[i]), a[i] || spin[i] > 0 ? ANGRY : hp[i] < max[i] * 0.3f ? SCARED : CALM, 1, 1, clamp(vx[i] * 0.05f, -12, 12));
        if (!behind) weapon(c, job[i], x[i] + cos(aim[i]) * 20, y[i] + 6 - run + sin(aim[i]) * 14, a0, sw);
        if (sw > 0 && (job[i] == KNIGHT || job[i] == ROGUE || job[i] == BERSERKER)) arc(c, x[i], y[i], reach(i) * 0.86f, aim[i] * 57.3f - 58 + (1 - sw) * 30, 90, (job[i] == BERSERKER ? 22 : 14) * sw, alpha(WHITE, 0.75f * sw));
        if (spin[i] > 0) for (int q = 0; q < 2; q++) arc(c, x[i], y[i], reach(i), t * 1260 + q * 180, 110, 15, 0xAAFF8A6A);
        for (int q = 0; q < relic[i][ORB]; q++) {
            glow(c, orbX(i, q), orbY(i, q), 26, 0xAABFE8FF);
            circ(c, orbX(i, q), orbY(i, q), 9, 0xFFE8F8FF);
        }
    }

    static void weapon(Canvas c, int job, float x0, float y0, float a0, float sw) {
        c.save();
        c.translate(x0, y0);
        c.rotate(a0 * 57.3f);
        switch (job) {
            case KNIGHT:
                line(c, 2, 0, 50, 0, 10, INK);
                line(c, 8, 0, 48, 0, 6, 0xFFE4ECF8);
                line(c, 8, -9, 8, 9, 6, GOLD);
                break;
            case ROGUE:
                line(c, 0, 0, 32, 0, 9, INK);
                line(c, 6, 0, 30, 0, 5, 0xFFD5DEEA);
                break;
            case BERSERKER: {
                line(c, -4, 0, 48, 0, 9, INK);
                line(c, -2, 0, 46, 0, 5, 0xFF9A6A3C);
                float[] p = {34, 0, 28, -23, 50, -19, 54, 0, 50, 19, 28, 23};
                opoly(c, 0xFFC4CDDE, 4, p, 6);
                break;
            }
            case ARCHER:
                arc(c, 2, 0, 23, -74, 148, 8, INK);
                arc(c, 2, 0, 23, -74, 148, 4.5f, 0xFFA8703C);
                line(c, 8, -22, 8 - sw * 8, 0, 2, WHITE);
                line(c, 8, 22, 8 - sw * 8, 0, 2, WHITE);
                break;
            case BOMBER:
                circ(c, 14, 0, 14, INK);
                circ(c, 14, 0, 11, 0xFF4A4668);
                star(c, 24, -9, 7, time * 9, GOLD);
                break;
            default:
                line(c, -8, 0, 40, 0, 9, INK);
                line(c, -6, 0, 38, 0, 5, 0xFF8A5A34);
                glow(c, 42, 0, 24 + sw * 20, alpha(C_COL[job], 0.8f));
                circ(c, 42, 0, 9, INK);
                circ(c, 42, 0, 7, C_COL[job]);
        }
        c.restore();
    }

    private void monster(Canvas c, int k) {
        float r = size[k], x0 = ex[k], y0 = ey[k], w = t * 8 + k;
        if (born[k] > 0) {
            // a circle on the floor warns before they crawl out
            float q = 1 - born[k] / 0.7f;
            ring(c, x0, y0, r * (0.4f + q), 5, alpha(0xFFFF4F5D, 0.8f));
            circ(c, x0, y0, r * q, 0x66300A20);
            return;
        }
        boolean lit = hit[k] > 0;
        int col;
        shadow(c, x0, y0 + r * 0.85f, r);
        float fx0 = cos(face[k]), fy0 = sin(face[k]);
        switch (ek[k]) {
            case SLIME: {
                float q = sin(w) * 0.12f;
                col = lit ? WHITE : biome() == 1 ? 0xFF7CD06A : 0xFF6FA8E8;
                oval(c, x0, y0 + r * 0.1f, r * (1.05f + q) + 3, r * (0.85f - q) + 3, INK);
                oval(c, x0, y0 + r * 0.1f, r * (1.05f + q), r * (0.85f - q), col);
                circ(c, x0 - r * 0.35f, y0 - r * 0.25f, r * 0.2f, 0x99FFFFFF);
                eyes(c, x0 + fx0 * r * 0.25f, y0 + fy0 * r * 0.15f, r * 0.34f, r * 0.2f, WHITE, INK);
                break;
            }
            case BONES:
                obox(c, x0 - 10, y0 - 2, x0 + 10, y0 + 21, 4, lit ? WHITE : 0xFFC8C4B4);
                for (int q = 0; q < 2; q++) line(c, x0 - 7, y0 + 5 + q * 7, x0 + 7, y0 + 5 + q * 7, 3, 0xFF5A5468);
                circ(c, x0, y0 - 11, 18, INK);
                circ(c, x0, y0 - 11, 15, lit ? WHITE : 0xFFF0ECDC);
                eyes(c, x0 + fx0 * 5, y0 - 12 + fy0 * 3, 6, 4.6f, 0xFF2A2036, 0xFFFF5F5F);
                line(c, x0 - 5, y0 - 1, x0 + 5, y0 - 1, 2.5f, 0xFF5A5468);
                break;
            case BAT: {
                float f = sin(t * 24 + k) * 15;
                y0 -= 22;
                for (int e = -1; e <= 1; e += 2) {
                    float[] p = {x0 + e * 6, y0 - 4, x0 + e * 28, y0 - 14 - f, x0 + e * 40, y0 - f * 0.4f, x0 + e * 24, y0 + 4, x0 + e * 8, y0 + 8};
                    opoly(c, lit ? WHITE : 0xFF6A4A8A, 4, p, 5);
                }
                circ(c, x0, y0, r + 2.5f, INK);
                circ(c, x0, y0, r, lit ? WHITE : 0xFF7F5AA8);
                eyes(c, x0 + fx0 * 4, y0 + fy0 * 3, 6, 4, 0xFFFFE27A, INK);
                break;
            }
            case SHROOM: {
                float q = act[k] < 0.5f ? 1.16f : 1 + sin(w * 0.4f) * 0.04f;
                obox(c, x0 - 14, y0 - 4, x0 + 14, y0 + 24, 9, 0xFFF4EAD4);
                oval(c, x0, y0 - 10, r * 1.25f * q + 3, r * 0.85f * q + 3, INK);
                oval(c, x0, y0 - 10, r * 1.25f * q, r * 0.85f * q, lit ? WHITE : 0xFFD8508A);
                for (int e = -1; e <= 1; e++) circ(c, x0 + e * 15, y0 - 14 - (e == 0 ? 7 : 0), 5, 0xFFFFE4F0);
                eyes(c, x0, y0 + 8, 6, 4, WHITE, INK);
                break;
            }
            case GUARD:
                obox(c, x0 - r * 0.8f, y0 - r * 0.7f, x0 + r * 0.8f, y0 + r * 0.9f, 10, lit ? WHITE : 0xFF6E7894);
                obox(c, x0 - r * 0.62f, y0 - r * 1.15f, x0 + r * 0.62f, y0 - r * 0.2f, 9, lit ? WHITE : 0xFF8A93B4);
                rect(c, x0 - r * 0.42f, y0 - r * 0.78f, x0 + r * 0.42f, y0 - r * 0.55f, 0xFF1A1428);
                eyes(c, x0 + fx0 * 5, y0 - r * 0.67f, 6, 2.8f, 0xFFFF5F5F, 0xFFFFD0A0);
                c.save();
                c.translate(x0 + fx0 * 24, y0 + 3 + fy0 * 20);
                c.rotate(face[k] * 57.3f);
                obox(c, -6, -23, 7, 23, 6, 0xFFC98A3A);
                circ(c, 1, 0, 6, GOLD);
                c.restore();
                break;
            case GHOST: {
                float[] p = {x0 - r, y0 + 20, x0 - r, y0 - 8, x0 - r * 0.5f, y0 - 25, x0 + r * 0.5f, y0 - 25, x0 + r, y0 - 8, x0 + r, y0 + 20, x0 + r * 0.45f, y0 + 11 + sin(w) * 5, x0, y0 + 21, x0 - r * 0.45f, y0 + 11 - sin(w) * 5};
                gpoly(c, lit ? WHITE : 0xDDE8F0FF, 0x779FB4F0, p, 9);
                eyes(c, x0 + fx0 * 5, y0 - 7 + fy0 * 4, 8, 5, 0xFF2A2450, 0xFF7FE8FF);
                break;
            }
            case IMP:
                for (int e = -1; e <= 1; e += 2) line(c, x0 + e * 10, y0 - 15, x0 + e * 18, y0 - 29, 7, 0xFF4A1A1E);
                circ(c, x0, y0, r + 2.5f, INK);
                circ(c, x0, y0, r, lit ? WHITE : 0xFFE8503A);
                eyes(c, x0 + fx0 * 5, y0 - 3 + fy0 * 4, 8, 5, 0xFFFFE27A, INK);
                line(c, x0 - 6, y0 + 9, x0 + 6, y0 + 9, 3, INK);
                break;
            case BEETLE:
                for (int e = -1; e <= 1; e += 2) for (int q = -1; q <= 1; q++) line(c, x0 + e * 12, y0 + q * 9, x0 + e * 27, y0 + q * 12 + sin(w * 2 + q) * 4, 4, INK);
                circ(c, x0, y0, r + 2.5f, INK);
                circ(c, x0, y0, r, lit || (int) (t * 7 + k) % 4 == 0 ? 0xFFFFB02E : 0xFFB03A2E);
                line(c, x0, y0 - r, x0, y0 + r, 3, INK);
                eyes(c, x0 + fx0 * 9, y0 + fy0 * 9, 6, 3.6f, 0xFFFFE27A, INK);
                break;
            case TOTEM:
                for (int q = 0; q < 3; q++) obox(c, x0 - 20 + q * 2, y0 + 8 - q * 24, x0 + 20 - q * 2, y0 + 32 - q * 24, 5, lit ? WHITE : q % 2 == 0 ? 0xFF9A6A3C : 0xFF7A8A4A);
                eyes(c, x0, y0 - 28, 8, 5, 0xFF7CF29A, INK);
                glow(c, x0, y0 - 28, 40, alpha(0xFF7CF29A, act[k] < 1 ? 0.9f : 0.3f));
                break;
            default: guardian(c, k, x0, y0, lit && (int) (t * 22) % 5 == 0);
        }
        if (ice[k] > 0) {
            circ(c, x0, y0, r * 1.15f, 0x887FD8FF);
            for (int q = 0; q < 4; q++) line(c, x0 + cos(q * 1.57f) * r * 0.5f, y0 + sin(q * 1.57f) * r * 0.5f, x0 + cos(q * 1.57f) * r * 1.2f, y0 + sin(q * 1.57f) * r * 1.2f, 4, 0xCCFFFFFF);
        }
    }

    private static void eyes(Canvas c, float x0, float y0, float gap, float r, int white, int pupil) {
        for (int e = -1; e <= 1; e += 2) {
            circ(c, x0 + e * gap, y0, r, white);
            circ(c, x0 + e * gap, y0, r * 0.5f, pupil);
        }
    }

    private void guardian(Canvas c, int k, float x0, float y0, boolean lit) {
        if (chargeT >= 0 && chargeT < 0.75f) line(c, x0, y0, x0 + cos(chargeA) * 640, y0 + sin(chargeA) * 640, 130, alpha(0xFFFF3A3A, 0.14f + 0.2f * chargeT));
        float b0 = sin(t * 3) * 3, r = size[k];
        int angry = ehp[k] < emax[k] * 0.45f ? 0xFFFF3A3A : 0xFFFFE27A;
        float lx = cos(face[k]) * 9, ly = sin(face[k]) * 6;
        if (biome() == 0) {
            // a crowned skull with ribs and hands
            for (int e = -1; e <= 1; e += 2) {
                float hx = x0 + e * (r * 1.3f + sin(t * 2.4f + e) * 9), hy = y0 + 30 + cos(t * 2 + e) * 14;
                line(c, x0 + e * 50, y0 + 20, hx, hy, 15, INK);
                line(c, x0 + e * 50, y0 + 20, hx, hy, 9, 0xFFD8D4C4);
                for (int q = -1; q <= 1; q++) line(c, hx, hy, hx + e * 9 + q * 11, hy + 24, 8, 0xFFE8E4D4);
            }
            obox(c, x0 - 42, y0 + 18, x0 + 42, y0 + 80, 14, 0xFF5A3A78);
            circ(c, x0, y0 - 6 + b0, r * 0.86f + 5, INK);
            circ(c, x0, y0 - 6 + b0, r * 0.86f, lit ? 0xFFFFFFFF : 0xFFEDE8D8);
            obox(c, x0 - 30, y0 + 36 + b0, x0 + 30, y0 + 62 + b0, 7, 0xFFEDE8D8);
            for (int q = -1; q <= 1; q++) line(c, x0 + q * 15, y0 + 38 + b0, x0 + q * 15, y0 + 60 + b0, 4, INK);
            float[] p = {x0 - 46, y0 - 58 + b0, x0 - 56, y0 - 104 + b0, x0 - 24, y0 - 80 + b0, x0, y0 - 116 + b0, x0 + 24, y0 - 80 + b0, x0 + 56, y0 - 104 + b0, x0 + 46, y0 - 58 + b0};
            opoly(c, GOLD, 7, p, 7);
            for (int e = -1; e <= 1; e += 2) {
                circ(c, x0 + e * 27 + lx * 0.4f, y0 - 8 + b0, 19, 0xFF1C1428);
                glow(c, x0 + e * 27 + lx, y0 - 8 + ly + b0, 24, alpha(angry, 0.9f));
                circ(c, x0 + e * 27 + lx, y0 - 8 + ly + b0, 8, angry);
            }
            poly(c, 0xFF1C1428, x0 - 7, y0 + 24 + b0, x0, y0 + 10 + b0, x0 + 7, y0 + 24 + b0);
        } else if (biome() == 1) {
            for (int q = 0; q < 6; q++) {
                float a0 = q * 1.047f + sin(t + q) * 0.2f;
                line(c, x0, y0 + 30, x0 + cos(a0) * r * 1.4f, y0 + 40 + sin(a0) * r * 0.7f, 21, INK);
                line(c, x0, y0 + 30, x0 + cos(a0) * r * 1.4f, y0 + 40 + sin(a0) * r * 0.7f, 14, 0xFFBFA88A);
            }
            obox(c, x0 - 46, y0 - 6, x0 + 46, y0 + 64, 26, 0xFFF0E4CC);
            oval(c, x0, y0 - 24 + b0, r * 1.45f + 5, r * 0.8f + 5, INK);
            oval(c, x0, y0 - 24 + b0, r * 1.45f, r * 0.8f, lit ? WHITE : 0xFF8A4AB8);
            lit(c, x0, y0 - 24 + b0, r * 1.45f, r * 0.8f);
            for (int q = 0; q < 6; q++) {
                float qx = x0 + (q - 2.5f) * 34, qy = y0 - 34 - (q % 2) * 26 + b0;
                circ(c, qx, qy, 12, 0xFF5FF0C0);
                glow(c, qx, qy, 26, 0x885FF0C0);
            }
            eyes(c, x0 + lx, y0 + 22 + ly * 0.5f, 19, 11, angry, INK);
            arc(c, x0, y0 + 42, 14, 200, 140, 6, INK);
        } else {
            for (int e = -1; e <= 1; e += 2) {
                float hx = x0 + e * (r * 1.35f), hy = y0 + 26 + sin(t * 2.6f + e * 1.5f) * 16;
                line(c, x0 + e * 44, y0 - 14, hx, hy, 34, INK);
                line(c, x0 + e * 44, y0 - 14, hx, hy, 25, 0xFF5A5468);
                obox(c, hx - 26, hy - 20, hx + 26, hy + 26, 9, lit ? WHITE : 0xFF7A7490);
            }
            obox(c, x0 - 62, y0 - 58 + b0, x0 + 62, y0 + 66 + b0, 18, lit ? WHITE : 0xFF6A6480);
            obox(c, x0 - 32, y0 - 6 + b0, x0 + 32, y0 + 46 + b0, 9, 0xFF2A1A1E);
            glow(c, x0, y0 + 20 + b0, 60, alpha(0xFFFF7A1E, 0.8f + 0.2f * sin(t * 7)));
            for (int q = 0; q < 3; q++) box(c, x0 - 24, y0 + 2 + q * 14 + b0, x0 + 24, y0 + 9 + q * 14 + b0, 3, q % 2 == 0 ? 0xFFFFB02E : 0xFFFF7A1E);
            obox(c, x0 - 40, y0 - 96 + b0, x0 + 40, y0 - 44 + b0, 12, lit ? WHITE : 0xFF8A84A2);
            eyes(c, x0 + lx, y0 - 72 + ly * 0.6f + b0, 17, 10, angry, 0xFF7A1A0A);
        }
    }

    private void missile(Canvas c, int k) {
        float a0 = ang(bvx[k], bvy[k]), ca = cos(a0), sa = sin(a0), x0 = bx[k], y0 = by[k];
        switch (bk[k]) {
            case 0:
                line(c, x0 - ca * 22, y0 - sa * 22, x0 + ca * 8, y0 + sa * 8, 7, INK);
                line(c, x0 - ca * 20, y0 - sa * 20, x0 + ca * 6, y0 + sa * 6, 3.5f, 0xFFF0E0B0);
                break;
            case 1:
                glow(c, x0, y0, 34, 0xCCFF8A2E);
                circ(c, x0 - ca * 9, y0 - sa * 9, 8, 0xAAFF6A1E);
                circ(c, x0, y0, 11, 0xFFFFC04A);
                circ(c, x0, y0, 6, WHITE);
                break;
            case 2:
                glow(c, x0, y0, 30, 0xBBFFE27A);
                star(c, x0, y0, 12, t * 9, 0xFFFFF6C0);
                break;
            case 3:
                circ(c, x0, y0, 8, INK);
                circ(c, x0, y0, 6, 0xFFFFD23F);
                line(c, x0 - sa * 4, y0 + ca * 4, x0 + sa * 4, y0 - ca * 4, 3, INK);
                for (int e = -1; e <= 1; e += 2) circ(c, x0 - sa * 8 * e, y0 + ca * 8 * e - 3, 4.5f, 0xAAFFFFFF);
                break;
            case 4:
            case 8: {
                float big = bk[k] == 8 ? 1.9f : 1, h0 = Math.abs(sin(bl[k] * 4)) * 26;
                shadow(c, x0, y0 + 14, 12 * big);
                circ(c, x0, y0 - h0, 14 * big, INK);
                circ(c, x0, y0 - h0, 11 * big, (int) (bl[k] * 16) % 2 == 0 ? 0xFFFF6B4A : 0xFF4A4668);
                star(c, x0 + 8 * big, y0 - h0 - 12 * big, 8, t * 12, GOLD);
                break;
            }
            case 5:
                c.save();
                c.rotate(t * 700, x0, y0);
                line(c, x0 - 9, y0, x0 + 9, y0, 9, INK);
                line(c, x0 - 9, y0, x0 + 9, y0, 5.5f, 0xFFF4F0E0);
                c.restore();
                break;
            case 6:
                glow(c, x0, y0, 24, 0xAAD86AF0);
                circ(c, x0, y0, 8, 0xFFE8A8FF);
                break;
            default:
                glow(c, x0, y0, 30, 0xCCFF5A1E);
                circ(c, x0, y0, 10, 0xFFFF7A2E);
                circ(c, x0, y0, 5, 0xFFFFE27A);
        }
    }

    private void bars(Canvas c, int i) {
        if (down[i] > 0) {
            ring(c, x[i], y[i], 44, 8, 0x88200A18);
            arc(c, x[i], y[i], 44, -90, 360 * help[i], 8, 0xFF7CF29A);
            otext(c, "HELP!", x[i], y[i] - 62, 22, (int) (t * 4) % 2 == 0 ? 0xFFFF6B6B : WHITE);
            return;
        }
        float w = 25, k = hp[i] / max[i];
        box(c, x[i] - w - 2, y[i] - 56, x[i] + w + 2, y[i] - 47, 4, 0xCC140A20);
        box(c, x[i] - w, y[i] - 54, x[i] - w + w * 2 * clamp(k, 0.03f, 1), y[i] - 49, 2.5f, k < 0.3f ? 0xFFFF4F4F : COL[i]);
    }

    private void signs(Canvas c) {
        float mid = views > 1 ? H / 2 : 28;
        String s0 = Tr.f("FLOOR #", floor) + "  \u2022  " + (inFloor + (state == 0 ? 1 : 0)) + "/6";
        otext(c, s0, W / 2 - (views > 1 ? 210 : 190), mid, 21, 0xFFD8D0FF);
        circ(c, W / 2 + 150, mid, 11, INK);
        circ(c, W / 2 + 150, mid, 9, GOLD);
        otext(c, String.valueOf(gold), W / 2 + 192, mid, 24, GOLD);
        for (int k = 0; k < E; k++) if (on[k] && ek[k] == CHIEF) {
            float y0 = views > 1 ? H / 2 + 34 : 66;
            obox(c, W / 2 - 280, y0 - 10, W / 2 + 280, y0 + 10, 8, 0xFF2A1430);
            gbox(c, W / 2 - 277, y0 - 7, W / 2 - 277 + 554 * Math.max(0.02f, ehp[k] / emax[k]), y0 + 7, 6, 0xFFFF7A8A, 0xFFB81E4A);
            text(c, BOSS_NAME[biome()], W / 2, y0, 14, WHITE);
        }
        if (banner > 0 && room == BOSS_ROOM && state == 0) banner(c, BOSS_NAME[biome()], H / 2 - 90, 62, 0xFFFF6B5A);
        else if (banner > 0) banner(c, FLOOR_NAME[biome()], H / 2 - 90, 70, WHITE);
        if (state == 1 && stateT > 1.2f && stateT < 5 && rooms < 3) otext(c, "CHOOSE A DOOR", W / 2, 170, 34, GOLD);
        if (gone >= 0) otext(c, "THE DARK KEEPS YOU", W / 2, H / 2, fit("THE DARK KEEPS YOU", 72, W - 100), 0xFFFF6B6B);
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        if (!human[i]) return;
        float g = grip(v), x0 = w * 0.3f, y0 = h - 22 * g;
        text(c, HERO[job[i]], x0 + 50 * g, y0, 19 * g, C_COL[job[i]]);
        int q = 0;
        for (int r = 0; r < R; r++) if (relic[i][r] > 0) {
            float ux = x0 + (118 + q % 11 * 25) * g, uy = y0 - q / 11 * 25 * g;
            circ(c, ux, uy, 11.5f * g, 0xAA140A24);
            circ(c, ux, uy, 9.5f * g, RELIC_COL[r]);
            relicIcon(c, r, ux, uy, 5.5f * g);
            if (relic[i][r] > 1) otext(c, String.valueOf(relic[i][r]), ux + 7 * g, uy + 7 * g, 11 * g, WHITE);
            q++;
        }
        if (t < 8) text(c, Tr.f("SPECIAL: #", Tr.t(ART[job[i]])), w - 180 * g, h - 196 * g, 17 * g, C_COL[job[i]]);
    }

    @Override
    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) {
            line(c, x0 - s * 0.8f, y0 + s * 0.8f, x0 + s * 0.8f, y0 - s * 0.8f, s * 0.3f, col);
            line(c, x0 - s * 0.7f, y0 + s * 0.05f, x0 - s * 0.05f, y0 + s * 0.7f, s * 0.24f, col);
        } else star(c, x0, y0, s * 0.95f, t * 0.6f, col);
    }

    @Override
    public int result() {
        return floor;
    }

    @Override
    public String summary() {
        int k = 0;
        for (int i = 0; i < n; i++) k += kills[i];
        return Tr.f("FLOOR #, # ROOMS, # MONSTERS", floor, rooms, k);
    }

    @Override
    public String scoreText(int i) {
        return String.valueOf(kills[i]);
    }

    @Override
    public int poster() {
        return 30;
    }

    @Override
    public boolean posing() {
        for (int k = 0; k < E; k++) if (on[k] && ek[k] == CHIEF && state == 0 && stateT > 7) {
            int near = 0;
            for (int q = 0; q < B; q++) if (bl[q] > 0) near++;
            return near > 9;
        }
        return false;
    }
}
