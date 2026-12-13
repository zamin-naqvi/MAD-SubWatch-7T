package com.subwatch.app.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.subwatch.app.R;
import com.subwatch.app.data.Category;
import com.subwatch.app.data.Presets;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.util.Ui;

public class LogoView extends View {

    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Drawable icon;
    private String letter = "";
    private boolean showRing;
    private float iconScale = 0.5f;

    public LogoView(Context context) {
        this(context, null);
    }

    public LogoView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        bg.setColor(0xFFEEEEF3);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(Ui.dp(context, 1));
        ring.setColor(0xFFE3E4EB);
        text.setTextAlign(Paint.Align.CENTER);
        Typeface tf = ResourcesCompat.getFont(context, R.font.urbanist_800);
        text.setTypeface(tf);
    }

    public void bind(Subscription s) {
        Presets.Service p = Presets.find(s.preset);
        if (p == null) p = Presets.match(s.name);
        if (p != null) {
            bindPreset(p);
            return;
        }
        int fg = Ui.onColor(s.color);
        String l = s.name == null || s.name.trim().isEmpty() ? "?" : s.name.trim().substring(0, 1).toUpperCase();
        set(s.color, fg, 0, l);
        Category c = Category.of(s.category);
        if (c != null && s.name.trim().isEmpty()) set(s.color, fg, c.icon, "");
    }

    public void bindPreset(Presets.Service p) {
        set(p.logoBg, p.logoFg, p.icon, p.letter);
    }

    public void bindCustom(String name, int color) {
        String l = name == null || name.trim().isEmpty() ? "+" : name.trim().substring(0, 1).toUpperCase();
        set(color, Ui.onColor(color), 0, l);
    }

    public void bindIcon(int bgColor, int fgColor, int iconRes) {
        set(bgColor, fgColor, iconRes, "");
    }

    public void setIconScale(float s) {
        iconScale = s;
        invalidate();
    }

    private void set(int bgColor, int fgColor, int iconRes, String l) {
        bg.setColor(bgColor);
        showRing = Ui.isDark(bgColor) ? false : (bgColor & 0x00FFFFFF) > 0xF0F0F0;
        text.setColor(fgColor);
        letter = l == null ? "" : l;
        if (iconRes != 0) {
            Drawable d = ContextCompat.getDrawable(getContext(), iconRes);
            if (d != null) {
                d = d.mutate();
                d.setColorFilter(new PorterDuffColorFilter(fgColor, PorterDuff.Mode.SRC_IN));
            }
            icon = d;
        } else {
            icon = null;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float r = Math.min(w, h) / 2f;
        canvas.drawCircle(w / 2f, h / 2f, r, bg);
        if (showRing) canvas.drawCircle(w / 2f, h / 2f, r - ring.getStrokeWidth() / 2f, ring);
        if (icon != null) {
            int s = (int) (r * 2 * iconScale);
            int l = (int) (w / 2f - s / 2f);
            int t = (int) (h / 2f - s / 2f);
            icon.setBounds(l, t, l + s, t + s);
            icon.draw(canvas);
        } else if (!letter.isEmpty()) {
            text.setTextSize(r * (letter.length() > 1 ? 0.78f : 1.02f));
            float y = h / 2f - (text.descent() + text.ascent()) / 2f;
            canvas.drawText(letter, w / 2f, y, text);
        }
    }
}
