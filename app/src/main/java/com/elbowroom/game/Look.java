package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.Random;

/**
 * What a character looks like: an animal in clothes of the player's colour. Everything but the eyes
 * and the mouth is painted once, in detail, into two small pictures (behind and in front of the
 * face); only the face is drawn live.
 */
public final class Look {
    public static final int[] PAINT = {0xFFFF4B55, 0xFF2F8BFF, 0xFF34C26A, 0xFFFFC22E, 0xFFA05CFF, 0xFFFF6FBE, 0xFFFF8A30, 0xFF16C2B6, 0xFFEFF2FA, 0xFF4A4C69,
            0xFFA8693E, 0xFFB4E033, 0xFF4B5BFF, 0xFFE0388F};
    public static final int FOX = 0, CAT = 1, CAPYBARA = 2, RACCOON = 3, PANDA = 4, RED_PANDA = 5, WOLF = 6, SHIBA = 7, TIGER = 8, BUNNY = 9, BEAR = 10, FROG = 11, AXOLOTL = 12,
            PENGUIN = 13, OWL = 14, DRAGON = 15, LION = 16, KOALA = 17, HEDGEHOG = 18, CROCODILE = 19, SHARK = 20, UNICORN = 21, ELEPHANT = 22, ALIEN = 23,
            FIRE_FOX = 24, MONKEY = 25, PIG = 26, COW = 27, MOUSE = 28, HAMSTER = 29, CHICKEN = 30, OCTOPUS = 31;
    public static final int ANIMALS = 32, EYES = 7, FURS = 8, HATS = 40, EXTRAS = 18, WEARS = 16;
    public static final String[] ANIMAL_NAME = {"FOX", "CAT", "CAPYBARA", "RACCOON", "PANDA", "RED PANDA", "WOLF", "SHIBA", "TIGER", "BUNNY", "BEAR", "FROG", "AXOLOTL", "PENGUIN", "OWL", "DRAGON",
            "LION", "KOALA", "HEDGEHOG", "CROCODILE", "SHARK", "UNICORN", "ELEPHANT", "ALIEN",
            "FIRE FOX", "MONKEY", "PIG", "COW", "MOUSE", "HAMSTER", "CHICKEN", "OCTOPUS"};
    public static final String[] HAT_NAME = {"NO HAT", "CROWN", "TOP HAT", "PARTY HAT", "PROPELLER", "CHEF", "VIKING", "COWBOY", "FLOWER", "USHANKA", "SANTA", "TUBETEIKA",
            "PIRATE", "WIZARD", "SOMBRERO", "GRADUATE", "HALO", "HARD HAT", "ICE CREAM", "PINEAPPLE", "SPACE HELMET", "SAMURAI", "CAP", "BEANIE", "MANDARIN", "NINJA BAND", "MOTO HELMET", "HORNS",
            "BERET", "BANDANA", "BUNNY EARS", "MUSHROOM", "SAILOR", "POLICE", "ANTLERS", "LEGIONARY", "BURNING", "DISCO BALL", "FLYING SAUCER", "DIAMOND CROWN"};
    public static final String[] EXTRA_NAME = {"NOTHING", "GLASSES", "SHADES", "BOW TIE", "SCARF", "MOUSTACHE", "MONOCLE", "EYE PATCH", "CAPE", "HEADPHONES", "MASK", "BEARD", "MEDAL", "CYBER VISOR", "HEART GLASSES", "GOLD CHAIN", "WINGS", "JET PACK"};
    public static final String[] EYES_NAME = {"ROUND", "BIG", "CHILL", "SPARKLY", "BUTTONS", "COOL", "FIERCE"};
    public static final String[] FUR_NAME = {"NATURAL", "SNOW", "MIDNIGHT", "GOLD", "ROSE", "MINT", "LAVA", "MY COLOUR"};
    public static final String[] WEAR_NAME = {"HOODIE", "T-SHIRT", "BOMBER", "TRACKSUIT", "ARMOUR", "NINJA", "SPACE SUIT", "TUXEDO", "PUFFER", "OVERALLS", "HAWAII", "CYBER", "FOOTBALL", "PIRATE", "HERO", "ROYAL"};

    public int color, animal, eyes, fur, hat, extra, wear;

    /** Looks of the four players. */
    public static final Look[] of = {first(0), first(1), first(2), first(3)};

    public Look(int color, int animal, int eyes, int fur, int hat, int extra, int wear) {
        this.color = color;
        this.animal = animal;
        this.eyes = eyes;
        this.fur = fur;
        this.hat = hat;
        this.extra = extra;
        this.wear = wear;
    }

    /** What player i wears when the app is new. */
    static Look first(int i) {
        return i == 0 ? new Look(0, FOX, 0, 0, 0, 0, 0) : i == 1 ? new Look(1, CAT, 5, 2, 0, 9, 2) : i == 2 ? new Look(2, CAPYBARA, 2, 0, 24, 0, 1) : new Look(3, RACCOON, 0, 0, 22, 0, 8);
    }

    public Look copy() {
        return new Look(color, animal, eyes, fur, hat, extra, wear);
    }

    public int pack() {
        // The newer animals, hats and extras put their highest bit where older versions left a gap.
        return color | (animal & 15) << 4 | (animal >> 4) << 29 | eyes << 8 | (hat >> 5) << 11 | fur << 12 | (extra >> 4) << 15 | (hat & 31) << 16 | (extra & 15) << 21 | wear << 25;
    }

    public static Look unpack(int v) {
        return new Look((v & 15) % PAINT.length, ((v >> 4 & 15) | (v >> 29 & 1) << 4) % ANIMALS, (v >> 8 & 7) % EYES, (v >> 12 & 7) % FURS, ((v >> 16 & 31) | (v >> 11 & 1) << 5) % HATS,
                ((v >> 21 & 15) | (v >> 15 & 1) << 4) % EXTRAS, (v >> 25 & 15) % WEARS);
    }

    public static Look random(Random r, int hats, int extras) {
        return new Look(r.nextInt(PAINT.length), r.nextInt(ANIMALS), r.nextInt(EYES), r.nextInt(3) > 0 ? 0 : r.nextInt(FURS), r.nextInt(4) == 0 ? 0 : r.nextInt(hats), r.nextInt(2) == 0 ? 0 : r.nextInt(extras), r.nextInt(WEARS));
    }

    /** Makes player i's colour follow the look, everywhere in the game. */
    public static void apply(int i) {
        int c = PAINT[of[i].color];
        COL[i] = c;
        DARK[i] = shade(c, 0.3f);
        LIGHT[i] = light(c, 0.62f);
    }

    // ---------------------------------------------------------------- species

    /** Fur, light parts, dark parts. */
    private static final int[][] TONE = {
            {0xFFF27F30, 0xFFFFF4E6, 0xFF4E2E26}, {0xFF7F88A3, 0xFFF0F2FA, 0xFF474E68}, {0xFFB47D4C, 0xFFD8AD7C, 0xFF6A4529}, {0xFF9DA3B4, 0xFFF4F5FA, 0xFF363A4C},
            {0xFFF8F6F3, 0xFFFFFFFF, 0xFF2C2C3C}, {0xFFCF5427, 0xFFFFEBD6, 0xFF4C2320}, {0xFF7485A6, 0xFFF1F5FC, 0xFF3E4A68}, {0xFFEAA455, 0xFFFFF8EC, 0xFFB06F30},
            {0xFFF7952B, 0xFFFFF8EA, 0xFF2B2136}, {0xFFECE2DA, 0xFFFFFFFF, 0xFFFF9FB2}, {0xFF90603E, 0xFFDDB48E, 0xFF5A3724}, {0xFF66BE45, 0xFFE4F7B8, 0xFF37812E},
            {0xFFFFB0C6, 0xFFFFE8EE, 0xFFEE5C8A}, {0xFF2D3956, 0xFFFFFFFF, 0xFFFFAE2A}, {0xFF9B7450, 0xFFF7E6C8, 0xFF5B402B}, {0xFF3AAE8B, 0xFFFFECAE, 0xFF1C6A58},
            {0xFFF4B653, 0xFFFFF4DC, 0xFFA9542A}, {0xFF9DA8BC, 0xFFE9EEF6, 0xFF4E586E}, {0xFFF0CDA2, 0xFFFFF2E0, 0xFF6B4638}, {0xFF63AD4C, 0xFFEAF2B4, 0xFF2F6E38},
            {0xFF6E90BE, 0xFFF6FAFF, 0xFF39558A}, {0xFFF9F2FF, 0xFFFFFFFF, 0xFFB189FF}, {0xFF9DA4BE, 0xFFC9CDE0, 0xFF69708C}, {0xFF90E263, 0xFFDCFFC6, 0xFF3C8E4C},
            {0xFFF2501E, 0xFFFFE08A, 0xFF5A1018}, {0xFF9A6240, 0xFFF5D0A4, 0xFF5A3422}, {0xFFFFA6BC, 0xFFFFD0DA, 0xFFE0708E}, {0xFFF8F4F0, 0xFFFFC2C8, 0xFF4A3A44},
            {0xFFA9AEC2, 0xFFFFC0CE, 0xFF6A7088}, {0xFFF2AE62, 0xFFFFF6E6, 0xFFB87434}, {0xFFFFFBF2, 0xFFFFFFFF, 0xFFE8394A}, {0xFFB070E8, 0xFFE8CCFF, 0xFF7A3FC0}};
    private static final int[] IRIS = {0xFFE89A1E, 0xFF4FD07A, 0xFF7A4A28, 0xFF5AA8E8, 0xFF6A4A3A, 0xFFB0702E, 0xFF6FD0FF, 0xFF6A3F22, 0xFFF0C22E, 0xFFE0607A, 0xFF6A4228, 0xFFFFC23A, 0xFF3A4A8A,
            0xFF4A8AE0, 0xFFFFB31F, 0xFFFF5A3A, 0xFFE0A020, 0xFF6A4A38, 0xFF5A3A2C, 0xFFFFD23F, 0xFF3F62A0, 0xFFE05ACF, 0xFF5A7AB8, 0xFF2E5A6A,
            0xFFFFD21A, 0xFF6A4028, 0xFF4A6AA0, 0xFF5A3A2C, 0xFF3A3A50, 0xFF5A3A2A, 0xFFE08A20, 0xFF5A2A9A};
    /** Where the eyes and the mouth sit, for a body of radius 1. */
    private static final float[] EX = {0.37f, 0.36f, 0.50f, 0.37f, 0.38f, 0.38f, 0.37f, 0.36f, 0.37f, 0.36f, 0.36f, 0.48f, 0.52f, 0.33f, 0.36f, 0.38f, 0.37f, 0.42f, 0.34f, 0.44f, 0.50f, 0.38f, 0.42f, 0.42f, 0.37f, 0.30f, 0.40f, 0.42f, 0.36f, 0.37f, 0.36f, 0.36f};
    private static final float[] EY = {-0.20f, -0.20f, -0.36f, -0.18f, -0.18f, -0.18f, -0.22f, -0.20f, -0.20f, -0.16f, -0.22f, -0.62f, -0.12f, -0.22f, -0.22f, -0.26f, -0.18f, -0.16f, -0.12f, -0.66f, -0.16f, -0.20f, -0.24f, -0.16f, -0.20f, -0.16f, -0.20f, -0.26f, -0.12f, -0.16f, -0.20f, -0.12f};
    private static final float[] MY = {0.34f, 0.30f, 0.46f, 0.34f, 0.34f, 0.32f, 0.36f, 0.34f, 0.32f, 0.32f, 0.36f, 0.12f, 0.20f, 0.10f, 0.08f, 0.32f, 0.34f, 0.44f, 0.36f, 0.32f, 0.26f, 0.40f, 0.34f, 0.40f, 0.34f, 0.38f, 0.44f, 0.50f, 0.34f, 0.32f, 0.10f, 0.30f};

    /** Colours of this animal in its fur variant: {fur, light, dark}. */
    /** Colour of the fur. */
    public int coat() {
        return tones()[0];
    }

    int[] tones() {
        int[] t = TONE[animal].clone();
        int f, l, d;
        switch (fur) {
            case 1: f = 0xFFF3F6FC; l = 0xFFFFFFFF; d = 0xFFA9B6CE; break;
            case 2: f = 0xFF3B3F5C; l = 0xFF8A90B4; d = 0xFF1E2036; break;
            case 3: f = 0xFFF5BE3A; l = 0xFFFFF3C0; d = 0xFFA8701A; break;
            case 4: f = 0xFFFF9EC0; l = 0xFFFFE9F1; d = 0xFFC4507E; break;
            case 5: f = 0xFF62D3B4; l = 0xFFE4FFF4; d = 0xFF237A68; break;
            case 6: f = 0xFF3A2430; l = 0xFFFF9A3A; d = 0xFFFF5A26; break;
            case 7: f = PAINT[color]; l = light(f, 0.72f); d = shade(f, 0.5f); break;
            default: return t;
        }
        if (animal == PANDA && fur != 6) {
            // A panda is light with dark parts, whatever the paint.
            t[0] = light(f, 0.55f);
            t[1] = WHITE;
            t[2] = shade(d, 0.25f);
            return t;
        }
        t[0] = f;
        t[1] = l;
        if (animal != PENGUIN && animal != CHICKEN) t[2] = d;
        if (animal == COW) t[1] = 0xFFFFC2C8;
        return t;
    }

