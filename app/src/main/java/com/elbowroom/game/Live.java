package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;

/**
 * The detailed characters: photographs of models with fur, cloth and glass eyes (see tools/sculpt.py). A
 * character is laid together from tail and paws, clothes, head, hat and extras. All pictures come from one
 * camera, so they fit without any measuring; heads exist in five moods and from behind.
 * The models look a little to the left; for the other side the picture is mirrored.
 */
final class Live {
    private Live() {}

    /** Names of the pictures, in the order of Look. */
    static final String[] ANIMAL = {"fox", "cat", "capybara", "raccoon", "panda", "red_panda", "wolf", "shiba", "tiger", "bunny", "bear", "frog", "axolotl", "penguin", "owl", "dragon",
            "lion", "koala", "hedgehog", "crocodile", "shark", "unicorn", "elephant", "alien", "fire_fox", "monkey", "pig", "cow", "mouse", "hamster", "chicken", "octopus"};
    static final String[] WEAR = {"hoodie", "tshirt", "bomber", "tracksuit", "armour", "ninja", "space", "tuxedo", "puffer", "overalls", "hawaii", "cyber", "football", "pirate", "hero", "royal"};
    private static final String[] FACE = {"calm", "happy", "angry", "scared", "closed"};
    /** The camera sees 4 units, 1 is the radius of the body; its centre lies 0.5 above that of the body. */
    private static final float SPAN = 4, RISE = 0.5f;
    private static HashMap<String, int[]> places;

