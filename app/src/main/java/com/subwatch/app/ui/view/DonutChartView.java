package com.subwatch.app.ui.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.subwatch.app.R;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class DonutChartView extends View {

    private float[] shares = new float[0];
    private int[] colors = new int[0];
    private String center = "";
    private String caption = "";
    private float progress = 0f;
    private int trackColor = 0xFFEFF0F5;
    private float strokeDp = 26f;

    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    public DonutChartView(Context context) {
        this(context, null);
    }

    public DonutChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeCap(Paint.Cap.ROUND);
        track.setStyle(Paint.Style.STROKE);
        big.setTextAlign(Paint.Align.CENTER);
        big.setColor(0xFF121316);
        big.setTypeface(ResourcesCompat.getFont(context, R.font.urbanist_700));
        small.setTextAlign(Paint.Align.CENTER);
        small.setColor(0xFF9A9DAC);
        small.setTypeface(ResourcesCompat.getFont(context, R.font.urbanist_600));
    }

    public void setDark(boolean dark) {
        trackColor = dark ? 0xFF2A2C33 : 0xFFEFF0F5;
        big.setColor(dark ? 0xFFFFFFFF : 0xFF121316);
        invalidate();
    }

    public void setStroke(float dp) {
        strokeDp = dp;
        invalidate();
    }

    public void setData(float[] shares, int[] colors, String center, String caption, boolean animate) {
        this.shares = shares;
        this.colors = colors;
        this.center = center;
        this.caption = caption;
        if (animate) {
            ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
            a.setDuration(1300);
            a.setInterpolator(Anim.EMPHASIZED);
            a.addUpdateListener(an -> {
                progress = (float) an.getAnimatedValue();
                invalidate();
            });
            a.start();
        } else {
            progress = 1f;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        float sw = Ui.dp(getContext(), strokeDp);
        float size = Math.min(getWidth(), getHeight());
        float l = (getWidth() - size) / 2f + sw / 2f;
        float t = (getHeight() - size) / 2f + sw / 2f;
        oval.set(l, t, l + size - sw, t + size - sw);
        arc.setStrokeWidth(sw);
        track.setStrokeWidth(sw);
        track.setColor(trackColor);
        c.drawArc(oval, 0, 360, false, track);
        float gap = shares.length > 1 ? (float) Math.toDegrees(sw / (oval.width() / 2f)) + 4f : 0f;
        float start = -90f + 360f * (1 - progress) * 0.25f;
        float total = 360f * progress;
        for (int i = 0; i < shares.length; i++) {
            float sweep = shares[i] * total;
            float drawn = sweep - gap;
            if (drawn > 0.5f) {
                arc.setColor(colors[i % colors.length]);
                c.drawArc(oval, start + gap / 2f, drawn, false, arc);
            } else if (sweep > 0.5f) {
                arc.setColor(colors[i % colors.length]);
                c.drawArc(oval, start + sweep / 2f, 0.5f, false, arc);
            }
            start += sweep;
        }
        big.setTextSize(size * 0.15f);
        small.setTextSize(size * 0.085f);
        float cy = getHeight() / 2f;
        c.drawText(center, getWidth() / 2f, cy + big.getTextSize() * 0.2f, big);
        c.drawText(caption, getWidth() / 2f, cy + big.getTextSize() * 0.2f + small.getTextSize() * 1.5f, small);
    }
}
