package com.subwatch.app.data;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class ActivityLog {

    public static final String ADDED = "added";
    public static final String UPDATED = "updated";
    public static final String DELETED = "deleted";
    public static final String PAUSED = "paused";
    public static final String RESUMED = "resumed";

    public static class Entry {
        public String action;
        public String name;
        public double amount;
        public long time;

        public Entry() {
        }

        public Entry(String action, String name, double amount, long time) {
            this.action = action;
            this.name = name;
            this.amount = amount;
            this.time = time;
        }

        public static Entry from(DataSnapshot d) {
            Entry e = new Entry();
            e.action = d.child("action").getValue(String.class);
            e.name = d.child("name").getValue(String.class);
            Double a = d.child("amount").getValue(Double.class);
            e.amount = a == null ? 0 : a;
            Long t = d.child("time").getValue(Long.class);
            e.time = t == null ? 0 : t;
            return e;
        }
    }

    public static DatabaseReference ref() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        String uid = u == null ? "none" : u.getUid();
        return FirebaseDatabase.getInstance().getReference("activity").child(uid);
    }

    public static Task<Void> log(String action, Subscription s) {
        try {
            Map<String, Object> m = new HashMap<>();
            m.put("action", action);
            m.put("name", s.getName());
            m.put("amount", s.getPrice());
            m.put("time", System.currentTimeMillis());
            return ref().push().setValue(m);
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public static Task<Void> feedback(String text) {
        try {
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            String uid = u == null ? "none" : u.getUid();
            Map<String, Object> m = new HashMap<>();
            m.put("text", text);
            m.put("email", u == null ? "" : u.getEmail());
            m.put("time", System.currentTimeMillis());
            return FirebaseDatabase.getInstance().getReference("feedback").child(uid).push().setValue(m);
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public static Task<Void> clear() {
        try {
            return ref().removeValue();
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }
}