    // ---------------------------------------------------------------- brush for the pictures

    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG), EDGE = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        EDGE.setStyle(Paint.Style.STROKE);
        EDGE.setStrokeJoin(Paint.Join.ROUND);
        EDGE.setStrokeCap(Paint.Cap.ROUND);
    }

    /** Closed curve through the points. */
    private static Path curve(float... p) {
        int n = p.length / 2;
        Path q = new Path();
        q.moveTo(p[0], p[1]);
        for (int i = 0; i < n; i++) {
            int a = (i + n - 1) % n, b = i, d = (i + 1) % n, e = (i + 2) % n;
            q.cubicTo(p[b * 2] + (p[d * 2] - p[a * 2]) / 6, p[b * 2 + 1] + (p[d * 2 + 1] - p[a * 2 + 1]) / 6,
                    p[d * 2] - (p[e * 2] - p[b * 2]) / 6, p[d * 2 + 1] - (p[e * 2 + 1] - p[b * 2 + 1]) / 6, p[d * 2], p[d * 2 + 1]);
        }
        q.close();
        return q;
    }

    /** Mirrors a right half, given from top to bottom, into a whole outline. */
    private static float[] both(float... h) {
        int n = h.length / 2, top = h[0] == 0 ? 1 : 0, bot = h[n * 2 - 2] == 0 ? 1 : 0, m = n * 2 - top - bot, k = 0;
        float[] p = new float[m * 2];
        for (int i = 0; i < n; i++) {
            p[k++] = h[i * 2];
            p[k++] = h[i * 2 + 1];
        }
        for (int i = n - 1 - bot; i >= top; i--) {
            p[k++] = -h[i * 2];
            p[k++] = h[i * 2 + 1];
        }
        return p;
    }

    private static float[] side(int s, float... p) {
        float[] q = p.clone();
        if (s < 0) for (int i = 0; i < q.length; i += 2) q[i] = -q[i];
        return q;
    }

    private static final RectF BOX = new RectF();

    /** Outlined shape with light from above. */
    private static void shape(Canvas c, int col, float... p) {
        Path q = curve(p);
        EDGE.setColor(edge(col));
        EDGE.setStrokeWidth(6.6f);
        c.drawPath(q, EDGE);
        paint(c, q, light(col, 0.16f), shade(col, 0.17f));
    }

    /** Shape without an outline. */
    private static void patch(Canvas c, int col, float... p) {
        paint(c, curve(p), light(col, 0.1f), shade(col, 0.07f));
    }

    private static void paint(Canvas c, Path q, int top, int bot) {
        q.computeBounds(BOX, true);
        FILL.setShader(new LinearGradient(0, BOX.top, 0, BOX.bottom, top, bot, Shader.TileMode.CLAMP));
        c.drawPath(q, FILL);
        FILL.setShader(null);
    }

    /** Fills inside a clip: markings that end where the head ends. */
    private static void inside(Canvas c, float[] clip) {
        c.save();
        c.clipPath(curve(clip));
    }

    // ---------------------------------------------------------------- pictures

    static final int SPRITES = 18, BW = 236, BH = 262, HUGE = 3;
    /** Radius of the body inside a picture, and the position of its centre. */
    static final float BR = 66, BX = BW / 2f, BY = 162;
    private static final long[] key = new long[SPRITES];
    private static final Bitmap[] back = new Bitmap[SPRITES], front = new Bitmap[SPRITES];
    private static final long[] used = new long[SPRITES];
    private static long clock;
    private static final Paint IMG = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final RectF R = new RectF();

    /** Finds or paints the pictures of a look. The last slots are big ones, for close-ups. */
    private static int sprite(Look k, boolean close, boolean rear) {
        long id = (k.pack() & 0xFFFFFFFFL) + 1 | (rear ? 1L << 36 : 0) | (long) (Toon.head() ? Toon.style : 0) << 40;
        int from = close ? SPRITES - HUGE : 0, to = close ? SPRITES : SPRITES - HUGE, old = from;
        for (int i = from; i < to; i++) {
            if (key[i] == id) {
                used[i] = ++clock;
                return i;
            }
            if (used[i] < used[old]) old = i;
        }
        int z = close ? 2 : 1;
        if (back[old] == null) {
            back[old] = Bitmap.createBitmap(BW * z, BH * z, Bitmap.Config.ARGB_8888);
            front[old] = Bitmap.createBitmap(BW * z, BH * z, Bitmap.Config.ARGB_8888);
        }
        key[old] = id;
        used[old] = ++clock;
        float keep = res, time0 = time;
        res = BR * z / 50;
        Bitmap body = Bitmap.createBitmap(BW * z, BH * z, Bitmap.Config.ARGB_8888);
        front[old].eraseColor(0);
        back[old].eraseColor(0);
        for (int layer = 0; layer < 2; layer++) {
            Canvas c = new Canvas(layer == 0 ? body : front[old]);
            c.scale(z, z);
            c.translate(BX, BY);
            c.scale(BR / 50, BR / 50);
            if (Toon.head()) {
                // body and clothes only; the head is a picture
                if (layer == 0 && !Toon.whole(k.animal)) k.trunk(c, rear);
            } else if (rear) {
                if (layer == 0) k.rear(c);
                else k.hat(c, k.hat, 0, k.hatY(), 47);
            } else if (layer == 0) k.body(c);
            else k.outfit(c);
        }
        coat(body, z, k.animal);
        if (Toon.head()) Toon.put(k, body, front[old], z, rear);
        else lamp(front[old], z, 0.5f);
        // A rim in the player's colour around everything keeps look-alikes apart, even when small.
        Canvas c = new Canvas(back[old]);
        Paint rim = new Paint(Paint.FILTER_BITMAP_FLAG);
        rim.setColor(light(PAINT[k.color], 0.2f));
        Bitmap a = body.extractAlpha(), b = front[old].extractAlpha();
        for (int q = 0; q < 16; q++) {
            float dx = (float) Math.cos(q * Math.PI / 8) * 4.6f * z, dy = (float) Math.sin(q * Math.PI / 8) * 4.6f * z;
            c.drawBitmap(a, dx, dy, rim);
            if (!Toon.head()) c.drawBitmap(b, dx, dy, rim);
        }
        c.drawBitmap(body, 0, 0, null);
        if (Toon.head()) {
            // a head that moves takes its rim along
            Canvas h = new Canvas(front[old]);
            rim.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_OVER));
            for (int q = 0; q < 16; q++) h.drawBitmap(b, (float) Math.cos(q * Math.PI / 8) * 4.6f * z, (float) Math.sin(q * Math.PI / 8) * 4.6f * z, rim);
        }
        a.recycle();
        b.recycle();
        body.recycle();
        res = keep;
        time = time0;
        return old;
    }

    private static final Paint ON = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    static {
        ON.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_ATOP));
        ON.setStrokeCap(Paint.Cap.ROUND);
    }

    /** Fur, feathers or scales over the painted body, then light. Only what is already painted takes the colour. */
    private static void coat(Bitmap b, int z, int animal) {
        Canvas c = new Canvas(b);
        c.scale(z, z);
        java.util.Random r = new java.util.Random(animal * 7 + 1);
        boolean smooth = animal == FROG || animal == AXOLOTL || animal == SHARK || animal == ALIEN || animal == ELEPHANT || animal == PIG || animal == OCTOPUS, scales = animal == CROCODILE || animal == DRAGON, down = animal == PENGUIN || animal == OWL || animal == CHICKEN;
        ON.setStyle(Paint.Style.STROKE);
        if (scales) {
            ON.setStrokeWidth(1);
            for (int j = 0; j < 38; j++) for (int i = 0; i < 34; i++) {
                float x = i * 7 + j % 2 * 3.5f, y = j * 6.6f;
                ON.setColor(0x2E081018);
                R.set(x - 3.6f, y - 4, x + 3.6f, y + 3);
                c.drawArc(R, 10, 160, false, ON);
                ON.setColor(0x26FFFFFF);
                R.offset(0, -1);
                c.drawArc(R, 200, 100, false, ON);
            }
        } else if (smooth) {
            ON.setStyle(Paint.Style.FILL);
            for (int k = 0; k < 90; k++) {
                float x = r.nextFloat() * BW, y = r.nextFloat() * BH, q = 1 + r.nextFloat() * 3.2f;
                ON.setColor(k % 2 == 0 ? 0x1CFFFFFF : 0x1A081020);
                c.drawCircle(x, y, q, ON);
            }
        } else {
            // hairs grow away from the nose and hang down a little
            for (int k = 0; k < 3400; k++) {
                float x = r.nextFloat() * BW, y = 20 + r.nextFloat() * (BH - 30), dx = x - BX;
                // clothes have no hair
                if (y > BY + 27 && dx < 46 && dx > -60) continue;
                float dy = y - BY + 6, l = (float) Math.sqrt(dx * dx + dy * dy) + 1, len = (down ? 3 : 4.4f) + r.nextFloat() * 3.4f;
                float vx = dx / l + (r.nextFloat() - 0.5f) * 0.7f, vy = dy / l + 0.55f + (r.nextFloat() - 0.5f) * 0.6f;
                ON.setStrokeWidth(0.75f + r.nextFloat() * 0.5f);
                ON.setColor(k % 2 == 0 ? 0x28FFFFFF : 0x201B0A20);
                c.drawLine(x, y, x + vx * len, y + vy * len, ON);
            }
        }
        lamp(b, z, 1);
    }

    /** One lamp for body and clothes: warm from the upper left, cool shade at the lower right, a thin bright line where the sky catches the edge. */
    private static void lamp(Bitmap b, int z, float k) {
        Canvas c = new Canvas(b);
        c.scale(z, z);
        ON.setStyle(Paint.Style.FILL);
        ON.setColor(0xFF000000);
        ON.setShader(new android.graphics.RadialGradient(BX - 34, BY - 58, 120, new int[]{alpha(0xFFFFF4D8, 0.3f * k), 0x00FFF4D8}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, BW, BH, ON);
        ON.setShader(new android.graphics.RadialGradient(BX - 22, BY - 30, 175, new int[]{0x001A1048, 0x001A1048, alpha(0xFF1A1048, 0.32f * k)}, new float[]{0, 0.45f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, BW, BH, ON);
        ON.setShader(null);
    }

    /** Draws a character in the style that was chosen. */
    public static void draw(Canvas c, Look k, float x, float y, float r, float lx, float ly, int mood) {
        if (Toon.style == Toon.LIVE && Live.there()) Live.draw(c, k, x, y, r, lx, ly, mood);
        else if (Toon.style == 0 || Toon.style == Toon.LIVE) own(c, k, x, y, r, lx, ly, mood);
        else if (Toon.head()) {
            int i = sprite(k, r * res > 105, false);
            Toon.draw(c, k, back[i], front[i], x, y, r, lx, ly, mood);
        } else Toon.copy(c, k, x, y, r, mood, false);
    }

    /** Clothes, paws and tail without a head. */
    private void trunk(Canvas c, boolean rear) {
        int[] t = tones();
        int col = PAINT[color];
        if (!rear) {
            if (extra == 8) shape(c, 0xFFD8344F, both(0, 14, 24, 14, 40, 34, 58, 56, 34, 52, 16, 58, 0, 53));
            if (wear == 14) shape(c, light(col, 0.12f), both(0, 14, 24, 14, 42, 36, 54, 57, 32, 53, 14, 59, 0, 54));
            if (extra == 16) wings(c);
            if (extra == 17) pack(c);
        }
        tail(c, t[0], t[1], t[2]);
        for (int s = -1; s <= 1; s += 2) shape(c, wear == 4 ? 0xFF8A93AE : t[0], side(s, 7, 46, 18, 43, 27, 50, 25, 58, 13, 59, 5, 55));
        clothes(c, t[0], t[1], t[2], col);
        if (rear) {
            patch(c, col, both(0, 14, 18, 16, 26, 29, 25, 45, 13, 51, 0, 52));
            line(c, 0, 30, 0, 50, 3, shade(col, 0.2f));
            if (extra == 16) wings(c);
            if (extra == 17) pack(c);
        } else if (extra == 4) {
            int sc = 0xFFF2F4FB;
            shape(c, sc, both(0, 24, 24, 21, 33, 27, 24, 35, 0, 38));
            shape(c, sc, 12, 32, 24, 34, 26, 52, 14, 53);
            for (int s = -2; s <= 2; s++) line(c, s * 12 - 2, 27, s * 12 + 1, 35, 3.4f, col);
        }
    }

    /** Hat and extras for a head that is a picture. */
    void dress(Canvas c) {
        outfit(c);
    }

    /** Our own drawing. */
    static void own(Canvas c, Look k, float x, float y, float r, float lx, float ly, int mood) {
        int i = sprite(k, r * res > 105, false);
        float s = r / BR;
        R.set(x - BX * s, y - BY * s, x + (BW - BX) * s, y + (BH - BY) * s);
        c.drawBitmap(back[i], null, R, IMG);
        if (k.hat != 26) k.face(c, x, y, r, lx, ly, mood);
        R.set(x - BX * s, y - BY * s, x + (BW - BX) * s, y + (BH - BY) * s);
        c.drawBitmap(front[i], null, R, IMG);
        if (k.hat == 4) {
            float w = (float) Math.cos(time * 16) * r * 0.62f, py = y - r * 1.52f;
            line(c, x - w, py, x + w, py, r * 0.2f, INK);
            line(c, x - w, py, x + w, py, r * 0.12f, 0xFF4FB4FF);
        }
    }

    /** The same character seen from behind. */
    public static void drawRear(Canvas c, Look k, float x, float y, float r) {
        if (Toon.style == Toon.LIVE && Live.there()) Live.rear(c, k, x, y, r);
        else if (Toon.style > 0 && !Toon.head() && Toon.style != Toon.LIVE) Toon.copy(c, k, x, y, r, CALM, true);
        else ownRear(c, k, x, y, r);
    }

    static void ownRear(Canvas c, Look k, float x, float y, float r) {
        int i = sprite(k, r * res > 105, true);
        float s = r / BR;
        R.set(x - BX * s, y - BY * s, x + (BW - BX) * s, y + (BH - BY) * s);
        c.drawBitmap(back[i], null, R, IMG);
        c.drawBitmap(front[i], null, R, IMG);
    }

    // ---------------------------------------------------------------- the animal

    private void rear(Canvas c) {
        int[] t = tones();
        int f = t[0], l = t[1], d = t[2], col = PAINT[color];
        for (int s = -1; s <= 1; s += 2) shape(c, f, side(s, 7, 46, 18, 43, 27, 50, 25, 58, 13, 59, 5, 55));
        clothes(c, f, l, d, col);
        // plain cloth on the back
        int cloth = wear == 4 ? 0xFFAEB8D0 : wear == 6 ? 0xFFF1F4FB : wear == 7 || wear == 11 ? 0xFF2F2C48 : wear == 13 ? 0xFF7A2E3A : wear == 15 ? 0xFFF2C24A : col;
        patch(c, cloth, both(0, 14, 18, 16, 26, 29, 25, 45, 13, 51, 0, 52));
        if (extra == 8) shape(c, 0xFFD8344F, both(0, 14, 24, 14, 36, 34, 44, 56, 26, 52, 12, 58, 0, 53));
        else if (wear == 14) shape(c, light(col, 0.12f), both(0, 14, 24, 14, 38, 34, 46, 56, 28, 52, 12, 58, 0, 53));
        else if (wear == 12) text(c, String.valueOf(7 + color), 0, 37, 22, WHITE);
        else line(c, 0, 30, 0, 50, 3, shade(cloth, 0.2f));
        if (extra == 16) wings(c);
        if (extra == 17) pack(c);
        ears(c, f, l, d);
        for (int s = -1; s <= 1; s += 2) if (animal == FOX || animal == FIRE_FOX || animal == WOLF || animal == CAT || animal == SHIBA) patch(c, f, side(s, 22, -40, 33, -66, 42, -50, 42, -26));
        float[] sk = skull();
        shape(c, f, sk);
        inside(c, sk);
        if (animal == TIGER || animal == RACCOON) for (int k = 0; k < 3; k++) line(c, -26 + k * 4, -26 + k * 17, 26 - k * 4, -26 + k * 17, 6, d);
        if (animal == PENGUIN || animal == OWL) patch(c, f, sk);
        if (animal == LION || animal == HEDGEHOG) patch(c, d, both(0, -60, 40, -50, 60, 0, 30, 30, 0, 44));
        if (animal == HEDGEHOG) for (int k = 0; k < 16; k++) line(c, -34 + k * 37 % 68, -34 + k * 23 % 58, -34 + k * 37 % 68, -24 + k * 23 % 58, 4, light(d, 0.3f));
        if (animal == UNICORN) for (int k = 0; k < 3; k++) line(c, 0, -44 + k * 26, 0, -24 + k * 26, 13, k == 0 ? 0xFFFF8AD0 : k == 1 ? 0xFFFFE58A : 0xFF8FC8FF);
        if (animal == CROCODILE) for (int k = 0; k < 4; k++) poly(c, d, -7, -26 + k * 14, 7, -26 + k * 14, 0, -38 + k * 14);
        glow(c, -14, -34, 42, 0x3CFFFFFF);
        glow(c, 6, 44, 46, 0x30201038);
        c.restore();
        tail(c, f, l, d);
    }

    /** Outline of the head, right half. */
    private float[] skull() {
        switch (animal) {
            case FOX:
            case FIRE_FOX: return both(0, -47, 20, -46, 37, -34, 45, -14, 55, 4, 41, 10, 27, 22, 12, 31, 0, 33);
            case CAT: return both(0, -45, 23, -43, 40, -29, 47, -8, 45, 10, 31, 25, 13, 31, 0, 31);
            case CAPYBARA: return both(0, -45, 22, -44, 35, -34, 41, -14, 42, 10, 38, 27, 24, 36, 0, 37);
            case RACCOON: return both(0, -45, 22, -44, 38, -31, 46, -12, 56, 2, 43, 13, 27, 25, 11, 32, 0, 33);
            case PANDA:
            case BEAR: return both(0, -47, 24, -45, 42, -30, 49, -8, 46, 13, 32, 28, 14, 34, 0, 34);
            case RED_PANDA: return both(0, -45, 24, -43, 41, -29, 49, -9, 50, 8, 34, 24, 14, 31, 0, 32);
            case WOLF: return both(0, -48, 20, -46, 36, -34, 44, -16, 54, -6, 45, 3, 50, 13, 34, 18, 17, 32, 0, 36);
            case SHIBA: return both(0, -45, 22, -43, 40, -30, 47, -9, 48, 9, 34, 25, 14, 32, 0, 33);
            case TIGER: return both(0, -46, 24, -44, 41, -30, 49, -9, 52, 8, 38, 23, 15, 33, 0, 34);
            case BUNNY: return both(0, -43, 20, -41, 37, -27, 44, -6, 43, 12, 29, 27, 12, 32, 0, 32);
            case FROG: return both(0, -30, 24, -33, 46, -22, 53, 0, 45, 20, 24, 31, 0, 33);
            case AXOLOTL: return both(0, -38, 26, -36, 46, -24, 54, -2, 46, 17, 26, 27, 0, 29);
            case PENGUIN: return both(0, -47, 23, -44, 39, -29, 44, -6, 40, 14, 26, 28, 0, 33);
            case LION: return both(0, -45, 23, -43, 39, -30, 46, -9, 45, 10, 33, 26, 14, 33, 0, 34);
            case KOALA: return both(0, -44, 24, -42, 42, -27, 48, -4, 45, 14, 32, 28, 14, 34, 0, 34);
            case HEDGEHOG: return both(0, -40, 22, -38, 39, -25, 45, -4, 43, 12, 26, 28, 10, 33, 0, 33);
            case CROCODILE: return both(0, -34, 22, -36, 40, -26, 45, -6, 44, 14, 32, 28, 14, 34, 0, 34);
            case SHARK: return both(0, -49, 20, -46, 40, -31, 51, -6, 47, 15, 30, 29, 13, 34, 0, 34);
            case UNICORN: return both(0, -45, 20, -43, 35, -30, 41, -8, 38, 10, 32, 27, 16, 36, 0, 37);
            case ELEPHANT: return both(0, -48, 22, -47, 38, -33, 43, -10, 40, 12, 28, 28, 12, 33, 0, 33);
            case PIG:
            case MOUSE:
            case MONKEY: return both(0, -45, 24, -43, 42, -28, 48, -6, 45, 14, 32, 29, 14, 34, 0, 34);
            case COW: return both(0, -46, 22, -45, 37, -33, 41, -10, 38, 10, 34, 27, 16, 36, 0, 37);
            case HAMSTER: return both(0, -43, 24, -41, 41, -28, 49, -6, 54, 11, 41, 28, 16, 34, 0, 34);
            case OCTOPUS: return both(0, -58, 27, -54, 47, -34, 51, -8, 44, 16, 28, 30, 12, 35, 0, 35);
            case ALIEN: return both(0, -54, 26, -51, 48, -33, 53, -8, 40, 14, 22, 30, 9, 36, 0, 36);
            case OWL: return both(0, -41, 22, -44, 41, -34, 48, -10, 44, 12, 29, 27, 0, 33);
            default: return both(0, -45, 21, -43, 36, -30, 42, -12, 45, 6, 35, 22, 17, 32, 0, 33);
        }
    }

    /** Everything behind the face, for a body of radius 50 around the origin. */
    private void body(Canvas c) {
        int[] t = tones();
        int f = t[0], l = t[1], d = t[2], col = PAINT[color];
        if (extra == 8) shape(c, 0xFFD8344F, both(0, 14, 24, 14, 40, 34, 58, 56, 34, 52, 16, 58, 0, 53));
        if (wear == 14) shape(c, light(col, 0.12f), both(0, 14, 24, 14, 42, 36, 54, 57, 32, 53, 14, 59, 0, 54));
        if (extra == 16) wings(c);
        if (extra == 17) pack(c);
        tail(c, f, l, d);
        // feet
        int foot = animal == PENGUIN || animal == CHICKEN ? 0xFFFFAE2A : wear == 4 ? 0xFF8A93AE : wear == 6 ? 0xFFDDE3F0 : wear == 11 || wear == 7 || wear == 13 ? 0xFF2A2740 : wear == 15 ? 0xFFC8902A : wear == 14 ? shade(col, 0.3f) : animal == UNICORN || animal == FOX || animal == FIRE_FOX || animal == MONKEY || animal == COW || animal == RED_PANDA || animal == PANDA || animal == RACCOON ? d : f;
        for (int s = -1; s <= 1; s += 2) shape(c, foot, side(s, 7, 46, 18, 43, 27, 50, 25, 58, 13, 59, 5, 55));
        clothes(c, f, l, d, col);
        ears(c, f, l, d);
        float[] sk = skull();
        shape(c, f, sk);
        inside(c, sk);
        marks(c, f, l, d);
        // soft light from the upper left, soft shade at the chin
        glow(c, -14, -34, 42, 0x3CFFFFFF);
        glow(c, 6, 44, 46, 0x30201038);
        c.restore();
        nose(c, f, l, d);
        if (animal != FROG && animal != PENGUIN && animal != OWL && animal != CROCODILE && animal != ALIEN && animal != CHICKEN) for (int s = -1; s <= 1; s += 2) glow(c, s * EX[animal] * 72, MY[animal] * 50 - 12, 10, 0x66FF5F7E);
        if (extra == 4) {
            int sc = 0xFFF2F4FB;
            shape(c, sc, both(0, 24, 24, 21, 33, 27, 24, 35, 0, 38));
            shape(c, sc, 12, 32, 24, 34, 26, 52, 14, 53);
            for (int s = -2; s <= 2; s++) line(c, s * 12 - 2, 27, s * 12 + 1, 35, 3.4f, col);
        }
    }

    /** Two white wings, for the back. */
    private void wings(Canvas c) {
        for (int s = -1; s <= 1; s += 2) {
            shape(c, 0xFFF4F6FF, side(s, 16, 22, 40, -10, 70, -30, 84, -26, 80, -6, 84, 8, 70, 16, 68, 30, 52, 32, 44, 42, 22, 38));
            for (int k = 0; k < 3; k++) line(c, s * (36 + k * 6), 28 - k * 9, s * (62 + k * 7), 22 - k * 16, 3, 0xFFB9C3E4);
        }
    }

    /** Two bottles that spit fire. */
    private void pack(Canvas c) {
        for (int s = -1; s <= 1; s += 2) {
            shape(c, 0xFFFF9A2E, side(s, 36, 44, 54, 44, 52, 58, 45, 72, 38, 58));
            shape(c, 0xFFFFF0A0, side(s, 41, 46, 50, 46, 46, 60));
            shape(c, 0xFFC9D2E6, side(s, 32, 4, 45, -10, 58, 4, 58, 40, 32, 40));
            shape(c, 0xFFE8455A, side(s, 34, 2, 45, -12, 56, 2, 45, 5));
        }
    }

    private void tail(Canvas c, int f, int l, int d) {
        switch (animal) {
            case CROCODILE:
                shape(c, f, 14, 48, 36, 46, 54, 34, 74, 6, 80, 12, 72, 40, 54, 56, 30, 60);
                for (int k = 0; k < 4; k++) poly(c, d, 48 + k * 7, 40 - k * 9, 54 + k * 7, 26 - k * 10, 57 + k * 7, 32 - k * 9);
                break;
            case SHARK:
                shape(c, f, 14, 46, 38, 44, 56, 30, 60, 6, 74, -8, 72, 18, 84, 34, 66, 38, 46, 54, 28, 57);
                break;
            case UNICORN:
                shape(c, 0xFFFF8AD0, 14, 48, 36, 40, 56, 20, 72, 14, 84, 30, 78, 52, 64, 62, 60, 48, 36, 58);
                patch(c, 0xFF8FC8FF, 30, 50, 56, 34, 70, 26, 76, 38, 70, 54, 62, 48, 46, 52);
                patch(c, 0xFFFFE58A, 40, 50, 60, 38, 70, 40, 66, 52);
                break;
            case FIRE_FOX:
                shape(c, 0xFFE83A14, 16, 48, 38, 48, 52, 32, 49, 12, 57, 18, 55, -8, 67, -32, 71, -10, 79, -14, 79, 14, 72, 38, 58, 53, 34, 57);
                patch(c, 0xFFFF8A1E, 40, 46, 54, 34, 58, 18, 64, -8, 71, 8, 72, 24, 62, 42, 48, 50);
                patch(c, 0xFFFFE27A, 52, 40, 60, 28, 64, 10, 68, 24, 61, 38);
                break;
            case PIG:
                arc(c, 34, 44, 8, 0, 330, 8, edge(f));
                arc(c, 34, 44, 8, 0, 330, 4, f);
                break;
            case MOUSE:
                arc(c, 50, 30, 24, -60, 220, 9, edge(l));
                arc(c, 50, 30, 24, -60, 220, 4.5f, l);
                break;
            case CHICKEN:
                for (int k = 0; k < 3; k++) shape(c, k == 1 ? shade(f, 0.12f) : f, 20, 48, 40 + k * 6, 36 - k * 12, 62 + k * 5, 18 - k * 16, 70 + k * 2, 34 - k * 16, 50, 52 - k * 6, 30, 56);
                break;
            case OCTOPUS:
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) {
                    shape(c, f, side(s, 18, 30 + k * 8, 40, 26 + k * 14, 58, 14 + k * 22, 74, 18 + k * 22, 70, 30 + k * 20, 60, 28 + k * 20, 44, 42 + k * 11, 22, 48 + k * 6));
                    for (int q = 0; q < 3; q++) circ(c, s * (38 + q * 11), 36 + k * 14 - q * 3 + k * q * 2, 2.6f, l);
                }
                break;
            case COW:
            case ELEPHANT:
                line(c, 24, 46, 46, 54, 10, edge(f));
                line(c, 24, 46, 46, 54, 5, f);
                dot(c, 49, 54, 5, d);
                break;
            case HEDGEHOG:
            case KOALA: break;
            case FOX:
            case WOLF:
                shape(c, f, 16, 48, 36, 46, 52, 30, 56, 8, 68, -12, 80, 6, 78, 32, 60, 52, 34, 57);
                patch(c, l, 57, 5, 68, -11, 79, 6, 77, 18, 66, 12);
                break;
            case CAT:
            case LION:
            case MONKEY:
            case TIGER:
                EDGE.setStrokeWidth(17);
                EDGE.setColor(edge(f));
                Path q = new Path();
                q.moveTo(20, 48);
                q.cubicTo(58, 58, 66, 30, 56, 14);
                q.cubicTo(50, 2, 62, -10, 72, -6);
                c.drawPath(q, EDGE);
                EDGE.setStrokeWidth(10.5f);
                EDGE.setColor(f);
                c.drawPath(q, EDGE);
                if (animal == LION) shape(c, d, 62, -4, 70, -20, 82, -10, 78, 6, 68, 6);
                else if (animal == TIGER) for (int k = 0; k < 4; k++) line(c, 40 + k * 7, 49 - k * 11, 48 + k * 6, 53 - k * 12, 5, d);
                else circ(c, 71, -6, 5, l);
                break;
            case RACCOON:
            case RED_PANDA:
                shape(c, f, 16, 48, 38, 48, 56, 34, 62, 10, 74, -4, 82, 12, 78, 36, 60, 54, 34, 57);
                inside(c, new float[]{16, 48, 38, 48, 56, 34, 62, 10, 74, -4, 82, 12, 78, 36, 60, 54, 34, 57});
                for (int k = 0; k < 4; k++) line(c, 34 + k * 11, 36 - k * 13, 58 + k * 13, 62 - k * 15, 7, animal == RACCOON ? d : mix(d, f, 0.35f));
                c.restore();
                break;
            case SHIBA:
                shape(c, f, 24, 44, 40, 26, 58, 16, 68, 28, 60, 40, 50, 34, 44, 50, 30, 55);
                patch(c, l, 50, 26, 58, 19, 65, 29, 58, 36);
                break;
            case BUNNY: shape(c, l, 24, 38, 38, 32, 46, 42, 38, 52, 26, 50); break;
            case DRAGON:
                shape(c, f, 14, 50, 40, 52, 58, 42, 64, 20, 60, 2, 72, 14, 78, 34, 66, 54, 40, 62);
                shape(c, d, 58, 6, 54, -10, 66, -4, 78, 0, 70, 10);
                // folded wings
                for (int s = -1; s <= 1; s += 2) shape(c, d, side(s, 18, 22, 44, -2, 66, -14, 62, 6, 66, 18, 52, 20, 48, 32, 34, 30));
                break;
            case AXOLOTL: shape(c, f, 16, 48, 40, 44, 62, 24, 70, 30, 60, 50, 36, 58); break;
            case CAPYBARA:
            case BEAR:
            case HAMSTER:
            case PANDA: dot(c, 27, 44, 9, animal == PANDA ? d : f); break;
            default:
        }
    }

    /** Torso, arms and what covers them, mostly in the player's colour. */
    private void clothes(Canvas c, int f, int l, int d, int col) {
        float[] torso = both(0, 12, 20, 14, 29, 28, 28, 46, 14, 53, 0, 54);
        int main = wear == 4 ? 0xFFAEB8D0 : wear == 6 ? 0xFFF1F4FB : wear == 7 || wear == 11 ? 0xFF2F2C48 : wear == 13 ? 0xFF7A2E3A : wear == 15 ? 0xFFF2C24A : col, sleeve = wear == 8 || wear == 9 ? wear == 9 ? WHITE : 0xFF3A3D5C : wear == 1 || wear == 10 ? main : main;
        int paw = animal == FOX || animal == FIRE_FOX || animal == COW || animal == RACCOON || animal == PANDA || animal == RED_PANDA ? d : wear == 6 ? col : animal == PENGUIN ? f : f;
        for (int s = -1; s <= 1; s += 2) {
            boolean bare = wear == 1 || wear == 10 || wear == 12;
            shape(c, bare ? f : sleeve, side(s, 20, 18, 32, 20, 41, 34, 38, 44, 28, 42, 22, 30));
            if (bare) patch(c, main, side(s, 20, 17, 32, 19, 38, 28, 27, 34, 21, 28));
            if (wear == 3) line(c, s * 31, 21, s * 38, 38, 3.4f, WHITE);
            if (wear == 11) line(c, s * 30, 22, s * 37, 38, 3, light(col, 0.35f));
            if (wear == 4) shape(c, 0xFFC9D2E6, side(s, 18, 14, 32, 12, 41, 22, 34, 29, 22, 25));
            if (animal == PENGUIN) shape(c, f, side(s, 26, 18, 38, 22, 44, 40, 34, 44, 25, 32));
            else dot(c, s * 36, 42, 7.5f, paw);
        }
        shape(c, main, torso);
        inside(c, torso);
        switch (wear) {
            case 0: // hoodie
                patch(c, shade(col, 0.22f), both(0, 40, 13, 38, 19, 50, 0, 56));
                break;
            case 1:
                star(c, 0, 40, 9, 0, WHITE);
                break;
            case 2: // bomber
                rect(c, -7, 10, 7, 60, 0xFF26233A);
                line(c, -8, 10, -8, 56, 3, light(col, 0.5f));
                line(c, 8, 10, 8, 56, 3, light(col, 0.5f));
                rect(c, -40, 48, 40, 60, shade(col, 0.4f));
                break;
            case 3:
                line(c, 0, 12, 0, 60, 3, WHITE);
                for (int s = -1; s <= 1; s += 2) line(c, s * 22, 14, s * 25, 56, 3.4f, WHITE);
                break;
            case 4:
                rect(c, -11, 10, 11, 60, col);
                line(c, -30, 40, 30, 40, 4, 0xFF6E7894);
                star(c, 0, 33, 8, 0, 0xFFFFE27A);
                break;
            case 5:
                line(c, -22, 14, 14, 44, 6, shade(col, 0.45f));
                line(c, 22, 14, -14, 44, 6, shade(col, 0.45f));
                rect(c, -40, 40, 40, 47, 0xFF1E1B30);
                break;
            case 6:
                obox(c, -11, 30, 11, 44, 3, col);
                for (int k = 0; k < 3; k++) circ(c, -6 + k * 6, 37, 2.2f, k == 0 ? 0xFFFF6B6B : k == 1 ? GOLD : 0xFF7CF29A);
                break;
            case 7:
                poly(c, WHITE, -11, 12, 11, 12, 0, 50);
                for (int k = 0; k < 2; k++) circ(c, 0, 36 + k * 8, 1.8f, INK);
                line(c, -14, 12, -3, 44, 4, col);
                line(c, 14, 12, 3, 44, 4, col);
                break;
            case 8:
                for (int k = 0; k < 4; k++) line(c, -34, 24 + k * 9, 34, 24 + k * 9, 2.6f, shade(col, 0.35f));
                line(c, 0, 12, 0, 60, 3, shade(col, 0.45f));
                break;
            case 9:
                rect(c, -40, 8, 40, 32, WHITE);
                for (int s = -1; s <= 1; s += 2) {
                    line(c, s * 15, 12, s * 12, 36, 6, col);
                    circ(c, s * 12, 34, 3, GOLD);
                }
                obox(c, -9, 38, 9, 49, 3, shade(col, 0.12f));
                break;
            case 10:
                for (int k = 0; k < 6; k++) for (int a = 0; a < 5; a++) circ(c, -20 + k * 9 + (float) Math.cos(a * 1.257) * 3, 24 + k * 13 % 27 + (float) Math.sin(a * 1.257) * 3, 2.1f, k % 2 == 0 ? 0xFFFFF3B0 : WHITE);
                break;
            case 12: // football shirt with a number
                for (int k = -1; k <= 1; k++) rect(c, k * 18 - 4, 8, k * 18 + 4, 60, shade(col, 0.22f));
                text(c, String.valueOf(7 + color), 0, 41, 20, WHITE);
                break;
            case 13: // coat of a pirate captain
                poly(c, 0xFFF4ECDC, -9, 10, 9, 10, 0, 54);
                for (int s = -1; s <= 1; s += 2) {
                    line(c, s * 10, 12, s * 5, 56, 4, 0xFFFFD75A);
                    for (int k = 0; k < 3; k++) circ(c, s * 15, 28 + k * 9, 2.2f, 0xFFFFD75A);
                }
                rect(c, -40, 43, 40, 49, INK);
                obox(c, -6, 41, 6, 51, 2, 0xFFFFD75A);
                break;
            case 14: // hero: a sign on the chest
                poly(c, 0xFFFFD75A, -14, 28, 14, 28, 0, 50);
                poly(c, shade(col, 0.35f), -9, 31, 9, 31, 0, 45);
                star(c, 0, 35, 4.5f, 0, WHITE);
                break;
            case 15: // royal gold
                rect(c, -8, 10, 8, 60, 0xFFF4F1FA);
                for (int k = 0; k < 4; k++) circ(c, k % 2 * 6 - 3, 20 + k * 10, 1.9f, INK);
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) star(c, s * 19, 22 + k * 12, 3.6f, 0, col);
                break;
            default:
                for (int s = -1; s <= 1; s += 2) {
                    line(c, s * 8, 16, s * 8, 34, 3, light(col, 0.35f));
                    line(c, s * 8, 34, s * 20, 44, 3, light(col, 0.35f));
                }
                circ(c, 0, 38, 5, light(col, 0.45f));
        }
        glow(c, 0, 16, 34, 0x55150A28);
        c.restore();
        if (wear == 0) {
            // the hood lies on the shoulders
            shape(c, shade(col, 0.14f), both(0, 22, 18, 14, 40, 6, 44, 18, 30, 29, 12, 33, 0, 34));
            for (int s = -1; s <= 1; s += 2) line(c, s * 6, 34, s * 7, 44, 2.4f, WHITE);
        } else if (wear == 5) shape(c, shade(col, 0.3f), both(0, 20, 22, 14, 36, 14, 30, 28, 0, 33));
        else if (wear == 6) shape(c, 0xFFC9D2E6, both(0, 22, 26, 16, 38, 20, 28, 31, 0, 34));
        else if (wear == 15) {
            // a collar of white fur
            for (int k = -4; k <= 4; k++) dot(c, k * 8.2f, 27 - Math.abs(k) * 2.1f, 6.5f, 0xFFF6F4FC);
        } else if (wear == 13) shape(c, 0xFFFFD75A, both(0, 25, 20, 17, 33, 17, 26, 27, 0, 33));
        else if (wear == 2 || wear == 3 || wear == 8 || wear == 12) shape(c, shade(col, 0.26f), both(0, 24, 20, 17, 31, 18, 25, 28, 0, 33));
    }

    private void ears(Canvas c, int f, int l, int d) {
        if (animal == LION) {
            // the mane: two rings of locks
            for (int q = 0; q < 2; q++) {
                float[] m = new float[36];
                for (int k = 0; k < 18; k++) {
                    double a = k * Math.PI / 9;
                    float w = (k % 2 == 0 ? 66 : 56) - q * 12;
                    m[k * 2] = (float) Math.sin(a) * w;
                    m[k * 2 + 1] = -7 - (float) Math.cos(a) * w * 0.94f;
                }
                if (q == 0) shape(c, d, m);
                else patch(c, light(d, 0.16f), m);
            }
        } else if (animal == HEDGEHOG) {
            float[] m = new float[60];
            for (int k = 0; k < 30; k++) {
                double a = -2.5 + k * 5 / 29.0;
                float w = k % 2 == 0 ? 52 : 71;
                m[k * 2] = (float) Math.sin(a) * w;
                m[k * 2 + 1] = -6 - (float) Math.cos(a) * w * 0.96f;
            }
            opoly(c, d, 3.4f, m, 30);
            for (int k = 0; k < 14; k++) {
                double a = -2.3 + k * 4.6 / 13;
                line(c, (float) Math.sin(a) * 50, -6 - (float) Math.cos(a) * 48, (float) Math.sin(a) * 59, -6 - (float) Math.cos(a) * 57, 3.4f, light(d, 0.35f));
            }
        } else if (animal == SHARK) {
            shape(c, f, -17, -40, -8, -62, 14, -86, 14, -62, 20, -40);
        } else if (animal == ALIEN) for (int s = -1; s <= 1; s += 2) {
            line(c, s * 15, -46, s * 27, -76, 9, edge(f));
            line(c, s * 15, -46, s * 27, -76, 4, f);
            dot(c, s * 28, -79, 8, 0xFFFF6FD8);
        }
        if (animal == FIRE_FOX) {
            // the head burns
            shape(c, 0xFFE83A14, both(0, -78, 8, -98, 14, -74, 30, -104, 34, -78, 54, -92, 54, -62, 74, -58, 62, -36, 72, -14, 54, 2, 30, 10, 0, 10));
            patch(c, 0xFFFF8A1E, both(0, -66, 9, -84, 16, -62, 30, -86, 36, -62, 50, -72, 52, -50, 62, -44, 52, -20, 30, 0, 0, 0));
            patch(c, 0xFFFFDC5A, both(0, -52, 10, -66, 18, -50, 36, -58, 44, -40, 30, -20, 0, -20));
        }
        if (animal == CHICKEN) for (int k = -1; k <= 1; k++) dot(c, k * 13, -50 - (k == 0 ? 7 : 0), 11, d);
        for (int s = -1; s <= 1; s += 2) switch (animal) {
            case MONKEY:
                dot(c, s * 49, -8, 16, f);
                circ(c, s * 49, -7, 10, l);
                break;
            case PIG:
                shape(c, f, side(s, 12, -38, 24, -62, 48, -66, 52, -44, 44, -26));
                patch(c, d, side(s, 26, -46, 34, -58, 47, -60, 45, -44, 40, -34));
                break;
            case COW:
                shape(c, 0xFFFFF0CC, side(s, 14, -40, 18, -58, 30, -72, 32, -56, 28, -38));
                shape(c, s < 0 ? d : f, side(s, 34, -34, 54, -44, 70, -34, 62, -20, 40, -18));
                patch(c, l, side(s, 42, -30, 56, -37, 63, -31, 54, -24));
                break;
            case MOUSE:
                dot(c, s * 42, -46, 27, f);
                circ(c, s * 42, -44, 18, l);
                break;
            case HAMSTER:
                dot(c, s * 35, -42, 15, f);
                circ(c, s * 35, -40, 8.5f, 0xFFFFA9BA);
                break;
            case KOALA:
                shape(c, f, side(s, 26, -30, 30, -56, 50, -66, 68, -54, 72, -32, 60, -14, 42, -10));
                patch(c, l, side(s, 38, -30, 42, -50, 56, -52, 62, -36, 54, -20));
                break;
            case LION:
                shape(c, f, side(s, 20, -42, 26, -60, 40, -62, 48, -48, 40, -34));
                patch(c, l, side(s, 28, -44, 33, -55, 41, -52, 40, -40));
                break;
            case HEDGEHOG:
                shape(c, f, side(s, 26, -28, 30, -44, 44, -46, 50, -32, 42, -20));
                break;
            case CROCODILE:
                shape(c, f, side(s, 8, -30, 10, -48, 24, -56, 38, -47, 40, -26, 26, -16));
                break;
            case SHARK:
                shape(c, f, side(s, 40, 2, 58, 0, 74, 16, 70, 24, 54, 22, 40, 20));
                break;
            case UNICORN:
                shape(c, f, side(s, 14, -36, 20, -60, 31, -76, 39, -56, 36, -28));
                patch(c, 0xFFFFB8E0, side(s, 22, -42, 26, -58, 31, -66, 34, -52, 31, -36));
                break;
            case ELEPHANT:
                shape(c, f, side(s, 24, -36, 48, -48, 74, -34, 80, -6, 70, 18, 52, 24, 34, 8));
                patch(c, 0xFFF0B4C4, side(s, 40, -30, 58, -34, 70, -20, 70, -2, 60, 12, 44, 6));
                break;
            case FOX:
            case FIRE_FOX:
                shape(c, f, side(s, 10, -38, 24, -66, 40, -88, 50, -58, 46, -18));
                patch(c, d, side(s, 27, -70, 40, -87, 47, -68, 40, -66, 33, -62));
                patch(c, l, side(s, 24, -44, 34, -64, 41, -52, 40, -30));
                break;
            case WOLF:
                shape(c, f, side(s, 10, -40, 24, -68, 34, -84, 45, -58, 44, -20));
                patch(c, d, side(s, 20, -44, 33, -72, 40, -52, 39, -30));
                break;
            case CAT:
                shape(c, f, side(s, 9, -38, 20, -60, 36, -77, 46, -52, 46, -16));
                patch(c, 0xFFFF9FB4, side(s, 22, -42, 34, -64, 40, -48, 40, -28));
                break;
            case SHIBA:
                shape(c, f, side(s, 12, -36, 24, -58, 38, -70, 46, -48, 46, -16));
                patch(c, l, side(s, 25, -40, 36, -59, 41, -44, 40, -28));
                break;
            case TIGER:
            case BEAR:
            case PANDA:
            case CAPYBARA: {
                float ex = animal == CAPYBARA ? 31 : 35, ey = animal == CAPYBARA ? -41 : -40, er = animal == CAPYBARA ? 10 : 16;
                int ec = animal == PANDA ? d : f;
                shape(c, ec, side(s, ex - er, ey, ex, ey - er, ex + er, ey, ex, ey + er));
                patch(c, animal == TIGER ? l : animal == PANDA ? light(d, 0.18f) : d, side(s, ex - er * 0.5f, ey + 1, ex, ey - er * 0.5f, ex + er * 0.5f, ey + 1, ex, ey + er * 0.6f));
                break;
            }
            case RACCOON:
                shape(c, f, side(s, 14, -38, 24, -62, 40, -68, 50, -48, 44, -20));
                patch(c, l, side(s, 25, -42, 33, -57, 42, -56, 42, -34));
                break;
            case RED_PANDA:
                shape(c, l, side(s, 16, -36, 28, -60, 46, -66, 56, -44, 46, -16));
                patch(c, d, side(s, 27, -38, 35, -54, 46, -55, 46, -30));
                break;
            case BUNNY:
                shape(c, f, side(s, 6, -36, 10, -72, 22, -104, 34, -78, 28, -34));
                patch(c, 0xFFFFA9BA, side(s, 13, -44, 16, -74, 22, -92, 27, -72, 22, -42));
                break;
            case FROG:
                shape(c, f, side(s, 8, -30, 12, -48, 26, -55, 41, -46, 43, -26, 26, -16));
                break;
            case AXOLOTL:
                for (int k = 0; k < 3; k++) {
                    float a = -0.75f + k * 0.52f, x0 = 42, y0 = -18 + k * 13, x1 = x0 + (float) Math.cos(a) * 36, y1 = y0 + (float) Math.sin(a) * 30;
                    line(c, s * x0, y0, s * x1, y1, 13, edge(d));
                    line(c, s * x0, y0, s * x1, y1, 7, d);
                    for (int q = 1; q < 4; q++) circ(c, s * (x0 + (x1 - x0) * q / 3.4f), y0 + (y1 - y0) * q / 3.4f - 4, 3.6f, light(d, 0.4f));
                }
                break;
            case OWL:
                shape(c, f, side(s, 14, -36, 26, -54, 45, -68, 46, -44, 42, -22));
                break;
            case DRAGON:
                shape(c, l, side(s, 13, -38, 18, -62, 34, -82, 34, -60, 30, -34));
                shape(c, d, side(s, 34, -26, 54, -40, 66, -34, 56, -20, 62, -8, 42, -6));
                break;
            default:
        }
        if (animal == PENGUIN) for (int k = -1; k <= 1; k++) line(c, 0, -42, k * 9, -56 - (k == 0 ? 5 : 0), 5, edge(f));
    }

    /** Patterns on the head; drawn inside its outline. */
    private void marks(Canvas c, int f, int l, int d) {
        switch (animal) {
            case LION:
                patch(c, l, both(0, 4, 13, 3, 26, 12, 26, 28, 12, 42, 0, 42));
                for (int s = -1; s <= 1; s += 2) oval(c, s * 18, -32, 7, 4.4f, l);
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) circ(c, s * (13 + k % 2 * 6), 14 + k * 4, 1.7f, d);
                break;
            case KOALA:
                patch(c, l, both(0, 18, 16, 18, 26, 24, 20, 40, 0, 42));
                for (int s = -1; s <= 1; s += 2) line(c, s * 9, -44, s * 4, -33, 5, l);
                break;
            case HEDGEHOG: {
                // spikes hang into the forehead
                float[] p = {-60, -60, 60, -60, 52, -8, 40, -16, 36, -2, 27, -22, 20, -12, 11, -28, 0, -14, -11, -28, -20, -12, -27, -22, -36, -2, -40, -16, -52, -8};
                poly(c, d, p);
                for (int k = 0; k < 7; k++) line(c, -30 + k * 10, -40 + Math.abs(k - 3) * 3, -30 + k * 10, -31 + Math.abs(k - 3) * 3, 3, light(d, 0.35f));
                patch(c, l, both(0, 2, 12, 3, 24, 14, 20, 34, 0, 40));
                break;
            }
            case CROCODILE:
                for (int k = 0; k < 5; k++) circ(c, -18 + k * 9, -22 + k % 2 * 6, 3, d);
                break;
            case SHARK:
                patch(c, l, both(0, 2, 22, 0, 46, 2, 60, 12, 36, 42, 0, 44));
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) line(c, s * (37 + k * 5), -2 - k * 2, s * (35 + k * 5), 11 - k * 3, 2.8f, d);
                break;
            case UNICORN:
                patch(c, 0xFFE9D8FF, both(0, 6, 18, 6, 27, 18, 24, 40, 0, 42));
                // the mane falls over one eye
                patch(c, 0xFFFF8AD0, -12, -50, 10, -52, 30, -46, 46, -20, 44, 6, 36, -8, 26, -26, 4, -34);
                patch(c, 0xFFFFE58A, 6, -50, 28, -46, 44, -24, 46, -4, 38, -16, 26, -32);
                patch(c, 0xFF8FC8FF, 20, -50, 38, -38, 50, -14, 44, -16, 32, -34);
                break;
            case ELEPHANT:
                for (int s = -1; s <= 1; s += 2) arc(c, s * 21, -30, 11, 215, 110, 2.6f, d);
                for (int k = 0; k < 2; k++) line(c, -8, -38 + k * 6, 8, -38 + k * 6, 2.4f, d);
                break;
            case ALIEN:
                patch(c, l, both(0, 14, 12, 14, 18, 22, 12, 34, 0, 38));
                for (int k = 0; k < 4; k++) circ(c, -15 + k * 10, -43 + k % 2 * 5, 3.4f, d);
                break;
            case FIRE_FOX:
                patch(c, 0xFFFF8A1E, both(0, -50, 16, -50, 20, -34, 10, -22, 6, -34, 0, -12));
                patch(c, 0xFFFFE27A, both(0, -50, 8, -48, 6, -38, 0, -26));
                patch(c, l, both(0, 6, 10, 0, 22, 2, 36, -6, 60, 0, 50, 26, 20, 40, 0, 42));
                break;
            case MONKEY:
                patch(c, l, both(0, -20, 12, -30, 28, -26, 34, -8, 27, 4, 35, 18, 24, 34, 0, 40));
                break;
            case PIG:
                patch(c, light(f, 0.35f), both(0, 16, 20, 16, 32, 24, 18, 40, 0, 42));
                break;
            case COW:
                patch(c, d, 14, -52, 44, -44, 50, -6, 32, 6, 14, -4, 10, -24);
                patch(c, d, -50, -54, -26, -50, -24, -34, -44, -22);
                break;
            case HAMSTER:
                patch(c, l, both(0, 0, 12, -4, 26, 6, 46, 0, 60, 14, 40, 36, 0, 42));
                patch(c, l, both(0, -50, 8, -50, 6, -26, 0, -8));
                break;
            case MOUSE:
                patch(c, light(f, 0.55f), both(0, 6, 14, 6, 26, 16, 20, 36, 0, 40));
                break;
            case CHICKEN:
                for (int s = -1; s <= 1; s += 2) circ(c, s * 32, 6, 7, 0x66FF8A9A);
                break;
            case OCTOPUS:
                for (int k = 0; k < 6; k++) circ(c, -26 + k * 37 % 54, -50 + k * 13 % 22, 3 + k % 3 * 1.6f, light(f, 0.35f));
                break;
            case FOX:
                patch(c, l, both(0, 6, 10, 0, 22, 2, 36, -6, 60, 0, 50, 26, 20, 40, 0, 42));
                break;
            case CAT:
                patch(c, l, both(0, 4, 12, 6, 24, 16, 20, 34, 0, 40));
                for (int k = -1; k <= 1; k++) line(c, k * 9, -48, k * 7, -32 - (k == 0 ? -4 : 0), 5, d);
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) line(c, s * 52, -4 + k * 11, s * 37, 0 + k * 8, 4.6f, d);
                break;
            case CAPYBARA:
                patch(c, l, both(0, -8, 20, -6, 32, 6, 34, 26, 22, 42, 0, 44));
                break;
            case RACCOON:
                patch(c, l, both(0, -26, 12, -28, 30, -34, 52, -24, 40, -20, 14, -18, 0, -10));
                for (int s = -1; s <= 1; s += 2) patch(c, d, side(s, 5, -14, 20, -25, 38, -20, 58, 2, 40, 10, 22, 4, 8, 2));
                patch(c, l, both(0, 0, 9, 2, 22, 10, 34, 12, 20, 40, 0, 42));
                line(c, 0, -50, 0, -14, 6, d);
                break;
            case PANDA:
                for (int s = -1; s <= 1; s += 2) patch(c, d, side(s, 10, -14, 18, -26, 32, -22, 35, -4, 24, 8, 12, 2));
                break;
            case RED_PANDA:
                for (int s = -1; s <= 1; s += 2) {
                    patch(c, l, side(s, 26, 2, 40, -8, 60, 0, 48, 24, 28, 20));
                    patch(c, l, side(s, 9, -30, 20, -38, 30, -32, 20, -28));
                    line(c, s * 20, -4, s * 25, 22, 7, d);
                }
                patch(c, l, both(0, 2, 11, 4, 18, 16, 14, 34, 0, 38));
                break;
            case WOLF:
                patch(c, l, both(0, 0, 9, -8, 20, -30, 30, -30, 36, -10, 60, 0, 46, 28, 18, 42, 0, 44));
                patch(c, f, both(0, -40, 10, -34, 12, -10, 7, 6, 0, 8));
                break;
            case SHIBA:
                patch(c, l, both(0, 0, 10, 0, 24, 4, 36, -6, 60, 2, 46, 28, 18, 40, 0, 42));
                for (int s = -1; s <= 1; s += 2) oval(c, s * 15, -31, 6, 4.4f, l);
                break;
            case TIGER:
                patch(c, l, both(0, 6, 12, 2, 26, 8, 44, 2, 58, 12, 40, 34, 0, 42));
                for (int s = -1; s <= 1; s += 2) {
                    oval(c, s * 18, -33, 8, 4.6f, l);
                    for (int k = 0; k < 3; k++) poly(c, d, s * 54, -20 + k * 14, s * (31 + k % 2 * 3), -13 + k * 12, s * 54, -12 + k * 14);
                }
                poly(c, d, -5, -52, 5, -52, 0, -22);
                for (int s = -1; s <= 1; s += 2) poly(c, d, s * 10, -52, s * 18, -52, s * 9, -34);
                break;
            case BUNNY: patch(c, l, both(0, 4, 14, 6, 24, 18, 18, 36, 0, 40)); break;
            case BEAR: patch(c, l, both(0, 2, 14, 4, 22, 16, 16, 30, 0, 34)); break;
            case FROG:
                patch(c, l, both(0, 14, 26, 13, 48, 6, 44, 28, 20, 40, 0, 42));
                for (int s = -1; s <= 1; s += 2) circ(c, s * 14, -18, 3.4f, d);
                break;
            case AXOLOTL:
                patch(c, l, both(0, 10, 28, 8, 44, 12, 26, 36, 0, 38));
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) circ(c, s * (13 + k * 9), -29 + k % 2 * 5, 2.4f, d);
                break;
            case PENGUIN:
                patch(c, l, both(0, -14, 8, -28, 24, -32, 34, -14, 32, 12, 18, 30, 0, 34));
                break;
            case OWL:
                for (int s = -1; s <= 1; s += 2) {
                    circ(c, s * 18, -11, 21, d);
                    circ(c, s * 18, -11, 18, l);
                }
                for (int k = 0; k < 5; k++) arc(c, -20 + k * 10, 22 + k % 2 * 5, 5, 0, 180, 2.6f, d);
                break;
            default:
                patch(c, l, both(0, 6, 14, 6, 24, 16, 18, 34, 0, 40));
                for (int k = 0; k < 3; k++) poly(c, d, -5, -34 + k * 9, 5, -34 + k * 9, 0, -46 + k * 9);
        }
    }

    /** Noses and beaks that stick out of the face. */
    private void nose(Canvas c, int f, int l, int d) {
        float y = MY[animal] * 50;
        int n = 0xFF2A2030;
        switch (animal) {
            case CAPYBARA:
                shape(c, mix(l, d, 0.16f), both(0, -4, 16, -3, 25, 6, 26, 20, 17, 30, 0, 31));
                shape(c, mix(d, n, 0.4f), both(0, -1, 9, 0, 13, 5, 7, 10, 0, 11));
                for (int s = -1; s <= 1; s += 2) oval(c, s * 6.5f, 5, 2.4f, 3, n);
                break;
            case KOALA:
                shape(c, 0xFF3A3448, both(0, -10, 8, -8, 11, 3, 8, 12, 0, 14));
                oval(c, -3, -5, 2.6f, 3.6f, 0x99FFFFFF);
                break;
            case HEDGEHOG:
                shape(c, n, both(0, y - 14, 6, y - 13, 8, y - 8, 5, y - 4, 0, y - 3));
                oval(c, -2.5f, y - 11, 2.4f, 1.6f, 0xAAFFFFFF);
                break;
            case CROCODILE:
                // a broad snout with nostrils
                shape(c, light(f, 0.12f), both(0, -10, 14, -11, 24, -5, 37, 6, 39, 20, 28, 31, 12, 34, 0, 34));
                patch(c, l, both(0, 20, 20, 19, 37, 17, 28, 30, 12, 33, 0, 33));
                for (int s = -1; s <= 1; s += 2) oval(c, s * 9, -2, 3.4f, 2.4f, shade(f, 0.6f));
                break;
            case ELEPHANT:
                for (int s = -1; s <= 1; s += 2) shape(c, 0xFFFFF6E0, side(s, 12, 14, 19, 13, 23, 26, 20, 34, 14, 26));
                shape(c, f, -10, -8, 0, -11, 10, -8, 11, 10, 13, 26, 24, 33, 34, 28, 40, 36, 30, 47, 14, 47, -1, 38, -9, 20);
                for (int k = 0; k < 4; k++) line(c, -7 + k, 2 + k * 9, 8 + k, 1 + k * 9, 2.4f, shade(f, 0.28f));
                break;
            case UNICORN:
                for (int s = -1; s <= 1; s += 2) oval(c, s * 7, y - 9, 2.2f, 3, 0xFFB08AD8);
                break;
            case SHARK:
            case ALIEN:
                for (int s = -1; s <= 1; s += 2) circ(c, s * 4.5f, y - 10, 1.7f, shade(f, 0.55f));
                break;
            case PIG:
                shape(c, d, both(0, -5, 12, -4, 19, 4, 14, 14, 0, 16));
                patch(c, light(d, 0.25f), both(0, -3, 11, -2, 16, 4, 12, 10, 0, 12));
                for (int s = -1; s <= 1; s += 2) oval(c, s * 6.5f, 5, 3, 4.4f, shade(d, 0.55f));
                break;
            case COW:
                shape(c, l, both(0, 0, 20, 0, 33, 10, 32, 26, 18, 36, 0, 37));
                for (int s = -1; s <= 1; s += 2) oval(c, s * 13, 11, 4, 3.2f, 0xFFB85A70);
                break;
            case MONKEY:
                for (int s = -1; s <= 1; s += 2) oval(c, s * 4, y - 13, 2, 2.6f, shade(d, 0.2f));
                break;
            case PENGUIN:
            case OWL:
            case CHICKEN:
            case OCTOPUS:
            case FROG:
            case AXOLOTL: break;
            case MOUSE:
            case HAMSTER:
            case CAT:
            case TIGER:
            case BUNNY:
                patch(c, animal == TIGER ? 0xFFE8708A : 0xFFFF8FA6, both(0, y - 9.5f, 5, y - 10, 6.5f, y - 7, 0, y - 2));
                break;
            case DRAGON:
                for (int s = -1; s <= 1; s += 2) oval(c, s * 6, y - 8, 2.2f, 3, shade(f, 0.6f));
                break;
            default:
                shape(c, n, both(0, y - 12, 5, y - 12, 7, y - 9, 0, y - 3.5f));
                oval(c, -2, y - 10, 2.2f, 1.3f, 0xAAFFFFFF);
        }
    }

    // ---------------------------------------------------------------- things in front of the face

    private void outfit(Canvas c) {
        float r = 50, ey = EY[animal] * r, ex = EX[animal] * r, w = ex + 13;
        switch (extra) {
            case 1:
            case 2:
                for (int s = -1; s <= 1; s += 2) {
                    if (extra == 2) {
                        shape(c, 0xFF1E1B30, side(s, ex - 13, ey - 9, ex + 13, ey - 9, ex + 12, ey + 7, ex, ey + 10, ex - 12, ey + 5));
                        line(c, s * ex - 6, ey + 3, s * ex + 1, ey - 6, 3, 0x88FFFFFF);
                    } else {
                        ring(c, s * ex, ey, 15, 5.5f, INK);
                        circ(c, s * ex, ey, 13, 0x22FFFFFF);
                    }
                    line(c, s * (ex + 14), ey - 3, s * 46, ey - 6, 5, INK);
                }
                line(c, -ex + 13, ey - 3, ex - 13, ey - 3, 5, INK);
                break;
            case 3:
                for (int s = -1; s <= 1; s += 2) shape(c, 0xFFE84A5F, side(s, 0, 33, 16, 25, 19, 34, 16, 42));
                dot(c, 0, 33, 5, 0xFFFF7F92);
                break;
            case 5:
                for (int s = -1; s <= 1; s += 2) shape(c, 0xFF3A2A34, side(s, 0, MY[animal] * r - 1, 12, MY[animal] * r - 4, 26, MY[animal] * r + 1, 30, MY[animal] * r - 7, 24, MY[animal] * r + 8, 9, MY[animal] * r + 6));
                break;
            case 6:
                ring(c, ex, ey, 15, 6.5f, 0xFFB97A10);
                ring(c, ex, ey, 15, 3.4f, GOLD);
                line(c, ex + 11, ey + 11, 36, 34, 2.4f, GOLD);
                break;
            case 7:
                line(c, -46, ey - 16, 46, ey + 2, 6, INK);
                shape(c, 0xFF241E38, ex - 13, ey - 8, ex, ey - 13, ex + 13, ey - 6, ex + 9, ey + 11, ex - 5, ey + 12);
                break;
            case 9:
                arc(c, 0, -12, 50, 202, 136, 12, INK);
                arc(c, 0, -12, 50, 202, 136, 6, 0xFFE8ECF7);
                for (int s = -1; s <= 1; s += 2) {
                    obox(c, s * 49 - 9, -26, s * 49 + 9, 8, 8, 0xFF2E2B48);
                    box(c, s * 49 - 4, -20, s * 49 + 4, 2, 4, PAINT[color]);
                }
                break;
            case 10:
                for (int s = -1; s <= 1; s += 2) {
                    float[] m = side(s, 0, ey - 6, ex - 6, ey - 17, ex + 16, ey - 15, 62, ey - 24, 50, ey + 2, ex + 8, ey + 14, ex - 10, ey + 12, 0, ey + 4);
                    Path q = curve(m);
                    q.addCircle(s * ex, ey, 11.5f, s > 0 ? Path.Direction.CCW : Path.Direction.CW);
                    q.setFillType(Path.FillType.EVEN_ODD);
                    paint(c, q, 0xFF4A3D80, 0xFF2A2150);
                }
                break;
            case 11:
                for (int k = 0; k < 9; k++) {
                    double a = 0.12 + k * 0.36;
                    dot(c, (float) Math.cos(a) * 36, 6 + (float) Math.sin(a) * 34, 10.5f, 0xFFF4F1FA);
                }
                for (int s = -1; s <= 1; s += 2) dot(c, s * 10, MY[animal] * r - 1, 7.5f, WHITE);
                break;
            case 12:
                line(c, -20, 22, 0, 38, 7, 0xFF2F7BE0);
                line(c, 20, 22, 0, 38, 7, 0xFFE84A5F);
                dot(c, 0, 42, 10, GOLD);
                text(c, "1", 0, 41.5f, 13, 0xFF9A6A10);
                break;
            case 13:
                shape(c, 0xFF1C1A30, both(0, ey - 11, w - 4, ey - 12, w + 8, ey - 7, w + 5, ey + 7, w - 8, ey + 11, 8, ey + 8, 0, ey + 6));
                line(c, -w + 2, ey - 1, w - 2, ey - 1, 5, light(PAINT[color], 0.3f));
                for (int k = 0; k < 4; k++) circ(c, -w + 8 + k * 7, ey - 1, 1.8f, WHITE);
                break;
            case 14:
                for (int s = -1; s <= 1; s += 2) {
                    float hx = s * ex;
                    shape(c, 0xFFFF3F7A, hx, ey + 15, hx - 16, ey - 2, hx - 13, ey - 13, hx - 5, ey - 13, hx, ey - 7, hx + 5, ey - 13, hx + 13, ey - 13, hx + 16, ey - 2);
                    line(c, hx - 8, ey - 2, hx - 3, ey - 8, 3, 0xAAFFFFFF);
                    line(c, s * (ex + 15), ey - 3, s * 47, ey - 6, 5, 0xFFC02A5A);
                }
                line(c, -ex + 14, ey - 5, ex - 14, ey - 5, 5, 0xFFC02A5A);
                break;
            case 15:
                for (int k = -5; k <= 5; k++) dot(c, k * 4.6f, 42 - k * k * 0.72f, 3.8f, GOLD);
                dot(c, 0, 48, 8, GOLD);
                star(c, 0, 48, 5, 0, 0xFFB97A10);
                break;
            case 17:
                for (int s = -1; s <= 1; s += 2) line(c, s * 24, 17, s * 13, 48, 5, 0xFF3A3658);
                break;
            default:
        }
        hat(c, hat, 0, hatY(), r * 0.94f);
        if (animal == UNICORN && !Toon.head() && hat != 26 && hat != 20) {
            // the horn grows through any hat
            shape(c, 0xFFFFD75A, -9, -36, -6, -54, 0, -88, 6, -54, 9, -36, 0, -31);
            for (int k = 0; k < 4; k++) line(c, -7 + k * 1.3f, -40 - k * 11, 7 - k * 1.5f, -46 - k * 11, 2.6f, 0xFFC98A1E);
        }
    }

    /** Height at which a hat sits. */
    private float hatY() {
        return Toon.head() && Toon.top != 0 ? Toon.top : animal == OCTOPUS ? -52 : animal == FROG ? -49 : animal == AXOLOTL ? -36 : animal == CROCODILE ? -47 : animal == ALIEN ? -48 : -42;
    }

    /** Eyes and mouth. */
    private void face(Canvas c, float x, float y, float r, float lx, float ly, int mood) {
        if (r < 5) return;
        float o = Math.max(1.7f, r * 0.085f), t = time + color * 1.7f + animal, ey = y + r * EY[animal], ex = r * EX[animal];
        boolean blink = mood == CALM && t % 3.4f < 0.12f, dark = (animal == PANDA || animal == RACCOON) && fur != 6 || fur == 2 || fur == 6;
        int line0 = dark ? 0xFFF4F1FF : INK, white = animal == ALIEN ? 0xFF16202E : WHITE;
        float eh = r * (eyes == 1 ? 0.27f : eyes == 3 ? 0.255f : 0.225f) * (mood == SCARED ? 1.15f : 1), ew = eh * (eyes == 1 ? 0.92f : 0.84f);
        if (animal == CAPYBARA || animal == ELEPHANT || animal == SHARK) {
            eh *= 0.84f;
            ew *= 0.84f;
        } else if (animal == ALIEN) {
            eh *= 1.2f;
            ew *= 1.2f;
        }
        for (int s = -1; s <= 1; s += 2) {
            float px = x + s * ex;
            if (mood == HAPPY) {
                arc(c, px, ey + eh * 0.5f, ew * 0.92f, 196, 148, o * 1.2f, line0);
                continue;
            }
            if (mood == DIZZY) {
                float q = ew * 0.7f;
                line(c, px - q, ey - q, px + q, ey + q, o * 1.15f, line0);
                line(c, px + q, ey - q, px - q, ey + q, o * 1.15f, line0);
                continue;
            }
            if (mood == SLEEPY || blink) {
                arc(c, px, ey - eh * 0.2f, ew * 0.85f, 25, 130, o, line0);
                continue;
            }
            if (eyes == 4) {
                oval(c, px + lx * ew * 0.2f, ey + ly * eh * 0.2f, ew * 0.74f, eh * 0.8f, 0xFF1E1728);
                circ(c, px + lx * ew * 0.2f - ew * 0.24f, ey + ly * eh * 0.2f - eh * 0.3f, ew * 0.24f, WHITE);
                continue;
            }
            oval(c, px, ey, ew + Math.max(0.8f, r * 0.03f), eh + Math.max(0.8f, r * 0.03f), 0xDD241A33);
            oval(c, px, ey, ew, eh, white);
            float p = ew * (mood == SCARED ? 0.42f : eyes == 3 ? 0.86f : 0.74f), qx = px + lx * (ew - p) * 0.95f, qy = ey + ly * (eh - p) * 0.85f;
            circ(c, qx, qy, p, 0xFF2A1E36);
            if (r > 12) {
                circ(c, qx, qy, p * 0.84f, IRIS[animal]);
                if (animal == CAT || animal == FOX || animal == FIRE_FOX || animal == DRAGON || animal == CROCODILE) oval(c, qx, qy, p * 0.32f, p * 0.72f, 0xFF150E1E);
                else circ(c, qx, qy, p * 0.52f, 0xFF150E1E);
                circ(c, qx - p * 0.34f, qy - p * 0.42f, p * 0.3f, WHITE);
                if (eyes == 3) circ(c, qx + p * 0.36f, qy + p * 0.36f, p * 0.2f, WHITE);
            }
            boolean lid = (eyes == 2 || eyes == 5) && mood != SCARED;
            if (lid) {
                int[] tn = tones();
                int lc = animal == PANDA || animal == RACCOON ? tn[2] : animal == OWL || animal == PENGUIN ? tn[1] : tn[0];
                float cut = eyes == 2 ? 0.02f : 0.28f;
                pie(c, px, ey, eh + r * 0.045f, 180 + (float) Math.toDegrees(Math.asin(cut)), 180 - 2 * (float) Math.toDegrees(Math.asin(cut)), lc);
                line(c, px - ew * 1.02f, ey - eh * cut, px + ew * 1.02f, ey - eh * cut, o * 0.9f, 0xFF241A33);
            }
            if (mood == ANGRY || eyes == 6 || eyes == 5) line(c, px - s * ew * 0.95f, ey - eh * (eyes == 5 && mood != ANGRY ? 0.95f : 0.6f), px + s * ew * 1.05f, ey - eh * 1.24f, o * 1.25f, dark ? 0xFF120C1C : INK);
            else if (eyes == 3 && r > 16) line(c, px + s * ew * 0.75f, ey - eh * 0.72f, px + s * ew * 1.25f, ey - eh * 1.1f, o * 0.7f, INK);
        }
        mouth(c, x, y + r * MY[animal], r, o, mood);
    }

    private void mouth(Canvas c, float x, float my, float r, float o, int mood) {
        boolean open = mood == HAPPY || mood == SCARED || mood == DIZZY;
        int ink = fur == 2 || fur == 6 ? 0xFF120C1C : INK;
        switch (animal) {
            case PENGUIN:
            case CHICKEN:
            case OWL: {
                float k = open ? r * 0.12f : 0, w = r * (animal == OWL ? 0.12f : 0.2f), h = r * (animal == OWL ? 0.22f : 0.15f);
                if (open) poly(c, 0xFFB0452A, x - w * 0.8f, my, x + w * 0.8f, my, x, my + h * 0.7f + k);
                poly(c, ink, x - w - o * 0.5f, my - h * 0.7f, x + w + o * 0.5f, my - h * 0.7f, x, my + h + o * 0.6f);
                poly(c, 0xFFFFAE2A, x - w, my - h * 0.55f, x + w, my - h * 0.55f, x, my + h * 0.8f);
                poly(c, 0x66FFFFFF, x - w * 0.7f, my - h * 0.45f, x, my - h * 0.45f, x - w * 0.1f, my + h * 0.3f);
                if (animal == CHICKEN) for (int s = -1; s <= 1; s += 2) dot(c, x + s * r * 0.06f, my + h * 0.9f + k, r * 0.085f, 0xFFE8394A);
                return;
            }
            case FROG:
            case AXOLOTL: {
                float w = r * (animal == FROG ? 0.5f : 0.3f);
                if (open) {
                    pie(c, x, my - r * 0.02f, w * 0.72f, 0, 180, ink);
                    pie(c, x, my + r * 0.05f, w * 0.52f, 20, 140, 0xFFFF6B8A);
                } else arc(c, x, my - w * 0.9f, w * 1.15f, 42, 96, o, ink);
                return;
            }
            case SHARK:
            case CROCODILE: {
                float w = r * (animal == SHARK ? 0.4f : 0.52f), h = r * 0.1f;
                if (open) {
                    pie(c, x, my - r * 0.03f, w * 0.8f, 0, 180, ink);
                    pie(c, x, my + r * 0.09f, w * 0.5f, 15, 150, 0xFFFF6B8A);
                    if (r > 12) for (int k = -2; k <= 2; k++) poly(c, WHITE, x + (k - 0.5f) * w * 0.3f, my - r * 0.03f, x + (k + 0.5f) * w * 0.3f, my - r * 0.03f, x + k * w * 0.3f, my + h);
                } else {
                    arc(c, x, my - w * 0.9f, w * 1.2f, 45, 90, o, ink);
                    if (r > 12) for (int k = -2; k <= 2; k++) {
                        float tx = x + k * w * 0.32f, ty = my + w * 0.3f - k * k * w * 0.055f;
                        poly(c, WHITE, tx - w * 0.11f, ty - o * 0.2f, tx + w * 0.11f, ty - o * 0.2f, tx, ty + h * 0.9f);
                    }
                }
                return;
            }
            case ELEPHANT:
                // beside the trunk
                if (open) pie(c, x - r * 0.3f, my + r * 0.05f, r * 0.12f, 0, 180, ink);
                else arc(c, x - r * 0.32f, my, r * 0.12f, 20, 120, o * 0.8f, ink);
                return;
            case ALIEN:
                if (open) oval(c, x, my + r * 0.04f, r * 0.09f, r * 0.11f, ink);
                else arc(c, x, my - r * 0.12f, r * 0.2f, 50, 80, o * 0.85f, ink);
                return;
            case CAPYBARA:
                if (open) {
                    oval(c, x, my + r * 0.03f, r * 0.13f, r * 0.1f, ink);
                    box(c, x - r * 0.07f, my - r * 0.06f, x + r * 0.07f, my + r * 0.04f, 1, WHITE);
                } else line(c, x - r * 0.13f, my, x + r * 0.13f, my, o * 0.85f, ink);
                return;
            default:
        }
        if (open) {
            pie(c, x, my - r * 0.04f, r * (mood == HAPPY ? 0.21f : 0.15f), 0, 180, ink);
            if (r > 12) {
                pie(c, x, my + r * 0.05f, r * 0.12f, 10, 160, 0xFFFF6B8A);
                if (animal == BUNNY) box(c, x - r * 0.08f, my - r * 0.03f, x + r * 0.08f, my + r * 0.07f, 1, WHITE);
                else if (animal != PANDA && animal != BEAR && animal != KOALA && animal != HEDGEHOG && animal != UNICORN && animal < MONKEY) for (int s = -1; s <= 1; s += 2) poly(c, WHITE, x + s * r * 0.15f, my - r * 0.03f, x + s * r * 0.08f, my - r * 0.03f, x + s * r * 0.115f, my + r * 0.06f);
            }
            return;
        }
        if (mood == ANGRY) {
            arc(c, x, my + r * 0.12f, r * 0.14f, 205, 130, o * 0.85f, ink);
            return;
        }
        for (int s = -1; s <= 1; s += 2) arc(c, x + s * r * 0.075f, my - r * 0.03f, r * 0.078f, 15, 150, o * 0.72f, ink);
        if ((animal == BUNNY || animal == HEDGEHOG || animal == HAMSTER || animal == MOUSE) && r > 13) box(c, x - r * 0.055f, my + r * 0.045f, x + r * 0.055f, my + r * 0.15f, 1, WHITE);
        if ((animal == CAT || animal == TIGER) && r > 20) for (int s = -1; s <= 1; s += 2) for (int q = 0; q < 2; q++)
            line(c, x + s * r * 0.36f, my - r * 0.05f + q * r * 0.09f, x + s * r * 0.8f, my - r * 0.12f + q * r * 0.2f, o * 0.3f, 0x99201030);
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
            case 22: { // baseball cap, worn sideways
                int cc = 0xFF2A2744;
                shape(c, cc, x - r * 0.62f, y + r * 0.1f, x - r * 0.6f, y - r * 0.3f, x - r * 0.3f, y - r * 0.6f, x + r * 0.15f, y - r * 0.64f, x + r * 0.5f, y - r * 0.4f, x + r * 0.62f, y, x + r * 0.55f, y + r * 0.1f);
                shape(c, 0xFFFF4B66, x + r * 0.1f, y + r * 0.02f, x + r * 0.7f, y - r * 0.12f, x + r * 1.16f, y + r * 0.02f, x + r * 1.1f, y + r * 0.16f, x + r * 0.6f, y + r * 0.14f);
                star(c, x - r * 0.12f, y - r * 0.24f, r * 0.17f, 0, WHITE);
                circ(c, x, y - r * 0.63f, r * 0.06f, 0xFFFF4B66);
                break;
            }
            case 23: // beanie
                shape(c, 0xFF3F9A8C, x - r * 0.68f, y + r * 0.04f, x - r * 0.62f, y - r * 0.4f, x - r * 0.28f, y - r * 0.76f, x + r * 0.28f, y - r * 0.76f, x + r * 0.62f, y - r * 0.4f, x + r * 0.68f, y + r * 0.04f);
                for (int k = -2; k <= 2; k++) line(c, x + k * r * 0.22f, y - r * (0.62f - Math.abs(k) * 0.1f), x + k * r * 0.25f, y - r * 0.12f, r * 0.05f, 0x44000000);
                obox(c, x - r * 0.74f, y - r * 0.12f, x + r * 0.74f, y + r * 0.16f, r * 0.12f, 0xFF52B8A8);
                dot(c, x, y - r * 0.82f, r * 0.17f, WHITE);
                break;
            case 24: // a mandarin, as every capybara should have
                dot(c, x, y - r * 0.26f, r * 0.32f, 0xFFFF9A1F);
                for (int k = 0; k < 5; k++) circ(c, x - r * 0.16f + k * 31 % 7 * r * 0.055f, y - r * 0.38f + k * 17 % 6 * r * 0.06f, r * 0.018f, 0xFFD87A10);
                line(c, x, y - r * 0.54f, x + r * 0.03f, y - r * 0.68f, r * 0.07f, 0xFF6A4A24);
                shape(c, 0xFF4FB84F, x + r * 0.03f, y - r * 0.62f, x + r * 0.2f, y - r * 0.78f, x + r * 0.4f, y - r * 0.7f, x + r * 0.22f, y - r * 0.58f);
                break;
            case 25: // ninja band
                box(c, x - r * 0.92f, y + r * 0.04f, x + r * 0.92f, y + r * 0.34f, r * 0.08f, INK);
                gbox(c, x - r * 0.9f, y + r * 0.08f, x + r * 0.9f, y + r * 0.3f, r * 0.06f, 0xFFFF5F6D, 0xFFC02A44);
                obox(c, x - r * 0.3f, y + r * 0.05f, x + r * 0.3f, y + r * 0.33f, r * 0.05f, 0xFFC9D2E6);
                arc(c, x, y + r * 0.19f, r * 0.08f, 20, 280, r * 0.04f, 0xFF4A5470);
                shape(c, 0xFFE03A54, x + r * 0.88f, y + r * 0.12f, x + r * 1.3f, y + r * 0.02f, x + r * 1.5f, y + r * 0.22f, x + r * 1.2f, y + r * 0.26f, x + r * 1.42f, y + r * 0.5f, x + r * 1.1f, y + r * 0.44f);
                break;
            case 26: { // motorcycle helmet: hides the whole face behind a visor
                shape(c, 0xFF23203A, x, y - r * 0.2f, x + r * 0.6f, y - r * 0.08f, x + r * 1.02f, y + r * 0.4f, x + r * 1.06f, y + r * 0.95f, x + r * 0.76f, y + r * 1.4f, x, y + r * 1.56f,
                        x - r * 0.76f, y + r * 1.4f, x - r * 1.06f, y + r * 0.95f, x - r * 1.02f, y + r * 0.4f, x - r * 0.6f, y - r * 0.08f);
                shape(c, 0xFF39C8FF, x, y + r * 0.42f, x + r * 0.6f, y + r * 0.44f, x + r * 0.9f, y + r * 0.66f, x + r * 0.78f, y + r * 1.0f, x, y + r * 1.1f, x - r * 0.78f, y + r * 1.0f, x - r * 0.9f, y + r * 0.66f, x - r * 0.6f, y + r * 0.44f);
                patch(c, 0xFF1A3F86, x, y + r * 0.72f, x + r * 0.82f, y + r * 0.76f, x + r * 0.7f, y + r * 0.96f, x, y + r * 1.05f, x - r * 0.7f, y + r * 0.96f, x - r * 0.82f, y + r * 0.76f);
                poly(c, 0x99FFFFFF, x - r * 0.62f, y + r * 0.52f, x - r * 0.3f, y + r * 0.48f, x - r * 0.52f, y + r * 0.9f, x - r * 0.72f, y + r * 0.84f);
                for (int s = -1; s <= 1; s += 2) line(c, x + s * r * 0.2f, y - r * 0.1f, x + s * r * 0.26f, y + r * 0.3f, r * 0.09f, 0xFFFF4B66);
                break;
            }
            case 27: // horns
                for (int s = -1; s <= 1; s += 2) {
                    shape(c, 0xFFD8304A, side2(x, y, s, r, 0.24f, 0.04f, 0.3f, -0.4f, 0.62f, -0.78f, 0.94f, -0.96f, 0.8f, -0.5f, 0.66f, -0.02f));
                    for (int k = 0; k < 2; k++) line(c, x + s * r * (0.32f + k * 0.14f), y - r * (0.16f + k * 0.28f), x + s * r * (0.64f + k * 0.06f), y - r * (0.12f + k * 0.26f), r * 0.045f, 0x66300010);
                }
                break;
            case 28: // beret
                shape(c, 0xFFD8344F, x - r * 0.66f, y + r * 0.06f, x - r * 0.98f, y - r * 0.2f, x - r * 0.7f, y - r * 0.5f, x, y - r * 0.6f, x + r * 0.6f, y - r * 0.44f, x + r * 0.7f, y - r * 0.12f, x + r * 0.6f, y + r * 0.08f);
                line(c, x - r * 0.05f, y - r * 0.56f, x + r * 0.03f, y - r * 0.72f, r * 0.09f, 0xFF8A1E34);
                line(c, x - r * 0.58f, y + r * 0.05f, x + r * 0.56f, y + r * 0.06f, r * 0.12f, 0xFF8A1E34);
                break;
            case 29: // bandana
                shape(c, 0xFF2F7BE0, x - r * 0.74f, y + r * 0.2f, x - r * 0.7f, y - r * 0.16f, x - r * 0.3f, y - r * 0.4f, x + r * 0.3f, y - r * 0.4f, x + r * 0.7f, y - r * 0.16f, x + r * 0.74f, y + r * 0.2f, x, y + r * 0.08f);
                for (int k = 0; k < 7; k++) circ(c, x + (k - 3) * r * 0.2f, y - r * (0.18f - k % 2 * 0.12f), r * 0.055f, WHITE);
                shape(c, 0xFF2F7BE0, x + r * 0.7f, y + r * 0.1f, x + r * 1.12f, y - r * 0.1f, x + r * 1.06f, y + r * 0.16f, x + r * 1.2f, y + r * 0.4f, x + r * 0.84f, y + r * 0.3f);
                break;
            case 30: // bunny ears on a band
                arc(c, x, y + r * 0.5f, r * 0.78f, 205, 130, r * 0.16f, INK);
                arc(c, x, y + r * 0.5f, r * 0.78f, 206, 128, r * 0.09f, 0xFFFF8AC0);
                for (int s = -1; s <= 1; s += 2) {
                    shape(c, WHITE, side2(x, y, s, r, 0.14f, -0.22f, 0.12f, -0.8f, 0.32f, -1.3f, 0.52f, -0.84f, 0.44f, -0.16f));
                    patch(c, 0xFFFF9FC8, side2(x, y, s, r, 0.24f, -0.34f, 0.23f, -0.8f, 0.32f, -1.08f, 0.42f, -0.8f, 0.36f, -0.32f));
                }
                break;
            case 31: // mushroom
                shape(c, 0xFFE83A48, x - r * 0.9f, y + r * 0.08f, x - r * 0.92f, y - r * 0.34f, x - r * 0.5f, y - r * 0.78f, x, y - r * 0.92f, x + r * 0.5f, y - r * 0.78f, x + r * 0.92f, y - r * 0.34f, x + r * 0.9f, y + r * 0.08f, x, y + r * 0.18f);
                circ(c, x, y - r * 0.52f, r * 0.2f, WHITE);
                for (int s = -1; s <= 1; s += 2) {
                    oval(c, x + s * r * 0.56f, y - r * 0.26f, r * 0.15f, r * 0.18f, WHITE);
                    circ(c, x + s * r * 0.36f, y - r * 0.74f, r * 0.08f, WHITE);
                }
                oval(c, x, y + r * 0.04f, r * 0.12f, r * 0.07f, WHITE);
                break;
            case 32: // sailor
                shape(c, WHITE, x - r * 0.8f, y - r * 0.12f, x - r * 0.72f, y - r * 0.42f, x, y - r * 0.56f, x + r * 0.72f, y - r * 0.42f, x + r * 0.8f, y - r * 0.12f, x, y - r * 0.04f);
                obox(c, x - r * 0.64f, y - r * 0.16f, x + r * 0.64f, y + r * 0.14f, r * 0.05f, 0xFF24407A);
                star(c, x, y - r * 0.01f, r * 0.12f, 0, GOLD);
                shape(c, 0xFF24407A, x + r * 0.6f, y, x + r * 0.98f, y + r * 0.18f, x + r * 0.9f, y + r * 0.42f, x + r * 0.62f, y + r * 0.16f);
                dot(c, x, y - r * 0.58f, r * 0.12f, 0xFFE8455A);
                break;
            case 33: // police
                shape(c, 0xFF24346A, x - r * 0.66f, y - r * 0.08f, x - r * 0.98f, y - r * 0.42f, x - r * 0.5f, y - r * 0.7f, x, y - r * 0.78f, x + r * 0.5f, y - r * 0.7f, x + r * 0.98f, y - r * 0.42f, x + r * 0.66f, y - r * 0.08f);
                obox(c, x - r * 0.66f, y - r * 0.2f, x + r * 0.66f, y + r * 0.04f, r * 0.04f, 0xFF1A1E38);
                shape(c, 0xFF12142A, x - r * 0.6f, y + r * 0.02f, x, y - r * 0.02f, x + r * 0.6f, y + r * 0.02f, x + r * 0.42f, y + r * 0.24f, x, y + r * 0.3f, x - r * 0.42f, y + r * 0.24f);
                star(c, x, y - r * 0.44f, r * 0.21f, 0, GOLD);
                break;
            case 34: // antlers
                for (int pass = 0; pass < 2; pass++) for (int s = -1; s <= 1; s += 2) {
                    float w = r * (pass == 0 ? 0.24f : 0.13f);
                    int cc = pass == 0 ? INK : 0xFFB9814A;
                    line(c, x + s * r * 0.3f, y + r * 0.04f, x + s * r * 0.5f, y - r * 0.6f, w, cc);
                    line(c, x + s * r * 0.5f, y - r * 0.6f, x + s * r * 0.92f, y - r * 1.0f, w, cc);
                    line(c, x + s * r * 0.5f, y - r * 0.6f, x + s * r * 0.4f, y - r * 1.12f, w, cc);
                    line(c, x + s * r * 0.4f, y - r * 0.32f, x + s * r * 0.86f, y - r * 0.46f, w, cc);
                }
                dot(c, x, y - r * 0.02f, r * 0.12f, 0xFFE8344F);
                break;
            case 35: // legionary
                shape(c, 0xFFD8304A, x - r * 0.12f, y - r * 0.4f, x - r * 0.8f, y - r * 0.62f, x - r * 0.56f, y - r * 1.02f, x, y - r * 1.18f, x + r * 0.56f, y - r * 1.02f, x + r * 0.8f, y - r * 0.62f, x + r * 0.12f, y - r * 0.4f);
                for (int k = -3; k <= 3; k++) line(c, x + k * r * 0.07f, y - r * 0.5f, x + k * r * 0.19f, y - r * (1.06f - Math.abs(k) * 0.08f), r * 0.03f, 0x55500010);
                shape(c, 0xFFE8B84A, x - r * 0.72f, y + r * 0.3f, x - r * 0.76f, y - r * 0.2f, x - r * 0.4f, y - r * 0.58f, x + r * 0.4f, y - r * 0.58f, x + r * 0.76f, y - r * 0.2f, x + r * 0.72f, y + r * 0.3f, x + r * 0.52f, y + r * 0.04f, x, y - r * 0.02f, x - r * 0.52f, y + r * 0.04f);
                break;
            case 36: // burning
                shape(c, 0xFFFF5A26, x - r * 0.62f, y + r * 0.1f, x - r * 0.82f, y - r * 0.36f, x - r * 0.6f, y - r * 0.8f, x - r * 0.42f, y - r * 0.56f, x - r * 0.12f, y - r * 1.28f, x + r * 0.16f, y - r * 0.72f, x + r * 0.42f, y - r * 1.02f, x + r * 0.8f, y - r * 0.4f, x + r * 0.62f, y + r * 0.1f, x, y);
                patch(c, 0xFFFFB02E, x - r * 0.44f, y + r * 0.02f, x - r * 0.52f, y - r * 0.36f, x - r * 0.3f, y - r * 0.4f, x - r * 0.08f, y - r * 0.92f, x + r * 0.14f, y - r * 0.44f, x + r * 0.38f, y - r * 0.64f, x + r * 0.5f, y - r * 0.3f, x + r * 0.44f, y + r * 0.02f);
                patch(c, 0xFFFFF4A8, x - r * 0.24f, y, x - r * 0.24f, y - r * 0.26f, x - r * 0.04f, y - r * 0.58f, x + r * 0.12f, y - r * 0.26f, x + r * 0.26f, y - r * 0.32f, x + r * 0.24f, y);
                break;
            case 37: // disco ball
                dot(c, x, y - r * 0.5f, r * 0.6f, 0xFFB9C6E8);
                for (int k = 0; k < 24; k++) {
                    float a = -1 + k % 6 * 0.4f, b = -0.9f + k / 6 * 0.6f, w = (float) Math.cos(b) * (float) Math.sin(a), u = (float) Math.sin(b);
                    int[] tint = {0xFFFF8AD0, 0xFF8FE0FF, 0xFFFFE58A, WHITE, 0xFFB98CFF, 0xFF8FF0C0};
                    box(c, x + w * r * 0.52f - r * 0.07f, y - r * 0.5f + u * r * 0.52f - r * 0.06f, x + w * r * 0.52f + r * 0.07f, y - r * 0.5f + u * r * 0.52f + r * 0.06f, 1, tint[k * 7 % 6]);
                }
                star(c, x - r * 0.24f, y - r * 0.76f, r * 0.2f, 0.4f, WHITE);
                break;
            case 38: // flying saucer
                shape(c, 0xAA9FF0FF, x - r * 0.4f, y - r * 0.3f, x - r * 0.36f, y - r * 0.66f, x, y - r * 0.86f, x + r * 0.36f, y - r * 0.66f, x + r * 0.4f, y - r * 0.3f);
                shape(c, 0xFFB9C3DC, x - r * 1.08f, y - r * 0.16f, x - r * 0.5f, y - r * 0.4f, x + r * 0.5f, y - r * 0.4f, x + r * 1.08f, y - r * 0.16f, x + r * 0.5f, y + r * 0.04f, x - r * 0.5f, y + r * 0.04f);
                for (int k = -2; k <= 2; k++) circ(c, x + k * r * 0.36f, y - r * 0.18f + k * k * r * 0.004f, r * 0.08f, k % 2 == 0 ? 0xFFFFE27A : 0xFFFF6FD8);
                break;
            case 39: { // crown of diamonds
                float[] p = {x - r * 0.66f, y + r * 0.08f, x - r * 0.84f, y - r * 0.6f, x - r * 0.44f, y - r * 0.32f, x - r * 0.3f, y - r * 0.92f, x, y - r * 0.42f, x + r * 0.3f, y - r * 0.92f, x + r * 0.44f, y - r * 0.32f, x + r * 0.84f, y - r * 0.6f, x + r * 0.66f, y + r * 0.08f};
                opoly(c, 0xFF8FF0FF, 3.4f, p, 9);
                for (int k = 0; k < 4; k++) {
                    float gx = x + (k < 2 ? -1 : 1) * r * (k % 2 == 0 ? 0.84f : 0.3f), gy = y - r * (k % 2 == 0 ? 0.66f : 0.98f);
                    dot(c, gx, gy, r * 0.1f, k % 2 == 0 ? 0xFFFF6FD8 : 0xFFFFE27A);
                }
                for (int k = 0; k < 3; k++) poly(c, 0xCCFFFFFF, x + (k - 1) * r * 0.4f - r * 0.1f, y - r * 0.1f, x + (k - 1) * r * 0.4f, y - r * 0.24f, x + (k - 1) * r * 0.4f + r * 0.1f, y - r * 0.1f, x + (k - 1) * r * 0.4f, y + r * 0.03f);
                line(c, x - r * 0.62f, y + r * 0.08f, x + r * 0.62f, y + r * 0.08f, r * 0.12f, 0xFF4FB4E8);
                break;
            }
            default:
        }
    }

    private static float[] side2(float x, float y, int s, float r, float... p) {
        float[] q = new float[p.length];
        for (int i = 0; i < p.length; i += 2) {
            q[i] = x + s * p[i] * r;
            q[i + 1] = y + p[i + 1] * r;
        }
        return q;
    }
}
