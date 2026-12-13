package com.subwatch.app.ui.main;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.subwatch.app.R;
import com.subwatch.app.data.Insights;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.databinding.FragmentAnalyticsBinding;
import com.subwatch.app.databinding.ItemCategoryBinding;
import com.subwatch.app.databinding.ItemLegendBinding;
import com.subwatch.app.util.Anim;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AnalyticsFragment extends TabFragment {

    private static final int[] PALETTE = {0xFFFFD25E, 0xFF34C9A6, 0xFF8E7CF8, 0xFFFF7A9A, 0xFF6FA8FF};

    private FragmentAnalyticsBinding b;
    private int months = 6;
    private boolean yearlyScope = false;
    private float[] series = new float[0];

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentAnalyticsBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        chrome(b.root, b.target, b.scroll, b.content, b.topEdge, b.topEdgeBlur, b.topBar, b.backBtn, b.titlePill);
        b.backBtn.setOnClickListener(v -> main().selectTab(0));
        b.period.setTabs(getString(R.string.six_months), getString(R.string.twelve_months));
        b.period.setOnTab(i -> {
            months = i == 0 ? 6 : 12;
            render(true);
        });
        b.line.setOnSelect(this::showMonth);
        b.scopeChip.setOnClickListener(v -> {
            yearlyScope = !yearlyScope;
            b.scopeLabel.setText(yearlyScope ? R.string.yearly : R.string.monthly);
            render(true);
        });
        Anim.pressAll(b.backBtn, b.scopeChip, b.tip.getRoot());
        repo().subscriptions().observe(getViewLifecycleOwner(), l -> render(true));
        repo().profile().observe(getViewLifecycleOwner(), p -> render(false));
        entrance();
    }

    private void entrance() {
        Anim.enter(b.period, 40);
        Anim.enter(b.insightCard, 100);
        Anim.enter(b.statsRow, 180);
        Anim.enter(b.donutCard, 260);
    }

    private void showMonth(int i) {
        if (b == null || i < 0 || i >= series.length) return;
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(Insights.monthStart(i - series.length + 1));
        String month = c.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.ENGLISH);
        b.insightAmount.setText(Money.format(series[i], currency()));
        b.insightSub.setText(getString(R.string.charged) + " in " + month + " " + c.get(Calendar.YEAR));
    }

    private void render(boolean animate) {
        if (b == null) return;
        List<Subscription> all = repo().subscriptions().getValue();
        if (all == null) return;
        String cur = currency();
        series = Insights.monthlyCharges(all, months);
        b.line.setData(series, Insights.monthLabels(months), animate);
        int last = series.length - 1;
        Anim.countUp(b.insightAmount, 0, series[last], cur, false);
        showMonthSub(last);

        double monthly = Insights.monthlyTotal(all);
        b.yearly.setText(Money.format(monthly * 12, cur));
        int activeCount = Insights.active(all).size();
        b.average.setText(Money.format(activeCount == 0 ? 0 : monthly / activeCount, cur));

        List<Insights.Slice> slices = Insights.categories(all);
        int n = Math.min(slices.size(), 4);
        float[] shares;
        int[] colors;
        if (slices.size() > 4) {
            shares = new float[5];
            colors = new int[5];
            float rest = 1f;
            for (int i = 0; i < 4; i++) {
                shares[i] = slices.get(i).share;
                colors[i] = PALETTE[i];
                rest -= shares[i];
            }
            shares[4] = Math.max(0, rest);
            colors[4] = PALETTE[4];
        } else {
            shares = new float[n];
            colors = new int[n];
            for (int i = 0; i < n; i++) {
                shares[i] = slices.get(i).share;
                colors[i] = PALETTE[i];
            }
        }
        double scopeTotal = yearlyScope ? monthly * 12 : monthly;
        b.donut.setData(shares, colors, Money.compact(scopeTotal, cur), getString(R.string.total), animate);

        b.legend.removeAllViews();
        for (int i = 0; i < shares.length && i < 4; i++) {
            ItemLegendBinding l = ItemLegendBinding.inflate(getLayoutInflater(), b.legend, false);
            l.legendBar.setBackgroundTintList(ColorStateList.valueOf(colors[i]));
            l.legendPct.setText(Math.round(shares[i] * 100) + "%");
            l.legendName.setText(i < slices.size() && !(slices.size() > 4 && i == 4) ? slices.get(i).category.label : "Other");
            b.legend.addView(l.getRoot());
        }
        if (animate) Anim.stagger(b.legend, 300, 80);

        b.categories.removeAllViews();
        int idx = 0;
        for (Insights.Slice s : slices) {
            ItemCategoryBinding c = ItemCategoryBinding.inflate(getLayoutInflater(), b.categories, false);
            c.catIcon.setImageResource(s.category.icon);
            c.catIcon.setImageTintList(ColorStateList.valueOf(darken(s.category.color)));
            c.catIcon.setBackgroundTintList(ColorStateList.valueOf(s.category.tint));
            c.catName.setText(s.category.label);
            c.catAmount.setText(Money.format(yearlyScope ? s.amount * 12 : s.amount, cur));
            c.catRing.setValue(s.share, s.category.color, animate ? 200 + idx * 90L : 0);
            b.categories.addView(c.getRoot());
            idx++;
        }
        if (animate) Anim.stagger(b.categories, 200, 70);
        b.tip.tipText.setText(Insights.tip(all, cur));
        b.tip.getRoot().setOnClickListener(v -> main().selectTab(1));
    }

    private void showMonthSub(int i) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(Insights.monthStart(i - series.length + 1));
        b.insightSub.setText(getString(R.string.charged) + " in " + c.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.ENGLISH)
                + " " + c.get(Calendar.YEAR));
    }

    private static int darken(int color) {
        return androidx.core.graphics.ColorUtils.blendARGB(color, 0xFF000000, 0.18f);
    }

    @Override
    public void onShown() {
        if (b == null) return;
        entrance();
        render(true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
