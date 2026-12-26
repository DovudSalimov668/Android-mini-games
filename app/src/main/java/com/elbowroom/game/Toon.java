package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.RectF;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/**
 * The characters in other drawing styles. 1 to 5 are heads from open picture collections on our bodies
 * and clothes (see tools/characters.py); pixels and pencil are made from our own drawings while the app runs.
 */
final class Toon {
    private Toon() {}

    static final int OWN = 0, HEADS = 5, PIXELS = 6, PENCIL = 7, LIVE = 8, STYLES = 9;
    static final String[] NAME = {"OISHA ROOM", "3D TOYS", "STICKERS", "CARTOON", "COMIC", "BIG EYES", "PIXELS", "PENCIL", "REAL FUR"};
    /** The order on the page where the style is chosen. */
    static final int[] ORDER = {LIVE, OWN, 1, 2, 3, 4, 5, PIXELS, PENCIL};
    static int style = LIVE;

    /** Can the eyes be chosen in the wardrobe? */
    static boolean eyes() {
        return style == OWN || style == PIXELS || style == PENCIL;
    }

    /** Is the picture being drawn mirrored? */
    static boolean mirrored;

    /** Does the style bring its own heads? */
    static boolean head() {
        return style > 0 && style <= HEADS;
    }

    /** Height of the top of the head that is being dressed; 0 when there is none. */
    static float top;

    /** Animals that a collection shows from head to toe: they stand on a disc of the player's colour and wear no clothes. */
    static boolean whole(int animal) {
        switch (animal) {
            case Look.PENGUIN:
            case Look.OWL:
            case Look.HEDGEHOG:
            case Look.CROCODILE:
            case Look.SHARK:
            case Look.ELEPHANT:
            case Look.OCTOPUS: return true;
            case Look.KOALA: return style >= 4;
            case Look.CHICKEN: return style == 5;
            default: return false;
        }
    }

    /** A hat would hang in the air over an animal that is seen from the side. */
    private static boolean bareheaded(int animal) {
        return animal == Look.CROCODILE || animal == Look.SHARK || animal == Look.ELEPHANT || animal == Look.HEDGEHOG && style != 2 && style != 5
                || animal == Look.CHICKEN && style == 5 || animal == Look.KOALA && style == 4 || (animal == Look.PENGUIN || animal == Look.OCTOPUS) && style == 3 || animal == Look.OWL && style == 4;
    }

    static Bitmap picture(int style, int animal) {
        if (Art.files == null) return null;
        try {
            InputStream in = Art.files.open("style/" + style + "/" + animal + ".webp");
            try {
                return BitmapFactory.decodeStream(in);
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return null;
        }
    }

    private static final Paint PIC = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG), RAW = new Paint();
    private static final RectF R = new RectF();

