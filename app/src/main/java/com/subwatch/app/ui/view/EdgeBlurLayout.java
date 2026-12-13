package com.subwatch.app.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class EdgeBlurLayout extends FrameLayout {

    private final Paint mask = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean fromBottom;
    private int lastH = -1;

    public EdgeBlurLayout(@NonNull Context context) {
        this(context, null);
    }

    public EdgeBlurLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mask.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        setWillNotDraw(false);
        if (attrs != null) {
            String tag = attrs.getAttributeValue("http://schemas.android.com/apk/res/android", "tag");
            fromBottom = "bottom".equals(tag);
        }
    }

    public void setFromBottom(boolean b) {
        fromBottom = b;
        lastH = -1;
        invalidate();
    }

    private void ensureShader() {
        int h = getHeight();
        if (h == lastH) return;
        lastH = h;
        int[] colors = {0xFF000000, 0xFF000000, 0xB0000000, 0x00000000};
        float[] pos = {0f, 0.45f, 0.75f, 1f};
        LinearGradient g = fromBottom
                ? new LinearGradient(0, h, 0, 0, colors, pos, Shader.TileMode.CLAMP)
                : new LinearGradient(0, 0, 0, h, colors, pos, Shader.TileMode.CLAMP);
        mask.setShader(g);
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        if (getWidth() == 0 || getHeight() == 0) return;
        ensureShader();
        int save = canvas.saveLayer(0, 0, getWidth(), getHeight(), null);
        super.dispatchDraw(canvas);
        canvas.drawRect(0, 0, getWidth(), getHeight(), mask);
        canvas.restoreToCount(save);
    }
}
