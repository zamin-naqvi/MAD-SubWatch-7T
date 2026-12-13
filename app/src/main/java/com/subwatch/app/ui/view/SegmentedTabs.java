package com.subwatch.app.ui.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.subwatch.app.R;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class SegmentedTabs extends FrameLayout {

    public interface OnTab {
        void onTab(int index);
    }

    private final View indicator;
    private final LinearLayout row;
    private final List<TextView> tabs = new ArrayList<>();
    private int selected = 0;
    private OnTab listener;
    private int activeText = 0xFFFFFFFF;
    private int idleText = 0xFF5D6070;

    public SegmentedTabs(@NonNull Context context) {
        this(context, null);
    }

    public SegmentedTabs(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        int pad = Ui.dp(context, 4);
        setPadding(pad, pad, pad, pad);
        setBackgroundResource(R.drawable.bg_tabs);
        indicator = new View(context);
        indicator.setBackgroundResource(R.drawable.bg_tab_indicator);
        addView(indicator, new LayoutParams(0, LayoutParams.MATCH_PARENT));
        row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    public void setColors(int indicatorRes, int bgRes, int active, int idle) {
        indicator.setBackgroundResource(indicatorRes);
        setBackgroundResource(bgRes);
        activeText = active;
        idleText = idle;
        refresh(false);
    }

    public void setTabs(String... labels) {
        row.removeAllViews();
        tabs.clear();
        for (int i = 0; i < labels.length; i++) {
            TextView tv = new TextView(getContext());
            tv.setText(labels[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(14.5f);
            tv.setTypeface(ResourcesCompat.getFont(getContext(), R.font.urbanist_700));
            tv.setIncludeFontPadding(false);
            final int idx = i;
            tv.setOnClickListener(v -> select(idx, true, true));
            row.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
            tabs.add(tv);
        }
        post(() -> refresh(false));
    }

    public void setLabel(int i, String label) {
        if (i < tabs.size()) tabs.get(i).setText(label);
    }

    public void setOnTab(OnTab l) {
        listener = l;
    }

    public int getSelected() {
        return selected;
    }

    public void select(int i, boolean animate, boolean notify) {
        if (i == selected && notify) return;
        selected = i;
        refresh(animate);
        if (notify && listener != null) listener.onTab(i);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        post(() -> refresh(false));
    }

    private void refresh(boolean animate) {
        if (tabs.isEmpty()) return;
        int inner = getWidth() - getPaddingLeft() - getPaddingRight();
        int w = inner / tabs.size();
        LayoutParams lp = (LayoutParams) indicator.getLayoutParams();
        if (lp.width != w) {
            lp.width = w;
            indicator.setLayoutParams(lp);
        }
        float x = (float) w * selected;
        if (animate) {
            indicator.animate().translationX(x).setDuration(420)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.1f)).start();
        } else {
            indicator.setTranslationX(x);
        }
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).setTextColor(i == selected ? activeText : idleText);
        }
        if (animate) {
            TextView t = tabs.get(selected);
            t.setScaleX(0.92f);
            t.setScaleY(0.92f);
            t.animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(Anim.EMPHASIZED).start();
        }
    }
}
