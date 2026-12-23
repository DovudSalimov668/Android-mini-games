package com.elbowroom.game;

import android.graphics.Bitmap;

import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Not a test: makes the preview pictures for the list of games. Run it with -Dpictures=FOLDER and
 * turn the results into 400 x 200 WebP files in assets/thumb.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Pictures {
    @Test
    public void draw() throws Exception {
        String out = System.getProperty("pictures");
        Assume.assumeNotNull(out);
        Art.init(RuntimeEnvironment.getApplication().getAssets());
        for (int i = 0; i < 4; i++) Look.apply(i);
        for (int id = 0; id < Games.COUNT; id++) {
            Bitmap b = Screens.picture(id, 1440, 0.6f);
            FileOutputStream f = new FileOutputStream(new File(out, id + ".png"));
            b.compress(Bitmap.CompressFormat.PNG, 100, f);
            f.close();
        }
    }
}
