package com.subwatch.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import androidx.core.app.ActivityOptionsCompat;
import androidx.core.util.Pair;

import com.google.firebase.auth.FirebaseAuth;
import com.subwatch.app.R;
import com.subwatch.app.databinding.ActivityLoginBinding;
import com.subwatch.app.ui.InputSheet;
import com.subwatch.app.ui.view.LogoView;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class LoginActivity extends AuthBase {

    private ActivityLoginBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setupWindow();
        super.onCreate(savedInstanceState);
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setupChrome(b.root, b.hero.getRoot(), b.sheet, b.form, b.hero.back, b.hero.brand, b.hero.floaters,
                new LogoView[]{b.hero.f1, b.hero.f2, b.hero.f3, b.hero.f4, b.hero.f5}, 250);

        linkText(b.switchMode, R.string.new_here);
        String lastEmail = new com.subwatch.app.data.Prefs(this).getLastEmail();
        if (!lastEmail.isEmpty()) b.email.setText(lastEmail);
        passwordToggle(b.togglePassword, b.password);
        clearOnType(b.email, b.emailBox, b.emailError);
        clearOnType(b.password, b.passwordBox, b.passwordError);
        Anim.pressAll(b.submit, b.switchMode, b.forgot);

        b.password.setOnEditorActionListener((v, id, e) -> {
            if (id == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
        b.submit.setOnClickListener(v -> submit());
        b.forgot.setOnClickListener(v -> showReset());
        b.switchMode.setOnClickListener(v -> {
            Intent i = new Intent(this, SignupActivity.class);
            ActivityOptionsCompat o = ActivityOptionsCompat.makeSceneTransitionAnimation(this,
                    Pair.create(b.sheetBg, "auth_sheet"));
            startActivity(i, o.toBundle());
            b.getRoot().postDelayed(this::finish, 900);
        });
    }

    private boolean submitting;

    private void submit() {
        if (submitting) return;
        String email = b.email.getText().toString().trim();
        String pass = b.password.getText().toString();
        boolean ok = true;
        if (!validEmail(email)) {
            showError(b.emailBox, b.emailError, getString(R.string.err_email));
            ok = false;
        }
        if (pass.length() < 6) {
            showError(b.passwordBox, b.passwordError, getString(R.string.err_password_short));
            ok = false;
        }
        if (!ok) return;
        Ui.hideKeyboard(b.password);
        submitting = true;
        setLoading(b.submit, b.submitLabel, b.progress, true);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(r -> {
                    new com.subwatch.app.data.Prefs(this).setLastEmail(email);
                    android.widget.Toast.makeText(this, getString(R.string.toast_logged_in), android.widget.Toast.LENGTH_SHORT).show();
                    goHome();
                })
                .addOnFailureListener(e -> {
                    submitting = false;
                    setLoading(b.submit, b.submitLabel, b.progress, false);
                    showError(b.passwordBox, b.passwordError, friendlyError(e));
                });
    }

    private void showReset() {
        String prefill = b.email.getText().toString().trim();
        InputSheet sheet = new InputSheet(this, R.drawable.ph_key, getString(R.string.reset_title),
                getString(R.string.reset_sub), getString(R.string.email_hint), prefill,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                getString(R.string.send_link), (s, value) -> {
            if (!validEmail(value)) {
                s.error(getString(R.string.err_email));
                return;
            }
            s.loading(true);
            FirebaseAuth.getInstance().sendPasswordResetEmail(value)
                    .addOnSuccessListener(r -> {
                        s.loading(false);
                        s.success(getString(R.string.reset_sent_title), getString(R.string.reset_sent_sub, value));
                    })
                    .addOnFailureListener(e -> {
                        s.loading(false);
                        s.error(friendlyError(e));
                    });
        });
        sheet.show();
    }
}
