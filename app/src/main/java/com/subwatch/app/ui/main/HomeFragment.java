package com.subwatch.app.ui.main;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;

import com.google.android.material.snackbar.Snackbar;
import com.subwatch.app.R;
import com.subwatch.app.data.Insights;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.Presets;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.data.UserProfile;
import com.subwatch.app.databinding.FragmentHomeBinding;
import com.subwatch.app.databinding.ItemStatChipBinding;
import com.subwatch.app.databinding.ItemSubRowBinding;
import com.subwatch.app.ui.NotificationsSheet;
import com.subwatch.app.ui.SubBinder;
import com.subwatch.app.ui.adapter.UpcomingAdapter;
import com.subwatch.app.ui.view.LogoView;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.UnderlineSpan;
import com.subwatch.app.util.Ui;

import java.util.List;

public class HomeFragment extends TabFragment {

    private FragmentHomeBinding b;
    private UpcomingAdapter upcoming;
    private double shownTotal = 0;
    private boolean floating;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentHomeBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        chrome(b.root, b.target, b.scroll, b.content, b.topEdge, b.topEdgeBlur, b.topBar, b.greetPill, b.bell);
        setHeadline();

        upcoming = new UpcomingAdapter(this::openDetail);
        b.upcoming.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        b.upcoming.setAdapter(upcoming);
        b.upcoming.setNestedScrollingEnabled(false);
        new LinearSnapHelper().attachToRecyclerView(b.upcoming);

        b.viewDetails.setOnClickListener(v -> main().selectTab(2));
        b.totalCard.setOnClickListener(v -> main().selectTab(2));
        b.clusterCard.setOnClickListener(v -> main().selectTab(1));
        b.clusterAdd.setOnClickListener(v -> openEditor(null, b.clusterAdd, ContextCompat.getColor(requireContext(), R.color.surface_dim)));
        b.viewAllUpcoming.setOnClickListener(v -> main().selectTab(1));
        b.seeAll.setOnClickListener(v -> main().selectTab(1));
        b.bell.setOnClickListener(v -> new NotificationsSheet(requireContext(), subs(), currency(), this::openDetail).show());
        b.greetPill.setOnClickListener(v -> main().selectTab(3));
        b.empty.emptyAdd.setOnClickListener(v -> openEditor(null, b.empty.emptyAdd));
        b.empty.emptyDemo.setOnClickListener(v -> {
            b.empty.emptyDemo.setEnabled(false);
            repo().loadDemo()
                    .addOnSuccessListener(r -> Ui.toast(getContext(), getString(R.string.toast_demo_loaded)))
                    .addOnFailureListener(e -> {
                        if (b != null) b.empty.emptyDemo.setEnabled(true);
                        Ui.toast(getContext(), e.getMessage() == null ? getString(R.string.err_generic) : e.getMessage());
                    });
        });
        b.bars.setOnSelect(i -> {
            String[] labels = Insights.monthLabels(12);
            b.selectedMonth.setText(labels[i]);
        });
        Anim.pressAll(b.totalCard, b.clusterCard, b.viewDetails, b.bell, b.greetPill, b.clusterAdd,
                b.empty.emptyAdd, b.empty.emptyDemo, b.tip.getRoot());

