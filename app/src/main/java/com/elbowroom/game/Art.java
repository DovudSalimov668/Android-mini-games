package com.elbowroom.game;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.HashMap;

/**
 * Every pixel in the game is drawn by these helpers. Light comes from the upper left: balls are lit
 * like balls, boxes have a face and a lower edge, shadows are soft. There are no image files, so
 * everything stays sharp on any screen. Main thread only: the paints are shared.
 */
public final class Art {
    private Art() {}

    public static final int INK = 0xFF2B1B3D;
    public static final int CREAM = 0xFFFFF3DA;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GOLD = 0xFFFFC93C;
    /** Colours of the four players. {@link Look#apply} changes them when somebody picks another colour. */
    public static final int[] COL = {0xFFFF4B55, 0xFF2F8BFF, 0xFF34C26A, 0xFFFFC22E};
    public static final int[] DARK = {0xFFC93A48, 0xFF1E6FC4, 0xFF27934B, 0xFFD9930F};
    public static final int[] LIGHT = {0xFFFFC2BD, 0xFFB5DCFF, 0xFFBDEEC9, 0xFFFFE9A8};
    /** Names of the four players, in the language of the game or as typed by the players. */
    public static final String[] NAME = {"RUSTY", "SHADOW", "CAPY", "BANDIT"};

    public static final int CALM = 0, HAPPY = 1, DIZZY = 2, SCARED = 3, ANGRY = 4, SLEEPY = 5;

    /** Seconds since launch, used for blinking and idle wobbles. */
    public static float time;

    private static final Paint F = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint S = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint T = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint IMG = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final RectF R = new RectF();
    private static final Matrix M = new Matrix();
    private static Typeface body = Typeface.create("sans-serif-black", Typeface.NORMAL), head = body;

    static {
        F.setStyle(Paint.Style.FILL);
        S.setStyle(Paint.Style.STROKE);
        S.setStrokeCap(Paint.Cap.ROUND);
        S.setStrokeJoin(Paint.Join.ROUND);
        T.setTextAlign(Paint.Align.CENTER);
        T.setTypeface(body);
        T.setStrokeJoin(Paint.Join.ROUND);
    }

    /** Loads the typefaces. Without this call the game falls back to the system font. */
    public static void init(AssetManager a) {
        Grain.photos(a);
        try {
            body = Typeface.createFromAsset(a, "font/main.ttf");
            head = Typeface.createFromAsset(a, "font/title.ttf");
            T.setTypeface(body);
        } catch (RuntimeException e) {
            // Keep the system font.
        }
    }

    // ---------------------------------------------------------------- colour

    public static int mix(int a, int b, float k) {
        k = k < 0 ? 0 : k > 1 ? 1 : k;
        int aa = a >>> 24, ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255;
        int ba = b >>> 24, br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255;
        return (int) (aa + (ba - aa) * k) << 24 | (int) (ar + (br - ar) * k) << 16
                | (int) (ag + (bg - ag) * k) << 8 | (int) (ab + (bb - ab) * k);
    }

    public static int alpha(int col, float a) {
        a = a < 0 ? 0 : a > 1 ? 1 : a;
        return (int) ((col >>> 24) * a) << 24 | col & 0xFFFFFF;
    }

    public static int light(int col, float k) {
        return mix(col, WHITE, k);
    }

    /** Darker, and a touch cooler, like something in the shade. */
    public static int shade(int col, float k) {
        return mix(col, col & 0xFF000000 | 0x1B1035, k);
    }

    /** Outline colour that goes with a fill: dark, but still tinted. */
    public static int edge(int col) {
        return shade(col | 0xFF000000, 0.74f);
    }

    // ---------------------------------------------------------------- light

    private static Bitmap ball, soft, frameShade;

