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
 */
final class Live {
    private Live() {}

    /** Names of the pictures, in the order of Look. */
    static final String[] ANIMAL = {"fox", "cat", "capybara", "raccoon", "panda", "red_panda", "wolf", "shiba", "tiger", "bunny", "bear", "frog", "axolotl", "penguin", "owl", "dragon",
            "lion", "koala", "hedgehog", "crocodile", "shark", "unicorn", "elephant", "alien", "fire_fox", "monkey", "pig", "cow", "mouse", "hamster", "chicken", "octopus"};
    static final String[] WEAR = {"hoodie", "tshirt", "bomber", "tracksuit", "armour", "ninja", "space", "tuxedo", "puffer", "overalls", "hawaii", "cyber", "football", "pirate", "hero", "royal"};
    private static final String[] FACE = {"calm", "happy", "angry", "scared", "closed"};
    /** The camera sees 3.6 units, 1 is the radius of the body; its centre lies 0.36 above that of the body. */
    private static final float SPAN = 3.6f, RISE = 0.36f;
    /** Eyes of the animals, where they differ from the usual place: animal, distance from the middle, height, radius. */
    private static final float[][] EYE = {{Look.CAPYBARA, 0.5f, 0.36f, 0.15f}, {Look.BUNNY, 0.4f, 0.2f, 0.2f}, {Look.FROG, 0.47f, 0.62f, 0.22f}, {Look.AXOLOTL, 0.58f, 0.14f, 0.13f}, {Look.PENGUIN, 0.35f, 0.22f, 0.17f},
            {Look.OWL, 0.37f, 0.2f, 0.25f}, {Look.KOALA, 0.44f, 0.22f, 0.16f}, {Look.HEDGEHOG, 0.34f, 0.16f, 0.17f}, {Look.CROCODILE, 0.4f, 0.6f, 0.2f}, {Look.SHARK, 0.52f, 0.24f, 0.15f}, {Look.UNICORN, 0.42f, 0.22f, 0.2f},
            {Look.ELEPHANT, 0.42f, 0.18f, 0.13f}, {Look.ALIEN, 0.43f, 0.16f, 0.3f}, {Look.PIG, 0.42f, 0.24f, 0.16f}, {Look.COW, 0.42f, 0.26f, 0.18f}, {Look.MOUSE, 0.36f, 0.2f, 0.18f}, {Look.HAMSTER, 0.38f, 0.22f, 0.18f},
            {Look.CHICKEN, 0.38f, 0.24f, 0.16f}, {Look.OCTOPUS, 0.38f, 0.12f, 0.2f}};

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
    private static void lay(Canvas c, Bitmap b, String name, float dx, float dz, float sx, Paint p) {
        if (b == null) return;
        int[] at = places.get(name);
        float u = SPAN / at[2], mid = SPAN / 2;
        float l = at[0] * u - mid, r = l + b.getWidth() * u, t = at[1] * u;
        R.set((mid + l * sx + dx) / SPAN, (t - dz) / SPAN, (mid + r * sx + dx) / SPAN, (t + b.getHeight() * u - dz) / SPAN);
        c.drawBitmap(b, null, R, p);
        b.recycle();
    }