    /** Puts the head on the painted clothes. Called with the pictures of Look, whose body has the radius 50 after scaling. */
    static void put(Look k, Bitmap body, Bitmap front, int z, boolean rear) {
        Bitmap p = picture(style, k.animal);
        if (p == null) return;
        boolean all = whole(k.animal);
        Canvas c = new Canvas(front);
        c.scale(z, z);
        c.translate(Look.BX, Look.BY);
        c.scale(Look.BR / 50, Look.BR / 50);
        float s = all ? 126 : 120, low = all ? 57 : 38;
        if (all) {
            Canvas d = new Canvas(body);
            d.scale(z, z);
            d.translate(Look.BX, Look.BY);
            d.scale(Look.BR / 50, Look.BR / 50);
            int col = Look.PAINT[k.color];
            oval(d, 0, 52, 46, 12, edge(col));
            oval(d, 0, 50, 43, 10, col);
            oval(d, 0, 48, 36, 7, light(col, 0.35f));
        }
        Paint q = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        int f = k.coat();
        if (rear) {
            // from behind only the shape is seen, in the colour of the fur
            float[] m = {0, 0, 0, 0, red(f) * 0.93f, 0, 0, 0, 0, green(f) * 0.93f, 0, 0, 0, 0, blue(f) * 0.93f, 0, 0, 0, 1, 0};
            q.setColorFilter(new ColorMatrixColorFilter(m));
        } else if (k.fur != 0) {
            float a = 0.42f, b = 0.82f, g = 0.16f, dim = k.fur == 2 || k.fur == 6 ? 1.9f : 1.12f;
            float[] m = {a * red(f) / 255 * dim, b * red(f) / 255 * dim, g * red(f) / 255 * dim, 0, 0, a * green(f) / 255 * dim, b * green(f) / 255 * dim, g * green(f) / 255 * dim, 0, 0,
                    a * blue(f) / 255 * dim, b * blue(f) / 255 * dim, g * blue(f) / 255 * dim, 0, 0, 0, 0, 0, 1, 0};
            q.setColorFilter(new ColorMatrixColorFilter(m));
        }
        R.set(-s / 2, low - s, s / 2, low);
        c.drawBitmap(p, null, R, q);
        // the hat sits on the head between the ears
        int w = p.getWidth(), y = 0;
        while (y < w - 1 && (p.getPixel(w / 2, y) >>> 24) < 128) y++;
        top = k.animal == Look.FIRE_FOX ? -38 : Math.min(-14, low - s + s * y / w + 7);
        if (!bareheaded(k.animal)) {
            if (rear) {
                int extra = k.extra;
                k.extra = 0;
                k.dress(c);
                k.extra = extra;
            } else k.dress(c);
        }
        top = 0;
        p.recycle();
    }

    private static int red(int c) {
        return c >> 16 & 255;
    }

    private static int green(int c) {
        return c >> 8 & 255;
    }

    private static int blue(int c) {
        return c & 255;
    }

    /** Body and head from a collection. */
    static void draw(Canvas c, Look k, Bitmap back, Bitmap front, float x, float y, float r, float lx, float ly, int mood) {
        float s = r / Look.BR;
        AT.set(x - Look.BX * s, y - Look.BY * s, x + (Look.BW - Look.BX) * s, y + (Look.BH - Look.BY) * s);
        pose(c, k, back, front, x, y, r, lx, ly, mood, whole(k.animal), k.hat == 4 && !bareheaded(k.animal) ? 1.52f : 0);
    }

    /** The same for square pictures with the centre cx, cy and half the width w. */
    static void pose(Canvas c, Look k, Bitmap back, Bitmap front, float cx, float cy, float w, float x, float y, float r, float lx, float ly, int mood) {
        AT.set(cx - w, cy - w, cx + w, cy + w);
        pose(c, k, back, front, x, y, r, lx, ly, mood, false, k.hat == 4 ? 1.78f : 0);
    }

    private static final RectF AT = new RectF();

