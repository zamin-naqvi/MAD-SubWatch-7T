package com.subwatch.app.data;

import com.google.firebase.firestore.DocumentSnapshot;

public class UserProfile {
    public String name = "";
    public String email = "";
    public String currency = "PKR";
    public double budget = 0;
    public boolean reminders = true;
    public int defaultRemindDays = 3;

    public UserProfile() {
    }

    public UserProfile(String name, String email, String currency) {
        this.name = name;
        this.email = email;
        this.currency = currency;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    public boolean isReminders() { return reminders; }
    public void setReminders(boolean reminders) { this.reminders = reminders; }
    public int getDefaultRemindDays() { return defaultRemindDays; }
    public void setDefaultRemindDays(int defaultRemindDays) { this.defaultRemindDays = defaultRemindDays; }

    public static UserProfile from(DocumentSnapshot d) {
        UserProfile p = new UserProfile();
        if (d == null || !d.exists()) return p;
        if (d.getString("name") != null) p.name = d.getString("name");
        if (d.getString("email") != null) p.email = d.getString("email");
        if (d.getString("currency") != null) p.currency = d.getString("currency");
        Double b = d.getDouble("budget");
        p.budget = b == null ? 0 : b;
        Boolean r = d.getBoolean("reminders");
        p.reminders = r == null || r;
        Long days = d.getLong("defaultRemindDays");
        p.defaultRemindDays = days == null ? 3 : (int) (long) days;
        return p;
    }

    public String firstName() {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) return "there";
        int sp = n.indexOf(' ');
        return sp > 0 ? n.substring(0, sp) : n;
    }

    public String initials() {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) return "S";
        String[] parts = n.split("\\s+");
        String a = parts[0].substring(0, 1);
        String b = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (a + b).toUpperCase();
    }
}
