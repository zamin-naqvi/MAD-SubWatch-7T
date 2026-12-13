package com.subwatch.app.work;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.subwatch.app.App;
import com.subwatch.app.R;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.data.UserProfile;
import com.subwatch.app.ui.SplashActivity;

import java.util.concurrent.TimeUnit;

public class ReminderWorker extends Worker {

    private static final String NAME = "renewal_reminders";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    public static void schedule(Context c) {
        Constraints constraints = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(ReminderWorker.class, 12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build();
        WorkManager.getInstance(c).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req);
    }

    public static void runNow(Context c) {
        WorkManager.getInstance(c).enqueue(new OneTimeWorkRequest.Builder(ReminderWorker.class).build());
    }

    @NonNull
    @Override
    public Result doWork() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return Result.success();
        Context ctx = getApplicationContext();
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return Result.success();
        }
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentSnapshot userDoc = Tasks.await(db.collection("users").document(user.getUid()).get(), 30, TimeUnit.SECONDS);
            UserProfile profile = UserProfile.from(userDoc);
            if (!profile.reminders) return Result.success();
            QuerySnapshot snap = Tasks.await(db.collection("users").document(user.getUid())
                    .collection("subscriptions").get(), 30, TimeUnit.SECONDS);
            SharedPreferences prefs = ctx.getSharedPreferences("reminders", Context.MODE_PRIVATE);
            int n = 0;
            for (DocumentSnapshot d : snap.getDocuments()) {
                Subscription s = Subscription.from(d);
                if (!s.active || !s.remind) continue;
                int days = s.daysUntilRenewal();
                if (days > s.remindDays) continue;
                String key = s.id + "_" + s.nextRenewal();
                if (prefs.getBoolean(key, false)) continue;
                notify(ctx, s, days, profile.currency, 1000 + n++);
                prefs.edit().putBoolean(key, true).apply();
            }
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    private void notify(Context ctx, Subscription s, int days, String currency, int id) {
        Intent open = new Intent(ctx, SplashActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(ctx, id, open, PendingIntent.FLAG_IMMUTABLE);
        String when = days <= 0 ? "today" : days == 1 ? "tomorrow" : "in " + days + " days";
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, App.CHANNEL_RENEWALS)
                .setSmallIcon(R.drawable.ph_bell_ringing)
                .setContentTitle(s.name + " renews " + when)
                .setContentText(Money.format(s.price, currency) + " will be charged to " + s.paymentLabel())
                .setColor(s.color)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        try {
            NotificationManagerCompat.from(ctx).notify(id, b.build());
        } catch (SecurityException ignored) {
        }
    }
}
