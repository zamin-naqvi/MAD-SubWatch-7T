package com.subwatch.app.ui.detail;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.transition.platform.MaterialContainerTransform;
import com.google.android.material.transition.platform.MaterialContainerTransformSharedElementCallback;
import com.subwatch.app.R;
import com.subwatch.app.data.Category;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.data.SubscriptionRepository;
import com.subwatch.app.databinding.ActivityDetailBinding;
import com.subwatch.app.databinding.ItemHistoryBinding;
import com.subwatch.app.databinding.ItemInfoRowBinding;
import com.subwatch.app.ui.OptionSheet;
import com.subwatch.app.ui.SubBinder;
import com.subwatch.app.ui.edit.EditActivity;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.util.Collections;
import java.util.List;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_TRANSITION = "transition";
    public static final String EXTRA_NAME = "name";

    private ActivityDetailBinding b;
    private String id;
    private Subscription sub;
    private boolean entered;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        String tn = getIntent().getStringExtra(EXTRA_TRANSITION);
        setEnterSharedElementCallback(new MaterialContainerTransformSharedElementCallback());
        setExitSharedElementCallback(new MaterialContainerTransformSharedElementCallback());
        getWindow().setSharedElementsUseOverlay(false);
        if (tn != null) {
            getWindow().setSharedElementEnterTransition(transform(true));
            getWindow().setSharedElementReturnTransition(transform(false));
        }
        super.onCreate(savedInstanceState);
        b = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Ui.edgeToEdge(this, true);
        if (tn != null) b.hero.setTransitionName(tn);

        id = getIntent().getStringExtra(EXTRA_ID);
        String passedName = getIntent().getStringExtra(EXTRA_NAME);
        if (passedName != null) b.title.setText(passedName);
        int glass = ContextCompat.getColor(this, R.color.glass);
        Ui.blur(b.topEdgeBlur, b.target, 18f, ContextCompat.getColor(this, R.color.glass_bar));
        Ui.blur(b.bottomEdgeBlur, b.target, 18f, ContextCompat.getColor(this, R.color.glass_bar));
        Ui.blur(b.backBtn, b.target, 22f, glass);
        Ui.blur(b.moreBtn, b.target, 22f, glass);
        Ui.blur(b.titlePill, b.target, 22f, glass);
        Ui.blur(b.pauseBtn, b.target, 22f, glass);
        b.bottomEdge.setFromBottom(true);
        Ui.onInsets(b.root, bars -> {
            Ui.setTopMargin(b.topBar, bars.top + Ui.dp(this, 8));
            Ui.setHeight(b.topEdge, bars.top + Ui.dp(this, 96));
            Ui.setBottomMargin(b.bottomBar, bars.bottom + Ui.dp(this, 14));
            Ui.setHeight(b.bottomEdge, bars.bottom + Ui.dp(this, 120));
            b.content.setPadding(b.content.getPaddingLeft(), bars.top + Ui.dp(this, 80),
                    b.content.getPaddingRight(), bars.bottom + Ui.dp(this, 110));
        });
        b.scroll.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, x, y, ox, oy) ->
                b.topEdge.setAlpha(0.35f + 0.65f * Math.min(1f, y / (float) Ui.dp(this, 40))));
        b.topEdge.setAlpha(0.35f);

        b.backBtn.setOnClickListener(v -> supportFinishAfterTransition());
        b.moreBtn.setOnClickListener(v -> more());
        b.editBtn.setOnClickListener(v -> edit());
        b.pauseBtn.setOnClickListener(v -> togglePause());
        Anim.pressAll(b.backBtn, b.moreBtn, b.editBtn, b.pauseBtn, b.hero);

        sub = SubscriptionRepository.get().find(id);
        if (sub == null) {
            finish();
            return;
        }
        bind(sub, false);
        SubscriptionRepository.get().subscriptions().observe(this, list -> {
            Subscription s = SubscriptionRepository.get().find(id);
            if (s == null) {
                finish();
                return;
            }
            sub = s;
            bind(s, entered);
        });
        enterAnimations(tn != null);
    }

    private MaterialContainerTransform transform(boolean enter) {
        Subscription pre = SubscriptionRepository.get().find(getIntent().getStringExtra(EXTRA_ID));
        int cardColor = pre == null ? ContextCompat.getColor(this, R.color.surface) : pre.color;
        int row = ContextCompat.getColor(this, R.color.surface);
        com.google.android.material.shape.ShapeAppearanceModel small = com.google.android.material.shape.ShapeAppearanceModel.builder()
                .setAllCornerSizes(Ui.dp(this, 22)).build();
        com.google.android.material.shape.ShapeAppearanceModel big = com.google.android.material.shape.ShapeAppearanceModel.builder()
                .setAllCornerSizes(Ui.dp(this, 32)).build();
        MaterialContainerTransform t = new MaterialContainerTransform();
        t.addTarget(R.id.hero);
        t.setDuration(enter ? 540 : 440);
        t.setInterpolator(Anim.EMPHASIZED);
        t.setPathMotion(new com.google.android.material.transition.platform.MaterialArcMotion());
        t.setScrimColor(Color.TRANSPARENT);
        t.setElevationShadowEnabled(false);
        t.setFadeMode(MaterialContainerTransform.FADE_MODE_CROSS);
        t.setStartContainerColor(enter ? row : cardColor);
        t.setEndContainerColor(enter ? cardColor : row);
        t.setStartShapeAppearanceModel(enter ? small : big);
        t.setEndShapeAppearanceModel(enter ? big : small);
        return t;
    }
    private void enterAnimations(boolean shared) {
        long base = shared ? 260 : 80;
        if (!shared) Anim.enter(b.hero, 40);
        Anim.enter(b.infoCard, base);
        Anim.enter(b.paymentCard, base + 70);
        Anim.enter(b.historyHeader, base + 140);
        Anim.enter(b.history, base + 190);
        b.bottomBar.setTranslationY(Ui.dp(this, 120));
        b.bottomBar.animate().translationY(0).setStartDelay(base + 120).setDuration(650)
                .setInterpolator(new android.view.animation.OvershootInterpolator(1.1f)).start();
        b.topBar.setAlpha(0f);
        b.topBar.animate().alpha(1f).setStartDelay(base).setDuration(400).start();
        b.getRoot().postDelayed(() -> entered = true, base + 500);
    }

    private String currency() {
        return SubscriptionRepository.get().currentProfile().currency;
    }

    private void bind(Subscription s, boolean animate) {
        String cur = currency();
        int fg = Ui.onColor(s.color);
        int soft = Ui.onColorSoft(s.color);
        b.hero.setBackground(Ui.cardGradient(s.color, Ui.dp(this, 32)));
        b.logo.bind(s);
        b.logoRing.setBackgroundTintList(ColorStateList.valueOf(Ui.isDark(s.color) ? 0x33FFFFFF : 0xFFFFFFFF));
        b.name.setText(s.name);
        b.name.setTextColor(fg);
        b.since.setText("Subscribed " + Ui.date(s.startDate));
        b.since.setTextColor(soft);
        SubBinder.status(b.status, s);
        b.cycle.setText(s.cycleLabel());
        b.cycle.setTextColor(soft);
        b.plan.setText(s.plan.isEmpty() ? "Standard plan" : s.plan + " plan");
        b.plan.setTextColor(fg);
        String full = Money.formatFull(s.price, cur);
        int dot = full.lastIndexOf('.');
        b.price.setText(full.substring(0, dot));
        b.cents.setText(full.substring(dot));
        b.price.setTextColor(fg);
        b.cents.setTextColor(fg);
        b.nextLabel.setTextColor(soft);
        b.next.setText(s.active ? Ui.date(s.nextRenewal()) : getString(R.string.paused));
        b.next.setTextColor(Ui.isDark(s.color) ? ColorUtils.blendARGB(0xFFFFE08A, s.color, 0.05f) : fg);
        b.title.setText(s.name);

        b.infoCard.removeAllViews();
        int days = s.daysUntilRenewal();
        info(getString(R.string.due_in), s.active ? (days <= 0 ? "Today" : days == 1 ? "1 day" : days + " days") : "Paused", 0, 0);
        info(getString(R.string.start_date), Ui.date(s.startDate), 0, 0);
        info(getString(R.string.plan), s.plan.isEmpty() ? "-" : s.plan, 0, 0);
        info(getString(R.string.billing_cycle), s.cycleLabel(), 0, 0);
        Category c = Category.of(s.category);
        info(getString(R.string.category), c.label, c.tint, ColorUtils.blendARGB(c.color, 0xFF000000, 0.28f));
        info(getString(R.string.reminder), !s.remind ? getString(R.string.off)
                : s.remindDays == 1 ? getString(R.string.day_before) : getString(R.string.days_before, s.remindDays), 0, 0);
        info(getString(R.string.total_paid), Money.format(s.totalPaid(), cur), 0, 0);

        b.payment.setText(s.paymentLabel());
        b.yearlyCost.setText(Money.compact(s.yearlyCost(), cur) + "/yr");
        b.notesCard.setVisibility(s.notes.isEmpty() ? View.GONE : View.VISIBLE);
        b.notes.setText(s.notes);

        b.historyTotal.setText(Money.format(s.price, cur) + s.cycleShort());
        b.history.removeAllViews();
        if (s.active) history(s.nextRenewal(), false, s, cur);
        List<Long> past = s.pastCharges();
        Collections.reverse(past);
        for (int i = 0; i < past.size() && i < 12; i++) history(past.get(i), true, s, cur);

        b.pauseIcon.setImageResource(s.active ? R.drawable.ph_pause : R.drawable.ph_play);
        b.pauseBtn.setContentDescription(getString(s.active ? R.string.pause : R.string.resume));
        if (animate) Anim.stagger(b.history, 0, 30);
    }

    private void info(String label, String value, int chipBg, int chipFg) {
        ItemInfoRowBinding r = ItemInfoRowBinding.inflate(getLayoutInflater(), b.infoCard, false);
        r.infoLabel.setText(label);
        r.infoValue.setText(value);
        if (chipBg != 0) {
            TextView v = r.infoValue;
            v.setBackgroundResource(R.drawable.bg_pill);
            v.setBackgroundTintList(ColorStateList.valueOf(chipBg));
            v.setTextColor(chipFg);
            int p = Ui.dp(this, 12);
            v.setPadding(p, Ui.dp(this, 5), p, Ui.dp(this, 5));
            v.setTextSize(13);
        }
        b.infoCard.addView(r.getRoot());
    }

    private void history(long date, boolean paid, Subscription s, String cur) {
        ItemHistoryBinding h = ItemHistoryBinding.inflate(getLayoutInflater(), b.history, false);
        h.hDate.setText(Ui.date(date));
        h.hChip.setText(paid ? R.string.paid : R.string.due);
        h.hChip.setTextColor(ContextCompat.getColor(this, paid ? R.color.info : R.color.warning));
        h.hChip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, paid ? R.color.info_bg : R.color.warning_bg)));
        h.hMethod.setText(s.paymentLabel());
        h.hAmount.setText(Money.format(s.price, cur));
        b.history.addView(h.getRoot());
    }

    private void edit() {
        Intent i = new Intent(this, EditActivity.class);
        i.putExtra(EditActivity.EXTRA_ID, id);
        b.editBtn.setTransitionName("editor");
        i.putExtra(EditActivity.EXTRA_TRANSITION, "editor");
        i.putExtra(EditActivity.EXTRA_START_COLOR, ContextCompat.getColor(this, R.color.cta_2));
        startActivity(i, ActivityOptionsCompat.makeSceneTransitionAnimation(this, b.editBtn, "editor").toBundle());
    }

    private void togglePause() {
        if (sub == null) return;
        boolean next = !sub.active;
        b.pauseIcon.animate().scaleX(0f).scaleY(0f).setDuration(140).withEndAction(() -> {
            b.pauseIcon.setImageResource(next ? R.drawable.ph_pause : R.drawable.ph_play);
            b.pauseIcon.animate().scaleX(1f).scaleY(1f).setDuration(300)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(2.5f)).start();
        }).start();
        String msg = getString(next ? R.string.resumed_msg : R.string.paused_msg, sub.getName());
        SubscriptionRepository.get().setActive(sub.getId(), next).addOnSuccessListener(r -> Ui.toast(getApplicationContext(), msg));
    }

    private void more() {
        if (sub == null) return;
        String[] titles = {getString(R.string.edit_subscription), getString(sub.active ? R.string.pause : R.string.resume),
                getString(R.string.delete)};
        int[] icons = {R.drawable.ph_pencil_simple, sub.active ? R.drawable.ph_pause : R.drawable.ph_play, R.drawable.ph_trash};
        new OptionSheet(this, sub.name, null, null, icons, 2, titles, null, -1, i -> {
            if (i == 0) edit();
            else if (i == 1) togglePause();
            else confirmDelete();
        }).show();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_sub_q, sub.name))
                .setMessage(R.string.delete_sub_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    String msg = getString(R.string.deleted, sub.getName());
                    SubscriptionRepository.get().delete(sub.getId()).addOnSuccessListener(r -> Ui.toast(getApplicationContext(), msg));
                    finish();
                })
                .show();
    }
}
