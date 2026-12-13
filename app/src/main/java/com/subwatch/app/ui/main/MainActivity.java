package com.subwatch.app.ui.main;

import android.Manifest;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.transition.platform.MaterialContainerTransformSharedElementCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.subwatch.app.R;
import com.subwatch.app.data.SubscriptionRepository;
import com.subwatch.app.databinding.ActivityMainBinding;
import com.subwatch.app.ui.auth.OnboardingActivity;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;
import com.subwatch.app.work.ReminderWorker;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_WELCOME = "welcome";
    private static final String[] TAGS = {"home", "subs", "analytics", "settings"};

    private ActivityMainBinding b;
    private int current = -1;
    private static final int[] TAB_IDS = {R.id.tab_home, R.id.tab_subs, R.id.tab_analytics, R.id.tab_settings};
    private boolean syncingNav;
    private float navScale = 1f;
    private ActivityResultLauncher<String> notifPermission;
    private final Runnable permissionAsk = this::askNotificationPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().requestFeature(android.view.Window.FEATURE_ACTIVITY_TRANSITIONS);
        setExitSharedElementCallback(new MaterialContainerTransformSharedElementCallback());
        getWindow().setSharedElementsUseOverlay(false);
        super.onCreate(savedInstanceState);
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Ui.edgeToEdge(this, true);
        SubscriptionRepository.get().start();

        Ui.blur(b.bottomEdgeBlur, b.target, 18f, ContextCompat.getColor(this, R.color.glass_bar));
        Ui.blur(b.nav, b.target, 24f, ContextCompat.getColor(this, R.color.glass_strong));
        Ui.onInsets(b.root, bars -> {
            Ui.setBottomMargin(b.nav, bars.bottom + Ui.dp(this, 14));
            Ui.setHeight(b.bottomEdge, bars.bottom + Ui.dp(this, 120));
        });

        b.bottomNav.setItemActiveIndicatorEnabled(false);
        b.bottomNav.addOnLayoutChangeListener((v, l, tp, r, bt, ol, ot, or, ob) -> b.bottomNav.post(this::alignNavIcons));
        b.bottomNav.setOnItemSelectedListener(item -> {
            if (!syncingNav) selectTab(indexOfTab(item.getItemId()));
            return true;
        });
        b.bottomNav.setOnItemReselectedListener(item -> selectTab(indexOfTab(item.getItemId())));
        notifPermission = registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) ReminderWorker.runNow(this);
        });

        int start = savedInstanceState == null ? 0 : savedInstanceState.getInt("tab", 0);
        restoreFragments();
        selectTab(start, false);

        b.nav.setTranslationY(Ui.dp(this, 120));
        b.nav.animate().translationY(0).setStartDelay(250).setDuration(700)
                .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f)).start();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (current != 0) selectTab(0);
                else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        b.getRoot().postDelayed(permissionAsk, 1600);
    }

    private void restoreFragments() {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction t = fm.beginTransaction();
        for (String tag : TAGS) {
            Fragment f = fm.findFragmentByTag(tag);
            if (f != null) t.hide(f);
        }
        t.commitNow();
    }

    private void alignNavIcons() {
        android.view.ViewGroup menu = (android.view.ViewGroup) b.bottomNav.getChildAt(0);
        if (menu == null || b.bottomNav.getHeight() == 0) return;
        float target = b.bottomNav.getHeight() / 2f;
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            View icon = item.findViewById(com.google.android.material.R.id.navigation_bar_item_icon_view);
            if (icon == null || icon.getHeight() == 0) continue;
            View holder = (View) icon.getParent();
            float center = icon.getHeight() / 2f;
            View v = icon;
            while (v != null && v != b.bottomNav) {
                center += v.getTop();
                if (v.getParent() instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) v.getParent()).setClipChildren(false);
                    ((android.view.ViewGroup) v.getParent()).setClipToPadding(false);
                }
                v = v.getParent() instanceof View ? (View) v.getParent() : null;
            }
            holder.setTranslationY(target - center);
        }
    }
    private static int indexOfTab(int id) {
        for (int i = 0; i < TAB_IDS.length; i++) if (TAB_IDS[i] == id) return i;
        return 0;
    }

    public View navView() {
        return b.nav;
    }

    public void askNotificationPermission() {
        if (isFinishing() || isDestroyed() || notifPermission == null) return;
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            try {
                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            } catch (IllegalStateException ignored) {
            }
        }
    }

    public void selectTab(int index) {
        selectTab(index, true);
    }

    private Fragment create(int i) {
        switch (i) {
            case 1:
                return new SubscriptionsFragment();
            case 2:
                return new AnalyticsFragment();
            case 3:
                return new SettingsFragment();
            default:
                return new HomeFragment();
        }
    }

    private void selectTab(int index, boolean animate) {
        if (index == current) {
            Fragment f = getSupportFragmentManager().findFragmentByTag(TAGS[index]);
            if (f != null && f.getView() != null) {
                View scroll = f.getView().findViewById(R.id.scroll);
                if (scroll instanceof androidx.core.widget.NestedScrollView) {
                    ((androidx.core.widget.NestedScrollView) scroll).smoothScrollTo(0, 0);
                }
            }
            return;
        }
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction t = fm.beginTransaction().setReorderingAllowed(true);
        Fragment old = current >= 0 ? fm.findFragmentByTag(TAGS[current]) : null;
        Fragment next = fm.findFragmentByTag(TAGS[index]);
        boolean fresh = next == null;
        if (old != null) t.hide(old);
        if (fresh) {
            next = create(index);
            t.add(R.id.container, next, TAGS[index]);
        } else {
            t.show(next);
        }
        t.commitNow();
        View nv = next.getView();
        if (nv != null && animate) {
            nv.setAlpha(0f);
            nv.setScaleX(0.97f);
            nv.setScaleY(0.97f);
            nv.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(Anim.EMPHASIZED).start();
        }
        if (!fresh && next instanceof TabFragment) ((TabFragment) next).onShown();
        moveIndicator(index, animate && current >= 0);
        current = index;
    }

    private void moveIndicator(int index, boolean animate) {
        float x = Ui.dp(this, 2) + Ui.dp(this, 60) * index;
        if (animate) {
            android.animation.ObjectAnimator move = android.animation.ObjectAnimator.ofFloat(b.navIndicator, View.TRANSLATION_X, x);
            move.setDuration(520);
            move.setInterpolator(new android.view.animation.OvershootInterpolator(1.3f));
            ValueAnimator squish = ValueAnimator.ofFloat(0f, 1f);
            squish.setDuration(520);
            squish.addUpdateListener(an -> {
                float f = (float) an.getAnimatedValue();
                float s = (float) Math.sin(f * Math.PI);
                b.navIndicator.setScaleX(1f + 0.16f * s);
                b.navIndicator.setScaleY(1f - 0.10f * s);
            });
            move.start();
            squish.start();
        } else {
            b.navIndicator.setTranslationX(x);
        }
        if (b.bottomNav.getSelectedItemId() != TAB_IDS[index]) {
            syncingNav = true;
            b.bottomNav.setSelectedItemId(TAB_IDS[index]);
            syncingNav = false;
        }
        View item = b.bottomNav.findViewById(TAB_IDS[index]);
        if (item != null && animate) {
            item.setScaleX(0.7f);
            item.setScaleY(0.7f);
            item.animate().scaleX(1f).scaleY(1f).setDuration(420)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(2.5f)).start();
        }
    }
    public void onChildScroll(int dy) {
        float target = dy > 6 ? 0.92f : dy < -6 ? 1f : navScale;
        if (target != navScale) {
            navScale = target;
            b.nav.animate().scaleX(target).scaleY(target).setDuration(260).setInterpolator(Anim.EMPHASIZED).start();
        }
    }

    @Override
    protected void onDestroy() {
        if (b != null) b.getRoot().removeCallbacks(permissionAsk);
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(@androidx.annotation.NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", Math.max(0, current));
    }
}
