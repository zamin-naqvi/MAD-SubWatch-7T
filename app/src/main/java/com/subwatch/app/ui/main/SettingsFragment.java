package com.subwatch.app.ui.main;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.subwatch.app.R;
import com.subwatch.app.data.Money;
import com.subwatch.app.data.UserProfile;
import com.subwatch.app.databinding.FragmentSettingsBinding;
import com.subwatch.app.databinding.ItemSettingBinding;
import com.subwatch.app.ui.InputSheet;
import com.subwatch.app.ui.OptionSheet;
import com.subwatch.app.ui.auth.OnboardingActivity;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;
import com.subwatch.app.work.ReminderWorker;

import java.util.HashMap;
import java.util.Map;

public class SettingsFragment extends TabFragment {

    private FragmentSettingsBinding b;
    private ItemSettingBinding currencyRow, budgetRow, remindersRow, daysRow, verifyRow;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentSettingsBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        chrome(b.root, b.target, b.scroll, b.content, b.topEdge, b.topEdgeBlur, b.topBar, b.titlePill, b.logoutBtn);

        currencyRow = row(b.prefs, R.drawable.ph_currency_circle_dollar, getString(R.string.currency), v -> pickCurrency());
        budgetRow = row(b.prefs, R.drawable.ph_wallet, getString(R.string.monthly_budget), v -> editBudget());
        remindersRow = row(b.prefs, R.drawable.ph_bell_ringing, getString(R.string.renewal_reminders), null);
        remindersRow.setCaret.setVisibility(View.GONE);
        remindersRow.setSwitch.setVisibility(View.VISIBLE);
        remindersRow.setRow.setOnClickListener(v -> remindersRow.setSwitch.toggle());
        daysRow = row(b.prefs, R.drawable.ph_hourglass, getString(R.string.remind_me), v -> pickDays());