    private static void index() {
        if (places != null || Art.files == null) return;
        places = new HashMap<>();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(Art.files.open("live/index.txt"), "UTF-8"));
            try {
                for (String l = r.readLine(); l != null; l = r.readLine()) {
                    String[] p = l.split(" ");
                    if (p.length == 4) places.put(p[0], new int[]{Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3])});
                }
            } finally {
                r.close();
            }
        } catch (IOException e) {
            // Without the pictures the drawn characters appear.
        }
    }

    static boolean there() {
        index();
        return places != null && !places.isEmpty();
    }

    static boolean has(String name) {
        index();
        return places != null && places.containsKey(name);
    }

    private static Bitmap load(String name) {
        if (!has(name)) return null;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        o.inMutable = true;
        try {
            InputStream in = Art.files.open("live/" + name + ".webp");
            try {
                return BitmapFactory.decodeStream(in, null, o);
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- laying together

    private static final Paint PIC = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final RectF R = new RectF();

    /** One picture at its place. A canvas unit is the width of the view. */
    private static void lay(Canvas c, Bitmap b, String name, Paint p) {
        if (b == null) return;
        int[] at = places.get(name);
        float u = 1f / at[2];
        R.set(at[0] * u, at[1] * u, (at[0] + b.getWidth()) * u, (at[1] + b.getHeight()) * u);
        c.drawBitmap(b, null, R, p);
        b.recycle();
    }

    private static void lay(Canvas c, String name, Paint p) {
        lay(c, load(name), name, p);
    }

    /** From stored brightness to real light and back, in 256 and 1024 steps. */
    private static final float[] LIGHT_OF = new float[256];
    private static final int[] SHOWN = new int[1025];

    static {
        for (int k = 0; k < 256; k++) {
            float v = k / 255f;
            LIGHT_OF[k] = v <= 0.04045f ? v / 12.92f : (float) Math.pow((v + 0.055) / 1.055, 2.4);
        }
        for (int k = 0; k <= 1024; k++) {
            float v = k / 1024f;
            SHOWN[k] = Math.min(255, Math.round(255 * (v <= 0.0031308f ? v * 12.92f : 1.055f * (float) Math.pow(v, 1 / 2.4) - 0.055f)));
        }
    }

    /** Clothes were photographed in black and in white; what differs takes the colour of the player. */
    private static void clothes(Canvas c, int wear, int col, boolean rear) {
        String end = rear ? "_rear" : "", dark = "body_" + WEAR[wear] + "_0" + end, bright = "body_" + WEAR[wear] + "_1" + end;
        Bitmap a = load(dark), b = load(bright);
        if (a == null || b == null) return;
        int w = Math.min(a.getWidth(), b.getWidth()), h = Math.min(a.getHeight(), b.getHeight());
        int[] p = new int[w * h], q = new int[w * h];
        a.getPixels(p, 0, w, 0, 0, w, h);
        b.getPixels(q, 0, w, 0, 0, w, h);
        float[] tint = {LIGHT_OF[col >> 16 & 255] / 0.82f, LIGHT_OF[col >> 8 & 255] / 0.82f, LIGHT_OF[col & 255] / 0.82f};
        for (int k = 0; k < p.length; k++) {
            int al = Math.max(p[k] >>> 24, q[k] >>> 24);
            if (al == 0) continue;
            int v = al << 24;
            for (int e = 0; e < 3; e++) {
                int sh = 16 - e * 8;
                float d = LIGHT_OF[p[k] >> sh & 255], l = d + Math.max(0, LIGHT_OF[q[k] >> sh & 255] - d) * tint[e];
                v |= SHOWN[Math.min(1024, (int) (l * 1024 + 0.5f))] << sh;
            }
            q[k] = v;
        }
        b.recycle();
        Bitmap o = Bitmap.createBitmap(q, w, h, Bitmap.Config.ARGB_8888);
        a.recycle();
        lay(c, o, dark, PIC);
    }

    /** Other furs: brightness of the photograph, colour of the fur. */
    private static Paint fur(Look k) {
        if (k.fur == 0) return PIC;
        int f = k.coat();
        float r = (f >> 16 & 255) / 255f, g = (f >> 8 & 255) / 255f, b = (f & 255) / 255f, z = k.fur == 2 || k.fur == 6 ? 1.6f : 1.08f, keep = 0.14f;
        float[] m = {0.42f * r * z + keep, 0.8f * r * z, 0.16f * r * z, 0, 0, 0.42f * g * z, 0.8f * g * z + keep, 0.16f * g * z, 0, 0, 0.42f * b * z, 0.8f * b * z, 0.16f * b * z + keep, 0, 0, 0, 0, 0, 1, 0};
        Paint p = new Paint(PIC);
        p.setColorFilter(new ColorMatrixColorFilter(m));
        return p;
    }

    /** Tail, paws, clothes and what is worn on the back or round the neck. */
    private static void trunk(Canvas c, Look k, boolean rear) {
        String limbs = "limbs_" + ANIMAL[k.animal];
        boolean pack = k.extra == 8 || k.extra == 16 || k.extra == 17, neck = k.extra == 3 || k.extra == 4 || k.extra == 12 || k.extra == 15;
        Paint fur = fur(k);
        if (rear) {
            lay(c, limbs + "_rear", fur);
            clothes(c, k.wear, Look.PAINT[k.color], true);
            lay(c, limbs + "_tail", fur);
            if (pack || k.extra == 4) lay(c, "extra_" + k.extra + "_rear", PIC);
            return;
        }
        if (pack) lay(c, "extra_" + k.extra, PIC);
        lay(c, limbs, fur);
        clothes(c, k.wear, Look.PAINT[k.color], false);
        if (neck) lay(c, "extra_" + k.extra, PIC);
    }

    /** Head, hat and what is worn on the face. face is a number of FACE, or -1 from behind. */
    private static void head(Canvas c, Look k, int face) {
        String animal = ANIMAL[k.animal], head = "head_" + animal + "_" + (face < 0 ? "rear" : FACE[face]);
        lay(c, head, fur(k));
        if (k.fur != 0 && (face == 0 || face == 3)) {
            // open eyes are not dyed
            Path eyes = new Path();
            float top = 0;
            for (int q = 0; q < 2; q++) {
                int[] e = places.get((q == 0 ? "eyea_" : "eyeb_") + animal);
                if (e == null) continue;
                float r = e[2] / 1000f, z = e[1] / 1000f;
                eyes.addCircle(0.5f + e[0] / 1000f / SPAN, 0.5f - (z - RISE) / SPAN, r / SPAN, Path.Direction.CW);
                top = 0.5f - (z + r * (k.animal == Look.CAPYBARA ? 0.35f : 0.72f) - RISE) / SPAN;
            }
            c.save();
            c.clipPath(eyes);
            if (face == 0) c.clipRect(0, top, 1, 1);
            lay(c, head, PIC);
            c.restore();
        }
        boolean worn = k.extra == 1 || k.extra == 2 || k.extra >= 5 && k.extra <= 7 || k.extra >= 9 && k.extra <= 11 || k.extra == 13 || k.extra == 14, ears = k.extra == 9;
        String thing = face < 0 ? "extra_9_rear" : "face_" + k.extra + "_" + animal;
        if (worn && !ears && face >= 0) lay(c, thing, PIC);
        if (k.hat > 0) {
            String hat = "hat_" + k.hat + (face < 0 ? "_rear" : "");
            int[] seat = places.get("seat_" + animal);
            boolean helmet = k.hat == 20 || k.hat == 26;
            float z = seat == null || helmet ? 1 : seat[0] / 1000f, up = seat == null || helmet ? 0 : seat[1] / 1000f;
            // wider or narrower round the crown of the head
            float x0 = 0.5f - (face < 0 ? 0 : 0.027f) / SPAN, y0 = 0.5f - (1.234f - RISE) / SPAN;
            c.save();
            c.translate(0, -up / SPAN);
            c.scale(z, z, x0, y0);
            lay(c, hat, PIC);
            c.restore();
        }
        if (ears) lay(c, thing, PIC);
    }

    // ---------------------------------------------------------------- finished pictures

    private static final int SMALL = 256, LARGE = 512, KEEP = 40, KEEP_LARGE = 9;
    private static final long[] key = new long[KEEP + KEEP_LARGE], used = new long[KEEP + KEEP_LARGE];
    private static final Bitmap[] done = new Bitmap[KEEP + KEEP_LARGE];
    private static long clock;
    /** When the last picture was made, so that no two are made in the same moment without need. */
    private static float made = -1;

    static void forget() {
        java.util.Arrays.fill(key, 0);
        java.util.Arrays.fill(done, null);
    }

    /** part: 0 trunk, 1 trunk from behind, 2 head from behind, 3 and more the faces. */
    private static long id(Look k, int part) {
        return (k.pack() & 0xFFFFFFFFL) + 1 | (long) part << 36;
    }

    private static int find(long id, boolean large) {
        for (int i = large ? KEEP : 0, to = large ? KEEP + KEEP_LARGE : KEEP; i < to; i++) if (key[i] == id && done[i] != null) return i;
        return -1;
    }

    private static Bitmap get(Look k, int part, boolean large) {
        long id = id(k, part);
        int i = find(id, large);
        if (i < 0) {
            i = large ? KEEP : 0;
            for (int q = i, to = large ? KEEP + KEEP_LARGE : KEEP; q < to; q++) if (used[q] < used[i]) i = q;
            done[i] = make(k, part, large ? LARGE : SMALL, done[i]);
            key[i] = id;
            made = time;
        }
        used[i] = ++clock;
        return done[i];
    }

    private static Bitmap make(Look k, int part, int size, Bitmap old) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(size, size);
        if (part < 2) trunk(c, k, part == 1);
        else head(c, k, part - 3);
        // the rim in the colour of the player
        Bitmap o = old != null && old.getWidth() == size ? old : Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        o.eraseColor(0);
        Canvas m = new Canvas(o);
        Paint rim = new Paint(Paint.FILTER_BITMAP_FLAG);
        rim.setColor(light(Look.PAINT[k.color], 0.2f));
        Bitmap a = b.extractAlpha();
        float w = size * 0.0125f;
        for (int q = 0; q < 16; q++) m.drawBitmap(a, (float) Math.cos(q * Math.PI / 8) * w, (float) Math.sin(q * Math.PI / 8) * w, rim);
        m.drawBitmap(b, 0, 0, null);
        a.recycle();
        b.recycle();
        return o;
    }

    private static int face(int mood) {
        return mood == HAPPY ? 1 : mood == ANGRY ? 2 : mood == SCARED ? 3 : mood == DIZZY || mood == SLEEPY ? 4 : 0;
    }

    private static final float[] facing = new float[Look.PAINT.length], turned = new float[Look.PAINT.length];

    /** 1 for a character that looks to the left, -1 to the right; in between while it turns. */
    private static float turn(Look k, float lx) {
        int i = k.color;
        if (facing[i] == 0) facing[i] = i % 2 == 0 ? -1 : 1;
        if (Math.abs(time - turned[i]) > 0.35f && (lx > 0.3f && facing[i] > 0 || lx < -0.3f && facing[i] < 0)) {
            facing[i] = -facing[i];
            turned[i] = time;
        }
        float t = (time - turned[i]) / 0.14f;
        if (t < 0 || t >= 1) return facing[i];
        float v = facing[i] * (2 * t - 1);
        return Math.abs(v) < 0.12f ? 0.12f * (v < 0 ? -1 : 1) : v;
    }

    static void draw(Canvas c, Look k, float x, float y, float r, float lx, float ly, int mood) {
        boolean large = r * res > 105, blink = mood == CALM && (time + k.color * 1.7f + k.animal) % 3.4f < 0.12f;
        int f = blink ? 4 : face(mood);
        float w = r * SPAN / 2;
        Bitmap trunk = get(k, 0, large), head;
        // a blink is not worth a wait
        if (blink && find(id(k, 3 + f), large) < 0 && Math.abs(time - made) < 0.3f) f = 0;
        head = get(k, 3 + f, large);
        float side = turn(k, lx);
        c.save();
        c.scale(side, 1, x, y);
        Toon.mirrored = side < 0;
        // the picture looks to the left already
        Toon.pose(c, k, trunk, head, x, y - r * RISE, w, x, y, r, lx * 0.4f * Math.signum(side), ly, mood);
        Toon.mirrored = false;
        c.restore();
        if (Math.abs(time - made) > 0.35f) {
            // get the other faces ready one by one, before they are needed
            for (int q = 1; q < 5; q++) if (find(id(k, 3 + (q == 1 ? 4 : q - 1)), large) < 0 && clock % 5 == 0) {
                get(k, 3 + (q == 1 ? 4 : q - 1), large);
                break;
            }
        }
    }

    static void rear(Canvas c, Look k, float x, float y, float r) {
        boolean large = r * res > 105;
        float w = r * SPAN / 2, cy = y - r * RISE;
        Bitmap trunk = get(k, 1, large), head = get(k, 2, large);
        R.set(x - w, cy - w, x + w, cy + w);
        c.drawBitmap(trunk, null, R, PIC);
        c.drawBitmap(head, null, R, PIC);
    }
}
