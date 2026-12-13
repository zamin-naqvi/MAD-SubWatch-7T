package com.subwatch.app.data;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    private static final String FILE = "subwatch_prefs";
    private static final String KEY_ONBOARDING_SEEN = "onboarding_seen";
    private static final String KEY_LAST_EMAIL = "last_email";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_BUDGET = "budget";
    private static final String KEY_REMINDERS = "reminders";
    private static final String KEY_REMIND_DAYS = "remind_days";
    private static final String KEY_WALLET_VIEW = "wallet_view";

    private final SharedPreferences sp;

    public Prefs(Context context) {
        sp = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean isOnboardingSeen() {
        return sp.getBoolean(KEY_ONBOARDING_SEEN, false);
    }

    public void setOnboardingSeen(boolean seen) {
        sp.edit().putBoolean(KEY_ONBOARDING_SEEN, seen).apply();
    }

    public String getLastEmail() {
        return sp.getString(KEY_LAST_EMAIL, "");
    }

    public void setLastEmail(String email) {
        sp.edit().putString(KEY_LAST_EMAIL, email).apply();
    }

    public boolean isWalletView() {
        return sp.getBoolean(KEY_WALLET_VIEW, false);
    }

    public void setWalletView(boolean wallet) {
        sp.edit().putBoolean(KEY_WALLET_VIEW, wallet).apply();
    }

    public void saveProfile(UserProfile p) {
        sp.edit()
                .putString(KEY_CURRENCY, p.getCurrency())
                .putFloat(KEY_BUDGET, (float) p.getBudget())
                .putBoolean(KEY_REMINDERS, p.isReminders())
                .putInt(KEY_REMIND_DAYS, p.getDefaultRemindDays())
                .apply();
    }

    public UserProfile loadProfile() {
        UserProfile p = new UserProfile();
        p.setCurrency(sp.getString(KEY_CURRENCY, "PKR"));
        p.setBudget(sp.getFloat(KEY_BUDGET, 0f));
        p.setReminders(sp.getBoolean(KEY_REMINDERS, true));
        p.setDefaultRemindDays(sp.getInt(KEY_REMIND_DAYS, 3));
        return p;
    }

    public void put(String key, Object value) {
        SharedPreferences.Editor e = sp.edit();
        switch (key) {
            case "currency":
                e.putString(KEY_CURRENCY, String.valueOf(value));
                break;
            case "budget":
                e.putFloat(KEY_BUDGET, ((Number) value).floatValue());
                break;
            case "reminders":
                e.putBoolean(KEY_REMINDERS, (Boolean) value);
                break;
            case "defaultRemindDays":
                e.putInt(KEY_REMIND_DAYS, ((Number) value).intValue());
                break;
            default:
                return;
        }
        e.apply();
    }

    public void clearSession() {
        sp.edit().remove(KEY_CURRENCY).remove(KEY_BUDGET).remove(KEY_REMINDERS).remove(KEY_REMIND_DAYS).remove(KEY_WALLET_VIEW).apply();
    }
}
