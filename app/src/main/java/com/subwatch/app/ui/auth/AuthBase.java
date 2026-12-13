package com.subwatch.app.ui.auth;

import android.content.Intent;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.TransitionSet;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.subwatch.app.R;
import com.subwatch.app.data.Presets;
import com.subwatch.app.ui.main.MainActivity;
import com.subwatch.app.ui.view.LogoView;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public abstract class AuthBase extends AppCompatActivity {

    protected void setupWindow() {
        TransitionSet move = new TransitionSet();
        move.addTransition(new ChangeBounds());
        move.setDuration(520);
        move.setInterpolator(Anim.EMPHASIZED);
        getWindow().setSharedElementEnterTransition(move);
        getWindow().setSharedElementReturnTransition(move.clone());
        Fade fade = new Fade();
        fade.setDuration(260);
        fade.excludeTarget(android.R.id.statusBarBackground, true);
        fade.excludeTarget(android.R.id.navigationBarBackground, true);
        getWindow().setEnterTransition(fade);
        getWindow().setReturnTransition(fade.clone());
    }

    protected void setupChrome(View root, View hero, View sheet, View form, View back, View brand, View floaters,
                               LogoView[] logos, int topSpaceDp) {
        Ui.edgeToEdge(this, false);
        brand.addOnLayoutChangeListener((v, l, t, r, bt, ol, ot, or, ob) -> placeSheet(sheet, brand));
        Ui.onInsetsIme(root, (bars, ime) -> {
            boolean typing = ime > bars.bottom;
            statusTop = bars.top;
            this.typing = typing;
            Ui.setTopMargin(back, bars.top + Ui.dp(this, 8));
            Ui.setTopMargin(brand, bars.top + Ui.dp(this, 24));
            placeSheet(sheet, brand);
            Ui.setBottomMargin(sheet, typing ? ime : 0);
            form.setPadding(form.getPaddingLeft(), form.getPaddingTop(), form.getPaddingRight(),
                    (typing ? 0 : bars.bottom) + Ui.dp(this, 16));
            brand.animate().alpha(typing ? 0f : 1f).setDuration(200).start();
            if (typing) {
                sheet.postDelayed(() -> {
                    View f = getCurrentFocus();
                    if (f != null) {
                        android.graphics.Rect r = new android.graphics.Rect(0, -Ui.dp(this, 40), f.getWidth(), f.getHeight() + Ui.dp(this, 40));
                        f.requestRectangleOnScreen(r, false);
                    }
                }, 80);
            }
        });
        View.OnFocusChangeListener scrollToFocus = (v, has) -> {
            if (has) v.postDelayed(() -> v.requestRectangleOnScreen(
                    new android.graphics.Rect(0, -Ui.dp(this, 40), v.getWidth(), v.getHeight() + Ui.dp(this, 40)), false), 120);
        };
        attachFocus((android.view.ViewGroup) form, scrollToFocus);
        back.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        Anim.press(back);
        String[] keys = {"netflix", "spotify", "chatgpt", "youtube", "notion"};
        for (int i = 0; i < logos.length; i++) {
            Presets.Service p = Presets.find(keys[i]);
            if (p != null) logos[i].bindPreset(p);
        }
        brand.setAlpha(0f);
        brand.setTranslationY(-Ui.dp(this, 16));
        brand.animate().alpha(1f).translationY(0).setStartDelay(200).setDuration(600).setInterpolator(Anim.EMPHASIZED).start();
        Anim.stagger((android.view.ViewGroup) form, 220, 45);
    }

    private int statusTop;
    private boolean typing;

    private void placeSheet(View sheet, View brand) {
        int top = typing
                ? statusTop + Ui.dp(this, 68)
                : (brand.getBottom() > 0 ? brand.getBottom() : statusTop + Ui.dp(this, 200)) + Ui.dp(this, 20);
        android.view.ViewGroup.MarginLayoutParams lp = (android.view.ViewGroup.MarginLayoutParams) sheet.getLayoutParams();
        if (lp.topMargin != top) {
            lp.topMargin = top;
            sheet.setLayoutParams(lp);
        }
    }

    private void attachFocus(android.view.ViewGroup g, View.OnFocusChangeListener l) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c instanceof EditText) c.setOnFocusChangeListener(l);
            else if (c instanceof android.view.ViewGroup) attachFocus((android.view.ViewGroup) c, l);
        }
    }

    protected void linkText(TextView tv, int resId) {
        SpannableString s = new SpannableString(getString(resId));
        int split = s.toString().indexOf('?') + 1;
        s.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.ink_2)), 0, split, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        s.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.ink)), split, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        s.setSpan(new UnderlineSpan(), split + 1, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tv.setText(s);
    }

    protected void passwordToggle(ImageView toggle, EditText... fields) {
        toggle.setOnClickListener(v -> {
            boolean show = fields[0].getTransformationMethod() instanceof PasswordTransformationMethod;
            for (EditText f : fields) {
                int pos = f.getSelectionEnd();
                f.setTransformationMethod(show ? HideReturnsTransformationMethod.getInstance() : PasswordTransformationMethod.getInstance());
                f.setSelection(Math.max(0, pos));
            }
            toggle.setImageResource(show ? R.drawable.ph_eye_slash : R.drawable.ph_eye);
            toggle.animate().rotationBy(180).setDuration(300).setInterpolator(Anim.EMPHASIZED).start();
        });
    }

    protected boolean validEmail(String e) {
        return e != null && Patterns.EMAIL_ADDRESS.matcher(e.trim()).matches();
    }

    protected void showError(View box, TextView error, String message) {
        error.setText(message);
        if (error.getVisibility() != View.VISIBLE) {
            error.setVisibility(View.VISIBLE);
            error.setAlpha(0f);
            error.setTranslationY(-Ui.dp(this, 6));
            error.animate().alpha(1f).translationY(0).setDuration(240).start();
        }
        box.setBackgroundResource(R.drawable.bg_field_error);
        Anim.shake(box);
    }

    protected void clearOnType(EditText input, View box, TextView error) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (error.getVisibility() == View.VISIBLE) {
                    error.setVisibility(View.GONE);
                    box.setBackgroundResource(R.drawable.bg_field);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    protected void setLoading(View button, View label, View progress, boolean loading) {
        button.setEnabled(!loading);
        label.animate().alpha(loading ? 0f : 1f).setDuration(160).start();
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    protected String friendlyError(Exception e) {
        if (e instanceof FirebaseNetworkException) return getString(R.string.err_network);
        if (e instanceof FirebaseAuthUserCollisionException) return getString(R.string.err_email_used);
        if (e instanceof FirebaseAuthWeakPasswordException) return getString(R.string.err_weak_password);
        if (e instanceof FirebaseAuthInvalidUserException) return getString(R.string.err_no_account);
        if (e instanceof FirebaseAuthInvalidCredentialsException) return getString(R.string.err_wrong_credentials);
        if (e instanceof FirebaseTooManyRequestsException) return getString(R.string.err_too_many);
        return e == null || e.getMessage() == null ? getString(R.string.err_generic) : e.getMessage();
    }

    protected void goHome() {
        Intent i = new Intent(this, MainActivity.class);
        i.putExtra(MainActivity.EXTRA_WELCOME, true);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        overridePendingTransition(R.anim.enter_up, R.anim.hold);
        finish();
    }
}
