package com.subwatch.app.util;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.subwatch.app.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import eightbitlab.com.blurview.BlurTarget;
import eightbitlab.com.blurview.BlurView;

public class Ui {

    public interface InsetsListener {
        void onInsets(Insets bars);
    }

    public static void toast(Context c, String message) {
        if (c == null || message == null) return;
        android.widget.Toast.makeText(c.getApplicationContext(), message, android.widget.Toast.LENGTH_SHORT).show();
    }

    public static void loadAvatar(android.widget.ImageView view, String name, String background) {
        try {
            String n = name == null || name.trim().isEmpty() ? "SubWatch" : name.trim();
            String url = "https://ui-avatars.com/api/?size=256&bold=true&format=png&color=121316&background=" + background
                    + "&name=" + java.net.URLEncoder.encode(n, "UTF-8");
            com.bumptech.glide.Glide.with(view)
                    .load(url)
                    .circleCrop()
                    .transition(com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions.withCrossFade(300))
                    .into(view);
        } catch (Exception e) {
            view.setImageDrawable(null);
        }
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static void edgeToEdge(Activity a, boolean lightBars) {
        Window w = a.getWindow();
        WindowCompat.setDecorFitsSystemWindows(w, false);
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(w, w.getDecorView());
        c.setAppearanceLightStatusBars(lightBars);
        c.setAppearanceLightNavigationBars(true);
    }

    public static void onInsets(View root, InsetsListener l) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            l.onInsets(bars);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    public interface ImeListener {
        void onInsets(Insets bars, int ime);
    }

    public static void onInsetsIme(View root, ImeListener l) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            int ime = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            l.onInsets(bars, ime);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    public static void setHeight(View v, int h) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        lp.height = h;
        v.setLayoutParams(lp);
    }

    public static void setTopMargin(View v, int m) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
        lp.topMargin = m;
        v.setLayoutParams(lp);
    }

    public static void setBottomMargin(View v, int m) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
        lp.bottomMargin = m;
        v.setLayoutParams(lp);
    }

    public static void blur(BlurView view, BlurTarget target, float radius, int overlay) {
        Drawable clear = new ColorDrawable(ContextCompat.getColor(view.getContext(), R.color.bg));
        view.setupWith(target, 4f, false)
                .setFrameClearDrawable(clear)
                .setBlurRadius(radius)
                .setOverlayColor(overlay);
        view.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        view.setClipToOutline(true);
    }

    public static void glass(BlurView view, BlurTarget target) {
        blur(view, target, 22f, ContextCompat.getColor(view.getContext(), R.color.glass));
    }

    public static boolean isDark(int color) {
        return ColorUtils.calculateLuminance(color) < 0.45;
    }

    public static int onColor(int color) {
        return isDark(color) ? Color.WHITE : 0xFF121316;
    }

    public static int onColorSoft(int color) {
        return isDark(color) ? 0xB3FFFFFF : 0x99121316;
    }

    public static void tintBg(View v, int color) {
        v.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    public static GradientDrawable rounded(int color, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        return g;
    }

    public static GradientDrawable cardGradient(int color, float radiusPx) {
        int light = ColorUtils.blendARGB(color, Color.WHITE, 0.18f);
        int dark = ColorUtils.blendARGB(color, Color.BLACK, 0.12f);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{light, color, dark});
        g.setCornerRadius(radiusPx);
        return g;
    }

    public static String date(long t) {
        return new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(new Date(t));
    }

    public static String shortDate(long t) {
        return new SimpleDateFormat("d MMM", Locale.ENGLISH).format(new Date(t));
    }

    public static String dueText(int days) {
        if (days <= 0) return "Today";
        if (days == 1) return "Tomorrow";
        return "In " + days + " days";
    }

    public static void hideKeyboard(View v) {
        InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }
}
