package com.subwatch.app.ui.auth;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;

import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.util.Pair;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.subwatch.app.R;
import com.subwatch.app.data.SubscriptionRepository;
import com.subwatch.app.databinding.ActivitySignupBinding;
import com.subwatch.app.ui.view.LogoView;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class SignupActivity extends AuthBase {

    private ActivitySignupBinding b;
    private int strength = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setupWindow();
        super.onCreate(savedInstanceState);
        b = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        b.hero.floaters.setVisibility(View.GONE);
        b.hero.tagline.setVisibility(View.GONE);
        b.hero.brandTitle.setTextSize(24);
        android.view.ViewGroup.MarginLayoutParams tl = (android.view.ViewGroup.MarginLayoutParams) b.hero.brandTitle.getLayoutParams();
        tl.topMargin = Ui.dp(this, 10);
        b.hero.logo.getLayoutParams().width = Ui.dp(this, 56);
        b.hero.logo.getLayoutParams().height = Ui.dp(this, 56);
        setupChrome(b.root, b.hero.getRoot(), b.sheet, b.form, b.hero.back, b.hero.brand, b.hero.floaters,
                new LogoView[]{b.hero.f1, b.hero.f2, b.hero.f3, b.hero.f4, b.hero.f5}, 150);

        linkText(b.switchMode, R.string.already_have);
        passwordToggle(b.togglePassword, b.password, b.confirm);
        clearOnType(b.name, b.nameBox, b.nameError);
        clearOnType(b.email, b.emailBox, b.emailError);
        clearOnType(b.password, b.passwordBox, b.passwordError);
        clearOnType(b.confirm, b.confirmBox, b.confirmError);
        Anim.pressAll(b.submit, b.switchMode);

        b.password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            @Override
            public void onTextChanged(CharSequence s, int st, int bf, int c) {
                updateStrength(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        b.confirm.setOnEditorActionListener((v, id, e) -> {
            if (id == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
        b.submit.setOnClickListener(v -> submit());
        b.switchMode.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            ActivityOptionsCompat o = ActivityOptionsCompat.makeSceneTransitionAnimation(this,
                    Pair.create(b.sheetBg, "auth_sheet"));
            startActivity(i, o.toBundle());
            b.getRoot().postDelayed(this::finish, 900);
        });
    }

    private void updateStrength(String p) {
        int score = 0;
        if (p.length() >= 6) score++;
        if (p.length() >= 10) score++;
        if (p.matches(".*[A-Z].*") && p.matches(".*[a-z].*")) score++;
        if (p.matches(".*\\d.*")) score++;
        if (p.matches(".*[^A-Za-z0-9].*")) score++;
        int level = p.isEmpty() ? 0 : score <= 2 ? 1 : score <= 3 ? 2 : 3;
        if (level == strength) return;
        strength = level;
        int color;
        int label;
        switch (level) {
            case 1:
                color = R.color.danger;
                label = R.string.strength_weak;
                break;
            case 2:
                color = R.color.accent_orange;
                label = R.string.strength_okay;
                break;
            case 3:
                color = R.color.success;
                label = R.string.strength_strong;
                break;
            default:
                color = R.color.line;
                label = R.string.strength_empty;
        }
        int c = ContextCompat.getColor(this, color);
        b.strengthBar.setBackgroundTintList(ColorStateList.valueOf(c));
        b.strengthLabel.setText(label);
        b.strengthLabel.setTextColor(level == 0 ? ContextCompat.getColor(this, R.color.ink_3) : c);
        int target = (int) (b.strengthTrack.getWidth() * (level / 3f));
        ValueAnimator a = ValueAnimator.ofInt(b.strengthBar.getWidth(), target);
        a.setDuration(420);
        a.setInterpolator(Anim.EMPHASIZED);
        a.addUpdateListener(an -> {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) b.strengthBar.getLayoutParams();
            lp.width = (int) an.getAnimatedValue();
            b.strengthBar.setLayoutParams(lp);
        });
        a.start();
    }

    private boolean submitting;

    private void submit() {
        if (submitting) return;
        String name = b.name.getText().toString().trim();
        String email = b.email.getText().toString().trim();
        String pass = b.password.getText().toString();
        String confirm = b.confirm.getText().toString();
        boolean ok = true;
        if (name.length() < 2) {
            showError(b.nameBox, b.nameError, getString(R.string.err_name));
            ok = false;
        }
        if (!validEmail(email)) {
            showError(b.emailBox, b.emailError, getString(R.string.err_email));
            ok = false;
        }
        if (pass.length() < 6) {
            showError(b.passwordBox, b.passwordError, getString(R.string.err_password_short));
            ok = false;
        }
        if (!confirm.equals(pass)) {
            showError(b.confirmBox, b.confirmError, getString(R.string.err_password_match));
            ok = false;
        }
        if (!ok) return;
        Ui.hideKeyboard(b.confirm);
        submitting = true;
        setLoading(b.submit, b.submitLabel, b.progress, true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(r -> {
                    FirebaseUser user = r.getUser();
                    if (user == null) {
                        goHome();
                        return;
                    }
                    user.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(name).build());
                    user.sendEmailVerification();
                    new com.subwatch.app.data.Prefs(this).setLastEmail(email);
                    android.widget.Toast.makeText(this, getString(R.string.toast_account_created), android.widget.Toast.LENGTH_SHORT).show();
                    SubscriptionRepository.createUserDoc(user, name)
                            .addOnCompleteListener(t -> goHome());
                })
                .addOnFailureListener(e -> {
                    submitting = false;
                    setLoading(b.submit, b.submitLabel, b.progress, false);
                    String msg = friendlyError(e);
                    if (msg.equals(getString(R.string.err_email_used))) showError(b.emailBox, b.emailError, msg);
                    else showError(b.passwordBox, b.passwordError, msg);
                });
    }
}
