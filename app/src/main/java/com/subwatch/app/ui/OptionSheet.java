package com.subwatch.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.subwatch.app.R;
import com.subwatch.app.databinding.ItemOptionBinding;
import com.subwatch.app.databinding.SheetListBinding;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class OptionSheet {

    public interface OnPick {
        void onPick(int index);
    }

    private final BottomSheetDialog dialog;

    public OptionSheet(Context c, String title, String sub, String[] badges, String[] titles, String[] subs,
                       int selected, OnPick onPick) {
        this(c, title, sub, badges, null, -1, titles, subs, selected, onPick);
    }

    public OptionSheet(Context c, String title, String sub, String[] badges, int[] icons, int dangerIndex,
                       String[] titles, String[] subs, int selected, OnPick onPick) {
        dialog = new BottomSheetDialog(c);
        SheetListBinding b = SheetListBinding.inflate(LayoutInflater.from(c));
        dialog.setContentView(b.getRoot());
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);
        b.sheetTitle.setText(title);
        if (sub == null) b.sheetSub.setVisibility(View.GONE);
        else b.sheetSub.setText(sub);
        int danger = ContextCompat.getColor(c, R.color.danger);
        for (int i = 0; i < titles.length; i++) {
            ItemOptionBinding o = ItemOptionBinding.inflate(LayoutInflater.from(c), b.sheetList, false);
            if (icons != null) {
                o.optionBadge.setText("");
                Drawable d = ContextCompat.getDrawable(c, icons[i]);
                if (d != null) {
                    d = d.mutate();
                    int s = Ui.dp(c, 20);
                    d.setBounds(0, 0, s, s);
                    d.setTint(i == dangerIndex ? danger : ContextCompat.getColor(c, R.color.ink));
                    o.optionBadge.setCompoundDrawablesRelative(null, d, null, null);
                    o.optionBadge.setPadding(0, Ui.dp(c, 11), 0, 0);
                }
                if (i == dangerIndex) {
                    o.optionBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, R.color.danger_bg)));
                    o.optionTitle.setTextColor(danger);
                }
            } else {
                o.optionBadge.setText(badges == null ? String.valueOf(i + 1) : badges[i]);
            }
            o.optionTitle.setText(titles[i]);
            if (subs == null || subs[i] == null) o.optionSub.setVisibility(View.GONE);
            else o.optionSub.setText(subs[i]);
            o.optionCheck.setVisibility(i == selected ? View.VISIBLE : View.INVISIBLE);
            final int idx = i;
            o.option.setOnClickListener(v -> {
                if (selected >= 0) {
                    o.optionCheck.setVisibility(View.VISIBLE);
                    Anim.pop(o.optionCheck);
                }
                v.postDelayed(() -> {
                    dialog.dismiss();
                    onPick.onPick(idx);
                }, selected >= 0 ? 220 : 60);
            });
            b.sheetList.addView(o.getRoot());
        }
        Anim.stagger(b.sheetList, 60, 40);
        Ui.onInsets(b.getRoot(), bars -> b.getRoot().setPadding(0, b.getRoot().getPaddingTop(), 0, bars.bottom + Ui.dp(c, 16)));
    }

    public void show() {
        dialog.show();
    }
}
