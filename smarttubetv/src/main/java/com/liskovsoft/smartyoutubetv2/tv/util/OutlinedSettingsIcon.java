package com.liskovsoft.smartyoutubetv2.tv.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.PixelFormat;
import androidx.core.content.ContextCompat;

public final class OutlinedSettingsIcon extends Drawable {
    private final Bitmap mGlyph;
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint mRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mBounds = new RectF();
    private final Path mClipPath = new Path();

    private OutlinedSettingsIcon(Bitmap glyph) {
        mGlyph = glyph;
        mPaint.setColor(Color.WHITE);
        mRingPaint.setColor(Color.WHITE);
        mRingPaint.setStyle(Paint.Style.STROKE);
        mRingPaint.setStrokeWidth(4f);
    }

    public static Drawable fromResource(Context context, int resourceId) {
        Bitmap source = BitmapFactory.decodeResource(context.getResources(), resourceId);
        if (source == null) {
            return ContextCompat.getDrawable(context, resourceId);
        }

        int width = source.getWidth();
        int height = source.getHeight();
        int[] pixels = new int[width * height];
        source.getPixels(pixels, 0, width, 0, 0, width, height);

        boolean hasTransparency = false;
        for (int pixel : pixels) {
            if (Color.alpha(pixel) < 255) {
                hasTransparency = true;
                break;
            }
        }

        for (int i = 0; i < pixels.length; i++) {
            int color = pixels[i];
            int alpha = Color.alpha(color);
            int luminance = (Color.red(color) * 299 + Color.green(color) * 587 +
                    Color.blue(color) * 114) / 1000;
            int glyphAlpha = hasTransparency ? alpha : alpha * (255 - luminance) / 255;
            pixels[i] = Color.argb(glyphAlpha, 255, 255, 255);
        }

        Bitmap glyph = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        glyph.setPixels(pixels, 0, width, 0, 0, width, height);
        source.recycle();
        return new OutlinedSettingsIcon(glyph);
    }

    @Override
    protected void onBoundsChange(android.graphics.Rect bounds) {
        float size = Math.min(bounds.width(), bounds.height());
        float left = bounds.left + (bounds.width() - size) / 2f;
        float top = bounds.top + (bounds.height() - size) / 2f;
        mBounds.set(left, top, left + size, top + size);
    }

    @Override
    public void draw(Canvas canvas) {
        float size = mBounds.width();
        float centerX = mBounds.centerX();
        float centerY = mBounds.centerY();
        float radius = size * 0.44f;
        float glyphSize = size * 0.62f;
        RectF glyphBounds = new RectF(centerX - glyphSize / 2f, centerY - glyphSize / 2f,
                centerX + glyphSize / 2f, centerY + glyphSize / 2f);
        // Some source icons contain a square badge. Clip the complete glyph bitmap
        // to the inner circle so its corners cannot protrude beyond the round frame.
        float clipRadius = Math.max(0f, radius - mRingPaint.getStrokeWidth() / 2f);
        mClipPath.reset();
        mClipPath.addCircle(centerX, centerY, clipRadius, Path.Direction.CW);
        int saveCount = canvas.save();
        canvas.clipPath(mClipPath);
        canvas.drawBitmap(mGlyph, null, glyphBounds, mPaint);
        canvas.restoreToCount(saveCount);
        canvas.drawCircle(centerX, centerY, radius, mRingPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        mPaint.setAlpha(alpha);
        mRingPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(android.graphics.ColorFilter colorFilter) {
        mPaint.setColorFilter(colorFilter);
        mRingPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}