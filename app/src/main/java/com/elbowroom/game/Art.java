package com.elbowroom.game;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Every pixel in the game is drawn by these helpers. There are no image files, which keeps the
 * APK tiny and sharp on any screen. Main thread only: the paints are shared.
 */
public final class Art {
    private Art() {}

    public static final int INK = 0xFF2B1B3D;
    public static final int CREAM = 0xFFFFF3DA;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GOLD = 0xFFFFC93C;
    /** Player colours: Chili, Bloop, Moss, Zest. */
    public static final int[] COL = {0xFFFF5A5F, 0xFF2F9BFF, 0xFF3CC46A, 0xFFFFC22E};
    public static final int[] DARK = {0xFFC93A48, 0xFF1E6FC4, 0xFF27934B, 0xFFD9930F};
    public static final int[] LIGHT = {0xFFFFC2BD, 0xFFB5DCFF, 0xFFBDEEC9, 0xFFFFE9A8};
    public static final String[] NAME = {"CHILI", "BLOOP", "MOSS", "ZEST"};

    public static final int CALM = 0, HAPPY = 1, DIZZY = 2, SCARED = 3, ANGRY = 4, SLEEPY = 5;

    public static final int HATS = 9;
    public static final String[] HAT_NAME = {"BARE", "CROWN", "TOP HAT", "PARTY", "PROPELLER",
            "CHEF", "VIKING", "COWBOY", "FLOWER"};
    /** Hat worn by each player. */
    public static final int[] hat = {0, 0, 0, 0};
    /** Seconds since launch, used for blinking and idle wobbles. */
    public static float time;

    private static final Paint F = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint S = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint T = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF R = new RectF();

