package com.subwatch.app.data;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Insights {

    public static class Slice {
        public final Category category;
        public final double amount;
        public final float share;

        Slice(Category category, double amount, float share) {
            this.category = category;
            this.amount = amount;
            this.share = share;
        }
    }

    public static List<Subscription> active(List<Subscription> all) {
        List<Subscription> out = new ArrayList<>();
        for (Subscription s : all) if (s.active) out.add(s);
        return out;
    }

    public static List<Subscription> paused(List<Subscription> all) {
        List<Subscription> out = new ArrayList<>();
        for (Subscription s : all) if (!s.active) out.add(s);
        return out;
    }

    public static double monthlyTotal(List<Subscription> all) {
        double t = 0;
        for (Subscription s : all) if (s.active) t += s.monthlyCost();
        return t;
    }

    public static double pausedMonthly(List<Subscription> all) {
        double t = 0;
        for (Subscription s : all) if (!s.active) t += s.monthlyCost();
        return t;
    }

    public static List<Subscription> upcoming(List<Subscription> all, int withinDays) {
        List<Subscription> out = new ArrayList<>();
        for (Subscription s : all) {
            if (s.active && s.daysUntilRenewal() <= withinDays) out.add(s);
        }
        Collections.sort(out, (a, b) -> Long.compare(a.nextRenewal(), b.nextRenewal()));
        return out;
    }

    public static List<Subscription> byRenewal(List<Subscription> all) {
        List<Subscription> out = new ArrayList<>(active(all));
        Collections.sort(out, (a, b) -> Long.compare(a.nextRenewal(), b.nextRenewal()));
        return out;
    }

    public static long monthStart(int offsetFromNow) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.MONTH, offsetFromNow);
        return c.getTimeInMillis();
    }

    public static float[] monthlyCharges(List<Subscription> all, int months) {
        float[] out = new float[months];
        for (int i = 0; i < months; i++) {
            long from = monthStart(i - months + 1);
            long to = monthStart(i - months + 2);
            double sum = 0;
            for (Subscription s : all) {
                if (!s.active) continue;
                sum += s.chargesBetween(from, to).size() * s.price;
            }
            out[i] = (float) sum;
        }
        return out;
    }

    public static String[] monthLabels(int months) {
        String[] out = new String[months];
        Calendar c = Calendar.getInstance();
        for (int i = 0; i < months; i++) {
            c.setTimeInMillis(monthStart(i - months + 1));
            out[i] = c.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.ENGLISH);
        }
        return out;
    }

    public static List<Slice> categories(List<Subscription> all) {
        Map<String, Double> map = new LinkedHashMap<>();
        double total = 0;
        for (Subscription s : all) {
            if (!s.active) continue;
            double m = s.monthlyCost();
            total += m;
            Double cur = map.get(s.category);
            map.put(s.category, (cur == null ? 0 : cur) + m);
        }
        List<Slice> out = new ArrayList<>();
        for (Map.Entry<String, Double> e : map.entrySet()) {
            out.add(new Slice(Category.of(e.getKey()), e.getValue(), total == 0 ? 0 : (float) (e.getValue() / total)));
        }
        Collections.sort(out, (a, b) -> Double.compare(b.amount, a.amount));
        return out;
    }

    public static Subscription mostExpensive(List<Subscription> all) {
        Subscription best = null;
        for (Subscription s : all) {
            if (!s.active) continue;
            if (best == null || s.monthlyCost() > best.monthlyCost()) best = s;
        }
        return best;
    }

    public static String tip(List<Subscription> all, String currency) {
        List<Subscription> paused = paused(all);
        if (!paused.isEmpty()) {
            Subscription p = paused.get(0);
            return "You paused " + p.name + ". Cancel it for good and save "
                    + Money.format(p.yearlyCost(), currency) + " a year.";
        }
        Subscription top = mostExpensive(all);
        if (top != null && Subscription.MONTHLY.equals(top.cycle)) {
            return top.name + " is your biggest cost. A yearly plan usually saves around "
                    + Money.format(top.yearlyCost() * 0.16, currency) + ".";
        }
        if (top != null) {
            return top.name + " costs you " + Money.format(top.monthlyCost(), currency)
                    + " a month. Check if you still use it.";
        }
        return "Add your subscriptions and we will find ways to save.";
    }
}
