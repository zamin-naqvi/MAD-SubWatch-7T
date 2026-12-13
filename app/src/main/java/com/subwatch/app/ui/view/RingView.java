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
import androidx.core.graphics.ColorUtils;

import com.subwatch.app.R;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class RingView extends View {

    private float value;
    private float shown;
    private int color = 0xFF34C9A6;
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    public RingView(Context context) {
        this(context, null);
    }

    public RingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        track.setStyle(Paint.Style.STROKE);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeCap(Paint.Cap.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
        text.setColor(0xFF5D6070);
        text.setTypeface(ResourcesCompat.getFont(context, R.font.urbanist_700));
    }

    public void setValue(float v, int color, long delay) {
        this.value = v;
        this.color = color;
        ValueAnimator a = ValueAnimator.ofFloat(0f, v);
        a.setStartDelay(delay);
        a.setDuration(1100);
        a.setInterpolator(Anim.EMPHASIZED);
        a.addUpdateListener(an -> {
            shown = (float) an.getAnimatedValue();
            invalidate();
        });
        a.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        float sw = Ui.dp(getContext(), 3.5f);
        float s = Math.min(getWidth(), getHeight());
        oval.set(sw, sw, s - sw, s - sw);
        fill.setColor(ColorUtils.setAlphaComponent(color, 28));
        c.drawCircle(s / 2f, s / 2f, s / 2f - sw, fill);
        track.setStrokeWidth(sw);
        track.setColor(ColorUtils.setAlphaComponent(color, 50));
        c.drawArc(oval, 0, 360, false, track);
        arc.setStrokeWidth(sw);
        arc.setColor(color);
        c.drawArc(oval, -90, 360 * shown, false, arc);
        text.setTextSize(s * 0.26f);
        c.drawText(Math.round(shown * 100) + "%", s / 2f, s / 2f - (text.descent() + text.ascent()) / 2f, text);
    }
}
