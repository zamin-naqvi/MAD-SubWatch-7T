package com.subwatch.app.ui.view;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.subwatch.app.R;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class LineChartView extends View {

    public interface OnSelect {
        void onSelect(int index);
    }

    private float[] values = new float[0];
    private String[] labels = new String[0];
    private int selected = -1;
    private float progress = 0f;
    private float selX = -1;
    private OnSelect listener;
    private ValueAnimator selAnim;

    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axis = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotOuter = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotInner = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path area = new Path();
    private final RectF r = new RectF();

    public LineChartView(Context context) {
        this(context, null);
    }

    public LineChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Ui.dp(context, 3));
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        line.setColor(0xFFFFC93C);
        axis.setColor(0xFF9A9DAC);
        axis.setTextSize(Ui.dp(context, 11.5f));
        axis.setTextAlign(Paint.Align.CENTER);
        axis.setTypeface(ResourcesCompat.getFont(context, R.font.urbanist_600));
        guide.setColor(0xFF34C9A6);
        guide.setStrokeWidth(Ui.dp(context, 2));
        dotOuter.setColor(0xFFFFFFFF);
        dotInner.setColor(0xFF34C9A6);
        badge.setColor(0xFF34C9A6);
        badgeText.setColor(0xFFFFFFFF);
        badgeText.setTextSize(Ui.dp(context, 12));
        badgeText.setTextAlign(Paint.Align.CENTER);
        badgeText.setTypeface(ResourcesCompat.getFont(context, R.font.urbanist_700));
    }

    public void setOnSelect(OnSelect l) {
        listener = l;
    }

    public void setData(float[] v, String[] l, boolean animate) {
        values = v;
        labels = l;
        selected = v.length - 1;
        selX = -1;
        if (animate) {
            ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
            a.setDuration(1400);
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

    public int getSelected() {
        return selected;
    }

    private float padTop() {
        return Ui.dp(getContext(), 44);
    }

    private float padBottom() {
        return Ui.dp(getContext(), 26);
    }

    private float padH() {
        return Ui.dp(getContext(), 14);
    }

    private float x(int i) {
        if (values.length <= 1) return getWidth() / 2f;
        return padH() + (getWidth() - 2 * padH()) * i / (values.length - 1f);
    }

    private float y(int i) {
        float max = 0;
        float min = Float.MAX_VALUE;
        for (float v : values) {
            max = Math.max(max, v);
            min = Math.min(min, v);
        }
        float range = max - min;
        if (range <= 0) range = Math.max(1, max);
        float lo = min - range * 0.35f;
        float hi = max + range * 0.15f;
        float h = getHeight() - padTop() - padBottom();
        return padTop() + h * (1 - (values[i] - lo) / (hi - lo));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        fill.setShader(new LinearGradient(0, padTop(), 0, h - padBottom(), 0x99FFD25E, 0x00FFD25E, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas c) {
        if (values.length == 0) return;
        path.reset();
        area.reset();
        float base = getHeight() - padBottom();
        path.moveTo(x(0), y(0));
        area.moveTo(x(0), base);
        area.lineTo(x(0), y(0));
        for (int i = 1; i < values.length; i++) {
            float x0 = x(i - 1), y0 = y(i - 1), x1 = x(i), y1 = y(i);
            float mx = (x0 + x1) / 2f;
            path.cubicTo(mx, y0, mx, y1, x1, y1);
            area.cubicTo(mx, y0, mx, y1, x1, y1);
        }
        area.lineTo(x(values.length - 1), base);
        area.close();

        int save = c.save();
        c.clipRect(0, 0, getWidth() * progress, getHeight());
        c.drawPath(area, fill);
        c.drawPath(path, line);
        c.restoreToCount(save);

        for (int i = 0; i < labels.length && i < values.length; i++) {
            axis.setColor(i == selected ? 0xFF121316 : 0xFF9A9DAC);
            c.drawText(labels[i], x(i), getHeight() - Ui.dp(getContext(), 4), axis);
        }

        if (selected >= 0 && progress > 0.85f) {
            float px = selX < 0 ? x(selected) : selX;
            float py = yAt(px);
            c.drawLine(px, py, px, base, guide);
            c.drawCircle(px, py, Ui.dp(getContext(), 8), dotOuter);
            c.drawCircle(px, py, Ui.dp(getContext(), 5), dotInner);
            String text = deltaText(selected);
            if (text != null) {
                float tw = badgeText.measureText(text) + Ui.dp(getContext(), 22);
                float th = Ui.dp(getContext(), 26);
                float bx = Math.max(0, Math.min(getWidth() - tw, px - tw / 2f));
                float by = Math.max(0, py - th - Ui.dp(getContext(), 14));
                r.set(bx, by, bx + tw, by + th);
                c.drawRoundRect(r, th / 2f, th / 2f, badge);
                c.drawText(text, bx + tw / 2f, by + th / 2f - (badgeText.descent() + badgeText.ascent()) / 2f, badgeText);
            }
        }
    }

    private float yAt(float px) {
        for (int i = 1; i < values.length; i++) {
            if (px <= x(i)) {
                float t = (px - x(i - 1)) / (x(i) - x(i - 1));
                float s = t * t * (3 - 2 * t);
                return y(i - 1) + (y(i) - y(i - 1)) * s;
            }
        }
        return y(values.length - 1);
    }

    public String deltaText(int i) {
        if (i <= 0 || i >= values.length) return null;
        float prev = values[i - 1];
        float cur = values[i];
        String vs = labels.length > i - 1 ? labels[i - 1] : "last month";
        if (prev <= 0) return cur > 0 ? "New vs " + vs : "Same as " + vs;
        int pct = Math.round((cur - prev) / prev * 100f);
        if (pct == 0) return "Same as " + vs;
        return (pct > 0 ? "\u2191 " : "\u2193 ") + Math.abs(pct) + "% vs " + vs;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (values.length == 0) return false;
        int act = e.getAction();
        if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_MOVE) {
            getParent().requestDisallowInterceptTouchEvent(true);
            int best = 0;
            float bd = Float.MAX_VALUE;
            for (int i = 0; i < values.length; i++) {
                float d = Math.abs(x(i) - e.getX());
                if (d < bd) {
                    bd = d;
                    best = i;
                }
            }
            if (best != selected) select(best);
            return true;
        }
        return true;
    }

    private void select(int i) {
        float from = selX < 0 ? x(selected) : selX;
        selected = i;
        if (selAnim != null) selAnim.cancel();
        selAnim = ValueAnimator.ofFloat(from, x(i));
        selAnim.setDuration(280);
        selAnim.setInterpolator(Anim.STANDARD);
        selAnim.addUpdateListener(a -> {
            selX = (float) a.getAnimatedValue();
            invalidate();
        });
        selAnim.start();
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        if (listener != null) listener.onSelect(i);
    }
}
