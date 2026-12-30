package com.example.quran.utils;

import android.content.Context;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;

/**
 * Loads the Meccan/Medinan icon into an ImageView, inverting the Meccan one in dark theme.
 */
public final class RevelationIconHelper {

    private static final String ASSET_MECCA = "mecca.png";
    private static final String ASSET_MADINA = "madina.png";

    /**
     * Inverts brightness and then rotates the hue by 180 degrees, so black becomes white
     * while green stays green and gold stays in the gold/brown range. Alpha is untouched.
     */
    private static final float[] INVERT_KEEP_HUE = {
            0.574f, -1.430f, -0.144f, 0, 255,
            -0.426f, -0.430f, -0.144f, 0, 255,
            -0.426f, -1.430f, 0.856f, 0, 255,
            0, 0, 0, 1, 0
    };

    private RevelationIconHelper() {
    }

    public static void load(Context context, ImageView imageView, String revelationType) {
        boolean isMeccan = Constants.MECCAN.equalsIgnoreCase(revelationType);
        String asset = isMeccan ? ASSET_MECCA : ASSET_MADINA;
        try (InputStream inputStream = context.getAssets().open(asset)) {
            Drawable drawable = Drawable.createFromStream(inputStream, null);
            imageView.setImageDrawable(drawable);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Only the Mecca icon is dark enough to need inverting; Madina is already light.
        if (isMeccan && new SettingsManager(context).isDarkTheme()) {
            imageView.setColorFilter(new ColorMatrixColorFilter(INVERT_KEEP_HUE));
        } else {
            imageView.clearColorFilter();
        }
    }
}
