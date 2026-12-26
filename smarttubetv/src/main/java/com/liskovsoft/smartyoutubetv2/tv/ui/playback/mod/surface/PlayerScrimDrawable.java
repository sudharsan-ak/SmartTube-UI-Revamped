package com.liskovsoft.smartyoutubetv2.tv.ui.playback.mod.surface;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * UI Revamped: darkens the top and bottom of the player overlay and leaves the middle of the video clear.<br/>
 * Stops are fractions of the height, so it follows any screen size and UI scale.
 */
class PlayerScrimDrawable extends Drawable {
    private static final int[] COLORS = {0xB3000000, 0x00000000, 0x00000000, 0x99000000, 0xE6000000};
    private static final float[] STOPS = {0f, 0.3f, 0.38f, 0.66f, 1f};
    private final Paint mPaint = new Paint();

    @Override
    protected void onBoundsChange(Rect bounds) {
        mPaint.setShader(new LinearGradient(0, bounds.top, 0, bounds.bottom, COLORS, STOPS, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawRect(getBounds(), mPaint);
    }

    @Override
    public void setAlpha(int alpha) { // used by the overlay fade animation
        mPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        mPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
