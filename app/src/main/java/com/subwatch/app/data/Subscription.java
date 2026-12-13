package com.subwatch.app.data;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Subscription {

    public static final String WEEKLY = "weekly";
    public static final String MONTHLY = "monthly";
    public static final String QUARTERLY = "quarterly";
    public static final String YEARLY = "yearly";

    public String id = "";
    public String name = "";
    public String plan = "";
    public double price;
    public String cycle = MONTHLY;
    public long startDate;
    public String category = Category.OTHER;
    public int color = 0xFF8E7CF8;
    public String preset = "";
    public String payment = "card";
    public String cardLast4 = "";
    public String notes = "";
    public boolean active = true;
    public boolean remind = true;
    public int remindDays = 3;
    public long createdAt;
    public long updatedAt;

    public Subscription() {
    }

    public Subscription(String name, String plan, double price, String cycle, long startDate, String category) {
        this.name = name;
        this.plan = plan;
        this.price = price;
        this.cycle = cycle;
        this.startDate = startDate;
        this.category = category;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPlan() { return plan; }
    public void setPlan(String plan) { this.plan = plan; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCycle() { return cycle; }
    public void setCycle(String cycle) { this.cycle = cycle; }
    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }
    public String getPreset() { return preset; }
    public void setPreset(String preset) { this.preset = preset; }
    public String getPayment() { return payment; }
    public void setPayment(String payment) { this.payment = payment; }
    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isRemind() { return remind; }
    public void setRemind(boolean remind) { this.remind = remind; }
    public int getRemindDays() { return remindDays; }
    public void setRemindDays(int remindDays) { this.remindDays = remindDays; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public Subscription copy() {
        Subscription s = new Subscription();
        s.id = id;
        s.name = name;
        s.plan = plan;
        s.price = price;
        s.cycle = cycle;
        s.startDate = startDate;
        s.category = category;
        s.color = color;
        s.preset = preset;
        s.payment = payment;
        s.cardLast4 = cardLast4;
        s.notes = notes;
        s.active = active;
        s.remind = remind;
        s.remindDays = remindDays;
        s.createdAt = createdAt;
        s.updatedAt = updatedAt;
        return s;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("plan", plan);
        m.put("price", price);
        m.put("cycle", cycle);
        m.put("startDate", startDate);
        m.put("category", category);
        m.put("color", (long) color);
        m.put("preset", preset);
        m.put("payment", payment);
        m.put("cardLast4", cardLast4);
        m.put("notes", notes);
        m.put("active", active);
        m.put("remind", remind);
        m.put("remindDays", remindDays);
        m.put("createdAt", createdAt);
        m.put("updatedAt", updatedAt);
        return m;
    }

    public static Subscription from(DocumentSnapshot d) {
        Subscription s = new Subscription();
        s.id = d.getId();
        s.name = str(d.getString("name"));
        s.plan = str(d.getString("plan"));
        s.price = num(d.getDouble("price"));
        s.cycle = d.getString("cycle") == null ? MONTHLY : d.getString("cycle");
        s.startDate = lng(d.getLong("startDate"));
        s.category = d.getString("category") == null ? Category.OTHER : d.getString("category");
        Long c = d.getLong("color");
        s.color = c == null ? 0xFF8E7CF8 : (int) (long) c;
        s.preset = str(d.getString("preset"));
        s.payment = d.getString("payment") == null ? "card" : d.getString("payment");
        s.cardLast4 = str(d.getString("cardLast4"));
        s.notes = str(d.getString("notes"));
        Boolean a = d.getBoolean("active");
        s.active = a == null || a;
        Boolean r = d.getBoolean("remind");
        s.remind = r == null || r;
        Long rd = d.getLong("remindDays");
        s.remindDays = rd == null ? 3 : (int) (long) rd;
        s.createdAt = lng(d.getLong("createdAt"));
        s.updatedAt = lng(d.getLong("updatedAt"));
        return s;
    }

    private static String str(String v) {
        return v == null ? "" : v;
    }

    private static double num(Double v) {
        return v == null ? 0 : v;
    }

    private static long lng(Long v) {
        return v == null ? 0 : v;
    }

    public double monthlyCost() {
        switch (cycle) {
            case WEEKLY:
                return price * 52.0 / 12.0;
            case QUARTERLY:
                return price / 3.0;
            case YEARLY:
                return price / 12.0;
            default:
                return price;
        }
    }

    public double yearlyCost() {
        return monthlyCost() * 12.0;
    }

    public static void step(Calendar c, String cycle, int times) {
        switch (cycle) {
            case WEEKLY:
                c.add(Calendar.WEEK_OF_YEAR, times);
                break;
            case QUARTERLY:
                c.add(Calendar.MONTH, 3 * times);
                break;
            case YEARLY:
                c.add(Calendar.YEAR, times);
                break;
            default:
                c.add(Calendar.MONTH, times);
        }
    }

    public static long startOfDay(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public long nextRenewal() {
        return nextRenewalFrom(System.currentTimeMillis());
    }

    public long nextRenewalFrom(long now) {
        long today = startOfDay(now);
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(startOfDay(startDate));
        int i = 0;
        int guard = 0;
        Calendar probe = (Calendar) c.clone();
        while (probe.getTimeInMillis() < today && guard < 5000) {
            i++;
            probe = (Calendar) c.clone();
            step(probe, cycle, i);
            guard++;
        }
        return probe.getTimeInMillis();
    }

    public int daysUntilRenewal() {
        long diff = nextRenewal() - startOfDay(System.currentTimeMillis());
        return (int) Math.round(diff / 86400000.0);
    }

    public List<Long> chargesBetween(long from, long to) {
        List<Long> out = new ArrayList<>();
        Calendar base = Calendar.getInstance();
        base.setTimeInMillis(startOfDay(startDate));
        for (int i = 0; i < 5000; i++) {
            Calendar c = (Calendar) base.clone();
            step(c, cycle, i);
            long t = c.getTimeInMillis();
            if (t >= to) break;
            if (t >= from) out.add(t);
        }
        return out;
    }

    public List<Long> pastCharges() {
        return chargesBetween(0, startOfDay(System.currentTimeMillis()) + 86400000L);
    }

    public double totalPaid() {
        return pastCharges().size() * price;
    }

    public String cycleLabel() {
        switch (cycle) {
            case WEEKLY:
                return "Weekly";
            case QUARTERLY:
                return "Quarterly";
            case YEARLY:
                return "Yearly";
            default:
                return "Monthly";
        }
    }

    public String cycleShort() {
        switch (cycle) {
            case WEEKLY:
                return "/wk";
            case QUARTERLY:
                return "/qtr";
            case YEARLY:
                return "/yr";
            default:
                return "/mo";
        }
    }

    public String paymentLabel() {
        switch (payment) {
            case "paypal":
                return "PayPal";
            case "jazzcash":
                return "JazzCash";
            case "easypaisa":
                return "Easypaisa";
            case "bank":
                return "Bank transfer";
            case "other":
                return "Other";
            default:
                return cardLast4.isEmpty() ? "Card" : "Card \u2022\u2022\u2022\u2022 " + cardLast4;
        }
    }

    public String displayName() {
        return plan.isEmpty() ? name : name + " \u2022 " + plan;
    }
}
