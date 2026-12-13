package com.subwatch.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.subwatch.app.data.Money;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.databinding.ItemUpcomingBinding;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class UpcomingAdapter extends RecyclerView.Adapter<UpcomingAdapter.VH> {

    public interface OnClick {
        void onClick(Subscription s, View card);
    }

    private final List<Subscription> items = new ArrayList<>();
    private String currency = "PKR";
    private final OnClick onClick;
    private boolean animateIn = true;

    public UpcomingAdapter(OnClick onClick) {
        this.onClick = onClick;
    }

    public void submit(List<Subscription> list, String currency, boolean animate) {
        items.clear();
        items.addAll(list);
        this.currency = currency;
        this.animateIn = animate;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemUpcomingBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Subscription s = items.get(position);
        h.b.logo.bind(s);
        h.b.name.setText(s.name);
        h.b.badge.setText(s.plan.isEmpty() ? s.cycleLabel() : s.plan);
        h.b.due.setText("Due " + Ui.shortDate(s.nextRenewal()));
        h.b.price.setText(Money.compact(s.price, currency));
        int d = s.daysUntilRenewal();
        h.b.days.setText(d <= 0 ? "Today" : d == 1 ? "1 day" : d + " days");
        h.b.card.setTransitionName("hero_" + s.id);
        h.b.card.setOnClickListener(v -> onClick.onClick(s, h.b.card));
        Anim.press(h.b.card);
        if (animateIn) {
            View v = h.itemView;
            v.setAlpha(0f);
            v.setTranslationX(Ui.dp(v.getContext(), 60));
            v.animate().alpha(1f).translationX(0).setStartDelay(120 + position * 80L).setDuration(600)
                    .setInterpolator(Anim.EMPHASIZED).start();
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemUpcomingBinding b;

        VH(ItemUpcomingBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
