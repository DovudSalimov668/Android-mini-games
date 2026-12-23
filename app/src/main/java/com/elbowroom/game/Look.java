package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.Random;

/**
 * What a character looks like. The body and the things it wears are painted once, in detail, into
 * two small pictures (behind and in front of the face); only the face is drawn live.
 */
public final class Look {
    public static final int[] PAINT = {0xFFFF5A5F, 0xFF2F9BFF, 0xFF3CC46A, 0xFFFFC22E, 0xFFA66BFF, 0xFFFF7FBF, 0xFFFF9440, 0xFF1FC7B9, 0xFFEFF2FA, 0xFF5B5D7A,
            0xFFB5784A, 0xFFB4E033, 0xFF4B6BFF, 0xFFE0489C};
    public static final int EARS = 8, EYES = 7, SKINS = 9, HATS = 22, EXTRAS = 13;
    public static final String[] HAT_NAME = {"NO HAT", "CROWN", "TOP HAT", "PARTY HAT", "PROPELLER", "CHEF", "VIKING", "COWBOY", "FLOWER", "USHANKA", "SANTA", "TUBETEIKA",
            "PIRATE", "WIZARD", "SOMBRERO", "GRADUATE", "HALO", "HARD HAT", "ICE CREAM", "PINEAPPLE", "SPACE HELMET", "SAMURAI"};
    public static final String[] EXTRA_NAME = {"NOTHING", "GLASSES", "SHADES", "BOW TIE", "SCARF", "MOUSTACHE", "MONOCLE", "EYE PATCH", "CAPE", "HEADPHONES", "MASK", "BEARD", "MEDAL"};
    public static final String[] EARS_NAME = {"IMP", "ALIEN", "FROG", "CHICK", "CAT", "BEAR", "BUNNY", "DINO"};
    public static final String[] EYES_NAME = {"ROUND", "BIG", "SLEEPY", "SPARKLY", "BUTTONS", "CYCLOPS", "FIERCE"};
    public static final String[] SKIN_NAME = {"PLAIN", "BELLY", "SPOTS", "STRIPES", "STAR", "HEART", "FRECKLES", "TWO-TONE", "BANDIT"};

    public int color, ears, eyes, skin, hat, extra;

    /** Looks of the four players. */
    public static final Look[] of = {new Look(0, 0, 0, 1, 6, 0), new Look(1, 1, 0, 1, 4, 0), new Look(2, 2, 0, 1, 1, 0), new Look(3, 3, 0, 1, 5, 0)};

    public Look(int color, int ears, int eyes, int skin, int hat, int extra) {
        this.color = color;
        this.ears = ears;
        this.eyes = eyes;
        this.skin = skin;
        this.hat = hat;
        this.extra = extra;
    }

    public Look copy() {
        return new Look(color, ears, eyes, skin, hat, extra);
    }

    public int pack() {
        return color | ears << 4 | eyes << 8 | skin << 12 | hat << 16 | extra << 21;
    }

    public static Look unpack(int v) {
        return new Look((v & 15) % PAINT.length, (v >> 4 & 15) % EARS, (v >> 8 & 15) % EYES, (v >> 12 & 15) % SKINS, (v >> 16 & 31) % HATS, (v >> 21 & 15) % EXTRAS);
    }

    public static Look random(Random r, int hats, int extras) {
        return new Look(r.nextInt(PAINT.length), r.nextInt(EARS), r.nextInt(EYES), r.nextInt(SKINS), r.nextInt(hats), r.nextInt(3) == 0 ? 0 : r.nextInt(extras));
    }

    /** Makes player i's colour follow the look, everywhere in the game. */
    public static void apply(int i) {
        int c = PAINT[of[i].color];
        COL[i] = c;
        DARK[i] = shade(c, 0.3f);
        LIGHT[i] = light(c, 0.62f);
    }

    // ---------------------------------------------------------------- drawing

    private static final int SPRITES = 14, BW = 236, BH = 262;
    /** Radius of the body inside a sprite, and the position of its centre. */
    private static final float BR = 66, BX = BW / 2f, BY = 162;
    private static final int[] key = new int[SPRITES];
    private static final Bitmap[] back = new Bitmap[SPRITES], front = new Bitmap[SPRITES];
    private static final long[] used = new long[SPRITES];
    private static long clock;
    private static final Paint IMG = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final RectF R = new RectF();

    private static int sprite(Look k) {
        int id = k.pack() + 1, old = 0;
        for (int i = 0; i < SPRITES; i++) {
            if (key[i] == id) {
                used[i] = ++clock;
                return i;
            }
            if (used[i] < used[old]) old = i;
        }
        if (back[old] == null) {
            back[old] = Bitmap.createBitmap(BW, BH, Bitmap.Config.ARGB_8888);
            front[old] = Bitmap.createBitmap(BW, BH, Bitmap.Config.ARGB_8888);
        }
        key[old] = id;
        used[old] = ++clock;
        float keep = res, time0 = time;
        res = BR / 50;
        for (int layer = 0; layer < 2; layer++) {
            Bitmap b = layer == 0 ? back[old] : front[old];
            b.eraseColor(0);
            Canvas c = new Canvas(b);
            c.translate(BX, BY);
            c.scale(BR / 50, BR / 50);
            if (layer == 0) k.body(c);
            else k.outfit(c);
        }
        res = keep;
        time = time0;
        return old;
    }

