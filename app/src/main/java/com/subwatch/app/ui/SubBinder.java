package com.subwatch.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.subwatch.app.R;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.databinding.ItemSubRowBinding;
import com.subwatch.app.util.Ui;

public class SubBinder {

    public static void status(TextView chip, Subscription s) {
        Context c = chip.getContext();
        int days = s.daysUntilRenewal();
        int bg;
        int fg;
        String text;
        if (!s.active) {
            bg = R.color.paused_bg;
            fg = R.color.paused;
            text = c.getString(R.string.paused);
        } else if (days <= 3) {
            bg = R.color.warning_bg;
            fg = R.color.warning;
            text = days <= 0 ? "Due today" : "Due soon";
        } else {
            bg = R.color.success_bg;
            fg = R.color.success;
            text = c.getString(R.string.active);
        }
        chip.setText(text);
        chip.setTextColor(ContextCompat.getColor(c, fg));
        chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, bg)));
    }

    public static String meta(Subscription s) {
        if (!s.active) return s.paymentLabel() + "  |  Paused";
        return s.paymentLabel() + "  |  Renews " + Ui.shortDate(s.nextRenewal());
    }

    public static void row(ItemSubRowBinding b, Subscription s, String currency) {
        b.logo.bind(s);
        b.name.setText(s.name);
        status(b.status, s);
        b.meta.setText(meta(s));
        b.price.setText(Money.format(s.price, currency));
        b.price.setAlpha(s.active ? 1f : 0.5f);
    }
}
