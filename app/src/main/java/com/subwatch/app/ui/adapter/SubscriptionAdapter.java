package com.subwatch.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.subwatch.app.data.Money;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.databinding.ItemSubscriptionBinding;
import com.subwatch.app.databinding.ItemWalletBinding;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onOpen(Subscription s, View shared);

        void onToggle(Subscription s, boolean active);
    }

    public static final int MODE_LIST = 0;
    public static final int MODE_WALLET = 1;

    private final List<Subscription> items = new ArrayList<>();
    private final Listener listener;
    private String currency = "PKR";
    private int mode = MODE_LIST;
    private int animateFrom = -1;

    public SubscriptionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setMode(int mode) {
        this.mode = mode;
        animateFrom = 0;
        notifyDataSetChanged();
    }

    public int getMode() {
        return mode;
    }

    public void replayEntrance() {
        animateFrom = 0;
        notifyDataSetChanged();
    }

    public Subscription get(int i) {
        return items.get(i);
    }

    public void submit(List<Subscription> list, String currency) {
        this.currency = currency;
        List<Subscription> old = new ArrayList<>(items);
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return old.size();
            }

            @Override
            public int getNewListSize() {
                return list.size();
            }

            @Override
            public boolean areItemsTheSame(int o, int n) {
                return old.get(o).id.equals(list.get(n).id);
            }

            @Override
            public boolean areContentsTheSame(int o, int n) {
                Subscription a = old.get(o), b = list.get(n);
                return a.updatedAt == b.updatedAt && a.active == b.active && a.price == b.price
                        && a.name.equals(b.name) && a.color == b.color;
            }
        });
        items.clear();
        items.addAll(list);
        diff.dispatchUpdatesTo(this);
    }

    @Override
    public int getItemViewType(int position) {
        return mode;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == MODE_WALLET) return new WalletVH(ItemWalletBinding.inflate(inf, parent, false));
        return new ListVH(ItemSubscriptionBinding.inflate(inf, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Subscription s = items.get(position);
        if (holder instanceof ListVH) bindList((ListVH) holder, s);
        else bindWallet((WalletVH) holder, s);
        if (animateFrom >= 0 && position >= animateFrom) {
            View v = holder.itemView;
            long delay = 60L + Math.min(position, 10) * 55L;
            if (mode == MODE_WALLET) {
                v.setAlpha(0f);
                v.setTranslationY(Ui.dp(v.getContext(), 140 + position * 30));
                v.setRotation(position % 2 == 0 ? 3f : -3f);
                v.animate().alpha(1f).translationY(0).rotation(0).setStartDelay(delay).setDuration(700)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(0.9f)).start();
            } else {
                v.setAlpha(0f);
                v.setTranslationY(Ui.dp(v.getContext(), 24));
                v.animate().alpha(1f).translationY(0).setStartDelay(delay).setDuration(520)
                        .setInterpolator(Anim.EMPHASIZED).start();
            }
            if (position >= items.size() - 1) animateFrom = -1;
        }
    }

    private void bindList(ListVH h, Subscription s) {
        h.b.logo.bind(s);
        h.b.name.setText(s.displayName());
        String meta = s.active
                ? "Renews " + Ui.shortDate(s.nextRenewal()) + " \u2022 " + Money.format(s.price, currency) + s.cycleShort()
                : "Paused \u2022 " + Money.format(s.price, currency) + s.cycleShort();
        h.b.meta.setText(meta);
        h.b.toggle.setOnCheckedChangeListener(null);
        h.b.toggle.setChecked(s.active);
        h.b.toggle.setOnCheckedChangeListener((btn, checked) -> listener.onToggle(s, checked));
        h.b.card.setAlpha(s.active ? 1f : 0.78f);
        h.b.card.setTransitionName("hero_" + s.id);
        h.b.card.setOnClickListener(v -> listener.onOpen(s, h.b.card));
        Anim.press(h.b.card);
    }

    private void bindWallet(WalletVH h, Subscription s) {
        int fg = Ui.onColor(s.color);
        int soft = Ui.onColorSoft(s.color);
        h.b.card.setBackground(Ui.cardGradient(s.color, Ui.dp(h.itemView.getContext(), 30)));
        h.b.logo.bind(s);
        h.b.name.setText(s.name);
        h.b.name.setTextColor(fg);
        h.b.plan.setText(s.plan.isEmpty() ? s.cycleLabel() : s.plan + (s.active ? "" : "  \u2022  Paused"));
        h.b.plan.setTextColor(soft);
        h.b.cycle.setText(s.cycleLabel());
        h.b.cycle.setTextColor(soft);
        h.b.price.setText(Money.format(s.price, currency));
        h.b.price.setTextColor(fg);
        h.b.nextLabel.setTextColor(soft);
        h.b.next.setText(s.active ? Ui.date(s.nextRenewal()) : "Paused");
        h.b.next.setTextColor(fg);
        h.b.arrow.setImageTintList(android.content.res.ColorStateList.valueOf(fg));
        h.b.arrow.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Ui.isDark(s.color) ? 0x33FFFFFF : 0x1A000000));
        h.b.card.setTransitionName("hero_" + s.id);
        h.b.card.setOnClickListener(v -> listener.onOpen(s, h.b.card));
        Anim.press(h.b.card);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ListVH extends RecyclerView.ViewHolder {
        final ItemSubscriptionBinding b;

        ListVH(ItemSubscriptionBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    public static class WalletVH extends RecyclerView.ViewHolder {
        final ItemWalletBinding b;

        WalletVH(ItemWalletBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