        row(b.accountGroup, R.drawable.ph_clock, getString(R.string.activity_history), v ->
                startActivity(new Intent(requireContext(), com.subwatch.app.ui.activity.ActivityLogActivity.class)));
        row(b.accountGroup, R.drawable.ph_paper_plane_tilt, getString(R.string.send_feedback), v -> sendFeedback());
        verifyRow = row(b.accountGroup, R.drawable.ph_seal_check, getString(R.string.verify_email), v -> sendVerification());
        row(b.accountGroup, R.drawable.ph_key, getString(R.string.change_password), v -> sendReset());
        row(b.accountGroup, R.drawable.ph_sign_out, getString(R.string.log_out), v -> confirmLogout());
        ItemSettingBinding del = row(b.accountGroup, R.drawable.ph_trash, getString(R.string.delete_account), v -> confirmDelete());
        int danger = ContextCompat.getColor(requireContext(), R.color.danger);
        del.setTitle.setTextColor(danger);
        del.setIcon.setImageTintList(ColorStateList.valueOf(danger));
        del.setIcon.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.danger_bg)));

        ItemSettingBinding ver = row(b.aboutGroup, R.drawable.ph_info, getString(R.string.version), null);
        ver.setValue.setText("1.0");
        ver.setCaret.setVisibility(View.GONE);
        ItemSettingBinding t1 = row(b.aboutGroup, R.drawable.ph_user_circle, getString(R.string.team_1), null);
        t1.setValue.setText(R.string.team_1_id);
        t1.setCaret.setVisibility(View.GONE);
        ItemSettingBinding t2 = row(b.aboutGroup, R.drawable.ph_user_circle, getString(R.string.team_2), null);
        t2.setValue.setText(R.string.team_2_id);
        t2.setCaret.setVisibility(View.GONE);

        b.editProfile.setOnClickListener(v -> editName());
        b.logoutBtn.setOnClickListener(v -> confirmLogout());
        Anim.pressAll(b.editProfile, b.logoutBtn, b.profileCard);
        repo().profile().observe(getViewLifecycleOwner(), this::render);
        entrance();
    }

    private void entrance() {
        Anim.enter(b.profileCard, 40);
        Anim.stagger(b.content, 60, 40);
    }

    private ItemSettingBinding row(LinearLayout group, int icon, String title, @Nullable View.OnClickListener click) {
        ItemSettingBinding r = ItemSettingBinding.inflate(getLayoutInflater(), group, false);
        r.setIcon.setImageResource(icon);
        r.setTitle.setText(title);
        if (click != null) r.setRow.setOnClickListener(click);
        else r.setRow.setClickable(false);
        group.addView(r.getRoot());
        return r;
    }

    private void render(UserProfile p) {
        if (b == null) return;
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        b.name.setText(p.name.isEmpty() ? "SubWatch user" : p.name);
        b.email.setText(u != null && u.getEmail() != null ? u.getEmail() : p.email);
        b.avatar.setText(p.initials());
        if (!p.getName().equals(b.avatarImg.getTag())) {
            b.avatarImg.setTag(p.getName());
            Ui.loadAvatar(b.avatarImg, p.getName(), "FFFFFF");
        }
        boolean verified = u != null && u.isEmailVerified();
        b.verified.setText(verified ? R.string.verified : R.string.not_verified);
        b.verified.setTextColor(ContextCompat.getColor(requireContext(), verified ? R.color.success : R.color.warning));
        b.verified.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), verified ? R.color.success_bg : R.color.warning_bg)));
        verifyRow.getRoot().setVisibility(verified ? View.GONE : View.VISIBLE);

        int ci = indexOf(Money.CODES, p.currency);
        currencyRow.setValue.setText(p.currency + "  " + Money.symbol(p.currency).trim());
        budgetRow.setValue.setText(p.budget > 0 ? Money.format(p.budget, p.currency) : getString(R.string.not_set));
        remindersRow.setSwitch.setOnCheckedChangeListener(null);
        remindersRow.setSwitch.setChecked(p.reminders);
        remindersRow.setSwitch.setOnCheckedChangeListener((btn, on) -> {
            save("reminders", on);
            if (on) {
                main().askNotificationPermission();
                ReminderWorker.runNow(requireContext());
            }
        });
        daysRow.setValue.setText(p.defaultRemindDays == 1 ? getString(R.string.day_before) : getString(R.string.days_before, p.defaultRemindDays));
        daysRow.getRoot().setAlpha(p.reminders ? 1f : 0.45f);
        if (ci < 0) currencyRow.setValue.setText(p.currency);
    }

    private static int indexOf(String[] arr, String v) {
        for (int i = 0; i < arr.length; i++) if (arr[i].equals(v)) return i;
        return -1;
    }

    private void save(String key, Object value) {
        Map<String, Object> m = new HashMap<>();
        m.put(key, value);
        repo().updateProfile(m)
                .addOnSuccessListener(r -> Ui.toast(getContext(), getString(R.string.toast_settings_saved)))
                .addOnFailureListener(e -> Ui.toast(getContext(), getString(R.string.err_generic)));
    }

    private void pickCurrency() {
        String[] badges = new String[Money.CODES.length];
        for (int i = 0; i < badges.length; i++) badges[i] = Money.symbol(Money.CODES[i]).trim();
        String[] subs = Money.CODES.clone();
        new OptionSheet(requireContext(), getString(R.string.choose_currency), null, badges, Money.NAMES, subs,
                indexOf(Money.CODES, profile().currency), i -> save("currency", Money.CODES[i])).show();
    }

    private void pickDays() {
        int[] days = {1, 3, 7};
        String[] titles = {getString(R.string.remind_1), getString(R.string.remind_3), getString(R.string.remind_7)};
        int sel = profile().defaultRemindDays == 1 ? 0 : profile().defaultRemindDays == 7 ? 2 : 1;
        new OptionSheet(requireContext(), getString(R.string.choose_reminder), null, new String[]{"1", "3", "7"}, titles, null, sel,
                i -> save("defaultRemindDays", days[i])).show();
    }

    private void editName() {
        new InputSheet(requireContext(), R.drawable.ph_user, getString(R.string.edit_name), getString(R.string.edit_name_sub),
                getString(R.string.name_hint), profile().name,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME | InputType.TYPE_TEXT_FLAG_CAP_WORDS,
                getString(R.string.save), (s, value) -> {
            if (value.length() < 2) {
                s.error(getString(R.string.err_name));
                return;
            }
            s.loading(true);
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            if (u != null) u.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(value).build());
            Map<String, Object> m = new HashMap<>();
            m.put("name", value);
            repo().updateProfile(m).addOnSuccessListener(r -> Ui.toast(getContext(), getString(R.string.toast_profile_saved)));
            s.dismiss();
        }).show();
    }

    private void editBudget() {
        UserProfile p = profile();
        new InputSheet(requireContext(), R.drawable.ph_wallet, getString(R.string.budget_title), getString(R.string.budget_sub),
                getString(R.string.budget_hint), p.budget > 0 ? Money.number(p.budget).replace(",", "") : "",
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL, getString(R.string.save), (s, value) -> {
            double v;
            try {
                v = value.isEmpty() ? 0 : Double.parseDouble(value);
            } catch (NumberFormatException e) {
                s.error(getString(R.string.err_sub_price));
                return;
            }
            if (v < 0) {
                s.error(getString(R.string.err_sub_price));
                return;
            }
            save("budget", v);
            s.dismiss();
        }).show();
    }

    private void sendFeedback() {
        new InputSheet(requireContext(), R.drawable.ph_paper_plane_tilt, getString(R.string.feedback_title),
                getString(R.string.feedback_sub), getString(R.string.feedback_hint), "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, getString(R.string.send), (s, value) -> {
            if (value.length() < 3) {
                s.error(getString(R.string.feedback_hint));
                return;
            }
            s.loading(true);
            com.subwatch.app.data.ActivityLog.feedback(value)
                    .addOnSuccessListener(r -> {
                        Ui.toast(getContext(), getString(R.string.toast_feedback));
                        s.dismiss();
                    })
                    .addOnFailureListener(e -> {
                        s.loading(false);
                        s.error(e.getMessage() == null ? getString(R.string.err_generic) : e.getMessage());
                    });
        }).show();
    }

    private void sendVerification() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) return;
        u.sendEmailVerification()
                .addOnSuccessListener(r -> snack(getString(R.string.verify_sent)))
                .addOnFailureListener(e -> snack(e.getMessage()));
    }

    private void sendReset() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null || u.getEmail() == null) return;
        FirebaseAuth.getInstance().sendPasswordResetEmail(u.getEmail())
                .addOnSuccessListener(r -> snack(getString(R.string.reset_sent_short)))
                .addOnFailureListener(e -> snack(e.getMessage()));
    }

    private void snack(String msg) {
        Ui.toast(getContext(), msg == null ? getString(R.string.err_generic) : msg);
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_q)
                .setMessage(R.string.logout_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.log_out, (d, w) -> logout())
                .show();
    }

    private void logout() {
        repo().stop();
        FirebaseAuth.getInstance().signOut();
        Ui.toast(getContext(), getString(R.string.toast_logged_out));
        toOnboarding();
    }

    private void toOnboarding() {
        Intent i = new Intent(requireContext(), OnboardingActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        requireActivity().overridePendingTransition(R.anim.enter_up, R.anim.fade_out_fast);
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_q)
                .setMessage(R.string.delete_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> askPasswordAndDelete())
                .show();
    }

    private void askPasswordAndDelete() {
        new InputSheet(requireContext(), R.drawable.ph_shield_check, getString(R.string.confirm_identity),
                getString(R.string.confirm_identity_sub), getString(R.string.password_hint), "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, getString(R.string.delete_account), (s, value) -> {
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            if (u == null || u.getEmail() == null) return;
            if (value.length() < 6) {
                s.error(getString(R.string.err_password_short));
                return;
            }
            s.loading(true);
            AuthCredential cred = EmailAuthProvider.getCredential(u.getEmail(), value);
            u.reauthenticate(cred)
                    .continueWithTask(t -> {
                        if (!t.isSuccessful()) throw t.getException();
                        return repo().deleteAllData();
                    })
                    .continueWithTask(t -> {
                        if (!t.isSuccessful()) throw t.getException();
                        return u.delete();
                    })
                    .addOnSuccessListener(r -> {
                        s.dismiss();
                        repo().stop();
                        FirebaseAuth.getInstance().signOut();
                        toOnboarding();
                    })
                    .addOnFailureListener(e -> {
                        s.loading(false);
                        if (e instanceof FirebaseAuthRecentLoginRequiredException) s.error(getString(R.string.err_generic));
                        else if (e instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) s.error(getString(R.string.err_wrong_credentials));
                        else s.error(e.getMessage() == null ? getString(R.string.err_generic) : e.getMessage());
                    });
        }).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u != null) u.reload().addOnSuccessListener(r -> {
            if (b != null) render(profile());
        });
    }

    @Override
    public void onShown() {
        if (b == null) return;
        entrance();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