    /** Body, then the head, which turns to where the character looks, and signs for its mood. */
    private static void pose(Canvas c, Look k, Bitmap back, Bitmap front, float x, float y, float r, float lx, float ly, int mood, boolean stiff, float blades) {
        float t = time + k.color * 1.7f;
        c.drawBitmap(back, null, AT, PIC);
        float hop = mood == HAPPY ? Math.abs((float) Math.sin(t * 7)) * r * 0.07f : 0, turn = lx * 4, dx = lx * r * 0.05f, dy = ly * r * 0.05f - hop;
        if (mood == DIZZY) turn = (float) Math.sin(t * 5) * 11;
        else if (mood == SCARED) dx += (float) Math.sin(t * 60) * r * 0.03f;
        else if (mood == SLEEPY) {
            turn = 7;
            dy += r * 0.04f * (float) Math.sin(t * 2);
        } else if (mood == ANGRY) dy += r * 0.03f;
        c.save();
        c.translate(dx, dy);
        if (!stiff) c.rotate(turn, x, y + r * 0.5f);
        c.drawBitmap(front, null, AT, PIC);
        c.restore();
        if (blades > 0) {
            float w = (float) Math.cos(time * 16) * r * 0.62f, py = y - r * blades + dy;
            line(c, x - w, py, x + w, py, r * 0.12f, 0xFF4FB4FF);
        }
        if (r < 9) return;
        float o = Math.max(1.6f, r * 0.08f);
        if (mood == DIZZY) for (int q = 0; q < 3; q++) {
            double a = t * 4 + q * 2.1;
            star(c, x + (float) Math.cos(a) * r * 0.8f, y - r * 0.95f + (float) Math.sin(a) * r * 0.2f, r * 0.26f, t * 3, INK);
            star(c, x + (float) Math.cos(a) * r * 0.8f, y - r * 0.95f + (float) Math.sin(a) * r * 0.2f, r * 0.18f, t * 3, GOLD);
        }
        else if (mood == ANGRY) for (int q = 0; q < 4; q++) {
            float ax = x + r * 0.72f, ay = y - r * 0.72f, d = r * (0.2f + 0.02f * (float) Math.sin(t * 12));
            int e = q % 2 * 2 - 1, g = q / 2 * 2 - 1;
            arc(c, ax + e * d, ay + g * d, d * 0.85f, q == 0 ? 0 : q == 1 ? 90 : q == 2 ? 270 : 180, 90, o * 1.9f, WHITE);
            arc(c, ax + e * d, ay + g * d, d * 0.85f, q == 0 ? 0 : q == 1 ? 90 : q == 2 ? 270 : 180, 90, o, 0xFFE8283A);
        }
        else if (mood == SCARED) for (int q = -1; q <= 1; q += 2) {
            float ax = x + q * r * 0.9f, ay = y - r * 0.6f + (t * 1.3f + (q + 1) * 0.25f) % 1 * r * 0.5f;
            circ(c, ax, ay, r * 0.15f, 0xFF2F6FB8);
            poly(c, 0xFF2F6FB8, ax - r * 0.13f, ay - r * 0.05f, ax + r * 0.13f, ay - r * 0.05f, ax, ay - r * 0.34f);
            circ(c, ax, ay, r * 0.1f, 0xFF9ADFFF);
        }
        else if (mood == SLEEPY) for (int q = 0; q < 2; q++) {
            float k0 = (t * 0.5f + q * 0.5f) % 1;
            // letters stay readable in a mirrored picture
            float zx = x + r * (0.6f + k0 * 0.5f);
            c.save();
            if (mirrored) c.scale(-1, 1, zx, y);
            text(c, "\u0001z", zx, y - r * (0.6f + k0 * 0.7f), r * (0.3f + k0 * 0.3f), alpha(WHITE, 1 - k0));
            c.restore();
        }
    }

    // ---------------------------------------------------------------- pixels and pencil

    private static final int SHOTS = 34, CELL = 6, PW = 40, PH = 44;
    private static final long[] shotOf = new long[SHOTS], shotAt = new long[SHOTS];
    private static final Bitmap[] shot = new Bitmap[SHOTS];
    private static long clock;

    static void forget() {
        Arrays.fill(shotOf, 0);
        Arrays.fill(shot, null);
        Live.forget();
    }

    /** A copy of our own drawing in another technique. One picture for every mood is kept. */
    static void copy(Canvas c, Look k, float x, float y, float r, int mood, boolean rear) {
        boolean blink = mood == CALM && !rear && (time + k.color * 1.7f + k.animal) % 3.4f < 0.12f;
        long id = (k.pack() & 0xFFFFFFFFL) + 1 | (long) (blink ? SLEEPY : mood) << 36 | (rear ? 1L << 40 : 0) | (long) style << 42;
        int at = 0;
        for (int q = 0; q < SHOTS; q++) {
            if (shotOf[q] == id && shot[q] != null) {
                at = q;
                break;
            }
            if (shotAt[q] < shotAt[at]) at = q;
        }
        if (shotOf[at] != id || shot[at] == null) {
            shotOf[at] = id;
            shot[at] = make(k, blink ? SLEEPY : mood, rear);
        }
        shotAt[at] = ++clock;
        // the picture shows 240 x 264 units of the canvas of Look
        float s = r / Look.BR;
        R.set(x - (Look.BX + 2) * s, y - (Look.BY + 1) * s, x + (238 - Look.BX) * s, y + (263 - Look.BY) * s);
        c.drawBitmap(shot[at], null, R, style == PIXELS ? RAW : PIC);
    }

