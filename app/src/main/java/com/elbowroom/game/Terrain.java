package com.elbowroom.game;

import android.graphics.Bitmap;

/** The big ground picture of the 3D games. There is only one at a time: it takes four megabytes. */
public final class Terrain {
    private Terrain() {}

    public static final int SIZE = 1024;
    public static int[] map;
    private static String of = "";

    public static boolean holds(String name) {
        return map != null && of.equals(name);
    }

    /** Keeps the pixels of a freshly painted ground and drops the picture. */
    public static int[] keep(Bitmap b, String name) {
        if (map == null) map = new int[SIZE * SIZE];
        b.getPixels(map, 0, SIZE, 0, 0, SIZE, SIZE);
        b.recycle();
        of = name;
        return map;
    }

    /**
     * Projects the ground into rows of pixels.
     *
     * @param p     pixels, bw per row
     * @param rows  number of rows; the first one is `first` pixels below the upper edge of the view
     * @param rs    units per pixel
     * @param hz    height of the horizon in units
     * @param f     focal length in units
     * @param world width of the ground picture in units
     */
    public static void cast(int[] p, int bw, int rows, int first, float rs, float w, float hz, float f, float ca, float sa, float cx, float cy, float cz, float world, int fog, float near, float far) {
        int fr = fog >> 16 & 255, fg = fog >> 8 & 255, fb = fog & 255;
        float ts = SIZE / world * 65536;
        for (int j = 0; j < rows; j++) {
            float yy = (first + j + 0.5f) * rs - hz;
            int o = j * bw;
            float d = yy < 0.4f ? 1e9f : cz * f / yy;
            if (d > far) {
                java.util.Arrays.fill(p, o, o + bw, 0xFF000000 | fog);
                continue;
            }
            float st = d / f * rs, x0 = cx + ca * d + sa * (w / 2) * d / f, y0 = cy + sa * d - ca * (w / 2) * d / f;
            int u = (int) ((long) (x0 * ts)), t0 = (int) ((long) (y0 * ts)), du = (int) (-sa * st * ts), dv = (int) (ca * st * ts), k = (int) (256 * MiniGame.clamp((d - near) / (far - near), 0, 1)), r1 = fr * k, g1 = fg * k, b1 = fb * k, n0 = 256 - k;
            for (int i = 0; i < bw; i++) {
                int s = map[(t0 >> 16 & SIZE - 1) << 10 | u >> 16 & SIZE - 1];
                p[o + i] = 0xFF000000 | ((s >> 16 & 255) * n0 + r1 >> 8) << 16 | ((s >> 8 & 255) * n0 + g1 >> 8) << 8 | (s & 255) * n0 + b1 >> 8;
                u += du;
                t0 += dv;
            }
        }
    }
}
