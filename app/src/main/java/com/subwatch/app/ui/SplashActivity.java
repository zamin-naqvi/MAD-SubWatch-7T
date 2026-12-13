package com.subwatch.app.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.google.firebase.auth.FirebaseAuth;
import com.subwatch.app.R;
import com.subwatch.app.data.Prefs;
import com.subwatch.app.ui.auth.LoginActivity;
import com.subwatch.app.ui.auth.OnboardingActivity;
import com.subwatch.app.ui.main.MainActivity;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean routed;
    private ObjectAnimator waveDrift;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        Ui.edgeToEdge(this, true);

        View logo = findViewById(R.id.logoTile);
        View ring = findViewById(R.id.ring);
        TextView title = findViewById(R.id.splashTitle);
        TextView tagline = findViewById(R.id.splashTagline);
        View wave = findViewById(R.id.waveBottom);

        findViewById(R.id.splashRoot).setOnClickListener(v -> route());

        logo.post(() -> {
            float fall = -(getResources().getDisplayMetrics().heightPixels / 2f + Ui.dp(this, 80));
            logo.setTranslationY(fall);
            logo.setScaleX(0.25f);
            logo.setScaleY(0.25f);
            logo.setRotation(-20f);

            wave.setTranslationY(Ui.dp(this, 200));
            wave.animate().translationY(0).setDuration(1100).setInterpolator(Anim.EMPHASIZED).start();
            wave.setScaleX(1.15f);
            waveDrift = ObjectAnimator.ofFloat(wave, View.TRANSLATION_X, -Ui.dp(this, 24), Ui.dp(this, 24));
            waveDrift.setDuration(2600);
            waveDrift.setRepeatMode(ValueAnimator.REVERSE);
            waveDrift.setRepeatCount(ValueAnimator.INFINITE);
            waveDrift.setInterpolator(new AccelerateDecelerateInterpolator());
            waveDrift.start();

            AnimatorSet drop = new AnimatorSet();
            drop.playTogether(
                    ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, fall, Ui.dp(this, 10)),
                    ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.25f, 1.1f),
                    ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.25f, 0.9f),
                    ObjectAnimator.ofFloat(logo, View.ROTATION, -20f, 3f));
            drop.setDuration(760);
            drop.setStartDelay(150);
            drop.setInterpolator(new AccelerateInterpolator(1.7f));
            drop.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    land(logo, ring, title, tagline);
                }
            });
            drop.start();
        });
    }

    private void land(View logo, View ring, TextView title, TextView tagline) {
        logo.animate().translationY(0).scaleX(1f).scaleY(1f).rotation(0).setDuration(640)
                .setInterpolator(new OvershootInterpolator(2.6f)).start();
        ring.setScaleX(0.95f);
        ring.setScaleY(0.95f);
        ring.setAlpha(1f);
        ring.animate().scaleX(1.9f).scaleY(1.9f).alpha(0f).setDuration(850).setInterpolator(Anim.EMPHASIZED).start();
        title.setTranslationY(Ui.dp(this, 22));
        title.animate().alpha(1f).translationY(0).setStartDelay(200).setDuration(600).setInterpolator(Anim.EMPHASIZED).start();
        tagline.setTranslationY(Ui.dp(this, 16));
        tagline.animate().alpha(1f).translationY(0).setStartDelay(320).setDuration(600).setInterpolator(Anim.EMPHASIZED).start();
        new Thread(() -> {
            try {
                Thread.sleep(1400);
            } catch (InterruptedException e) {
                return;
            }
            runOnUiThread(this::route);
        }).start();
    }

    private void route() {
        if (routed || isFinishing() || isDestroyed()) return;
        routed = true;
        Class<?> next;
        if (FirebaseAuth.getInstance().getCurrentUser() != null) next = MainActivity.class;
        else if (new Prefs(this).isOnboardingSeen()) next = LoginActivity.class;
        else next = OnboardingActivity.class;
        startActivity(new Intent(this, next));
        overridePendingTransition(R.anim.enter_up, R.anim.fade_out_fast);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (waveDrift != null) waveDrift.cancel();
        super.onDestroy();
    }
}
