package com.subwatch.app.ui.activity;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.subwatch.app.R;
import com.subwatch.app.data.ActivityLog;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.SubscriptionRepository;
import com.subwatch.app.ui.view.EdgeBlurLayout;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import eightbitlab.com.blurview.BlurTarget;
import eightbitlab.com.blurview.BlurView;

public class ActivityLogActivity extends AppCompatActivity {

    private final List<ActivityLog.Entry> entries = new ArrayList<>();
    private ArrayAdapter<ActivityLog.Entry> adapter;
    private Query query;
    private ValueEventListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);
        Ui.edgeToEdge(this, true);

        View root = findViewById(R.id.logRoot);
        BlurTarget target = findViewById(R.id.logTarget);
        ListView list = findViewById(R.id.logList);
        View empty = findViewById(R.id.logEmpty);
        EdgeBlurLayout topEdge = findViewById(R.id.logTopEdge);
        BlurView topEdgeBlur = findViewById(R.id.logTopEdgeBlur);
        View topBar = findViewById(R.id.logTopBar);
        BlurView back = findViewById(R.id.logBack);
        BlurView titlePill = findViewById(R.id.logTitlePill);

        Ui.blur(topEdgeBlur, target, 18f, ContextCompat.getColor(this, R.color.glass_bar));
        Ui.glass(back, target);
        Ui.glass(titlePill, target);
        Ui.onInsets(root, bars -> {
            Ui.setTopMargin(topBar, bars.top + Ui.dp(this, 8));
            Ui.setHeight(topEdge, bars.top + Ui.dp(this, 96));
            list.setPadding(list.getPaddingLeft(), bars.top + Ui.dp(this, 84), list.getPaddingRight(), bars.bottom + Ui.dp(this, 24));
        });
        back.setOnClickListener(v -> finish());
        Anim.press(back);

        String currency = SubscriptionRepository.get().currentProfile().getCurrency();
        adapter = new ArrayAdapter<ActivityLog.Entry>(this, R.layout.item_activity, entries) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View v = convertView != null ? convertView : LayoutInflater.from(getContext()).inflate(R.layout.item_activity, parent, false);
                ActivityLog.Entry e = entries.get(position);
                ImageView icon = v.findViewById(R.id.actIcon);
                TextView title = v.findViewById(R.id.actTitle);
                TextView time = v.findViewById(R.id.actTime);
                TextView amount = v.findViewById(R.id.actAmount);
                int[] style = style(e.action);
                icon.setImageResource(style[0]);
                icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), style[1])));
                icon.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), style[2])));
                title.setText((e.name == null ? "" : e.name) + " " + (e.action == null ? "" : e.action));
                time.setText(new SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH).format(new Date(e.time)));
                amount.setText(Money.format(e.amount, currency));
                return v;
            }
        };
        list.setAdapter(adapter);
        list.setEmptyView(empty);
        empty.setVisibility(View.GONE);

        query = ActivityLog.ref().orderByChild("time").limitToLast(50);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                entries.clear();
                for (DataSnapshot d : snapshot.getChildren()) entries.add(ActivityLog.Entry.from(d));
                Collections.reverse(entries);
                adapter.notifyDataSetChanged();
                list.setLayoutAnimation(android.view.animation.AnimationUtils.loadLayoutAnimation(ActivityLogActivity.this, R.anim.layout_stagger));
                list.scheduleLayoutAnimation();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Ui.toast(ActivityLogActivity.this, error.getMessage());
            }
        };
        query.addValueEventListener(listener);
    }

    private static int[] style(String action) {
        if (ActivityLog.ADDED.equals(action)) return new int[]{R.drawable.ph_plus, R.color.success, R.color.success_bg};
        if (ActivityLog.DELETED.equals(action)) return new int[]{R.drawable.ph_trash, R.color.danger, R.color.danger_bg};
        if (ActivityLog.PAUSED.equals(action)) return new int[]{R.drawable.ph_pause, R.color.paused, R.color.paused_bg};
        if (ActivityLog.RESUMED.equals(action)) return new int[]{R.drawable.ph_play, R.color.success, R.color.success_bg};
        return new int[]{R.drawable.ph_pencil_simple, R.color.info, R.color.info_bg};
    }

    @Override
    protected void onDestroy() {
        if (query != null && listener != null) query.removeEventListener(listener);
        super.onDestroy();
    }
}
