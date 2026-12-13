package com.subwatch.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.subwatch.app.R;
import com.subwatch.app.data.Insights;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.databinding.ItemSubRowBinding;
import com.subwatch.app.databinding.SheetListBinding;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.util.List;

public class NotificationsSheet {

    public interface OnOpen {
        void open(Subscription s, View shared);
    }

    private final BottomSheetDialog dialog;

    public NotificationsSheet(Context c, List<Subscription> all, String currency, OnOpen onOpen) {
        dialog = new BottomSheetDialog(c);
        SheetListBinding b = SheetListBinding.inflate(LayoutInflater.from(c));
        dialog.setContentView(b.getRoot());
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);
        List<Subscription> soon = Insights.upcoming(all, 7);
        if (soon.isEmpty()) {
            b.sheetTitle.setText(R.string.all_caught_up);
            b.sheetSub.setText(R.string.all_caught_up_sub);
            b.sheetEmpty.setVisibility(View.VISIBLE);
            Anim.pop(b.sheetEmpty.getChildAt(0));
        } else {
            b.sheetTitle.setText(R.string.renewing_soon);
            double sum = 0;
            for (Subscription s : soon) sum += s.price;
            b.sheetSub.setText(soon.size() + (soon.size() == 1 ? " plan renews" : " plans renew")
                    + " this week, " + Money.format(sum, currency) + " in total.");
            for (Subscription s : soon) {
                ItemSubRowBinding row = ItemSubRowBinding.inflate(LayoutInflater.from(c), b.sheetList, false);
                SubBinder.row(row, s, currency);
                row.meta.setText(Ui.dueText(s.daysUntilRenewal()) + "  |  " + Ui.date(s.nextRenewal()));
                row.row.setOnClickListener(v -> {
                    dialog.dismiss();
                    onOpen.open(s, null);
                });
                b.sheetList.addView(row.getRoot());
            }
            Anim.stagger(b.sheetList, 80, 60);
        }
        Ui.onInsets(b.getRoot(), bars -> b.getRoot().setPadding(0, b.getRoot().getPaddingTop(), 0, bars.bottom + Ui.dp(c, 16)));
    }

    public void show() {
        dialog.show();
    }
}
