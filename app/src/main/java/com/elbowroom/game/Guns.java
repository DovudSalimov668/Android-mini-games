package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

/** Weapons shared by the shooting games. */
public final class Guns {
    private Guns() {}

    public static final int PISTOL = 0, SMG = 1, SHOTGUN = 2, RIFLE = 3, MINIGUN = 4, ROCKET = 5, LASER = 6, FLAMER = 7, COUNT = 8;
    public static final String[] NAME = {"PISTOL", "SMG", "SHOTGUN", "RIFLE", "MINIGUN", "ROCKETS", "LASER", "FLAMETHROWER"};
    /** Damage of one bullet, seconds between shots, spread, bullets per shot, speed, range, ammunition, rarity 0..3. */
    public static final float[] DMG = {13, 9, 10, 38, 10, 80, 30, 5}, RATE = {0.26f, 0.085f, 0.7f, 0.46f, 0.055f, 1f, 0.42f, 0.05f}, SPREAD = {0.04f, 0.1f, 0.2f, 0.01f, 0.13f, 0.02f, 0, 0.2f},
            SPEED = {900, 900, 850, 1500, 950, 620, 2400, 460}, RANGE = {620, 540, 370, 1150, 620, 900, 1000, 270};
    public static final int[] PELLETS = {1, 1, 7, 1, 1, 1, 1, 1}, AMMO = {0, 110, 26, 32, 200, 12, 42, 260}, RARE = {0, 0, 1, 1, 2, 3, 2, 2};
    public static final int[] TINT = {0xFFD5DEEA, 0xFF7FD0FF, 0xFFFFA24F, 0xFF8CFF9A, 0xFFFFD23F, 0xFFFF5F5F, 0xFFFF7BF0, 0xFFFF7A2E};
    private static final int[] SOUND = {Sfx.SHOT, Sfx.SHOT, Sfx.SHOTGUN, Sfx.SHOT, Sfx.SHOT, Sfx.ROCKET, Sfx.LASER, Sfx.WHOOSH};
    private static final float[] PITCH = {1.15f, 1.3f, 1, 0.8f, 1.45f, 1, 1, 0.7f};

    public static void sound(int gun, float vol) {
        Sfx.play(SOUND[gun], vol, PITCH[gun] * (0.95f + (float) Math.random() * 0.1f));
    }

    /** A gun lying at (x, y), pointing along angle a; s is half its length. */
    public static void draw(Canvas c, int gun, float x, float y, float a, float s) {
        c.save();
        c.translate(x, y);
        c.rotate(a * 57.29578f);
        if (Math.abs(MiniGame.adiff(a, 0)) > 1.571f) c.scale(1, -1);
        int t = TINT[gun], d = 0xFF353048;
        switch (gun) {
            case PISTOL:
                obox(c, -s * 0.3f, -s * 0.1f, 0, s * 0.42f, 2, 0xFF6A4A34);
                obox(c, -s * 0.4f, -s * 0.24f, s * 0.6f, s * 0.08f, 2, 0xFF8A93AE);
                break;
            case SMG:
                obox(c, -s * 0.2f, 0, s * 0.02f, s * 0.6f, 2, d);
                obox(c, -s * 0.7f, -s * 0.22f, s * 0.6f, s * 0.12f, 3, 0xFF4A5470);
                obox(c, s * 0.55f, -s * 0.13f, s * 0.95f, s * 0.03f, 1, d);
                rect(c, -s * 0.4f, -s * 0.12f, s * 0.3f, -s * 0.04f, t);
                break;
            case SHOTGUN:
                obox(c, -s, -s * 0.1f, -s * 0.35f, s * 0.24f, 3, 0xFF8A5A34);
                obox(c, -s * 0.4f, -s * 0.2f, s, -s * 0.02f, 2, 0xFF6E7894);
                obox(c, 0, 0, s * 0.55f, s * 0.18f, 3, 0xFFA86C3C);
                break;
            case RIFLE:
                obox(c, -s, -s * 0.12f, -s * 0.3f, s * 0.2f, 3, 0xFF4F7A52);
                obox(c, -s * 0.4f, -s * 0.18f, s * 0.5f, s * 0.1f, 2, 0xFF5E8A60);
                obox(c, s * 0.5f, -s * 0.12f, s * 1.15f, 0, 1, d);
                obox(c, -s * 0.25f, -s * 0.42f, s * 0.2f, -s * 0.24f, 3, d);
                break;
            case MINIGUN:
                obox(c, -s * 0.7f, -s * 0.3f, s * 0.1f, s * 0.3f, 6, 0xFF6E7894);
                for (int k = -1; k <= 1; k++) obox(c, s * 0.1f, k * s * 0.17f - s * 0.07f, s, k * s * 0.17f + s * 0.07f, 1, 0xFFB9C3D6);
                obox(c, s * 0.75f, -s * 0.3f, s * 0.87f, s * 0.3f, 2, t);
                break;
            case ROCKET:
                obox(c, -s, -s * 0.24f, s * 0.8f, s * 0.2f, 5, 0xFF5E7A4A);
                poly(c, t, s * 0.8f, -s * 0.2f, s * 1.2f, 0, s * 0.8f, s * 0.18f);
                obox(c, -s * 0.1f, s * 0.15f, s * 0.12f, s * 0.5f, 2, d);
                break;
            case LASER:
                obox(c, -s * 0.8f, -s * 0.22f, s * 0.4f, s * 0.2f, 6, WHITE);
                rect(c, -s * 0.5f, -s * 0.06f, s * 0.3f, s * 0.04f, t);
                obox(c, s * 0.4f, -s * 0.12f, s * 0.9f, s * 0.1f, 3, t);
                break;
            default:
                obox(c, -s * 0.8f, -s * 0.05f, -s * 0.2f, s * 0.45f, 8, 0xFFD8304A);
                obox(c, -s * 0.5f, -s * 0.22f, s * 0.7f, s * 0.02f, 3, 0xFF8A93AE);
                obox(c, s * 0.65f, -s * 0.28f, s * 0.95f, s * 0.08f, 3, d);
        }
        c.restore();
    }

    /** A picture of the gun on a glowing disc, for things to pick up. */
    public static void drop(Canvas c, int gun, float x, float y, float s) {
        int rare = RARE[gun], col = rare == 0 ? 0xFFB9C3D6 : rare == 1 ? 0xFF5FD98A : rare == 2 ? 0xFFB07BFF : 0xFFFFB02E;
        float z = MiniGame.sin(time * 4 + x) * 3;
        shadow(c, x, y + s * 0.7f, s * 0.9f);
        glow(c, x, y + z, s * 1.9f, alpha(col, 0.7f));
        ring(c, x, y + z, s * 1.02f, 3, col);
        draw(c, gun, x, y + z, -0.35f, s * 0.8f);
    }
}
