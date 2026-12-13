package com.subwatch.app.util;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class UnderlineSpan extends ReplacementSpan {

    private final Typeface typeface;
    private final float thickness;
    private final int color;

    public UnderlineSpan(Typeface typeface, float thickness, int color) {
        this.typeface = typeface;
        this.thickness = thickness;
        this.color = color;
    }

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, @Nullable Paint.FontMetricsInt fm) {
        Typeface old = paint.getTypeface();
        paint.setTypeface(typeface);
        int w = Math.round(paint.measureText(text, start, end));
        if (fm != null) {
            Paint.FontMetricsInt m = paint.getFontMetricsInt();
            fm.ascent = m.ascent;
            fm.descent = m.descent + Math.round(thickness * 2);
            fm.top = m.top;
            fm.bottom = m.bottom + Math.round(thickness * 2);
        }
        paint.setTypeface(old);
        return w;
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint paint) {
        Typeface old = paint.getTypeface();
        paint.setTypeface(typeface);
        canvas.drawText(text, start, end, x, y, paint);
        float w = paint.measureText(text, start, end);
        int oldColor = paint.getColor();
        paint.setColor(color);
        float ly = y + paint.descent() * 0.55f;
        canvas.drawRect(x, ly, x + w, ly + thickness, paint);
        paint.setColor(oldColor);
        paint.setTypeface(old);
    }
}
