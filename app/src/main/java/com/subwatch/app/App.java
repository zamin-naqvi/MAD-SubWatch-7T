package com.subwatch.app;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;

import com.subwatch.app.work.ReminderWorker;

public class App extends Application {

    public static final String CHANNEL_RENEWALS = "renewals";

    @Override
    public void onCreate() {
        super.onCreate();
        com.subwatch.app.data.SubscriptionRepository.get().init(this);
        NotificationChannel ch = new NotificationChannel(CHANNEL_RENEWALS,
                getString(R.string.channel_renewals), NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription(getString(R.string.channel_renewals_desc));
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(ch);
        ReminderWorker.schedule(this);
    }
}
