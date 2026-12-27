package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.widget.ImageView;

import androidx.core.graphics.PathParser;

import org.telegram.ui.ActionBar.Theme;

/**
 * RuGram intro mark: the original vector outline is drawn progressively,
 * then a softly moving white waterline rises from the bottom and fills it.
 */
public class RuGramLogoAnimationView extends ImageView {
    private static final String LOGO_PATH_DATA = "M 338.3,89.0 L 330.0,82.8 L 321.2,77.7 L 313.2,74.8 L 307.8,74.0 L 307.3,73.1 L 291.8,70.6 L 276.3,70.6 L 249.9,74.4 L 213.5,84.0 L 161.9,101.6 L 153.6,105.4 L 98.7,125.5 L 90.7,129.3 L 79.0,133.0 L 72.7,136.4 L 68.9,140.2 L 66.4,144.8 L 66.0,152.7 L 68.5,158.6 L 72.7,163.2 L 79.4,167.8 L 112.5,183.7 L 116.7,186.3 L 119.6,190.4 L 113.3,225.6 L 112.5,235.7 L 108.7,258.3 L 103.7,309.4 L 102.9,348.4 L 105.0,353.8 L 107.5,357.2 L 113.3,360.6 L 119.2,361.0 L 122.6,360.1 L 128.4,356.4 L 135.1,344.6 L 145.6,317.8 L 154.0,302.7 L 161.9,293.1 L 175.4,281.4 L 177.0,281.4 L 199.7,296.9 L 216.0,305.2 L 233.6,311.5 L 248.7,314.9 L 254.5,315.3 L 269.6,314.9 L 281.4,312.4 L 292.3,308.6 L 306.5,300.2 L 314.5,293.5 L 322.4,285.1 L 334.2,269.2 L 343.8,251.2 L 349.7,237.8 L 356.8,217.7 L 358.9,207.6 L 359.7,206.8 L 362.2,195.5 L 362.6,189.2 L 363.9,186.3 L 363.9,181.2 L 364.7,180.0 L 365.6,163.6 L 365.2,145.6 L 362.2,128.8 L 358.9,118.8 L 353.4,107.5 L 347.1,98.3 Z M 300.2,177.9 L 298.5,195.5 L 297.3,198.0 L 295.6,207.2 L 289.7,224.8 L 285.1,234.4 L 279.7,242.8 L 273.8,249.5 L 265.4,255.8 L 263.3,256.2 L 260.8,258.3 L 258.3,257.9 L 260.0,257.1 L 261.3,252.5 L 270.5,231.5 L 275.5,215.6 L 277.2,207.2 L 276.3,195.9 L 273.4,190.9 L 267.5,186.3 L 260.0,184.6 L 252.9,185.0 L 248.3,186.3 L 236.1,191.3 L 222.3,199.2 L 202.6,213.1 L 177.0,236.1 L 172.4,236.9 L 169.9,234.4 L 167.0,242.0 L 167.8,242.8 L 166.6,242.8 L 167.0,243.7 L 165.7,244.5 L 165.7,246.6 L 168.7,244.1 L 169.5,244.5 L 161.5,255.0 L 161.1,253.7 L 163.6,248.7 L 166.6,237.8 L 168.7,234.0 L 169.5,229.4 L 171.6,225.6 L 180.8,199.2 L 181.2,195.1 L 179.5,190.9 L 176.2,187.9 L 169.9,186.3 L 116.3,177.5 L 103.7,174.5 L 129.3,173.7 L 155.2,169.9 L 182.5,163.2 L 185.4,163.2 L 190.9,161.1 L 199.7,159.4 L 201.8,158.2 L 204.3,158.2 L 220.6,153.2 L 222.7,153.2 L 223.5,152.3 L 248.7,146.0 L 267.5,143.9 L 276.3,144.8 L 282.6,146.9 L 288.1,150.2 L 293.5,155.7 L 298.5,166.1 Z";
    private static final long OUTLINE_DURATION = 2880L;
    private static final long FILL_DURATION = 5100L;
    private static final long HOLD_DURATION = 1440L;

    private final Path logoPath = PathParser.createPathFromPathData(LOGO_PATH_DATA);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path segmentPath = new Path();
    private final Path wavePath = new Path();
    private final float totalLength;
    private long startedAt;
    private boolean animationStarted;

    public RuGramLogoAnimationView(Context context) {
        this(context, null);
    }

    public RuGramLogoAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        logoPath.setFillType(Path.FillType.EVEN_ODD);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        PathMeasure measure = new PathMeasure(logoPath, false);
        float length = 0f;
        do {
            length += measure.getLength();
        } while (measure.nextContour());
        totalLength = length;
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startedAt = SystemClock.uptimeMillis();
        animationStarted = true;
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        animationStarted = false;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (getWidth() == 0 || getHeight() == 0) return;
        // Match the mark to the active app theme: white on dark, near-black on light.
        paint.setColor(Theme.isCurrentThemeDark() ? 0xFFFFFFFF : 0xFF111111);
        float scale = Math.min(getWidth(), getHeight()) / 432f;
        canvas.save();
        canvas.translate((getWidth() - 432f * scale) / 2f, (getHeight() - 432f * scale) / 2f);
        canvas.scale(scale, scale);

        long elapsed = animationStarted ? Math.max(0L, SystemClock.uptimeMillis() - startedAt) : 0L;
        float outlineProgress = Math.min(1f, elapsed / (float) OUTLINE_DURATION);
        float fillProgress = Math.max(0f, Math.min(1f, (elapsed - OUTLINE_DURATION) / (float) FILL_DURATION));

        if (outlineProgress < 1f) {
            drawProgressiveOutline(canvas, outlineProgress);
        } else {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5.5f);
            canvas.drawPath(logoPath, paint);

            if (fillProgress > 0f) {
                canvas.save();
                canvas.clipPath(logoPath);
                float top = 432f - fillProgress * 365f;
                float wave = (float) Math.sin(elapsed / 190.0) * 5.0f;
                wavePath.reset();
                wavePath.moveTo(0f, 432f);
                wavePath.lineTo(0f, top);
                wavePath.cubicTo(95f, top - wave, 125f, top + wave, 216f, top);
                wavePath.cubicTo(300f, top - wave, 340f, top + wave, 432f, top);
                wavePath.lineTo(432f, 432f);
                wavePath.close();
                paint.setStyle(Paint.Style.FILL);
                canvas.drawPath(wavePath, paint);
                canvas.restore();
            }
            if (fillProgress >= 1f) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawPath(logoPath, paint);
            }
        }
        canvas.restore();

        if (animationStarted && elapsed < OUTLINE_DURATION + FILL_DURATION + HOLD_DURATION) {
            postInvalidateOnAnimation();
        }
    }

    private void drawProgressiveOutline(Canvas canvas, float progress) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5.5f);
        float remaining = totalLength * progress;
        PathMeasure measure = new PathMeasure(logoPath, false);
        do {
            float contourLength = measure.getLength();
            float drawLength = Math.min(contourLength, remaining);
            if (drawLength > 0f) {
                segmentPath.reset();
                measure.getSegment(0f, drawLength, segmentPath, true);
                canvas.drawPath(segmentPath, paint);
                remaining -= drawLength;
            }
        } while (remaining > 0f && measure.nextContour());
    }
}