    public static void draw(Canvas c, Look k, float x, float y, float r, float lx, float ly, int mood) {
        int i = sprite(k);
        float s = r / BR;
        R.set(x - BX * s, y - BY * s, x + (BW - BX) * s, y + (BH - BY) * s);
        c.drawBitmap(back[i], null, R, IMG);
        k.face(c, x, y, r, lx, ly, mood);
        R.set(x - BX * s, y - BY * s, x + (BW - BX) * s, y + (BH - BY) * s);
        c.drawBitmap(front[i], null, R, IMG);
        if (k.hat == 4) {
            float w = (float) Math.cos(time * 16) * r * 0.62f, py = y - r * 1.52f;
            line(c, x - w, py, x + w, py, r * 0.2f, INK);
            line(c, x - w, py, x + w, py, r * 0.12f, 0xFF4FB4FF);
        }
    }

    /** Everything behind the face, for a body of radius 50 around the origin. */
    private void body(Canvas c) {
        int col = PAINT[color], dk = shade(col, 0.34f), eg = edge(col), lt = light(col, 0.6f);
        float r = 50;
        if (extra == 8) {
            float[] p = {-r * 0.7f, -r * 0.5f, r * 0.7f, -r * 0.5f, r * 1.32f, r * 1.02f, r * 0.5f, r * 0.9f, 0, r * 1.06f, -r * 0.5f, r * 0.9f, -r * 1.32f, r * 1.02f};
            opoly(c, 0xFFD8344F, 8, p, 7);
            gpoly(c, 0xFFFF5D78, 0xFF9C1F3C, p, 7);
        }
        switch (ears) {
            case 0:
                for (int s = -1; s <= 1; s += 2) {
                    float[] p = {s * r * 0.22f, -r * 0.72f, s * r * 0.62f, -r * 1.12f, s * r * 1.0f, -r * 1.5f, s * r * 1.03f, -r * 0.9f, s * r * 0.92f, -r * 0.3f};
                    opoly(c, dk, 8, p, 5);
                    gpoly(c, light(dk, 0.25f), shade(dk, 0.3f), p, 5);
                }
                break;
            case 1:
                for (int s = -1; s <= 1; s += 2) {
                    line(c, s * r * 0.34f, -r * 0.8f, s * r * 0.62f, -r * 1.38f, 8, eg);
                    line(c, s * r * 0.34f, -r * 0.8f, s * r * 0.62f, -r * 1.38f, 3, dk);
                    dot(c, s * r * 0.63f, -r * 1.42f, r * 0.19f, lt);
                }
                break;
            case 2:
                for (int s = -1; s <= 1; s += 2) dot(c, s * r * 0.5f, -r * 0.68f, r * 0.42f, col);
                break;
            case 3:
                for (int s = -1; s <= 1; s++) line(c, 0, -r * 0.85f, s * r * 0.34f, -r * (s == 0 ? 1.5f : 1.3f), 13, eg);
                for (int s = -1; s <= 1; s++) line(c, 0, -r * 0.85f, s * r * 0.34f, -r * (s == 0 ? 1.5f : 1.3f), 7, light(col, 0.3f));
                break;
            case 4:
                for (int s = -1; s <= 1; s += 2) {
                    float[] p = {s * r * 0.12f, -r * 0.86f, s * r * 0.78f, -r * 1.4f, s * r * 0.95f, -r * 0.34f};
                    opoly(c, col, 8, p, 3);
                    gpoly(c, light(col, 0.2f), shade(col, 0.15f), p, 3);
                    poly(c, 0xFFFFA9B8, s * r * 0.36f, -r * 0.86f, s * r * 0.72f, -r * 1.17f, s * r * 0.8f, -r * 0.6f);
                }
                break;
            case 5:
                for (int s = -1; s <= 1; s += 2) {
                    dot(c, s * r * 0.7f, -r * 0.76f, r * 0.34f, col);
                    circ(c, s * r * 0.7f, -r * 0.74f, r * 0.19f, lt);
                }
                break;
            case 6:
                for (int s = -1; s <= 1; s += 2) {
                    c.save();
                    c.rotate(s * 14, s * r * 0.36f, -r * 0.7f);
                    oval(c, s * r * 0.36f, -r * 1.3f, r * 0.25f, r * 0.68f, eg);
                    oval(c, s * r * 0.36f, -r * 1.3f, r * 0.19f, r * 0.62f, col);
                    oval(c, s * r * 0.36f, -r * 1.26f, r * 0.1f, r * 0.46f, 0xFFFFA9B8);
                    lit(c, s * r * 0.36f, -r * 1.3f, r * 0.19f, r * 0.62f);
                    c.restore();
                }
                break;
            default:
                for (int s = -2; s <= 2; s++) {
                    float a = -1.571f + s * 0.52f, cs = (float) Math.cos(a), sn = (float) Math.sin(a), h = r * (1.42f - Math.abs(s) * 0.09f);
                    float[] p = {cs * r * 0.8f - sn * r * 0.23f, sn * r * 0.8f + cs * r * 0.23f, cs * h, sn * h, cs * r * 0.8f + sn * r * 0.23f, sn * r * 0.8f - cs * r * 0.23f};
                    opoly(c, dk, 8, p, 3);
                    gpoly(c, light(dk, 0.35f), dk, p, 3);
                }
        }
        // feet and hands
        for (int s = -1; s <= 1; s += 2) {
            oval(c, s * r * 0.44f, r * 0.95f, r * 0.33f, r * 0.2f, eg);
            oval(c, s * r * 0.44f, r * 0.94f, r * 0.27f, r * 0.14f, dk);
            oval(c, s * r * 0.4f, r * 0.9f, r * 0.13f, r * 0.05f, 0x55FFFFFF);
        }
        circ(c, 0, 0, r, eg);
        circ(c, 0, 0, r - 4.5f, col);
        float q = r - 5;
        switch (skin) {
            case 1:
                oval(c, 0, r * 0.4f, r * 0.55f, r * 0.42f, lt);
                break;
            case 2:
                float[] sp = {-0.55f, -0.48f, 0.15f, 0.62f, -0.2f, 0.12f, 0.1f, -0.68f, 0.13f, -0.62f, 0.38f, 0.15f, 0.42f, 0.62f, 0.13f, 0.02f, 0.72f, 0.12f, -0.18f, 0.55f, 0.08f};
                for (int k = 0; k < sp.length; k += 3) circ(c, sp[k] * r, sp[k + 1] * r, sp[k + 2] * r, dk);
                break;
            case 3:
                for (float yy = -0.72f; yy < 0.9f; yy += 0.36f) {
                    float w = (float) Math.sqrt(Math.max(0, 1 - yy * yy)) * q - 4;
                    line(c, -w, yy * r, -w * 0.45f, yy * r + 3, 7, dk);
                    line(c, w, yy * r, w * 0.45f, yy * r + 3, 7, dk);
                }
                break;
            case 4:
                star(c, 0, r * 0.5f, r * 0.3f, 0, GOLD);
                break;
            case 5:
                heart(c, 0, r * 0.5f, r * 0.24f, 0xFFFF4F6D);
                break;
            case 6:
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) circ(c, s * r * (0.5f + (k % 2) * 0.17f), r * (0.12f + k * 0.11f), 2.6f, dk);
                break;
            case 7:
                pie(c, 0, 0, q + 0.5f, 0, 180, lt);
                break;
            case 8:
                oval(c, 0, -r * 0.16f, r * 0.82f, r * 0.27f, dk);
                break;
            default:
        }
        lit(c, 0, 0, r - 4.5f, r - 4.5f);
        for (int s = -1; s <= 1; s += 2) {
            oval(c, s * r * 0.6f, r * 0.16f, r * 0.13f, r * 0.085f, 0x70FF6B8A);
            dot(c, s * r * 0.98f, r * 0.26f, r * 0.14f, col);
        }
        if (extra == 4) {
            box(c, -r * 0.86f, r * 0.42f, r * 0.86f, r * 0.8f, r * 0.17f, edge(0xFFE84A5F));
            box(c, -r * 0.8f, r * 0.47f, r * 0.8f, r * 0.74f, r * 0.13f, 0xFFE84A5F);
            for (int s = -3; s <= 3; s += 2) box(c, s * r * 0.2f - 4, r * 0.47f, s * r * 0.2f + 4, r * 0.74f, 2, 0xFFFFF3DA);
            obox(c, r * 0.26f, r * 0.6f, r * 0.56f, r * 1.16f, 4, 0xFFE84A5F);
        }
    }

    /** Everything in front of the face. */
    private void outfit(Canvas c) {
        float r = 50, ey = ears == 2 ? -r * 0.5f : -r * 0.18f, ex = ears == 2 ? r * 0.46f : r * 0.37f;
        switch (extra) {
            case 1:
            case 2:
                for (int s = -1; s <= 1; s += 2) {
                    if (extra == 2) {
                        circ(c, s * ex, ey, r * 0.38f, INK);
                        gcirc(c, s * ex, ey, r * 0.31f, 0xFF5A6BA8, 0xFF1C1838);
                        line(c, s * ex - 9, ey + 4, s * ex + 2, ey - 9, 4, 0x88FFFFFF);
                    } else {
                        ring(c, s * ex, ey, r * 0.37f, 7, INK);
                        circ(c, s * ex, ey, r * 0.32f, 0x22FFFFFF);
                    }
                    line(c, s * (ex + r * 0.37f), ey, s * r * 0.92f, ey - 4, 6, INK);
                }
                line(c, -ex + r * 0.37f, ey, ex - r * 0.37f, ey, 6, INK);
                break;
            case 3:
                for (int s = -1; s <= 1; s += 2) {
                    float[] p = {0, r * 0.72f, s * r * 0.44f, r * 0.5f, s * r * 0.44f, r * 0.94f};
                    opoly(c, 0xFFE84A5F, 7, p, 3);
                    gpoly(c, 0xFFFF7F92, 0xFFC22F4B, p, 3);
                }
                dot(c, 0, r * 0.72f, r * 0.11f, 0xFFFF7F92);
                break;
            case 5:
                for (int s = -1; s <= 1; s += 2) {
                    arc(c, s * r * 0.24f, r * 0.1f, r * 0.24f, s > 0 ? 40 : 40, 100, 13, INK);
                    arc(c, s * r * 0.62f, r * 0.2f, r * 0.17f, s > 0 ? 10 : 70, 100, 6, INK);
                }
                break;
            case 6:
                ring(c, ex, ey, r * 0.36f, 7, 0xFFB97A10);
                ring(c, ex, ey, r * 0.36f, 3.5f, GOLD);
                line(c, ex + r * 0.3f, ey + r * 0.24f, r * 0.72f, r * 0.66f, 2.5f, GOLD);
                break;
            case 7:
                line(c, -r * 0.92f, ey - r * 0.32f, r * 0.9f, ey + r * 0.1f, 7, INK);
                circ(c, ex, ey, r * 0.33f, INK);
                gcirc(c, ex, ey, r * 0.27f, 0xFF55456B, 0xFF241A33);
                break;
            case 9:
                arc(c, 0, -r * 0.05f, r * 1.03f, 200, 140, 13, INK);
                arc(c, 0, -r * 0.05f, r * 1.03f, 200, 140, 6, 0xFFE8ECF7);
                for (int s = -1; s <= 1; s += 2) obox(c, s * r - r * 0.17f, -r * 0.34f, s * r + r * 0.17f, r * 0.26f, r * 0.15f, 0xFFFF4F79);
                break;
            case 10:
                box(c, -r * 0.94f, ey - r * 0.34f, r * 0.94f, ey - r * 0.2f, 6, 0xFF3A2D68);
                for (int s = -1; s <= 1; s += 2) {
                    ring(c, s * ex, ey, r * 0.39f, 11, 0xFF3A2D68);
                    float[] p = {s * r * 0.84f, ey - r * 0.3f, s * r * 1.28f, ey - r * 0.52f, s * r * 1.2f, ey - r * 0.1f};
                    poly(c, 0xFF3A2D68, p, 3);
                }
                break;
            case 11:
                for (int k = 0; k < 9; k++) {
                    double a = 0.12 + k * 0.36;
                    dot(c, (float) Math.cos(a) * r * 0.7f, r * 0.12f + (float) Math.sin(a) * r * 0.72f, r * 0.21f, 0xFFF4F1FA);
                }
                for (int s = -1; s <= 1; s += 2) dot(c, s * r * 0.2f, r * 0.2f, r * 0.16f, WHITE);
                break;
            case 12:
                line(c, -r * 0.5f, r * 0.34f, 0, r * 0.66f, 9, 0xFF2F7BE0);
                line(c, r * 0.5f, r * 0.34f, 0, r * 0.66f, 9, 0xFFE84A5F);
                dot(c, 0, r * 0.78f, r * 0.21f, GOLD);
                text(c, "1", 0, r * 0.77f, r * 0.27f, 0xFF9A6A10);
                break;
            default:
        }
        hat(c, hat, 0, -r * 0.86f, r);
    }

    private void face(Canvas c, float x, float y, float r, float lx, float ly, int mood) {
        float o = Math.max(1.8f, r * 0.1f), t = time + color * 1.7f + ears;
        float ey = ears == 2 ? y - r * 0.5f : y - r * 0.18f, ex = ears == 2 ? r * 0.46f : r * 0.37f;
        boolean blink = mood == CALM && t % 3.4f < 0.12f;
        int n = eyes == 5 ? 1 : 2;
        if (eyes == 5) ex = 0;
        float er = r * (eyes == 1 ? 0.33f : eyes == 5 ? 0.4f : eyes == 3 ? 0.31f : 0.275f) * (mood == SCARED ? 1.14f : 1);
        for (int k = 0; k < n; k++) {
            int s = n == 1 ? 0 : k * 2 - 1;
            float px = x + s * ex;
            if (mood == HAPPY) arc(c, px, ey + r * 0.09f, er * 0.74f, 192, 156, o * 1.15f, INK);
            else if (mood == DIZZY) {
                float q = er * 0.62f;
                line(c, px - q, ey - q, px + q, ey + q, o * 1.15f, INK);
                line(c, px + q, ey - q, px - q, ey + q, o * 1.15f, INK);
            } else if (mood == SLEEPY || blink) line(c, px - er * 0.7f, ey + er * 0.1f, px + er * 0.7f, ey + er * 0.1f, o * 1.1f, INK);
            else if (eyes == 4) {
                circ(c, px + lx * er * 0.3f, ey + ly * er * 0.3f, er * 0.72f, INK);
                circ(c, px + lx * er * 0.3f - er * 0.22f, ey + ly * er * 0.3f - er * 0.26f, er * 0.22f, WHITE);
            } else {
                circ(c, px, ey, er + Math.max(1, r * 0.035f), 0x66201030);
                circ(c, px, ey, er, WHITE);
                float p = er * (mood == SCARED ? 0.34f : eyes == 3 ? 0.74f : 0.6f), qx = px + lx * (er - p) * 0.92f, qy = ey + ly * (er - p) * 0.92f;
                circ(c, qx, qy, p, INK);
                if (r > 13) {
                    circ(c, qx - p * 0.34f, qy - p * 0.38f, p * 0.36f, WHITE);
                    if (eyes == 3) circ(c, qx + p * 0.36f, qy + p * 0.34f, p * 0.2f, WHITE);
                }
                if (eyes == 2 && mood != SCARED) {
                    pie(c, px, ey, er + 0.8f, 180, 180, shade(PAINT[color], 0.16f));
                    line(c, px - er, ey, px + er, ey, o * 0.7f, INK);
                }
                if (eyes == 3 && r > 16) for (int q = 0; q < 2; q++) line(c, px + (s == 0 ? 1 : s) * er * (0.75f + q * 0.2f), ey - er * (0.75f - q * 0.35f), px + (s == 0 ? 1 : s) * er * (1.12f + q * 0.24f), ey - er * (1.12f - q * 0.42f), o * 0.62f, INK);
                if (mood == ANGRY || eyes == 6) {
                    if (s == 0) line(c, px - er, ey - er * 0.95f, px + er, ey - er * 0.95f, o * 1.3f, INK);
                    else line(c, px - s * er * 0.85f, ey - er * 0.55f, px + s * er, ey - er * 1.22f, o * 1.2f, INK);
                }
            }
        }
        float my = y + r * 0.34f;
        if (ears == 3) {
            float open = mood == HAPPY || mood == SCARED || mood == DIZZY ? r * 0.12f : 0;
            poly(c, INK, x - r * 0.29f, my - r * 0.19f, x + r * 0.29f, my - r * 0.19f, x, my + r * 0.26f + open);
            poly(c, 0xFFE8702A, x - r * 0.17f, my - r * 0.1f, x + r * 0.17f, my - r * 0.1f, x, my + r * 0.14f + open);
            poly(c, 0xFFFF9A3C, x - r * 0.18f, my - r * 0.12f, x + r * 0.18f, my - r * 0.12f, x, my + r * 0.05f);
        } else if (mood == SCARED || mood == DIZZY) {
            oval(c, x, my + r * 0.05f, r * 0.13f, r * 0.17f, INK);
            oval(c, x, my + r * 0.12f, r * 0.08f, r * 0.07f, 0xFFFF6B8A);
        } else if (mood == HAPPY) {
            pie(c, x, my - r * 0.1f, r * 0.29f, 0, 180, INK);
            if (r > 13) {
                oval(c, x, my + r * 0.1f, r * 0.15f, r * 0.07f, 0xFFFF6B8A);
                if (ears == 6) box(c, x - r * 0.1f, my - r * 0.1f, x + r * 0.1f, my + r * 0.04f, 1.5f, WHITE);
            }
        } else if (ears == 4) {
            poly(c, 0xFFFF8FA3, x - r * 0.09f, my - r * 0.16f, x + r * 0.09f, my - r * 0.16f, x, my - r * 0.06f);
            for (int s = -1; s <= 1; s += 2) arc(c, x + s * r * 0.11f, my - r * 0.05f, r * 0.11f, 10, 160, o * 0.7f, INK);
            if (r > 18) for (int s = -1; s <= 1; s += 2) for (int q = 0; q < 2; q++) line(c, x + s * r * 0.5f, my - r * 0.02f + q * r * 0.1f, x + s * r * 0.86f, my - r * 0.08f + q * r * 0.2f, o * 0.35f, 0x99201030);
        } else {
            arc(c, x, my - r * 0.13f, r * 0.2f, 22, 136, o * 0.85f, INK);
            if (ears == 6 && r > 13) box(c, x - r * 0.08f, my + r * 0.06f, x + r * 0.08f, my + r * 0.2f, 1.5f, WHITE);
        }
    }

    // ---------------------------------------------------------------- hats

    /** Hat with its brim centred on (x, y), for a head of radius r. */
    static void hat(Canvas c, int h, float x, float y, float r) {
        float o = Math.max(2f, r * 0.1f);
        switch (h) {
            case 1:
                float[] cr = {x - r * 0.5f, y + r * 0.08f, x - r * 0.62f, y - r * 0.55f, x - r * 0.26f, y - r * 0.24f, x, y - r * 0.74f,
                        x + r * 0.26f, y - r * 0.24f, x + r * 0.62f, y - r * 0.55f, x + r * 0.5f, y + r * 0.08f};
                opoly(c, GOLD, o * 1.7f, cr, 7);
                gpoly(c, 0xFFFFEE9A, 0xFFF0A51E, cr, 7);
                line(c, x - r * 0.46f, y + r * 0.02f, x + r * 0.46f, y + r * 0.02f, r * 0.08f, 0xFFE08A12);
                dot(c, x, y - r * 0.14f, r * 0.1f, 0xFFFF4F79);
                for (int s = -1; s <= 1; s += 2) {
                    dot(c, x + s * r * 0.6f, y - r * 0.55f, r * 0.08f, 0xFF7FE8FF);
                    circ(c, x + s * r * 0.3f, y - r * 0.08f, r * 0.055f, 0xFF4FB4FF);
                }
                break;
            case 2:
                oval(c, x, y + r * 0.02f, r * 0.78f, r * 0.2f, INK);
                oval(c, x, y, r * 0.7f, r * 0.13f, 0xFF54446E);
                obox(c, x - r * 0.42f, y - r * 0.92f, x + r * 0.42f, y - r * 0.02f, r * 0.08f, 0xFF4A3A63);
                gbox(c, x - r * 0.42f, y - r * 0.32f, x + r * 0.42f, y - r * 0.11f, 0, 0xFFFF7F9E, 0xFFD8344F);
                oval(c, x, y - r * 0.9f, r * 0.38f, r * 0.07f, 0xFF6B5A8A);
                break;
            case 3:
                float[] pt = {x - r * 0.44f, y + r * 0.08f, x, y - r * 1.02f, x + r * 0.44f, y + r * 0.08f};
                opoly(c, 0xFF9B5DE5, o * 1.7f, pt, 3);
                gpoly(c, 0xFFC79BFF, 0xFF7A3FD0, pt, 3);
                line(c, x - r * 0.27f, y - r * 0.18f, x + r * 0.33f, y - r * 0.04f, r * 0.1f, GOLD);
                line(c, x - r * 0.15f, y - r * 0.5f, x + r * 0.2f, y - r * 0.4f, r * 0.09f, 0xFF7FF0D0);
                dot(c, x, y - r * 1.0f, r * 0.17f, 0xFFFFE14D);
                break;
            case 4:
                pie(c, x, y + r * 0.12f, r * 0.58f, 180, 180, INK);
                pie(c, x, y + r * 0.08f, r * 0.48f, 180, 60, 0xFFFF5A5F);
                pie(c, x, y + r * 0.08f, r * 0.48f, 240, 60, 0xFFFFD23F);
                pie(c, x, y + r * 0.08f, r * 0.48f, 300, 60, 0xFF3CC46A);
                oval(c, x - r * 0.18f, y - r * 0.2f, r * 0.14f, r * 0.08f, 0x77FFFFFF);
                line(c, x - r * 0.52f, y + r * 0.08f, x + r * 0.72f, y + r * 0.1f, r * 0.12f, INK);
                line(c, x, y - r * 0.4f, x, y - r * 0.64f, o, INK);
                break;
            case 5:
                for (int k = 0; k < 2; k++) {
                    float g = k == 0 ? o * 0.9f : 0;
                    int cc = k == 0 ? INK : WHITE;
                    circ(c, x - r * 0.36f, y - r * 0.52f, r * 0.29f + g, cc);
                    circ(c, x + r * 0.36f, y - r * 0.52f, r * 0.29f + g, cc);
                    circ(c, x, y - r * 0.68f, r * 0.34f + g, cc);
                    box(c, x - r * 0.4f - g, y - r * 0.45f - g, x + r * 0.4f + g, y + r * 0.08f + g, 3, cc);
                }
                lit(c, x - r * 0.36f, y - r * 0.52f, r * 0.29f, r * 0.29f);
                lit(c, x + r * 0.36f, y - r * 0.52f, r * 0.29f, r * 0.29f);
                lit(c, x, y - r * 0.68f, r * 0.34f, r * 0.34f);
                gbox(c, x - r * 0.4f, y - r * 0.24f, x + r * 0.4f, y + r * 0.08f, 2, WHITE, 0xFFD5D9EA);
                break;
            case 6:
                for (int s = -1; s <= 1; s += 2) {
                    float[] hn = {x + s * r * 0.38f, y - r * 0.24f, x + s * r * 0.72f, y - r * 0.4f, x + s * r * 1.0f, y - r * 0.86f, x + s * r * 0.96f, y - r * 0.34f, x + s * r * 0.5f, y + r * 0.08f};
                    opoly(c, CREAM, o * 1.7f, hn, 5);
                    gpoly(c, WHITE, 0xFFD8BE8C, hn, 5);
                }
                pie(c, x, y + r * 0.12f, r * 0.62f, 180, 180, INK);
                pie(c, x, y + r * 0.07f, r * 0.52f, 180, 180, 0xFFA9B5CC);
                oval(c, x - r * 0.18f, y - r * 0.24f, r * 0.17f, r * 0.09f, 0x99FFFFFF);
                line(c, x - r * 0.48f, y + r * 0.03f, x + r * 0.48f, y + r * 0.03f, r * 0.13f, 0xFF6E7A94);
                line(c, x, y - r * 0.42f, x, y, r * 0.1f, 0xFF6E7A94);
                for (int s = -1; s <= 1; s++) circ(c, x + s * r * 0.3f, y + r * 0.03f, r * 0.04f, GOLD);
                break;
            case 7:
                oval(c, x, y + r * 0.02f, r * 1.02f, r * 0.24f, INK);
                oval(c, x, y, r * 0.93f, r * 0.17f, 0xFFC98549);
                obox(c, x - r * 0.42f, y - r * 0.66f, x + r * 0.42f, y - r * 0.02f, r * 0.22f, 0xFFB5723A);
                oval(c, x, y - r * 0.6f, r * 0.17f, r * 0.08f, 0xFF8A5228);
                gbox(c, x - r * 0.42f, y - r * 0.24f, x + r * 0.42f, y - r * 0.09f, 0, 0xFFE84A5F, 0xFFA82842);
                star(c, x, y - r * 0.17f, r * 0.13f, 0, GOLD);
                break;
            case 8:
                for (int k = 0; k < 6; k++) {
                    double a = k * Math.PI / 3 + 0.4;
                    dot(c, x + r * 0.42f + (float) Math.cos(a) * r * 0.23f, y + (float) Math.sin(a) * r * 0.23f, r * 0.15f, 0xFFFF9BD2);
                }
                dot(c, x + r * 0.42f, y, r * 0.14f, GOLD);
                break;
            case 9: // ushanka
                for (int s = -1; s <= 1; s += 2) obox(c, x + s * r * 0.84f - r * 0.2f, y - r * 0.1f, x + s * r * 0.84f + r * 0.2f, y + r * 0.85f, r * 0.17f, 0xFF8A6142);
                obox(c, x - r * 0.64f, y - r * 0.8f, x + r * 0.64f, y - r * 0.05f, r * 0.3f, 0xFF5B4636);
                for (int k = 0; k < 9; k++) dot(c, x + (k - 4) * r * 0.2f, y - r * 0.12f + Math.abs(k - 4) * r * 0.022f, r * 0.17f, k % 2 == 0 ? 0xFFA5774F : 0xFF966A45);
                star(c, x, y - r * 0.2f, r * 0.15f, 0, 0xFFE8344F);
                break;
            case 10: // santa
                float[] sh = {x - r * 0.62f, y, x - r * 0.42f, y - r * 0.62f, x + r * 0.1f, y - r * 0.94f, x + r * 0.78f, y - r * 0.6f, x + r * 0.86f, y - r * 0.2f, x + r * 0.62f, y};
                opoly(c, 0xFFE8344F, o * 1.7f, sh, 6);
                gpoly(c, 0xFFFF6B7E, 0xFFB81E3A, sh, 6);
                for (int k = 0; k < 8; k++) dot(c, x + (k - 3.5f) * r * 0.2f, y + r * 0.02f, r * 0.15f, WHITE);
                dot(c, x + r * 0.92f, y - r * 0.2f, r * 0.2f, WHITE);
                break;
            case 11: // tubeteika
                float[] tb = {x - r * 0.62f, y + r * 0.08f, x - r * 0.5f, y - r * 0.44f, x, y - r * 0.62f, x + r * 0.5f, y - r * 0.44f, x + r * 0.62f, y + r * 0.08f};
                opoly(c, 0xFF1E2A4A, o * 1.7f, tb, 5);
                gpoly(c, 0xFF3A4C80, 0xFF141C36, tb, 5);
                for (int s = -1; s <= 1; s++) {
                    arc(c, x + s * r * 0.34f, y - r * 0.16f, r * 0.12f, 150, 240, r * 0.055f, WHITE);
                    circ(c, x + s * r * 0.34f, y - r * 0.18f, r * 0.05f, 0xFFFF6B8A);
                }
                for (int k = -5; k <= 5; k++) circ(c, x + k * r * 0.105f, y + r * 0.02f, r * 0.036f, k % 2 == 0 ? GOLD : 0xFF7FF0D0);
                break;
            case 12: // pirate
                float[] pr = {x - r * 1.05f, y - r * 0.05f, x - r * 0.6f, y - r * 0.62f, x, y - r * 0.92f, x + r * 0.6f, y - r * 0.62f, x + r * 1.05f, y - r * 0.05f, x, y + r * 0.1f};
                opoly(c, 0xFF2C2440, o * 1.7f, pr, 6);
                gpoly(c, 0xFF55486F, 0xFF1C1530, pr, 6);
                line(c, x - r * 0.98f, y - r * 0.05f, x, y + r * 0.06f, r * 0.07f, GOLD);
                line(c, x + r * 0.98f, y - r * 0.05f, x, y + r * 0.06f, r * 0.07f, GOLD);
                circ(c, x, y - r * 0.46f, r * 0.17f, WHITE);
                box(c, x - r * 0.09f, y - r * 0.36f, x + r * 0.09f, y - r * 0.22f, 2, WHITE);
                for (int s = -1; s <= 1; s += 2) circ(c, x + s * r * 0.065f, y - r * 0.46f, r * 0.045f, INK);
                break;
            case 13: // wizard
                float[] wz = {x - r * 0.5f, y, x - r * 0.12f, y - r * 0.8f, x + r * 0.3f, y - r * 1.4f, x + r * 0.26f, y - r * 0.75f, x + r * 0.5f, y};
                oval(c, x, y + r * 0.02f, r * 0.98f, r * 0.22f, INK);
                oval(c, x, y, r * 0.9f, r * 0.15f, 0xFF4B52C9);
                opoly(c, 0xFF4B52C9, o * 1.7f, wz, 5);
                gpoly(c, 0xFF8A90FF, 0xFF2D3192, wz, 5);
                star(c, x + r * 0.05f, y - r * 0.5f, r * 0.14f, 0.3f, GOLD);
                star(c, x - r * 0.2f, y - r * 0.2f, r * 0.09f, 0, GOLD);
                break;
            case 14: // sombrero
                oval(c, x, y, r * 1.34f, r * 0.31f, INK);
                oval(c, x, y - r * 0.02f, r * 1.25f, r * 0.23f, 0xFFF2B84B);
                oval(c, x, y - r * 0.05f, r * 0.95f, r * 0.14f, 0xFFDA9A2E);
                pie(c, x, y - r * 0.02f, r * 0.52f, 180, 180, INK);
                pie(c, x, y - r * 0.05f, r * 0.44f, 180, 180, 0xFFF2B84B);
                line(c, x - r * 0.42f, y - r * 0.12f, x + r * 0.42f, y - r * 0.12f, r * 0.11f, 0xFFE84A5F);
                for (int k = -4; k <= 4; k++) circ(c, x + k * r * 0.28f, y + r * 0.13f - Math.abs(k) * r * 0.022f, r * 0.055f, k % 2 == 0 ? 0xFFE84A5F : 0xFF3CC46A);
                break;
            case 15: // graduate
                obox(c, x - r * 0.44f, y - r * 0.34f, x + r * 0.44f, y + r * 0.08f, r * 0.1f, 0xFF3A3560);
                float[] gd = {x, y - r * 0.72f, x + r * 0.98f, y - r * 0.4f, x, y - r * 0.08f, x - r * 0.98f, y - r * 0.4f};
                opoly(c, 0xFF4A4478, o * 1.7f, gd, 4);
                gpoly(c, 0xFF7A74B0, 0xFF332D5C, gd, 4);
                line(c, x, y - r * 0.4f, x + r * 0.7f, y - r * 0.34f, r * 0.06f, GOLD);
                line(c, x + r * 0.7f, y - r * 0.34f, x + r * 0.72f, y + r * 0.05f, r * 0.06f, GOLD);
                circ(c, x + r * 0.72f, y + r * 0.09f, r * 0.1f, GOLD);
                break;
            case 16: // halo
                glow(c, x, y - r * 0.5f, r * 0.95f, 0x88FFF1A0);
                oval(c, x, y - r * 0.5f, r * 0.58f, r * 0.18f, 0xFFB97A10);
                c.save();
                arc(c, x, y - r * 0.5f, 0.1f, 0, 1, 0.1f, 0);
                c.restore();
                oval(c, x, y - r * 0.51f, r * 0.53f, r * 0.14f, 0xFFFFE98A);
                oval(c, x, y - r * 0.5f, r * 0.36f, r * 0.07f, 0xFF7C5AC8);
                break;
            case 17: // hard hat
                pie(c, x, y + r * 0.08f, r * 0.64f, 180, 180, INK);
                pie(c, x, y + r * 0.04f, r * 0.55f, 180, 180, 0xFFFFB31F);
                oval(c, x - r * 0.2f, y - r * 0.28f, r * 0.16f, r * 0.08f, 0x99FFFFFF);
                obox(c, x - r * 0.1f, y - r * 0.6f, x + r * 0.1f, y, r * 0.08f, 0xFFFFC94D);
                obox(c, x - r * 0.74f, y - r * 0.02f, x + r * 0.74f, y + r * 0.12f, r * 0.07f, 0xFFFFB31F);
                break;
            case 18: // ice cream
                float[] cn = {x - r * 0.3f, y - r * 0.6f, x + r * 0.42f, y - r * 0.62f, x + r * 0.2f, y - r * 1.36f};
                opoly(c, 0xFFE2A25B, o * 1.7f, cn, 3);
                gpoly(c, 0xFFC27F38, 0xFFF0BE7A, cn, 3);
                dot(c, x, y - r * 0.22f, r * 0.45f, 0xFFFFB3D1);
                for (int k = 0; k < 4; k++) dot(c, x - r * 0.38f + k * r * 0.26f, y + r * 0.02f + k % 2 * r * 0.05f, r * 0.13f, 0xFFFFB3D1);
                for (int k = 0; k < 5; k++) line(c, x - r * 0.24f + k * r * 0.12f, y - r * 0.3f + k % 2 * r * 0.16f, x - r * 0.18f + k * r * 0.12f, y - r * 0.25f + k % 2 * r * 0.16f, r * 0.045f, k % 3 == 0 ? 0xFF4FB4FF : k % 3 == 1 ? 0xFFFFE14D : 0xFFE84A5F);
                break;
            case 19: // pineapple
                for (int s = -2; s <= 2; s++) {
                    float[] lf = {x + s * r * 0.09f - r * 0.09f, y - r * 0.72f, x + s * r * 0.24f, y - r * (1.42f - Math.abs(s) * 0.12f), x + s * r * 0.09f + r * 0.09f, y - r * 0.72f};
                    opoly(c, 0xFF3CA85A, o * 1.2f, lf, 3);
                    gpoly(c, 0xFF7FE08A, 0xFF2A7F45, lf, 3);
                }
                oval(c, x, y - r * 0.36f, r * 0.48f, r * 0.54f, INK);
                oval(c, x, y - r * 0.36f, r * 0.41f, r * 0.47f, 0xFFF5B02E);
                for (int k = -2; k <= 2; k++) {
                    line(c, x + k * r * 0.15f - r * 0.14f, y - r * 0.66f + Math.abs(k) * r * 0.08f, x + k * r * 0.15f + r * 0.14f, y - r * 0.06f - Math.abs(k) * r * 0.08f, r * 0.03f, 0xFFB5701A);
                    line(c, x + k * r * 0.15f + r * 0.14f, y - r * 0.66f + Math.abs(k) * r * 0.08f, x + k * r * 0.15f - r * 0.14f, y - r * 0.06f - Math.abs(k) * r * 0.08f, r * 0.03f, 0xFFB5701A);
                }
                lit(c, x, y - r * 0.36f, r * 0.41f, r * 0.47f);
                break;
            case 20: // space helmet
                circ(c, x, y + r * 0.86f, r * 1.26f, 0x33BFE4FF);
                ring(c, x, y + r * 0.86f, r * 1.26f, r * 0.13f, INK);
                ring(c, x, y + r * 0.86f, r * 1.26f, r * 0.07f, 0xFFE8ECF7);
                arc(c, x, y + r * 0.86f, r * 1.08f, 200, 50, r * 0.09f, 0xAAFFFFFF);
                obox(c, x - r * 0.62f, y + r * 1.82f, x + r * 0.62f, y + r * 2.04f, r * 0.1f, 0xFFE8ECF7);
                dot(c, x + r * 0.9f, y - r * 0.16f, r * 0.12f, 0xFFFF4F4F);
                break;
            case 21: // samurai
                for (int s = -1; s <= 1; s += 2) {
                    float[] hn = {x + s * r * 0.1f, y - r * 0.4f, x + s * r * 0.5f, y - r * 0.75f, x + s * r * 0.62f, y - r * 1.4f, x + s * r * 0.78f, y - r * 0.7f, x + s * r * 0.3f, y - r * 0.2f};
                    opoly(c, GOLD, o * 1.5f, hn, 5);
                    gpoly(c, 0xFFFFF0A8, 0xFFD9930F, hn, 5);
                }
                pie(c, x, y + r * 0.14f, r * 0.68f, 180, 180, INK);
                pie(c, x, y + r * 0.09f, r * 0.58f, 180, 180, 0xFFC22F4B);
                oval(c, x - r * 0.22f, y - r * 0.26f, r * 0.16f, r * 0.08f, 0x77FFFFFF);
                for (int s = -1; s <= 1; s += 2) obox(c, x + s * r * 0.72f - r * 0.17f, y - r * 0.02f, x + s * r * 0.72f + r * 0.17f, y + r * 0.44f, r * 0.07f, 0xFFA82842);
                dot(c, x, y - r * 0.18f, r * 0.13f, GOLD);
                break;
            default:
        }
    }
}
