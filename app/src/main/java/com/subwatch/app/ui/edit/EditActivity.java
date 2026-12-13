package com.subwatch.app.ui.edit;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.transition.platform.MaterialContainerTransform;
import com.google.android.material.transition.platform.MaterialContainerTransformSharedElementCallback;
import com.subwatch.app.R;
import com.subwatch.app.data.Category;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.Presets;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.data.SubscriptionRepository;
import com.subwatch.app.data.UserProfile;
import com.subwatch.app.databinding.ActivityEditBinding;
import com.subwatch.app.databinding.ItemPresetBinding;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

public class EditActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_TRANSITION = "transition";
    public static final String EXTRA_START_COLOR = "start_color";

    private static final String[] CYCLES = {Subscription.WEEKLY, Subscription.MONTHLY, Subscription.QUARTERLY, Subscription.YEARLY};
    private static final String[] PAY_KEYS = {"card", "paypal", "jazzcash", "easypaisa", "bank"};
    private static final int[] DAYS = {1, 3, 7};

    private ActivityEditBinding b;
    private Subscription draft;
    private boolean editing;
    private int shownColor;
    private boolean suppressName;
    private final List<TextView> categoryChips = new ArrayList<>();
    private final List<TextView> payChips = new ArrayList<>();
    private final List<View> swatchViews = new ArrayList<>();
    private PresetAdapter presetAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS);
        boolean shared = getIntent().getStringExtra(EXTRA_TRANSITION) != null;
        if (shared) {
            setEnterSharedElementCallback(new MaterialContainerTransformSharedElementCallback());
            getWindow().setSharedElementEnterTransition(transform(560, true));
            getWindow().setSharedElementReturnTransition(transform(460, false));
            getWindow().setSharedElementsUseOverlay(false);
        }
        super.onCreate(savedInstanceState);
        b = ActivityEditBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Ui.edgeToEdge(this, true);
        if (!shared) overridePendingTransition(R.anim.enter_up, R.anim.hold);

        String id = getIntent().getStringExtra(EXTRA_ID);
        Subscription existing = id == null ? null : SubscriptionRepository.get().find(id);
        editing = existing != null;
        UserProfile profile = SubscriptionRepository.get().currentProfile();
        if (editing) {
            draft = existing.copy();
        } else {
            draft = new Subscription();
            draft.startDate = Subscription.startOfDay(System.currentTimeMillis());
            draft.color = Presets.SWATCHES[1];
            draft.remindDays = profile.defaultRemindDays;
            draft.remind = profile.reminders;
        }
        shownColor = draft.color;

        setupChrome();
        setupForm(profile);
        fillForm();
        updatePreview(false);
        entrance();
    }

    private MaterialContainerTransform transform(long duration, boolean enter) {
        int bg = ContextCompat.getColor(this, R.color.bg);
        int source = getIntent().getIntExtra(EXTRA_START_COLOR, ContextCompat.getColor(this, R.color.ink));
        com.google.android.material.shape.ShapeAppearanceModel round = com.google.android.material.shape.ShapeAppearanceModel.builder()
                .setAllCornerSizes(new com.google.android.material.shape.RelativeCornerSize(0.5f)).build();
        com.google.android.material.shape.ShapeAppearanceModel screen = com.google.android.material.shape.ShapeAppearanceModel.builder()
                .setAllCornerSizes(Ui.dp(this, 28)).build();
        MaterialContainerTransform t = new MaterialContainerTransform();
        t.addTarget(R.id.root);
        t.setDuration(duration);
        t.setInterpolator(Anim.EMPHASIZED);
        t.setPathMotion(new com.google.android.material.transition.platform.MaterialArcMotion());
        t.setScrimColor(0x1A000000);
        t.setElevationShadowEnabled(false);
        t.setFadeMode(MaterialContainerTransform.FADE_MODE_THROUGH);
        t.setFitMode(MaterialContainerTransform.FIT_MODE_HEIGHT);
        t.setStartContainerColor(enter ? source : bg);
        t.setEndContainerColor(enter ? bg : source);
        t.setStartShapeAppearanceModel(enter ? round : screen);
        t.setEndShapeAppearanceModel(enter ? screen : round);
        t.setFadeProgressThresholds(new MaterialContainerTransform.ProgressThresholds(enter ? 0.05f : 0.35f, enter ? 0.45f : 0.9f));
        return t;
    }

    private void setupChrome() {
        int glass = ContextCompat.getColor(this, R.color.glass);
        Ui.blur(b.topEdgeBlur, b.target, 18f, ContextCompat.getColor(this, R.color.glass_bar));
        Ui.blur(b.bottomEdgeBlur, b.target, 18f, ContextCompat.getColor(this, R.color.glass_bar));
        Ui.blur(b.closeBtn, b.target, 22f, glass);
        Ui.blur(b.titlePill, b.target, 22f, glass);
        Ui.blur(b.deleteBtn, b.target, 22f, glass);
        b.bottomEdge.setFromBottom(true);
        Ui.onInsetsIme(b.root, (bars, ime) -> {
            boolean typing = ime > bars.bottom;
            int bottom = typing ? ime : bars.bottom;
            Ui.setTopMargin(b.topBar, bars.top + Ui.dp(this, 8));
            Ui.setHeight(b.topEdge, bars.top + Ui.dp(this, 96));
            Ui.setBottomMargin(b.target, typing ? ime : 0);
            Ui.setBottomMargin(b.saveBtn, bottom + Ui.dp(this, 14));
            Ui.setHeight(b.bottomEdge, bottom + Ui.dp(this, 120));
            b.content.setPadding(b.content.getPaddingLeft(), bars.top + Ui.dp(this, 80),
                    b.content.getPaddingRight(), (typing ? 0 : bars.bottom) + Ui.dp(this, 110));
        });
        b.scroll.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, x, y, ox, oy) ->
                b.topEdge.setAlpha(0.35f + 0.65f * Math.min(1f, y / (float) Ui.dp(this, 40))));
        b.topEdge.setAlpha(0.35f);
        b.title.setText(editing ? R.string.edit_subscription : R.string.new_subscription);
        b.saveText.setText(editing ? R.string.save_changes : R.string.save_subscription);
        b.deleteBtn.setVisibility(editing ? View.VISIBLE : View.GONE);
        b.closeBtn.setOnClickListener(v -> close());
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                close();
            }
        });
        b.deleteBtn.setOnClickListener(v -> confirmDelete());
        b.saveBtn.setOnClickListener(v -> save());
        Anim.pressAll(b.closeBtn, b.deleteBtn, b.saveBtn, b.dateBox);
    }

    private void setupForm(UserProfile profile) {
        b.currencyPrefix.setText(Money.symbol(profile.currency).trim());

        presetAdapter = new PresetAdapter();
        b.presets.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        b.presets.setAdapter(presetAdapter);
        if (editing) {
            b.presetsTitle.setVisibility(View.GONE);
            b.presets.setVisibility(View.GONE);
        }

        b.name.addTextChangedListener(watcher(() -> {
            if (suppressName) return;
            String n = b.name.getText().toString().trim();
            draft.name = n;
            Presets.Service p = Presets.find(draft.preset);
            if (p != null && !n.toLowerCase().startsWith(p.name.toLowerCase())) {
                draft.preset = "";
                presetAdapter.notifyDataSetChanged();
            }
            clearError(b.nameBox, b.nameError);
            updatePreview(false);
        }));
        b.plan.addTextChangedListener(watcher(() -> {
            draft.plan = b.plan.getText().toString().trim();
            updatePreview(false);
        }));
        b.price.addTextChangedListener(watcher(() -> {
            draft.price = parsePrice();
            clearError(b.priceBox, b.priceError);
            updatePreview(false);
        }));
        b.last4.addTextChangedListener(watcher(() -> draft.cardLast4 = b.last4.getText().toString().trim()));
        b.notes.addTextChangedListener(watcher(() -> draft.notes = b.notes.getText().toString().trim()));

        b.cycle.setTabs(getString(R.string.weekly), getString(R.string.monthly), getString(R.string.quarterly), getString(R.string.yearly_cycle));
        b.cycle.setOnTab(i -> {
            draft.cycle = CYCLES[i];
            updatePreview(true);
        });

        b.dateBox.setOnClickListener(v -> pickDate());

        for (Category c : Category.ALL) {
            TextView chip = chip(c.label, c.icon);
            chip.setOnClickListener(v -> {
                draft.category = c.key;
                styleChips();
                Anim.pop(chip);
            });
            b.categoryChips.addView(chip);
            categoryChips.add(chip);
        }
        String[] payNames = {getString(R.string.pay_card), getString(R.string.pay_paypal), getString(R.string.pay_jazzcash),
                getString(R.string.pay_easypaisa), getString(R.string.pay_bank)};
        int[] payIcons = {R.drawable.ph_credit_card, R.drawable.ph_globe, R.drawable.ph_device_mobile, R.drawable.ph_device_mobile, R.drawable.ph_bank};
        for (int i = 0; i < PAY_KEYS.length; i++) {
            final String key = PAY_KEYS[i];
            TextView chip = chip(payNames[i], payIcons[i]);
            chip.setOnClickListener(v -> {
                draft.payment = key;
                styleChips();
                Anim.pop(chip);
            });
            b.paymentChips.addView(chip);
            payChips.add(chip);
        }
        for (int color : Presets.SWATCHES) {
            FrameLayout f = new FrameLayout(this);
            int size = Ui.dp(this, 44);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMarginEnd(Ui.dp(this, 10));
            View dot = new View(this);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(color);
            dot.setBackground(g);
            int inset = Ui.dp(this, 5);
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(size - inset * 2, size - inset * 2, Gravity.CENTER);
            f.addView(dot, dlp);
            ImageView check = new ImageView(this);
            check.setImageResource(R.drawable.ph_check);
            check.setImageTintList(ColorStateList.valueOf(Ui.onColor(color)));
            f.addView(check, new FrameLayout.LayoutParams(Ui.dp(this, 18), Ui.dp(this, 18), Gravity.CENTER));
            f.setTag(color);
            f.setOnClickListener(v -> {
                draft.color = color;
                styleSwatches();
                Anim.pop(dot);
                updatePreview(true);
            });
            b.swatches.addView(f, lp);
            swatchViews.add(f);
        }

        b.remind.setOnCheckedChangeListener((btn, on) -> {
            draft.remind = on;
            b.remindDays.animate().alpha(on ? 1f : 0.4f).setDuration(200).start();
        });
        b.remindDays.setTabs(getString(R.string.remind_1), getString(R.string.remind_3), getString(R.string.remind_7));
        b.remindDays.setOnTab(i -> draft.remindDays = DAYS[i]);
    }

    private void fillForm() {
        suppressName = true;
        b.name.setText(draft.name);
        suppressName = false;
        b.plan.setText(draft.plan);
        b.price.setText(draft.price > 0 ? Money.number(draft.price).replace(",", "") : "");
        b.last4.setText(draft.cardLast4);
        b.notes.setText(draft.notes);
        b.cycle.select(indexOf(CYCLES, draft.cycle, 1), false, false);
        int d = draft.remindDays == 1 ? 0 : draft.remindDays == 7 ? 2 : 1;
        b.remindDays.select(d, false, false);
        b.remind.setChecked(draft.remind);
        b.remindDays.setAlpha(draft.remind ? 1f : 0.4f);
        b.date.setText(Ui.date(draft.startDate));
        styleChips();
        styleSwatches();
    }

    private static int indexOf(String[] a, String v, int def) {
        for (int i = 0; i < a.length; i++) if (a[i].equals(v)) return i;
        return def;
    }

    private TextView chip(String label, int icon) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(14);
        t.setTypeface(ResourcesCompat.getFont(this, R.font.urbanist_600));
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setIncludeFontPadding(false);
        int h = Ui.dp(this, 16);
        t.setPadding(Ui.dp(this, 14), 0, h, 0);
        Drawable d = ContextCompat.getDrawable(this, icon);
        if (d != null) {
            d = d.mutate();
            int s = Ui.dp(this, 18);
            d.setBounds(0, 0, s, s);
            t.setCompoundDrawablesRelative(d, null, null, null);
            t.setCompoundDrawablePadding(Ui.dp(this, 8));
        }
        t.setBackgroundResource(R.drawable.bg_pill);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 42));
        lp.setMarginEnd(Ui.dp(this, 8));
        t.setLayoutParams(lp);
        return t;
    }

    private void styleChip(TextView t, boolean on) {
        int ink = ContextCompat.getColor(this, R.color.ink);
        int white = ContextCompat.getColor(this, R.color.surface);
        int dim = ContextCompat.getColor(this, R.color.surface_dim);
        t.setBackgroundTintList(ColorStateList.valueOf(on ? ink : dim));
        t.setTextColor(on ? white : ink);
        Drawable[] ds = t.getCompoundDrawablesRelative();
        if (ds[0] != null) ds[0].setTint(on ? white : ink);
    }

    private void styleChips() {
        for (int i = 0; i < categoryChips.size(); i++) styleChip(categoryChips.get(i), Category.ALL.get(i).key.equals(draft.category));
        for (int i = 0; i < payChips.size(); i++) styleChip(payChips.get(i), PAY_KEYS[i].equals(draft.payment));
        boolean card = "card".equals(draft.payment);
        if (card != (b.last4Wrap.getVisibility() == View.VISIBLE)) {
            b.last4Wrap.setVisibility(card ? View.VISIBLE : View.GONE);
            if (card) Anim.enter(b.last4Wrap, 0);
        }
    }

    private void styleSwatches() {
        for (View v : swatchViews) {
            int c = (int) v.getTag();
            boolean on = c == draft.color;
            v.setBackgroundResource(on ? R.drawable.bg_swatch_ring : 0);
            ((ViewGroup) v).getChildAt(1).setVisibility(on ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private double parsePrice() {
        try {
            String s = b.price.getText().toString().trim();
            return s.isEmpty() ? 0 : Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void updatePreview(boolean animateColor) {
        String cur = SubscriptionRepository.get().currentProfile().currency;
        int target = draft.color;
        if (animateColor && target != shownColor) {
            ValueAnimator a = ValueAnimator.ofObject(new ArgbEvaluator(), shownColor, target);
            a.setDuration(420);
            a.setInterpolator(Anim.STANDARD);
            a.addUpdateListener(an -> paintPreview((int) an.getAnimatedValue()));
            a.start();
        } else {
            paintPreview(target);
        }
        shownColor = target;
        b.pLogo.bind(draft);
        b.pName.setText(draft.name.isEmpty() ? getString(R.string.name_sub_hint).replace("e.g. ", "") : draft.name);
        b.pPlan.setText(draft.plan.isEmpty() ? Category.of(draft.category).label : draft.plan);
        b.pCycle.setText(draft.cycleLabel());
        b.pPrice.setText(Money.format(draft.price, cur));
        b.pNext.setText(Ui.date(draft.nextRenewal()));
    }

    private void paintPreview(int color) {
        int fg = Ui.onColor(color);
        int soft = Ui.onColorSoft(color);
        b.preview.setBackground(Ui.cardGradient(color, Ui.dp(this, 30)));
        b.pLogoRing.setBackgroundTintList(ColorStateList.valueOf(Ui.isDark(color) ? 0x33FFFFFF : 0xFFFFFFFF));
        b.pName.setTextColor(fg);
        b.pPlan.setTextColor(soft);
        b.pCycle.setTextColor(soft);
        b.pPrice.setTextColor(fg);
        b.pNextLabel.setTextColor(soft);
        b.pNext.setTextColor(fg);
    }

    private void applyPreset(Presets.Service p) {
        draft.preset = p.key;
        draft.color = p.cardColor;
        draft.category = p.category;
        suppressName = true;
        b.name.setText(p.name);
        b.name.setSelection(b.name.getText().length());
        suppressName = false;
        draft.name = p.name;
        if (b.plan.getText().toString().trim().isEmpty()) b.plan.setText(p.plan);
        if (b.price.getText().toString().trim().isEmpty()) b.price.setText(Money.number(p.price).replace(",", ""));
        clearError(b.nameBox, b.nameError);
        styleChips();
        styleSwatches();
        updatePreview(true);
        b.preview.setScaleX(0.96f);
        b.preview.setScaleY(0.96f);
        b.preview.animate().scaleX(1f).scaleY(1f).setDuration(500)
                .setInterpolator(new android.view.animation.OvershootInterpolator(2f)).start();
    }

    private void pickDate() {
        Calendar local = Calendar.getInstance();
        local.setTimeInMillis(draft.startDate);
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH));
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.start_date)
                .setSelection(utc.getTimeInMillis())
                .build();
        picker.addOnPositiveButtonClickListener(sel -> {
            Calendar u = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            u.setTimeInMillis(sel);
            Calendar l = Calendar.getInstance();
            l.clear();
            l.set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH));
            draft.startDate = l.getTimeInMillis();
            b.date.setText(Ui.date(draft.startDate));
            updatePreview(false);
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private void clearError(View box, TextView err) {
        if (err.getVisibility() == View.VISIBLE) {
            err.setVisibility(View.GONE);
            box.setBackgroundResource(R.drawable.bg_field);
        }
    }

    private void error(View box, TextView err, int msg) {
        err.setText(msg);
        err.setVisibility(View.VISIBLE);
        box.setBackgroundResource(R.drawable.bg_field_error);
        Anim.shake(box);
    }

    private void save() {
        draft.name = b.name.getText().toString().trim();
        draft.plan = b.plan.getText().toString().trim();
        draft.price = parsePrice();
        boolean ok = true;
        if (draft.name.isEmpty()) {
            error(b.nameBox, b.nameError, R.string.err_sub_name);
            ok = false;
        }
        if (b.price.getText().toString().trim().isEmpty()) {
            error(b.priceBox, b.priceError, R.string.err_sub_price);
            ok = false;
        }
        if (!ok) {
            b.scroll.smoothScrollTo(0, (int) b.form.getY());
            return;
        }
        if (!"card".equals(draft.payment)) draft.cardLast4 = "";
        Ui.hideKeyboard(b.name);
        b.saveLabel.animate().alpha(0f).setDuration(120).start();
        b.saveProgress.setVisibility(View.VISIBLE);
        b.saveBtn.setEnabled(false);
        SubscriptionRepository repo = SubscriptionRepository.get();
        String done = getString(editing ? R.string.toast_updated : R.string.toast_added, draft.getName());
        String failed = getString(R.string.err_generic);
        android.content.Context app = getApplicationContext();
        (editing ? repo.update(draft) : repo.add(draft))
                .addOnSuccessListener(r -> Ui.toast(app, done))
                .addOnFailureListener(e -> Ui.toast(app, failed));
        b.saveBtn.postDelayed(() -> {
            b.saveProgress.setVisibility(View.GONE);
            ((TextView) b.saveText).setText(R.string.saved);
            b.saveLabel.animate().alpha(1f).setDuration(160).start();
            b.saveBtn.postDelayed(this::close, 350);
        }, 450);
    }

    private boolean closing;

    private void close() {
        if (closing) return;
        closing = true;
        Ui.hideKeyboard(b.name);
        b.root.animate().cancel();
        b.saveBtn.animate().cancel();
        b.saveBtn.animate().translationY(Ui.dp(this, 90)).alpha(0f).setStartDelay(0).setDuration(220)
                .setInterpolator(Anim.STANDARD).start();
        b.root.setPivotX(b.root.getWidth() / 2f);
        b.root.setPivotY(b.root.getHeight() * 0.35f);
        b.root.animate().alpha(0f).scaleX(0.94f).scaleY(0.94f).translationY(Ui.dp(this, 36))
                .setStartDelay(0).setDuration(300).setInterpolator(new android.view.animation.PathInterpolator(0.4f, 0f, 0.2f, 1f))
                .withEndAction(() -> {
                    finish();
                    overridePendingTransition(0, 0);
                }).start();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_sub_q, draft.name))
                .setMessage(R.string.delete_sub_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    String msg = getString(R.string.deleted, draft.getName());
                    SubscriptionRepository.get().delete(draft.getId()).addOnSuccessListener(r -> Ui.toast(getApplicationContext(), msg));
                    close();
                })
                .show();
    }

    private void entrance() {
        long base = getIntent().getStringExtra(EXTRA_TRANSITION) != null ? 220 : 60;
        Anim.enter(b.preview, base);
        if (!editing) {
            Anim.enter(b.presetsTitle, base + 60);
            Anim.enter(b.presets, base + 100);
        }
        Anim.enter(b.form, base + 160);
        b.saveBtn.setTranslationY(Ui.dp(this, 120));
        b.saveBtn.animate().translationY(0).setStartDelay(base + 200).setDuration(650)
                .setInterpolator(new android.view.animation.OvershootInterpolator(1.1f)).start();
    }

    private static TextWatcher watcher(Runnable r) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int c, int d) {
                r.run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
    }

    private class PresetAdapter extends RecyclerView.Adapter<PresetAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemPresetBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Presets.Service p = Presets.ALL.get(position);
            h.b.presetLogo.bindPreset(p);
            h.b.presetName.setText(p.name);
            boolean on = p.key.equals(draft.preset);
            h.b.presetRing.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
            h.b.presetName.setTextColor(ContextCompat.getColor(EditActivity.this, on ? R.color.ink : R.color.ink_2));
            h.b.preset.setOnClickListener(v -> {
                applyPreset(p);
                notifyDataSetChanged();
                Anim.pop(h.b.presetLogo);
            });
            Anim.press(h.b.preset);
        }

        @Override
        public int getItemCount() {
            return Presets.ALL.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final ItemPresetBinding b;

            VH(ItemPresetBinding b) {
                super(b.getRoot());
                this.b = b;
            }
        }
    }
}