        repo().subscriptions().observe(getViewLifecycleOwner(), list -> render(true));
        repo().profile().observe(getViewLifecycleOwner(), p -> {
            renderProfile(p);
            render(false);
        });
        entrance();
    }

    private void setHeadline() {
        Typeface light = ResourcesCompat.getFont(requireContext(), R.font.urbanist_400);
        Typeface bold = ResourcesCompat.getFont(requireContext(), R.font.urbanist_700);
        SpannableStringBuilder s = new SpannableStringBuilder("Manage\nyour ");
        int start = s.length();
        s.append("subscriptions");
        s.setSpan(new UnderlineSpan(bold, Ui.dp(requireContext(), 2.5f), ContextCompat.getColor(requireContext(), R.color.ink)),
                start, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.headline.setTypeface(light);
        b.headline.setText(s);
    }

    private void renderProfile(UserProfile p) {
        b.greeting.setText("Hi, " + p.firstName());
        b.avatar.setText(p.initials());
        if (!p.getName().equals(b.avatarImg.getTag())) {
            b.avatarImg.setTag(p.getName());
            Ui.loadAvatar(b.avatarImg, p.getName(), "D9CCFF");
        }
    }

    private void render(boolean dataChanged) {
        if (b == null) return;
        List<Subscription> all = repo().subscriptions().getValue();
        if (all == null) return;
        String cur = currency();
        boolean empty = all.isEmpty();
        b.dataSection.setVisibility(empty ? View.GONE : View.VISIBLE);
        b.chipsScroll.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty && b.empty.getRoot().getVisibility() != View.VISIBLE) {
            b.empty.getRoot().setVisibility(View.VISIBLE);
            b.empty.emptyDemo.setEnabled(true);
            animateEmpty();
        } else if (!empty) {
            b.empty.getRoot().setVisibility(View.GONE);
        }

        double total = Insights.monthlyTotal(all);
        Anim.countUp(b.total, shownTotal, total, cur, true);
        shownTotal = total;
        List<Subscription> active = Insights.active(all);
        Anim.countInt(b.activeCount, active.size(), "");
        bindCluster(all);
        b.bellDot.setVisibility(Insights.upcoming(all, 3).isEmpty() ? View.GONE : View.VISIBLE);

        b.chips.removeAllViews();
        int dueSoon = Insights.upcoming(all, 7).size();
        addChip(R.drawable.ph_check_circle, "Active", active.size() + " plans");
        addChip(R.drawable.ph_piggy_bank, "Yearly", Money.compact(total * 12, cur));
        addChip(R.drawable.ph_calendar_check, "Due soon", dueSoon + (dueSoon == 1 ? " plan" : " plans"));
        addChip(R.drawable.ph_pause, "Paused", Insights.paused(all).size() + "");

        List<Subscription> next = Insights.byRenewal(all);
        List<Subscription> within = Insights.upcoming(all, 30);
        upcoming.submit(within.isEmpty() ? next.subList(0, Math.min(5, next.size())) : within, cur, dataChanged);
        b.noUpcoming.setVisibility(next.isEmpty() ? View.VISIBLE : View.GONE);

        b.savings.setText(Money.format(Insights.pausedMonthly(all), cur));
        UserProfile p = profile();
        if (p.budget > 0) {
            b.secondStat.setText(Math.round(total / p.budget * 100) + "%");
            b.secondStatLabel.setText(R.string.of_budget);
        } else {
            b.secondStat.setText(Money.compact(total * 12, cur));
            b.secondStatLabel.setText(R.string.yearly);
        }
        String[] labels = Insights.monthLabels(12);
        b.selectedMonth.setText(labels[11]);
        b.bars.setData(Insights.monthlyCharges(all, 12), labels, cur, dataChanged || animateNext);

        b.activeList.removeAllViews();
        int n = 0;
        for (Subscription s : all) {
            if (n >= 5) break;
            ItemSubRowBinding row = ItemSubRowBinding.inflate(getLayoutInflater(), b.activeList, false);
            SubBinder.row(row, s, cur);
            row.row.setTransitionName("hero_" + s.id);
            row.row.setOnClickListener(v -> openDetail(s, row.row));
            b.activeList.addView(row.getRoot());
            n++;
        }

        b.tip.tipText.setText(Insights.tip(all, cur));
        b.tip.getRoot().setOnClickListener(v -> {
            Subscription target = Insights.paused(all).isEmpty() ? Insights.mostExpensive(all) : Insights.paused(all).get(0);
            if (target != null) openDetail(target, null);
        });
        animateNext = false;
    }

    private void addChip(int icon, String label, String value) {
        ItemStatChipBinding c = ItemStatChipBinding.inflate(getLayoutInflater(), b.chips, false);
        c.chipIcon.setImageResource(icon);
        c.chipLabel.setText(label);
        c.chipValue.setText(value);
        b.chips.addView(c.getRoot());
    }

    private void bindCluster(List<Subscription> all) {
        LogoView[] bubbles = {b.b1, b.b2, b.b3, b.b4};
        String[] fallback = {"figma", "netflix", "spotify", "notion"};
        for (int i = 0; i < bubbles.length; i++) {
            if (i < all.size()) bubbles[i].bind(all.get(i));
            else {
                Presets.Service p = Presets.find(fallback[i]);
                if (p != null) bubbles[i].bindPreset(p);
            }
            bubbles[i].setAlpha(i < all.size() || all.isEmpty() ? 1f : 0.35f);
        }
        if (!floating) {
            floating = true;
            for (int i = 0; i < bubbles.length; i++) Anim.float_(bubbles[i], 3.5f, 1700 + i * 260L, i * 180L);
        }
    }

    private void animateEmpty() {
        View[] art = {b.empty.art1, b.empty.art2, b.empty.art3};
        float[] rot = {-12f, 8f, -2f};
        for (int i = 0; i < art.length; i++) {
            View v = art[i];
            v.setRotation(0);
            v.setTranslationY(Ui.dp(requireContext(), 40));
            v.setAlpha(0f);
            v.animate().rotation(rot[i]).translationY(0).alpha(1f).setStartDelay(150 + i * 120L).setDuration(700)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.3f)).start();
        }
        Presets.Service p = Presets.find("netflix");
        if (p != null) b.empty.artLogo.bindPreset(p);
        Anim.pop(b.empty.artLogo);
    }

    private void entrance() {
        Anim.enter(b.headline, 60);
        Anim.enter(b.totalCard, 140);
        Anim.enter(b.clusterCard, 220);
        Anim.enter(b.chipsScroll, 300);
        Anim.enter(b.dataSection, 380);
        b.topBar.setAlpha(0f);
        b.topBar.setTranslationY(-Ui.dp(requireContext(), 12));
        b.topBar.animate().alpha(1f).translationY(0).setDuration(500).setInterpolator(Anim.EMPHASIZED).start();
    }

    @Override
    public void onShown() {
        if (b == null) return;
        animateNext = true;
        entrance();
        render(true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
        floating = false;
    }
}
