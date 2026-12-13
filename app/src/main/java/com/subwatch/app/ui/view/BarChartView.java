package com.subwatch.app.ui.view;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.subwatch.app.R;
import com.subwatch.app.data.Money;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class BarChartView extends View {

    public interface OnSelect {
        void onSelect(int index);
    }

    private float[] values = new float[0];
    private String[] labels = new String[0];
    private String currency = "PKR";
    private int selected = -1;
    private float progress = 0f;
    private float tipX = -1;
    private OnSelect listener;

    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barSel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axis = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tip = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tipText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path tri = new Path();
    private ValueAnimator tipAnim;

    public BarChartView(Context context) {
        this(context, null);
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        barSel.setColor(0xFF121316);
        grid.setColor(0xFFE6E7EE);
        grid.setStrokeWidth(Ui.dp(context, 1));
        grid.setStyle(Paint.Style.STROKE);
        grid.setPathEffect(new DashPathEffect(new float[]{Ui.dp(context, 4), Ui.dp(context, 4)}, 0));
        axis.setColor(0xFF9A9DAC);
        axis.setTextSize(Ui.dp(context, 11));
        axis.setTypeface(ResourcesCompat.getFont(context, R.font.urbanist_600));
        tip.setColor(0xFF121316);
        tipText.setColor(0xFFFFFFFF);
        tipText.setTextSize(Ui.dp(context, 12.5f));
        tipText.setTypeface(ResourcesCompat.getFont(context, R.font.urbanist_700));
        tipText.setTextAlign(Paint.Align.CENTER);
    }

    public void setOnSelect(OnSelect l) {
        listener = l;
    }

    public void setData(float[] v, String[] l, String currency, boolean animate) {
        this.values = v;
        this.labels = l;
        this.currency = currency;
        selected = v.length - 1;
        tipX = -1;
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

    private float left() {
        return Ui.dp(getContext(), 38);
    }

    private float top() {
        return Ui.dp(getContext(), 38);
    }

    private float bottom() {
        return getHeight() - Ui.dp(getContext(), 22);
    }

    private float slot() {
        return values.length == 0 ? 0 : (getWidth() - left()) / values.length;
    }

    private float centerX(int i) {
        return left() + slot() * i + slot() / 2f;
    }

    private float max() {
        float m = 0;
        for (float v : values) m = Math.max(m, v);
        return m <= 0 ? 1 : m * 1.1f;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        bar.setShader(new LinearGradient(0, top(), 0, bottom(), 0xFFB6A9FF, 0xFFE4DEFF, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas c) {
        if (values.length == 0) return;
        float max = max();
        float b = bottom();
        float t = top();
        for (int g = 0; g <= 2; g++) {
            float y = b - (b - t) * g / 2f;
            c.drawLine(left(), y, getWidth(), y, grid);
            String lbl = Money.compact(max * g / 2f, currency).replace("Rs ", "");
            c.drawText(lbl, 0, y + axis.getTextSize() / 3f, axis);
        }
        float bw = Math.min(Ui.dp(getContext(), 16), slot() * 0.5f);
        for (int i = 0; i < values.length; i++) {
            float p = Math.max(0f, Math.min(1f, (progress - i * 0.035f) / 0.6f));
            float hgt = Math.max(Ui.dp(getContext(), 6), (b - t) * (values[i] / max)) * p;
            float cx = centerX(i);
            r.set(cx - bw / 2f, b - hgt, cx + bw / 2f, b);
            c.drawRoundRect(r, bw / 2f, bw / 2f, i == selected ? barSel : bar);
            if (labels.length > i && (values.length <= 7 || i % 2 == (values.length - 1) % 2)) {
                float tw = axis.measureText(labels[i]);
                c.drawText(labels[i], cx - tw / 2f, getHeight() - Ui.dp(getContext(), 4), axis);
            }
        }
        if (selected >= 0 && selected < values.length && progress > 0.6f) {
            float target = centerX(selected);
            float x = tipX < 0 ? target : tipX;
            float hgt = Math.max(Ui.dp(getContext(), 6), (b - t) * (values[selected] / max));
            String s = Money.format(values[selected], currency);
            float tw = tipText.measureText(s) + Ui.dp(getContext(), 20);
            float th = Ui.dp(getContext(), 26);
            float ty = Math.max(0, b - hgt - th - Ui.dp(getContext(), 10));
            float lx = Math.max(0, Math.min(getWidth() - tw, x - tw / 2f));
            tip.setAlpha((int) (255 * Math.min(1f, (progress - 0.6f) / 0.3f)));
            r.set(lx, ty, lx + tw, ty + th);
            c.drawRoundRect(r, th / 2f, th / 2f, tip);
            tri.reset();
            tri.moveTo(x - Ui.dp(getContext(), 5), ty + th - 1);
            tri.lineTo(x + Ui.dp(getContext(), 5), ty + th - 1);
            tri.lineTo(x, ty + th + Ui.dp(getContext(), 5));
            tri.close();
            c.drawPath(tri, tip);
            c.drawText(s, lx + tw / 2f, ty + th / 2f - (tipText.descent() + tipText.ascent()) / 2f, tipText);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (values.length == 0) return false;
        if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE) {
            getParent().requestDisallowInterceptTouchEvent(true);
            int i = (int) ((e.getX() - left()) / slot());
            i = Math.max(0, Math.min(values.length - 1, i));
            if (i != selected) select(i);
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_UP) performClick();
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void select(int i) {
        float from = tipX < 0 ? centerX(selected) : tipX;
        selected = i;
        if (tipAnim != null) tipAnim.cancel();
        tipAnim = ValueAnimator.ofFloat(from, centerX(i));
        tipAnim.setDuration(260);
        tipAnim.setInterpolator(Anim.STANDARD);
        tipAnim.addUpdateListener(a -> {
            tipX = (float) a.getAnimatedValue();
            invalidate();
        });
        tipAnim.start();
        performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
        if (listener != null) listener.onSelect(i);
    }
}