    static {
        F.setStyle(Paint.Style.FILL);
        S.setStyle(Paint.Style.STROKE);
        S.setStrokeCap(Paint.Cap.ROUND);
        S.setStrokeJoin(Paint.Join.ROUND);
        T.setTextAlign(Paint.Align.CENTER);
        T.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        T.setStrokeJoin(Paint.Join.ROUND);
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

    // ---------------------------------------------------------------- shapes

    public static void circ(Canvas c, float x, float y, float r, int col) {
        if (r <= 0) return;
        F.setColor(col);
        c.drawCircle(x, y, r, F);
    }

    /** Circle with a chunky ink outline, the house style for solid objects. */
    public static void dot(Canvas c, float x, float y, float r, int col) {
        if (r <= 0) return;
        F.setColor(INK);
        c.drawCircle(x, y, r + 3.5f, F);
        F.setColor(col);
        c.drawCircle(x, y, r, F);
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

    public static void obox(Canvas c, float l, float t, float r, float b, float rad, int col) {
        F.setColor(INK);
        R.set(l - 3.5f, t - 3.5f, r + 3.5f, b + 3.5f);
        c.drawRoundRect(R, rad + 3.5f, rad + 3.5f, F);
        F.setColor(col);
        R.set(l, t, r, b);
        c.drawRoundRect(R, rad, rad, F);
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
    }

    public static void heart(Canvas c, float x, float y, float r, int col) {
        for (int k = 0; k < 2; k++) {
            float g = k == 0 ? r * 0.22f : 0;
            int cc = k == 0 ? INK : col;
            circ(c, x - r * 0.45f, y - r * 0.25f, r * 0.52f + g, cc);
            circ(c, x + r * 0.45f, y - r * 0.25f, r * 0.52f + g, cc);
            poly(c, cc, x - r * 0.93f - g, y - g * 0.4f, x + r * 0.93f + g, y - g * 0.4f, x, y + r + g * 1.3f);
        }
    }

    /** Triangle arrow head pointing along angle a. */
    public static void arrow(Canvas c, float x, float y, float r, float a, int col) {
        float cs = (float) Math.cos(a), sn = (float) Math.sin(a);
        poly(c, col, x + cs * r, y + sn * r,
                x - cs * r * 0.6f - sn * r * 0.8f, y - sn * r * 0.6f + cs * r * 0.8f,
                x - cs * r * 0.6f + sn * r * 0.8f, y - sn * r * 0.6f - cs * r * 0.8f);
    }

    public static void shadow(Canvas c, float x, float y, float r) {
        oval(c, x, y, r, r * 0.36f, 0x33201030);
    }

    // ---------------------------------------------------------------- text

    public static void text(Canvas c, String s, float x, float y, float size, int col) {
        T.setStyle(Paint.Style.FILL);
        T.setTextSize(size);
        T.setColor(col);
        c.drawText(s, x, y + size * 0.36f, T);
    }

    /** Text with an ink outline. */
    public static void otext(Canvas c, String s, float x, float y, float size, int col) {
        T.setTextSize(size);
        T.setStyle(Paint.Style.STROKE);
        T.setStrokeWidth(size * 0.2f);
        T.setColor(INK);
        c.drawText(s, x, y + size * 0.36f, T);
        T.setStyle(Paint.Style.FILL);
        T.setColor(col);
        c.drawText(s, x, y + size * 0.36f, T);
    }

    public static float width(String s, float size) {
        T.setTextSize(size);
        return T.measureText(s);
    }

    /** Largest size up to `size` at which the text fits in `max` units. */
    public static float fit(String s, float size, float max) {
        float w = width(s, size);
        return w > max ? size * max / w : size;
    }

    /** Word-wrapped, centred text. Returns the height used. */
    public static float para(Canvas c, String s, float x, float y, float size, float max, int col) {
        String[] words = s.split(" ");
        StringBuilder row = new StringBuilder();
        float yy = y;
        for (String w : words) {
            if (row.length() > 0 && width(row + " " + w, size) > max) {
                text(c, row.toString(), x, yy, size, col);
                yy += size * 1.25f;
                row.setLength(0);
            }
            if (row.length() > 0) row.append(' ');
            row.append(w);
        }
        text(c, row.toString(), x, yy, size, col);
        return yy - y + size * 1.25f;
    }

    // ---------------------------------------------------------------- backdrops

    public static void bg(Canvas c, float w, float h, int col) {
        rect(c, -80, -80, w + 80, h + 80, col);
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

    // ---------------------------------------------------------------- critters

    /** Draws player `who`. lookX and lookY (-1..1) move the pupils. */
    public static void critter(Canvas c, int who, float x, float y, float r, float lookX, float lookY, int mood) {
        int col = COL[who], dk = DARK[who];
        float o = Math.max(2f, r * 0.12f);
        // ears first so that the body overlaps them
        if (who == 0) {
            for (int s = -1; s <= 1; s += 2) {
                poly(c, INK, x + s * r * 0.25f, y - r * 0.7f, x + s * r * 0.98f, y - r * 1.45f, x + s * r * 1.02f, y - r * 0.35f);
                poly(c, dk, x + s * r * 0.45f, y - r * 0.75f, x + s * r * 0.86f, y - r * 1.2f, x + s * r * 0.88f, y - r * 0.45f);
            }
        } else if (who == 1) {
            for (int s = -1; s <= 1; s += 2) {
                float wob = (float) Math.sin(time * 5 + s) * r * 0.08f;
                line(c, x + s * r * 0.35f, y - r * 0.8f, x + s * r * 0.6f + wob, y - r * 1.4f, o, INK);
                circ(c, x + s * r * 0.6f + wob, y - r * 1.4f, r * 0.24f, INK);
                circ(c, x + s * r * 0.6f + wob, y - r * 1.4f, r * 0.15f, LIGHT[1]);
            }
        } else if (who == 2) {
            for (int s = -1; s <= 1; s += 2) {
                circ(c, x + s * r * 0.5f, y - r * 0.68f, r * 0.47f, INK);
                circ(c, x + s * r * 0.5f, y - r * 0.68f, r * 0.47f - o, col);
            }
        } else {
            for (int s = -1; s <= 1; s++)
                line(c, x, y - r * 0.85f, x + s * r * 0.32f, y - r * (s == 0 ? 1.45f : 1.28f), o * 1.7f, INK);
        }
        circ(c, x, y, r, INK);
        circ(c, x, y, r - o, col);
        oval(c, x, y + r * 0.42f, r * 0.52f, r * 0.36f, LIGHT[who]);

        float ey = who == 2 ? y - r * 0.5f : y - r * 0.18f, ex = who == 2 ? r * 0.48f : r * 0.36f;
        float er = r * (mood == SCARED ? 0.32f : 0.27f);
        boolean blink = mood == CALM && (time + who * 1.7f) % 3.4f < 0.12f;
        for (int s = -1; s <= 1; s += 2) {
            float px = x + s * ex;
            if (mood == HAPPY) {
                arc(c, px, ey + r * 0.08f, r * 0.19f, 190, 160, o, INK);
            } else if (mood == DIZZY) {
                float q = r * 0.17f;
                line(c, px - q, ey - q, px + q, ey + q, o, INK);
                line(c, px + q, ey - q, px - q, ey + q, o, INK);
            } else if (mood == SLEEPY || blink) {
                line(c, px - r * 0.17f, ey, px + r * 0.17f, ey, o, INK);
            } else {
                circ(c, px, ey, er, WHITE);
                circ(c, px + lookX * er * 0.42f, ey + lookY * er * 0.42f, er * (mood == SCARED ? 0.36f : 0.58f), INK);
                if (mood == ANGRY) line(c, px - s * er * 0.8f, ey - er * 0.5f, px + s * er, ey - er * 1.2f, o, INK);
            }
        }
        float my = y + r * 0.32f;
        if (who == 3) {
            poly(c, INK, x - r * 0.27f, my - r * 0.18f, x + r * 0.27f, my - r * 0.18f, x, my + r * 0.24f);
            poly(c, 0xFFFF8A3C, x - r * 0.15f, my - r * 0.11f, x + r * 0.15f, my - r * 0.11f, x, my + r * 0.12f);
        } else if (mood == SCARED || mood == DIZZY) {
            circ(c, x, my + r * 0.06f, r * 0.15f, INK);
        } else if (mood == HAPPY) {
            pie(c, x, my - r * 0.08f, r * 0.27f, 0, 180, INK);
        } else {
            arc(c, x, my - r * 0.12f, r * 0.2f, 25, 130, o * 0.8f, INK);
        }
        if (r > 15) wear(c, hat[who], x, y - r * 0.86f, r);
    }

    /** Hat with its brim centred on (x, y). */
    public static void wear(Canvas c, int h, float x, float y, float r) {
        float o = Math.max(2f, r * 0.1f);
        switch (h) {
            case 1:
                float[] cr = {x - r * 0.5f, y + r * 0.05f, x - r * 0.6f, y - r * 0.55f, x - r * 0.24f, y - r * 0.26f, x, y - r * 0.7f,
                        x + r * 0.24f, y - r * 0.26f, x + r * 0.6f, y - r * 0.55f, x + r * 0.5f, y + r * 0.05f};
                opoly(c, GOLD, o * 1.6f, cr, 7);
                circ(c, x, y - r * 0.14f, r * 0.1f, 0xFFFF4F79);
                break;
            case 2:
                obox(c, x - r * 0.66f, y - r * 0.08f, x + r * 0.66f, y + r * 0.08f, r * 0.08f, 0xFF4A3A63);
                obox(c, x - r * 0.4f, y - r * 0.85f, x + r * 0.4f, y - r * 0.05f, r * 0.06f, 0xFF4A3A63);
                rect(c, x - r * 0.4f, y - r * 0.3f, x + r * 0.4f, y - r * 0.12f, 0xFFFF4F79);
                break;
            case 3:
                float[] pt = {x - r * 0.42f, y + r * 0.05f, x, y - r * 0.95f, x + r * 0.42f, y + r * 0.05f};
                opoly(c, 0xFF9B5DE5, o * 1.6f, pt, 3);
                line(c, x - r * 0.2f, y - r * 0.3f, x + r * 0.26f, y - r * 0.18f, o, GOLD);
                dot(c, x, y - r * 0.95f, r * 0.14f, 0xFFFFE14D);
                break;
            case 4:
                pie(c, x, y + r * 0.1f, r * 0.55f, 180, 180, INK);
                pie(c, x, y + r * 0.1f, r * 0.45f, 180, 90, 0xFFFF5A5F);
                pie(c, x, y + r * 0.1f, r * 0.45f, 270, 90, 0xFFFFD23F);
                float pw = (float) Math.cos(time * 14) * r * 0.6f;
                line(c, x, y - r * 0.4f, x, y - r * 0.62f, o, INK);
                line(c, x - pw, y - r * 0.64f, x + pw, y - r * 0.64f, o * 1.8f, 0xFF2F9BFF);
                break;
            case 5:
                for (int k = 0; k < 2; k++) {
                    float g = k == 0 ? o * 0.9f : 0;
                    int cc = k == 0 ? INK : WHITE;
                    circ(c, x - r * 0.34f, y - r * 0.5f, r * 0.27f + g, cc);
                    circ(c, x + r * 0.34f, y - r * 0.5f, r * 0.27f + g, cc);
                    circ(c, x, y - r * 0.64f, r * 0.31f + g, cc);
                    box(c, x - r * 0.38f - g, y - r * 0.45f - g, x + r * 0.38f + g, y + r * 0.06f + g, 3, cc);
                }
                break;
            case 6:
                for (int s = -1; s <= 1; s += 2) {
                    float[] hn = {x + s * r * 0.4f, y - r * 0.2f, x + s * r * 0.95f, y - r * 0.75f, x + s * r * 0.55f, y + r * 0.08f};
                    opoly(c, CREAM, o * 1.6f, hn, 3);
                }
                pie(c, x, y + r * 0.1f, r * 0.58f, 180, 180, INK);
                pie(c, x, y + r * 0.06f, r * 0.47f, 180, 180, 0xFFB9C3D6);
                line(c, x, y - r * 0.38f, x, y, o, 0xFF7C879E);
                break;
            case 7:
                obox(c, x - r * 0.36f, y - r * 0.6f, x + r * 0.36f, y, r * 0.18f, 0xFFB5723A);
                oval(c, x, y, r * 0.92f, r * 0.2f, INK);
                oval(c, x, y - o * 0.2f, r * 0.82f, r * 0.12f, 0xFFB5723A);
                break;
            case 8:
                for (int k = 0; k < 5; k++) {
                    double a = k * Math.PI * 0.4 + time * 0.6;
                    dot(c, x + r * 0.4f + (float) Math.cos(a) * r * 0.2f, y - r * 0.02f + (float) Math.sin(a) * r * 0.2f, r * 0.13f, 0xFFFF9BD2);
                }
                circ(c, x + r * 0.4f, y - r * 0.02f, r * 0.14f, GOLD);
                break;
            default:
        }
    }

    public static void cow(Canvas c, float x, float y, float r, int mood) {
        for (int s = -1; s <= 1; s += 2) {
            line(c, x + s * r * 0.5f, y + r * 0.5f, x + s * r * 0.5f, y + r * 0.95f, r * 0.26f, INK);
            oval(c, x + s * r * 0.95f, y - r * 0.55f, r * 0.3f, r * 0.17f, INK);
            line(c, x + s * r * 0.4f, y - r * 0.8f, x + s * r * 0.55f, y - r * 1.12f, r * 0.16f, 0xFFE9C46A);
        }
        dot(c, x, y, r * 0.85f, WHITE);
        circ(c, x - r * 0.45f, y - r * 0.3f, r * 0.3f, INK);
        circ(c, x + r * 0.5f, y + r * 0.05f, r * 0.24f, INK);
        oval(c, x, y + r * 0.38f, r * 0.55f, r * 0.33f, 0xFFFFB3BA);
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
        float bx = x + dir * r * 0.8f, by = y - r * 0.95f, gp = open ? r * 0.2f : r * 0.03f;
        poly(c, INK, bx - dir * 3, by - r * 0.22f - gp, bx + dir * (r * 0.55f + 5), by - gp * 1.8f, bx - dir * 3, by + 3 - gp * 0.4f);
        poly(c, INK, bx - dir * 3, by + r * 0.22f + gp, bx + dir * (r * 0.5f + 5), by + gp * 1.8f, bx - dir * 3, by - 3 + gp * 0.4f);
        poly(c, 0xFFFF9A3C, bx, by - r * 0.14f - gp, bx + dir * r * 0.5f, by - gp * 1.8f, bx, by - gp * 0.4f);
        poly(c, 0xFFFF9A3C, bx, by + r * 0.14f + gp, bx + dir * r * 0.45f, by + gp * 1.8f, bx, by + gp * 0.4f);
        circ(c, x + dir * r * 0.62f, y - r * 1.02f, r * 0.09f, INK);
        arc(c, x - dir * r * 0.3f, y + r * 0.3f, r * 0.35f, 20, 140, 4, 0xFFC9C2D6);
    }
}