    /** Shading of a lit sphere: white where the light falls, black where it does not. */
    private static Bitmap ball() {
        if (ball != null) return ball;
        int n = 192;
        int[] px = new int[n * n];
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            float x = (i + 0.5f) / n * 2 - 1, y = (j + 0.5f) / n * 2 - 1, q = x * x + y * y;
            if (q >= 1) continue;
            float z = (float) Math.sqrt(1 - q), d = Math.max(0, x * -0.42f + y * -0.62f + z * 0.66f);
            float lit = 0.56f + 0.66f * d;
            // Light bounced back from the ground.
            lit += Math.max(0, y * 0.8f + x * 0.35f - 0.35f) * 0.38f;
            float hx = -0.21f, hy = -0.31f, hz = 0.927f, s = Math.max(0, x * hx + y * hy + z * hz);
            float spec = (float) Math.pow(s, 60) * 0.7f;
            float white = Math.min(0.85f, Math.max(0, lit - 0.98f) * 1.1f + spec), black = Math.max(0, 0.98f - lit) * 0.66f;
            float rim = Math.min(1, (1 - (float) Math.sqrt(q)) * n / 2.4f);
            px[i + j * n] = white > black ? (int) (255 * white * rim) << 24 | 0xFFFFFF : (int) (255 * black * rim) << 24 | 0x1B1035;
        }
        ball = Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888);
        return ball;
    }

    /** A blurred dot: soft shadows and glows are tinted copies of it. */
    private static Bitmap soft() {
        if (soft != null) return soft;
        int n = 96;
        int[] px = new int[n * n];
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            float x = (i + 0.5f) / n * 2 - 1, y = (j + 0.5f) / n * 2 - 1, q = Math.max(0, 1 - (float) Math.sqrt(x * x + y * y));
            px[i + j * n] = (int) (255 * q * q * (3 - 2 * q)) << 24;
        }
        Bitmap b = Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888);
        soft = b.extractAlpha();
        return soft;
    }

    /** Lights a disc drawn in any colour. */
    public static void lit(Canvas c, float x, float y, float rx, float ry) {
        R.set(x - rx, y - ry, x + rx, y + ry);
        c.drawBitmap(ball(), null, R, IMG);
    }

    public static void glow(Canvas c, float x, float y, float r, int col) {
        // faint light is the first thing a weak phone can do without; bright light may be a warning
        if (lite && (col >>> 24) < 0x78) return;
        F.setColor(col);
        F.setFilterBitmap(true);
        R.set(x - r, y - r, x + r, y + r);
        c.drawBitmap(soft(), null, R, F);
    }

    /** Darkens the corners of the picture, like a lens. */
    public static void vignette(Canvas c, float w, float h) {
        if (lite) return;
        if (frameShade == null) {
            int n = 128, m = 64;
            int[] px = new int[n * m];
            for (int j = 0; j < m; j++) for (int i = 0; i < n; i++) {
                float x = (i + 0.5f) / n * 2 - 1, y = (j + 0.5f) / m * 2 - 1, q = Math.max(0, (x * x * x * x + y * y * y * y) * 0.62f - 0.12f);
                px[i + j * n] = (int) (255 * Math.min(0.3f, q * 0.42f)) << 24 | 0x140A28;
            }
            frameShade = Bitmap.createBitmap(px, n, m, Bitmap.Config.ARGB_8888);
        }
        R.set(0, 0, w, h);
        c.drawBitmap(frameShade, null, R, IMG);
    }

    private static final HashMap<Long, LinearGradient> GRADS = new HashMap<>();

    /** Vertical gradient between two heights, for the fill paint. */
    private static Shader grad(int top, int bot, float y0, float y1) {
        long k = (long) top << 32 | bot & 0xFFFFFFFFL;
        LinearGradient g = GRADS.get(k);
        if (g == null) {
            if (GRADS.size() > 220) GRADS.clear();
            g = new LinearGradient(0, 0, 0, 1, top, bot, Shader.TileMode.CLAMP);
            GRADS.put(k, g);
        }
        M.setScale(1, Math.max(0.01f, y1 - y0));
        M.postTranslate(0, y0);
        g.setLocalMatrix(M);
        return g;
    }

    /** Rounded box with a vertical gradient. */
    public static void gbox(Canvas c, float l, float t, float r, float b, float rad, int top, int bot) {
        if (lite && b - t < 70) {
            box(c, l, t, r, b, rad, mix(top, bot, 0.5f));
            return;
        }
        F.setColor(WHITE);
        F.setShader(grad(top, bot, t, b));
        R.set(l, t, r, b);
        c.drawRoundRect(R, rad, rad, F);
        F.setShader(null);
    }

    /** Circle with a vertical gradient. */
    public static void gcirc(Canvas c, float x, float y, float r, int top, int bot) {
        if (r <= 0) return;
        if (lite && r < 40) {
            circ(c, x, y, r, mix(top, bot, 0.5f));
            return;
        }
        F.setColor(WHITE);
        F.setShader(grad(top, bot, y - r, y + r));
        c.drawCircle(x, y, r, F);
        F.setShader(null);
    }

    public static void gpoly(Canvas c, int top, int bot, float[] p, int count) {
        float y0 = p[1], y1 = p[1];
        for (int i = 1; i < count; i++) {
            y0 = Math.min(y0, p[i * 2 + 1]);
            y1 = Math.max(y1, p[i * 2 + 1]);
        }
        Path q = outline(p, count);
        F.setColor(WHITE);
        F.setShader(grad(top, bot, (y0 - p[1]) * res, (y1 - p[1]) * res));
        c.save();
        c.translate(p[0], p[1]);
        c.scale(1 / res, 1 / res);
        c.drawPath(q, F);
        c.restore();
        F.setShader(null);
    }

    /** A thick slab lying on the ground: soft shadow, side of height h, lit top. */
    public static void slab(Canvas c, float l, float t, float r, float b, float rad, float h, int col) {
        glow(c, l, b + h, rad * 2 + 40, 0x44000000);
        glow(c, r, b + h, rad * 2 + 40, 0x44000000);
        F.setColor(0x38100820);
        R.set(l - 6, t + h * 0.6f, r + 6, b + h + 12);
        c.drawRoundRect(R, rad + 6, rad + 6, F);
        int e = edge(col);
        F.setColor(e);
        R.set(l - 4, t - 4, r + 4, b + h + 4);
        c.drawRoundRect(R, rad + 4, rad + 4, F);
        gbox(c, l, t + h, r, b + h, rad, shade(col, 0.34f), shade(col, 0.52f));
        gbox(c, l, t, r, b, rad, light(col, 0.12f), shade(col, 0.07f));
        S.setColor(alpha(WHITE, 0.3f));
        S.setStrokeWidth(4);
        R.set(l + 3, t + 3, r - 3, b - 1);
        c.drawRoundRect(R, rad, rad, S);
    }

    // ---------------------------------------------------------------- shapes

    public static void circ(Canvas c, float x, float y, float r, int col) {
        if (r <= 0) return;
        F.setColor(col);
        c.drawCircle(x, y, r, F);
    }

    /** A lit ball with a dark outline: the house style for round objects. */
    public static void dot(Canvas c, float x, float y, float r, int col) {
        if (r <= 0) return;
        float e = Math.min(3.5f, 1.4f + r * 0.14f);
        F.setColor(edge(col));
        c.drawCircle(x, y, r + e, F);
        F.setColor(col);
        c.drawCircle(x, y, r, F);
        if (r > 4) lit(c, x, y, r, r);
    }

    public static void ring(Canvas c, float x, float y, float r, float w, int col) {
        if (r <= 0) return;
        S.setColor(col);
        S.setStrokeWidth(w);
        c.drawCircle(x, y, r, S);
    }

    public static void oval(Canvas c, float x, float y, float rx, float ry, int col) {
        F.setColor(col);
        R.set(x - rx, y - ry, x + rx, y + ry);
        c.drawOval(R, F);
    }

    public static void rect(Canvas c, float l, float t, float r, float b, int col) {
        F.setColor(col);
        c.drawRect(l, t, r, b, F);
    }

    public static void box(Canvas c, float l, float t, float r, float b, float rad, int col) {
        F.setColor(col);
        R.set(l, t, r, b);
        c.drawRoundRect(R, rad, rad, F);
    }

    /** A solid box: outline, lower edge in shadow, lit face with a sheen. */
    public static void obox(Canvas c, float l, float t, float r, float b, float rad, int col) {
        float h = b - t, w = r - l, lip = Math.min(9, Math.min(h, w) * 0.17f);
        rad = Math.min(rad, Math.min(h, w) / 2);
        F.setColor(edge(col));
        R.set(l - 3.5f, t - 3.5f, r + 3.5f, b + 3.5f);
        c.drawRoundRect(R, rad + 3.5f, rad + 3.5f, F);
        F.setColor(shade(col, 0.32f));
        R.set(l, t, r, b);
        c.drawRoundRect(R, rad, rad, F);
        if (h > 64) gbox(c, l, t, r, b - lip, rad, light(col, 0.13f), shade(col, 0.05f));
        else {
            F.setColor(col);
            R.set(l, t, r, b - lip);
            c.drawRoundRect(R, rad, rad, F);
        }
        if (w > 9 && h > 9) {
            float in = Math.min(rad * 0.55f + 1.5f, w * 0.3f), s = Math.max(1.6f, Math.min(5, h * 0.09f));
            F.setColor(0x66FFFFFF);
            R.set(l + in, t + 2.2f, r - in, t + 2.2f + s);
            c.drawRoundRect(R, s / 2, s / 2, F);
        }
    }

    public static void frame(Canvas c, float l, float t, float r, float b, float rad, float w, int col) {
        S.setColor(col);
        S.setStrokeWidth(w);
        R.set(l, t, r, b);
        c.drawRoundRect(R, rad, rad, S);
    }

    public static void line(Canvas c, float x1, float y1, float x2, float y2, float w, int col) {
        S.setColor(col);
        S.setStrokeWidth(w);
        c.drawLine(x1, y1, x2, y2, S);
    }

    public static void lines(Canvas c, float[] pts, int off, int count, float w, int col) {
        if (count < 4) return;
        S.setColor(col);
        S.setStrokeWidth(w);
        c.drawLines(pts, off, count, S);
    }

    public static void arc(Canvas c, float x, float y, float r, float from, float sweep, float w, int col) {
        S.setColor(col);
        S.setStrokeWidth(w);
        R.set(x - r, y - r, x + r, y + r);
        c.drawArc(R, from, sweep, false, S);
    }

    public static void pie(Canvas c, float x, float y, float r, float from, float sweep, int col) {
        F.setColor(col);
        c.save();
        c.translate(x, y);
        c.scale(1 / res, 1 / res);
        R.set(-r * res, -r * res, r * res, r * res);
        c.drawArc(R, from, sweep, true, F);
        c.restore();
    }

    /**
     * Device pixels per world unit. Android 8 rasterises paths at scale 1 and stretches the result,
     * so paths are built at device size and drawn scaled down to stay sharp.
     */
    public static float res = 1.5f;
    /** Simple graphics for weak phones. */
    public static boolean lite;
    /** A strong phone: pictures that are painted once get all the pixels of the screen and every small thing. */
    public static boolean fine;

    private static final int CACHE = 256;
    private static final Path[] PATHS = new Path[CACHE];
    /** Rounded outline that each cached path was built from. */
    private static final int[][] SHAPES = new int[CACHE][];

    /**
     * Android 8 also re-rasterises a path on the CPU whenever it was modified. Identical outlines,
     * wherever they are on screen, therefore share one untouched Path object.
     */
    private static Path outline(float[] p, int count) {
        int h = count, m = count * 2;
        for (int i = 2; i < m; i++) {
            h = (h ^ Math.round((p[i] - p[i & 1]) * res * 4)) * 0x9E3779B1;
            h ^= h >>> 15;
        }
        int slot = h & CACHE - 1;
        Path q = PATHS[slot];
        int[] was = SHAPES[slot];
        if (q != null && was.length == m && same(was, p, m)) return q;
        if (q == null) q = PATHS[slot] = new Path();
        if (was == null || was.length != m) was = SHAPES[slot] = new int[m];
        for (int i = 2; i < m; i++) was[i] = Math.round((p[i] - p[i & 1]) * res * 4);
        q.reset();
        q.moveTo(0, 0);
        // Built from the rounded numbers, so that a cached outline never depends on who drew it first.
        for (int i = 1; i < count; i++) q.lineTo(was[i * 2] / 4f, was[i * 2 + 1] / 4f);
        q.close();
        return q;
    }

    private static boolean same(int[] was, float[] p, int m) {
        for (int i = 2; i < m; i++) if (was[i] != Math.round((p[i] - p[i & 1]) * res * 4)) return false;
        return true;
    }

    public static void poly(Canvas c, int col, float... p) {
        poly(c, col, p, p.length / 2);
    }

    public static void poly(Canvas c, int col, float[] p, int count) {
        Path q = outline(p, count);
        F.setColor(col);
        c.save();
        c.translate(p[0], p[1]);
        c.scale(1 / res, 1 / res);
        c.drawPath(q, F);
        c.restore();
    }

    /** Polygon with ink outline. */
    public static void opoly(Canvas c, int col, float w, float[] p, int count) {
        Path q = outline(p, count);
        S.setColor(INK);
        S.setStrokeWidth(w * res);
        F.setColor(col);
        c.save();
        c.translate(p[0], p[1]);
        c.scale(1 / res, 1 / res);
        c.drawPath(q, S);
        c.drawPath(q, F);
        c.restore();
    }

    private static final float[] STAR = new float[20];

    public static void star(Canvas c, float x, float y, float r, float rot, int col) {
        for (int i = 0; i < 10; i++) {
            double a = rot - Math.PI / 2 + i * Math.PI / 5;
            float q = i % 2 == 0 ? r : r * 0.48f;
            STAR[i * 2] = x + (float) Math.cos(a) * q;
            STAR[i * 2 + 1] = y + (float) Math.sin(a) * q;
        }
        opoly(c, col, r * 0.28f, STAR, 10);
        gpoly(c, light(col, 0.35f), shade(col, 0.12f), STAR, 10);
        if (r > 9) circ(c, x - r * 0.2f, y - r * 0.24f, r * 0.14f, 0x99FFFFFF);
    }

    public static void heart(Canvas c, float x, float y, float r, int col) {
        for (int k = 0; k < 2; k++) {
            float g = k == 0 ? r * 0.22f : 0;
            int cc = k == 0 ? INK : col;
            circ(c, x - r * 0.45f, y - r * 0.25f, r * 0.52f + g, cc);
            circ(c, x + r * 0.45f, y - r * 0.25f, r * 0.52f + g, cc);
            poly(c, cc, x - r * 0.93f - g, y - g * 0.4f, x + r * 0.93f + g, y - g * 0.4f, x, y + r + g * 1.3f);
        }
        oval(c, x - r * 0.5f, y - r * 0.42f, r * 0.2f, r * 0.13f, 0xAAFFFFFF);
    }

    /** Triangle arrow head pointing along angle a. */
    public static void arrow(Canvas c, float x, float y, float r, float a, int col) {
        float cs = (float) Math.cos(a), sn = (float) Math.sin(a);
        poly(c, col, x + cs * r, y + sn * r,
                x - cs * r * 0.6f - sn * r * 0.8f, y - sn * r * 0.6f + cs * r * 0.8f,
                x - cs * r * 0.6f + sn * r * 0.8f, y - sn * r * 0.6f - cs * r * 0.8f);
    }

    /** Soft contact shadow on the ground. */
    public static void shadow(Canvas c, float x, float y, float r) {
        F.setColor(0x9A120820);
        F.setFilterBitmap(true);
        R.set(x - r * 1.35f, y - r * 0.5f, x + r * 1.35f, y + r * 0.5f);
        c.drawBitmap(soft(), null, R, F);
    }

    // ---------------------------------------------------------------- text

    public static void text(Canvas c, String s, float x, float y, float size, int col) {
        s = Tr.t(s);
        T.setStyle(Paint.Style.FILL);
        T.setTextSize(size);
        T.setColor(col);
        c.drawText(s, x, y + size * 0.355f, T);
    }

    /** Raised lettering: outline, a lower edge, and the letter itself. */
    public static void otext(Canvas c, String s, float x, float y, float size, int col) {
        s = Tr.t(s);
        float base = y + size * 0.355f;
        T.setTextSize(size);
        T.setStyle(Paint.Style.STROKE);
        T.setStrokeWidth(size * 0.2f);
        T.setColor(INK);
        c.drawText(s, x, base + size * 0.065f, T);
        c.drawText(s, x, base, T);
        T.setStyle(Paint.Style.FILL);
        if (size > 30) {
            T.setColor(shade(col, 0.35f));
            c.drawText(s, x, base + size * 0.05f, T);
            T.setShader(grad(light(col, 0.42f), col, base - size * 0.72f, base));
            T.setColor(WHITE);
            c.drawText(s, x, base, T);
            T.setShader(null);
        } else {
            T.setColor(col);
            c.drawText(s, x, base, T);
        }
    }

    /** Big display lettering in the title face. */
    public static void title(Canvas c, String s, float x, float y, float size, int col) {
        T.setTypeface(head);
        s = Tr.t(s);
        float base = y + size * 0.36f;
        T.setTextSize(size);
        T.setStyle(Paint.Style.STROKE);
        T.setColor(INK);
        T.setStrokeWidth(size * 0.24f);
        c.drawText(s, x, base + size * 0.12f, T);
        c.drawText(s, x, base, T);
        T.setStyle(Paint.Style.FILL);
        for (int k = 5; k > 0; k--) {
            T.setColor(shade(col, 0.3f + k * 0.05f));
            c.drawText(s, x, base + size * 0.024f * k, T);
        }
        T.setShader(grad(light(col, 0.62f), col, base - size * 0.72f, base));
        T.setColor(WHITE);
        c.drawText(s, x, base, T);
        T.setShader(null);
        T.setTypeface(body);
    }

    public static float titleWidth(String s, float size) {
        T.setTypeface(head);
        float w = width(s, size);
        T.setTypeface(body);
        return w;
    }

    public static float width(String s, float size) {
        T.setTextSize(size);
        return T.measureText(Tr.t(s));
    }

    /** Largest size up to `size` at which the text fits in `max` units. */
    public static float fit(String s, float size, float max) {
        float w = width(s, size);
        return w > max ? size * max / w : size;
    }

    /** Word-wrapped, centred text. Returns the height used. */
    public static float para(Canvas c, String s, float x, float y, float size, float max, int col) {
        String raw = String.valueOf(Tr.RAW);
        String[] words = Tr.t(s).split(" ");
        StringBuilder row = new StringBuilder();
        float yy = y;
        for (String w : words) {
            if (row.length() > 0 && width(raw + row + " " + w, size) > max) {
                text(c, raw + row, x, yy, size, col);
                yy += size * 1.25f;
                row.setLength(0);
            }
            if (row.length() > 0) row.append(' ');
            row.append(w);
        }
        text(c, raw + row, x, yy, size, col);
        return yy - y + size * 1.25f;
    }

    // ---------------------------------------------------------------- backdrops

    public static void bg(Canvas c, float w, float h, int col) {
        bg(c, w, h, light(col, 0.16f), shade(col, 0.2f));
    }

    public static void bg(Canvas c, float w, float h, int top, int bot) {
        F.setColor(WHITE);
        F.setShader(grad(top, bot, 0, h));
        c.drawRect(-80, -80, w + 80, h + 80, F);
        F.setShader(null);
    }

    public static void dots(Canvas c, float w, float h, float step, float r, int col) {
        F.setColor(col);
        int row = 0;
        for (float y = step / 2; y < h + step; y += step, row++)
            for (float x = row % 2 == 0 ? 0 : step / 2; x < w + step; x += step) c.drawCircle(x, y, r, F);
    }

    public static void stripes(Canvas c, float w, float h, float step, float shift, int col) {
        S.setStrokeCap(Paint.Cap.BUTT);
        S.setColor(col);
        S.setStrokeWidth(step * 0.7f);
        shift %= step * 2;
        for (float x = -h - step * 2 + shift; x < w + step * 2; x += step * 2) c.drawLine(x, h + 40, x + h + 80, -40, S);
        S.setStrokeCap(Paint.Cap.ROUND);
    }

    public static void image(Canvas c, Bitmap b, float l, float t, float r, float d) {
        F.setColor(WHITE);
        F.setFilterBitmap(true);
        R.set(l, t, r, d);
        c.drawBitmap(b, null, R, F);
    }

    private static Bitmap rayMask;

    /** Sunburst. A single rotating alpha mask: big rotating wedges are far too slow on Android 8. */
    public static void rays(Canvas c, float x, float y, float r, float rot, int col) {
        if (lite) return;
        if (rayMask == null) {
            int s = 1024;
            rayMask = Bitmap.createBitmap(s, s, Bitmap.Config.ALPHA_8);
            Canvas m = new Canvas(rayMask);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(WHITE);
            for (int i = 0; i < 14; i++) m.drawArc(new RectF(-s, -s, s * 2, s * 2), i * 360f / 14, 180f / 14, true, p);
        }
        F.setColor(col);
        F.setFilterBitmap(true);
        c.save();
        c.rotate(rot % 360, x, y);
        R.set(x - r, y - r, x + r, y + r);
        c.drawBitmap(rayMask, null, R, F);
        c.restore();
    }

    // ---------------------------------------------------------------- characters

    /** Draws player `who`. lookX and lookY (-1..1) move the pupils. */
    public static void critter(Canvas c, int who, float x, float y, float r, float lookX, float lookY, int mood) {
        Look.draw(c, Look.of[who], x, y, r, lookX, lookY, mood);
    }

    /** The same, squashed: sx and sy scale the body around its feet, lean tilts it (degrees). */
    public static void critter(Canvas c, int who, float x, float y, float r, float lookX, float lookY, int mood, float sx, float sy, float lean) {
        c.save();
        c.translate(x, y + r);
        c.rotate(lean);
        c.scale(sx, sy);
        Look.draw(c, Look.of[who], 0, -r, r, lookX, lookY, mood);
        c.restore();
    }

    /** Hat of player `who` on something else, such as a cow. */
    public static void wear(Canvas c, int h, float x, float y, float r) {
        Look.hat(c, h, x, y, r);
    }

    public static void cow(Canvas c, float x, float y, float r, int mood) {
        for (int s = -1; s <= 1; s += 2) {
            line(c, x + s * r * 0.5f, y + r * 0.5f, x + s * r * 0.5f, y + r * 0.95f, r * 0.26f, INK);
            oval(c, x + s * r * 0.95f, y - r * 0.55f, r * 0.3f, r * 0.17f, INK);
            line(c, x + s * r * 0.4f, y - r * 0.8f, x + s * r * 0.55f, y - r * 1.12f, r * 0.16f, 0xFFE9C46A);
        }
        circ(c, x, y, r * 0.85f + 3, INK);
        circ(c, x, y, r * 0.85f, WHITE);
        circ(c, x - r * 0.45f, y - r * 0.3f, r * 0.3f, 0xFF4A3A55);
        circ(c, x + r * 0.5f, y + r * 0.05f, r * 0.24f, 0xFF4A3A55);
        lit(c, x, y, r * 0.85f, r * 0.85f);
        oval(c, x, y + r * 0.38f, r * 0.55f, r * 0.33f, 0xFFFFB3BA);
        oval(c, x, y + r * 0.26f, r * 0.42f, r * 0.12f, 0x55FFFFFF);
        circ(c, x - r * 0.2f, y + r * 0.36f, r * 0.07f, INK);
        circ(c, x + r * 0.2f, y + r * 0.36f, r * 0.07f, INK);
        for (int s = -1; s <= 1; s += 2) {
            float ex = x + s * r * 0.28f, ey = y - r * 0.2f;
            circ(c, ex, ey, r * 0.2f, WHITE);
            if (mood == DIZZY) {
                line(c, ex - r * 0.1f, ey - r * 0.1f, ex + r * 0.1f, ey + r * 0.1f, r * 0.08f, INK);
                line(c, ex + r * 0.1f, ey - r * 0.1f, ex - r * 0.1f, ey + r * 0.1f, r * 0.08f, INK);
            } else circ(c, ex, ey, r * (mood == SCARED ? 0.07f : 0.12f), INK);
        }
    }

    /** A goose. dir -1 faces left, 1 faces right. */
    public static void goose(Canvas c, float x, float y, float r, float dir, boolean open) {
        for (int k = 0; k < 2; k++) {
            float g = k == 0 ? 4 : 0;
            int cc = k == 0 ? INK : WHITE;
            oval(c, x - dir * r * 0.2f, y + r * 0.35f, r * 0.85f + g, r * 0.55f + g, cc);
            line(c, x + dir * r * 0.4f, y + r * 0.2f, x + dir * r * 0.5f, y - r * 0.8f, r * 0.36f + g * 2, cc);
            circ(c, x + dir * r * 0.55f, y - r * 0.95f, r * 0.32f + g, cc);
        }
        lit(c, x - dir * r * 0.2f, y + r * 0.35f, r * 0.85f, r * 0.55f);
        lit(c, x + dir * r * 0.55f, y - r * 0.95f, r * 0.32f, r * 0.32f);
        float bx = x + dir * r * 0.8f, by = y - r * 0.95f, gp = open ? r * 0.2f : r * 0.03f;
        poly(c, INK, bx - dir * 3, by - r * 0.22f - gp, bx + dir * (r * 0.55f + 5), by - gp * 1.8f, bx - dir * 3, by + 3 - gp * 0.4f);
        poly(c, INK, bx - dir * 3, by + r * 0.22f + gp, bx + dir * (r * 0.5f + 5), by + gp * 1.8f, bx - dir * 3, by - 3 + gp * 0.4f);
        poly(c, 0xFFFF9A3C, bx, by - r * 0.14f - gp, bx + dir * r * 0.5f, by - gp * 1.8f, bx, by - gp * 0.4f);
        poly(c, 0xFFFF9A3C, bx, by + r * 0.14f + gp, bx + dir * r * 0.45f, by + gp * 1.8f, bx, by + gp * 0.4f);
        circ(c, x + dir * r * 0.62f, y - r * 1.02f, r * 0.09f, INK);
        arc(c, x - dir * r * 0.3f, y + r * 0.3f, r * 0.35f, 20, 140, 4, 0xFFC9C2D6);
    }
}