    private static void lay(Canvas c, String name, Paint p) {
        lay(c, load(name), name, 0, 0, 1, p);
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
        lay(c, o, dark, 0, 0, 1, PIC);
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

    /** How much higher than usual a hat sits. */
    private static float lift(int animal) {
        switch (animal) {
            case Look.OCTOPUS: return 0.42f;
            case Look.ALIEN: return 0.18f;
            case Look.LION: return 0.16f;
            case Look.AXOLOTL: return -0.2f;
            case Look.CROCODILE: return -0.1f;
            case Look.FROG: return -0.04f;
            default: return 0;
        }
    }

    /** Tail, paws, clothes and what is worn on the back or round the neck. */
    private static void trunk(Canvas c, Look k, boolean rear) {
        String limbs = "limbs_" + ANIMAL[k.animal];
        boolean pack = k.extra == 8 || k.extra == 16 || k.extra == 17, neck = k.extra == 3 || k.extra == 4 || k.extra == 12 || k.extra == 15;
        Paint fur = fur(k);
        if (rear) {
            clothes(c, k.wear, Look.PAINT[k.color], true);
            lay(c, limbs + "_rear", fur);
            if (pack || k.extra == 4) lay(c, "extra_" + k.extra + "_rear", PIC);
            return;
        }
        if (pack) lay(c, "extra_" + k.extra, PIC);
        lay(c, limbs, fur);
        clothes(c, k.wear, Look.PAINT[k.color], false);
        // the chin would hide them
        String around = "extra_" + k.extra;
        if (neck) lay(c, load(around), around, 0, k.extra == 3 ? -0.26f : k.extra == 4 ? -0.12f : -0.06f, 1, PIC);
    }

    /** Head, hat and what is worn on the face. face is a number of FACE, or -1 from behind. */
    private static void head(Canvas c, Look k, int face) {
        String head = "head_" + ANIMAL[k.animal] + "_" + (face < 0 ? "rear" : FACE[face]);
        float ex = 0.38f, ez = 0.2f, er = 0.24f;
        for (float[] e : EYE) if (e[0] == k.animal) {
            ex = e[1];
            ez = e[2];
            er = e[3];
        }
        lay(c, head, fur(k));
        if (k.fur != 0 && (face == 0 || face == 3)) {
            // open eyes are not dyed; the camera looks down a little, so they appear lower
            Path eyes = new Path();
            float r = er * (face == 3 ? 1.02f : 0.95f), z = ez - 0.064f;
            for (int q = -1; q <= 1; q += 2) eyes.addCircle(0.5f + q * ex / SPAN, 0.5f - (z - RISE) / SPAN, r / SPAN, Path.Direction.CW);
            c.save();
            c.clipPath(eyes);
            if (face == 0) c.clipRect(0, 0.5f - (z + er * (k.animal == Look.CAPYBARA ? 0.3f : 0.72f) - RISE) / SPAN, 1, 1);
            lay(c, head, PIC);
            c.restore();
        }
        String extra = "extra_" + k.extra, hat = "hat_" + k.hat + (face < 0 ? "_rear" : "");
        boolean wide = k.extra == 1 || k.extra == 2 || k.extra == 10 || k.extra == 13 || k.extra == 14;
        if (face >= 0) {
            if (wide) lay(c, load(extra), extra, 0, ez - 0.2f, ex / 0.38f, PIC);
            else if (k.extra == 6 || k.extra == 7) lay(c, load(extra), extra, ex - 0.38f, ez - 0.2f, 1, PIC);
            else if (k.extra == 5 || k.extra == 11) lay(c, extra, PIC);
        }
        if (k.hat > 0) lay(c, load(hat), hat, 0, k.hat == 20 || k.hat == 26 ? 0 : lift(k.animal), 1, PIC);
        if (k.extra == 9) lay(c, extra + (face < 0 ? "_rear" : ""), PIC);
    }

    // ---------------------------------------------------------------- finished pictures

    private static final int SMALL = 238, LARGE = 448, KEEP = 40, KEEP_LARGE = 9;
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

    static void draw(Canvas c, Look k, float x, float y, float r, float lx, float ly, int mood) {
        boolean large = r * res > 105, blink = mood == CALM && (time + k.color * 1.7f + k.animal) % 3.4f < 0.12f;
        int f = blink ? 4 : face(mood);
        float w = r * SPAN / 2;
        Bitmap trunk = get(k, 0, large), head;
        // a blink is not worth a wait
        if (blink && find(id(k, 3 + f), large) < 0 && Math.abs(time - made) < 0.3f) f = 0;
        head = get(k, 3 + f, large);
        Toon.pose(c, k, trunk, head, x, y - r * RISE, w, x, y, r, lx, ly, mood);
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
