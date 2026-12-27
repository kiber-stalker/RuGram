package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Scales only the moderator verification mark, leaving the profile name untouched. */
public final class RuGramModeratorBadgeDrawable extends Drawable implements Drawable.Callback {
    private final Drawable delegate;
    private float scale = 1f;

    public RuGramModeratorBadgeDrawable(@NonNull Drawable delegate) {
        this.delegate = delegate;
        delegate.setCallback(this);
    }

    public void setScale(float value) {
        scale = value;
        invalidateSelf();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        int save = canvas.save();
        canvas.scale(scale, scale, getBounds().exactCenterX(), getBounds().exactCenterY());
        delegate.setBounds(getBounds());
        delegate.draw(canvas);
        canvas.restoreToCount(save);
    }

    @Override
    protected void onBoundsChange(android.graphics.Rect bounds) {
        delegate.setBounds(bounds);
    }

    @Override
    public void setAlpha(int alpha) {
        delegate.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        delegate.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public int getIntrinsicWidth() {
        return delegate.getIntrinsicWidth();
    }

    @Override
    public int getIntrinsicHeight() {
        return delegate.getIntrinsicHeight();
    }

    @Override
    public void invalidateDrawable(@NonNull Drawable who) {
        invalidateSelf();
    }

    @Override
    public void scheduleDrawable(@NonNull Drawable who, @NonNull Runnable what, long when) {
        scheduleSelf(what, when);
    }

    @Override
    public void unscheduleDrawable(@NonNull Drawable who, @NonNull Runnable what) {
        unscheduleSelf(what);
    }
}
