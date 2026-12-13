package com.subwatch.app.data;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubscriptionRepository {

    private static SubscriptionRepository instance;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final MutableLiveData<List<Subscription>> subscriptions = new MutableLiveData<>();
    private final MutableLiveData<UserProfile> profile = new MutableLiveData<>(new UserProfile());
    private Prefs prefs;
    private ListenerRegistration subsReg;
    private ListenerRegistration profileReg;
    private String uid;

    public static synchronized SubscriptionRepository get() {
        if (instance == null) instance = new SubscriptionRepository();
        return instance;
    }

    public void init(android.content.Context c) {
        prefs = new Prefs(c);
        UserProfile cached = prefs.loadProfile();
        profile.setValue(cached);
    }

    public Prefs prefs() {
        return prefs;
    }

    public LiveData<List<Subscription>> subscriptions() {
        return subscriptions;
    }

    public LiveData<UserProfile> profile() {
        return profile;
    }

    public UserProfile currentProfile() {
        UserProfile p = profile.getValue();
        return p == null ? new UserProfile() : p;
    }

    public List<Subscription> current() {
        List<Subscription> l = subscriptions.getValue();
        return l == null ? Collections.emptyList() : l;
    }

    @Nullable
    public Subscription find(String id) {
        for (Subscription s : current()) {
            if (s.id.equals(id)) return s;
        }
        return null;
    }

    public void start() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        if (user.getUid().equals(uid) && subsReg != null) return;
        stop();
        uid = user.getUid();
        profileReg = userDoc().addSnapshotListener((snap, e) -> {
            if (snap != null) {
                UserProfile p = UserProfile.from(snap);
                if (p.email.isEmpty() && user.getEmail() != null) p.email = user.getEmail();
                if (p.name.isEmpty() && user.getDisplayName() != null) p.name = user.getDisplayName();
                profile.setValue(p);
                if (prefs != null) prefs.saveProfile(p);
            }
        });
        subsReg = subsCollection().orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    List<Subscription> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) list.add(Subscription.from(d));
                    subscriptions.setValue(list);
                });
    }

    public void stop() {
        if (subsReg != null) subsReg.remove();
        if (profileReg != null) profileReg.remove();
        subsReg = null;
        profileReg = null;
        uid = null;
        subscriptions.setValue(null);
        profile.setValue(new UserProfile());
        if (prefs != null) prefs.clearSession();
    }

    private String requireUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? "none" : user.getUid();
    }

    public DocumentReference userDoc() {
        return db.collection("users").document(requireUid());
    }

    public CollectionReference subsCollection() {
        return userDoc().collection("subscriptions");
    }

    public static Task<Void> createUserDoc(FirebaseUser user, String name) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("email", user.getEmail());
        m.put("currency", "PKR");
        m.put("budget", 0.0);
        m.put("reminders", true);
        m.put("defaultRemindDays", 3);
        m.put("createdAt", System.currentTimeMillis());
        return FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .set(m, SetOptions.merge());
    }

    public Task<Void> updateProfile(Map<String, Object> fields) {
        try {
            if (prefs != null) {
                for (Map.Entry<String, Object> e : fields.entrySet()) prefs.put(e.getKey(), e.getValue());
            }
            return userDoc().set(fields, SetOptions.merge());
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public Task<Void> add(Subscription s) {
        try {
            DocumentReference ref = subsCollection().document();
            s.setId(ref.getId());
            long now = System.currentTimeMillis();
            s.setCreatedAt(now);
            s.setUpdatedAt(now);
            ActivityLog.log(ActivityLog.ADDED, s);
            return ref.set(s.toMap());
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public Task<Void> update(Subscription s) {
        try {
            s.setUpdatedAt(System.currentTimeMillis());
            ActivityLog.log(ActivityLog.UPDATED, s);
            return subsCollection().document(s.getId()).set(s.toMap());
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public Task<Void> restore(Subscription s) {
        try {
            ActivityLog.log(ActivityLog.ADDED, s);
            return subsCollection().document(s.getId()).set(s.toMap());
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public Task<Void> setActive(String id, boolean active) {
        try {
            Map<String, Object> m = new HashMap<>();
            m.put("active", active);
            m.put("updatedAt", System.currentTimeMillis());
            Subscription s = find(id);
            if (s != null) ActivityLog.log(active ? ActivityLog.RESUMED : ActivityLog.PAUSED, s);
            return subsCollection().document(id).update(m);
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public Task<Void> delete(String id) {
        try {
            Subscription s = find(id);
            if (s != null) ActivityLog.log(ActivityLog.DELETED, s);
            return subsCollection().document(id).delete();
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }

    public Task<List<Subscription>> queryByStatus(boolean active) {
        try {
            return subsCollection().whereEqualTo("active", active).get().continueWith(t -> {
                List<Subscription> out = new ArrayList<>();
                if (t.isSuccessful() && t.getResult() != null) {
                    for (DocumentSnapshot d : t.getResult().getDocuments()) out.add(Subscription.from(d));
                }
                return out;
            });
        } catch (Exception e) {
            return Tasks.forException(e);
        }
    }
    public Task<Void> deleteAllData() {
        return subsCollection().get().continueWithTask(t -> {
            WriteBatch batch = db.batch();
            if (t.isSuccessful() && t.getResult() != null) {
                for (DocumentSnapshot d : t.getResult().getDocuments()) batch.delete(d.getReference());
            }
            batch.delete(userDoc());
            ActivityLog.clear();
            return batch.commit();
        });
    }

    public Task<Void> loadDemo() {
        WriteBatch batch = db.batch();
        long now = System.currentTimeMillis();
        Object[][] rows = {
                {"netflix", 1100.0, Subscription.MONTHLY, -14, -9, true, "card", "0977"},
                {"spotify", 349.0, Subscription.MONTHLY, -10, -24, true, "jazzcash", ""},
                {"chatgpt", 5600.0, Subscription.MONTHLY, -5, -27, true, "card", "4412"},
                {"youtube", 479.0, Subscription.MONTHLY, -8, -3, true, "easypaisa", ""},
                {"prime", 8990.0, Subscription.YEARLY, -7, -40, true, "card", "0977"},
                {"notion", 2800.0, Subscription.MONTHLY, -6, -12, false, "card", "4412"},
                {"google", 250.0, Subscription.MONTHLY, -11, -18, true, "card", "0977"},
                {"xbox", 4200.0, Subscription.MONTHLY, -4, -6, false, "paypal", ""}
        };
        int i = 0;
        for (Object[] r : rows) {
            Presets.Service p = Presets.find((String) r[0]);
            if (p == null) continue;
            Subscription s = new Subscription();
            DocumentReference ref = subsCollection().document();
            s.id = ref.getId();
            s.name = p.name;
            s.plan = p.plan;
            s.price = (double) r[1];
            s.cycle = (String) r[2];
            Calendar c = Calendar.getInstance();
            c.add(Calendar.MONTH, (int) r[3]);
            c.add(Calendar.DAY_OF_MONTH, (int) r[4] % 28);
            s.startDate = Subscription.startOfDay(c.getTimeInMillis());
            s.category = p.category;
            s.color = p.cardColor;
            s.preset = p.key;
            s.active = (boolean) r[5];
            s.payment = (String) r[6];
            s.cardLast4 = (String) r[7];
            s.remind = true;
            s.remindDays = 3;
            s.createdAt = now - (i++ * 60000L);
            s.updatedAt = s.createdAt;
            batch.set(ref, s.toMap());
        }
        return batch.commit();
    }

    public static Task<Void> noop() {
        return Tasks.forResult(null);
    }
}