    private static Bitmap make(Look k, int mood, boolean rear) {
        int w = PW * CELL, h = PH * CELL;
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float keep = res;
        res = 1;
        int was = style;
        style = OWN;
        if (rear) Look.ownRear(c, k, Look.BX + 2, Look.BY + 1, Look.BR);
        else Look.own(c, k, Look.BX + 2, Look.BY + 1, Look.BR, 0, 0, mood);
        style = was;
        res = keep;
        int[] px = new int[w * h];
        b.getPixels(px, 0, w, 0, 0, w, h);
        if (style == PIXELS) {
            b.recycle();
            return pixels(px, w);
        }
        pencil(px, w, h, light(Look.PAINT[k.color], 0.2f));
        b.setPixels(px, 0, w, 0, 0, w, h);
        return b;
    }

    /** Every cell gets one colour of a small palette. */
    private static Bitmap pixels(int[] px, int w) {
        int[] out = new int[PW * PH];
        for (int y = 0; y < PH; y++) for (int x = 0; x < PW; x++) {
            int a = 0, r = 0, g = 0, b = 0, dark = 0;
            for (int j = 0; j < CELL; j++) for (int i = 0; i < CELL; i++) {
                int p = px[(y * CELL + j) * w + x * CELL + i], v = p >>> 24;
                a += v;
                r += red(p) * v;
                g += green(p) * v;
                b += blue(p) * v;
                if (v > 128 && red(p) + green(p) + blue(p) < 210) dark++;
            }
            if (a < CELL * CELL * 118) continue;
            r /= a;
            g /= a;
            b /= a;
            // outlines stay dark instead of being washed out
            float q = dark > CELL * CELL * 0.42f ? 0.45f : 1;
            out[y * PW + x] = 0xFF000000 | step(r * q) << 16 | step(g * q) << 8 | step(b * q);
        }
        return Bitmap.createBitmap(out, PW, PH, Bitmap.Config.ARGB_8888);
    }

    private static int step(float v) {
        return Math.min(255, Math.round(v / 23) * 23);
    }

    /** Lines where the colour changes, strokes where it is dark, a breath of crayon in between. */
    private static void pencil(int[] px, int w, int h, int rim) {
        int[] l = new int[px.length], in = px.clone();
        for (int q = 0; q < px.length; q++) l[q] = px[q] >>> 24 < 40 ? 255 : (red(px[q]) * 77 + green(px[q]) * 150 + blue(px[q]) * 29) >> 8;
        for (int y = 2; y < h - 2; y++) for (int x = 2; x < w - 2; x++) {
            int q = y * w + x, p = in[q];
            if (p >>> 24 < 8) continue;
            if (Math.abs(red(p) - red(rim)) + Math.abs(green(p) - green(rim)) + Math.abs(blue(p) - blue(rim)) < 26) continue;
            int sum = 0;
            for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) sum += l[q + j * w * 2 + i * 2];
            float edge = (sum / 9f - l[q]) / 34, grey = l[q] / 255f;
            int noise = (x * 7919 ^ y * 104729 ^ x * y * 31) & 15, stroke = (x + y + (noise > 12 ? 1 : 0)) % 6;
            float ink = Math.min(1, Math.max(0, edge));
            if (grey < 0.62f && stroke < 2) ink = Math.max(ink, 0.55f);
            if (grey < 0.34f && (x - y + 600) % 6 < 2) ink = Math.max(ink, 0.7f);
            if (grey < 0.17f) ink = Math.max(ink, 0.8f);
            ink = Math.max(0, ink - noise * 0.012f);
            float wash = 0.68f;
            int r = Math.round((252 * (1 - wash) + red(p) * wash) * (1 - ink) + 52 * ink), g = Math.round((248 * (1 - wash) + green(p) * wash) * (1 - ink) + 48 * ink), b = Math.round((238 * (1 - wash) + blue(p) * wash) * (1 - ink) + 62 * ink);
            px[q] = p & 0xFF000000 | r << 16 | g << 8 | b;
        }
    }
}
