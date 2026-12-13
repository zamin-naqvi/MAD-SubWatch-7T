package com.subwatch.app.util;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.TextView;

import com.subwatch.app.data.Money;

public class Anim {

    public static final PathInterpolator EMPHASIZED = new PathInterpolator(0.2f, 0f, 0f, 1f);
    public static final PathInterpolator STANDARD = new PathInterpolator(0.3f, 0f, 0.1f, 1f);

    @SuppressLint("ClickableViewAccessibility")
    public static void press(View v) {
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(120).setInterpolator(STANDARD).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(new OvershootInterpolator(2.6f)).start();
                    break;
            }
            return false;
        });
    }

    public static void pressAll(View... views) {
        for (View v : views) if (v != null) press(v);
    }

    public static void enter(View v, long delay) {
        v.setAlpha(0f);
        v.setTranslationY(Ui.dp(v.getContext(), 28));
        v.setScaleX(0.98f);
        v.setScaleY(0.98f);
        v.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setStartDelay(delay).setDuration(620).setInterpolator(EMPHASIZED).start();
    }

    public static void stagger(ViewGroup parent, long start, long step) {
        int n = parent.getChildCount();
        for (int i = 0; i < n; i++) {
            View c = parent.getChildAt(i);
            if (c.getVisibility() == View.VISIBLE) enter(c, start + i * step);
        }
    }

    public static void countUp(TextView tv, double from, double to, String currency, boolean full) {
        Object old = tv.getTag(com.subwatch.app.R.id.tag_count_anim);
        if (old instanceof ValueAnimator) ((ValueAnimator) old).cancel();
        ValueAnimator a = ValueAnimator.ofFloat((float) from, (float) to);
        a.setDuration(1100);
        a.setInterpolator(new DecelerateInterpolator(2.2f));
        a.addUpdateListener(an -> {
            float v = (float) an.getAnimatedValue();
            tv.setText(full ? Money.formatFull(v, currency) : Money.format(Math.round(v), currency));
        });
        a.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                tv.setText(full ? Money.formatFull(to, currency) : Money.format(to, currency));
            }
        });
        tv.setTag(com.subwatch.app.R.id.tag_count_anim, a);
        a.start();
    }

    public static void countInt(TextView tv, int to, String suffix) {
        ValueAnimator a = ValueAnimator.ofInt(0, to);
        a.setDuration(900);
        a.setInterpolator(new DecelerateInterpolator(2f));
        a.addUpdateListener(an -> tv.setText(an.getAnimatedValue() + suffix));
        a.start();
    }

    public static void shake(View v) {
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.TRANSLATION_X, 0, 18, -16, 12, -8, 4, 0);
        a.setDuration(420);
        a.start();
    }

    public static void colorBg(View v, int from, int to, ValueAnimator.AnimatorUpdateListener extra) {
        ValueAnimator a = ValueAnimator.ofObject(new ArgbEvaluator(), from, to);
        a.setDuration(420);
        a.setInterpolator(STANDARD);
        a.addUpdateListener(extra);
        a.start();
    }

    public static void float_(View v, float rangeDp, long duration, long delay) {
        Object old = v.getTag(com.subwatch.app.R.id.tag_float_anim);
        if (old instanceof ObjectAnimator) ((ObjectAnimator) old).cancel();
        float r = Ui.dp(v.getContext(), rangeDp);
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.TRANSLATION_Y, -r, r);
        a.setDuration(duration);
        a.setStartDelay(delay);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        a.start();
        v.setTag(com.subwatch.app.R.id.tag_float_anim, a);
    }

    public static void pop(View v) {
        v.setScaleX(0.6f);
        v.setScaleY(0.6f);
        v.setAlpha(0f);
        v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(520)
                .setInterpolator(new OvershootInterpolator(2.2f)).start();
    }
}
