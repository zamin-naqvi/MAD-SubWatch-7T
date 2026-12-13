package com.subwatch.app.ui.main;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.subwatch.app.R;
import com.subwatch.app.data.Category;
import com.subwatch.app.data.Insights;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.databinding.FragmentSubscriptionsBinding;
import com.subwatch.app.ui.OptionSheet;
import com.subwatch.app.ui.adapter.SubscriptionAdapter;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class SubscriptionsFragment extends TabFragment implements SubscriptionAdapter.Listener {

    private FragmentSubscriptionsBinding b;
    private SubscriptionAdapter adapter;
    private int filter = 0;
    private int sort = 0;
    private String query = "";
    private ItemTouchHelper swipe;
    private RecyclerView.ItemDecoration walletDeco;
    private List<Subscription> serverFiltered;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentSubscriptionsBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        chrome(b.root, b.target, b.scroll, b.content, b.topEdge, b.topEdgeBlur, b.topBar, b.modeBtn, b.titlePill);

        adapter = new SubscriptionAdapter(this);
        b.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.list.setAdapter(adapter);
        b.list.setNestedScrollingEnabled(false);
        b.list.setItemAnimator(null);
        walletDeco = new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect out, @NonNull View v, @NonNull RecyclerView p, @NonNull RecyclerView.State s) {
                int pos = p.getChildAdapterPosition(v);
                out.top = pos > 0 ? -Ui.dp(requireContext(), 126) : 0;
            }
        };
        swipe = new ItemTouchHelper(new SwipeToDelete());
        swipe.attachToRecyclerView(b.list);

        b.tabs.setTabs("All", "Active", "Paused");
        b.tabs.setOnTab(i -> {
            filter = i;
            serverFiltered = null;
            adapter.replayEntrance();
            apply();
            runStatusQuery();
        });

        b.search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int c, int d) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                b.clearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                apply();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        b.clearSearch.setOnClickListener(v -> {
            b.search.setText("");
            Ui.hideKeyboard(b.search);
            b.search.clearFocus();
        });

        b.sort.setOnClickListener(v -> {
            String[] names = {getString(R.string.sort_due), getString(R.string.sort_price), getString(R.string.sort_name), getString(R.string.sort_new)};
            new OptionSheet(requireContext(), "Sort by", null, new String[]{"1", "2", "3", "4"}, names, null, sort, i -> {
                sort = i;
                b.sortLabel.setText(names[i]);
                adapter.replayEntrance();
                apply();
            }).show();
        });

        b.modeBtn.setOnClickListener(v -> toggleMode());
        b.addBtn.setOnClickListener(v -> openEditor(null, b.addBtn));
        b.empty.emptyAdd.setOnClickListener(v -> openEditor(null, b.empty.emptyAdd));
        b.empty.emptyDemo.setOnClickListener(v -> {
            b.empty.emptyDemo.setEnabled(false);
            repo().loadDemo().addOnSuccessListener(r -> Ui.toast(getContext(), getString(R.string.toast_demo_loaded)));
        });
        Anim.pressAll(b.modeBtn, b.addBtn, b.sort, b.tip.getRoot(), b.empty.emptyAdd, b.empty.emptyDemo);

        repo().subscriptions().observe(getViewLifecycleOwner(), list -> {
            apply();
            runStatusQuery();
        });
        repo().profile().observe(getViewLifecycleOwner(), p -> apply());
        Anim.enter(b.searchBox, 60);
        Anim.enter(b.tabs, 120);
        if (repo().prefs() != null && repo().prefs().isWalletView()) toggleMode();
    }

    private void runStatusQuery() {
        if (filter == 0) return;
        final int asked = filter;
        repo().queryByStatus(asked == 1).addOnSuccessListener(list -> {
            if (b == null || filter != asked) return;
            serverFiltered = list;
            apply();
        });
    }

    private void toggleMode() {
        boolean toWallet = adapter.getMode() == SubscriptionAdapter.MODE_LIST;
        if (repo().prefs() != null) repo().prefs().setWalletView(toWallet);
        b.modeIcon.animate().rotationBy(180).scaleX(0.5f).scaleY(0.5f).setDuration(160).withEndAction(() -> {
            b.modeIcon.setImageResource(toWallet ? R.drawable.ph_list_bullets : R.drawable.ph_cards);
            b.modeIcon.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(Anim.EMPHASIZED).start();
        }).start();
        if (toWallet) {
            b.list.addItemDecoration(walletDeco);
            swipe.attachToRecyclerView(null);
            adapter.setMode(SubscriptionAdapter.MODE_WALLET);
        } else {
            b.list.removeItemDecoration(walletDeco);
            swipe.attachToRecyclerView(b.list);
            adapter.setMode(SubscriptionAdapter.MODE_LIST);
        }
    }

    private void apply() {
        if (b == null) return;
        List<Subscription> all = repo().subscriptions().getValue();
        if (all == null) return;
        int active = Insights.active(all).size();
        int paused = all.size() - active;
        b.tabs.setLabel(0, "All " + all.size());
        b.tabs.setLabel(1, "Active " + active);
        b.tabs.setLabel(2, "Paused " + paused);

        List<Subscription> out = new ArrayList<>();
        List<Subscription> source = filter != 0 && serverFiltered != null ? serverFiltered : all;
        for (Subscription s : source) {
            if (filter == 1 && !s.active) continue;
            if (filter == 2 && s.active) continue;
            if (!query.isEmpty()) {
                String hay = (s.name + " " + s.plan + " " + Category.of(s.category).label + " " + s.paymentLabel()).toLowerCase(Locale.ROOT);
                if (!hay.contains(query)) continue;
            }
            out.add(s);
        }
        switch (sort) {
            case 0:
                Collections.sort(out, (x, y) -> {
                    if (x.active != y.active) return x.active ? -1 : 1;
                    return Long.compare(x.nextRenewal(), y.nextRenewal());
                });
                break;
            case 1:
                Collections.sort(out, (x, y) -> Double.compare(y.monthlyCost(), x.monthlyCost()));
                break;
            case 2:
                Collections.sort(out, (x, y) -> x.name.compareToIgnoreCase(y.name));
                break;
            default:
                Collections.sort(out, (x, y) -> Long.compare(y.createdAt, x.createdAt));
        }
        adapter.submit(out, currency());
        b.countLabel.setText(out.size() + (out.size() == 1 ? " subscription" : " subscriptions"));
        boolean emptyAll = all.isEmpty();
        b.empty.getRoot().setVisibility(emptyAll ? View.VISIBLE : View.GONE);
        if (emptyAll) b.empty.emptyDemo.setEnabled(true);
        b.noResults.setVisibility(!emptyAll && out.isEmpty() ? View.VISIBLE : View.GONE);
        b.tip.getRoot().setVisibility(emptyAll ? View.GONE : View.VISIBLE);
        List<Subscription> pausedList = Insights.paused(all);
        b.tip.tipText.setText(pausedList.isEmpty() ? Insights.tip(all, currency()) : getString(R.string.tip_paused) + " " + Insights.tip(all, currency()));
        b.tip.getRoot().setOnClickListener(v -> {
            b.tabs.select(pausedList.isEmpty() ? 1 : 2, true, true);
        });
    }

    @Override
    public void onOpen(Subscription s, View shared) {
        openDetail(s, shared);
    }

    @Override
    public void onToggle(Subscription s, boolean active) {
        repo().setActive(s.getId(), active)
                .addOnSuccessListener(r -> Ui.toast(getContext(), getString(active ? R.string.resumed_msg : R.string.paused_msg, s.getName())))
                .addOnFailureListener(e -> Ui.toast(getContext(), getString(R.string.err_generic)));
    }

    @Override
    public void onShown() {
        if (b == null) return;
        adapter.replayEntrance();
        Anim.enter(b.searchBox, 40);
        Anim.enter(b.tabs, 100);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }

    private class SwipeToDelete extends ItemTouchHelper.SimpleCallback {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Drawable icon;

        SwipeToDelete() {
            super(0, ItemTouchHelper.LEFT);
            paint.setColor(ContextCompat.getColor(requireContext(), R.color.danger));
            icon = ContextCompat.getDrawable(requireContext(), R.drawable.ph_trash);
            if (icon != null) icon.setTint(0xFFFFFFFF);
        }

        @Override
        public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder t) {
            return false;
        }

        @Override
        public int getSwipeDirs(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
            return adapter.getMode() == SubscriptionAdapter.MODE_LIST ? ItemTouchHelper.LEFT : 0;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
            int pos = vh.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            Subscription s = adapter.get(pos).copy();
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                    .setTitle(getString(R.string.delete_sub_q, s.getName()))
                    .setMessage(R.string.delete_sub_body)
                    .setNegativeButton(R.string.cancel, (d, w) -> adapter.notifyItemChanged(pos))
                    .setOnCancelListener(d -> adapter.notifyItemChanged(pos))
                    .setPositiveButton(R.string.delete, (d, w) -> repo().delete(s.getId())
                            .addOnSuccessListener(r -> Ui.toast(getContext(), getString(R.string.deleted, s.getName())))
                            .addOnFailureListener(e -> {
                                adapter.notifyItemChanged(pos);
                                Ui.toast(getContext(), getString(R.string.err_generic));
                            }))
                    .show();
        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                float dX, float dY, int state, boolean active) {
            View v = vh.itemView;
            float r = Ui.dp(requireContext(), 22);
            float bottom = v.getBottom() - Ui.dp(requireContext(), 10);
            rect.set(v.getRight() + dX - r * 2, v.getTop(), v.getRight(), bottom);
            if (dX < 0) {
                paint.setAlpha((int) Math.min(255, Math.abs(dX) / v.getWidth() * 255 * 3));
                c.drawRoundRect(rect, r, r, paint);
                if (icon != null) {
                    int s = Ui.dp(requireContext(), 24);
                    int cx = (int) (v.getRight() - Ui.dp(requireContext(), 36));
                    int cy = (int) ((v.getTop() + bottom) / 2);
                    icon.setBounds(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2);
                    icon.setAlpha(Math.min(255, (int) (Math.abs(dX) / Ui.dp(requireContext(), 80) * 255)));
                    icon.draw(c);
                }
            }
            super.onChildDraw(c, rv, vh, dX, dY, state, active);
        }
    }
}
