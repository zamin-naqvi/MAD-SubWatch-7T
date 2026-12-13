package com.subwatch.app.ui;

import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.subwatch.app.R;
import com.subwatch.app.databinding.SheetInputBinding;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class InputSheet {

    public interface OnSubmit {
        void onSubmit(InputSheet sheet, String value);
    }

    private final BottomSheetDialog dialog;
    private final SheetInputBinding b;

    public InputSheet(Context c, int icon, String title, String sub, String hint, String value,
                      int inputType, String action, OnSubmit onSubmit) {
        dialog = new BottomSheetDialog(c);
        b = SheetInputBinding.inflate(dialog.getLayoutInflater());
        dialog.setContentView(b.getRoot());
        b.sheetIcon.setImageResource(icon);
        b.sheetTitle.setText(title);
        b.sheetSub.setText(sub);
        b.input.setHint(hint);
        b.input.setInputType(inputType);
        if (value != null) {
            b.input.setText(value);
            b.input.setSelection(value.length());
        }
        if ((inputType & InputType.TYPE_TEXT_VARIATION_PASSWORD) != 0) b.inputIcon.setImageResource(R.drawable.ph_lock_simple);
        else if ((inputType & InputType.TYPE_CLASS_NUMBER) != 0) b.inputIcon.setImageResource(R.drawable.ph_wallet);
        else if ((inputType & InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS) == 0) b.inputIcon.setImageResource(R.drawable.ph_user);
        b.sheetActionLabel.setText(action);
        b.sheetAction.setOnClickListener(v -> onSubmit.onSubmit(this, b.input.getText().toString().trim()));
        b.input.setOnEditorActionListener((v, id, e) -> {
            onSubmit.onSubmit(this, b.input.getText().toString().trim());
            return true;
        });
        Anim.press(b.sheetAction);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        Ui.onInsets(b.getRoot(), bars -> b.getRoot().setPadding(b.getRoot().getPaddingLeft(),
                b.getRoot().getPaddingTop(), b.getRoot().getPaddingRight(), bars.bottom + Ui.dp(c, 20)));
    }

    public void show() {
        dialog.show();
        b.input.requestFocus();
    }

    public void dismiss() {
        Ui.hideKeyboard(b.input);
        dialog.dismiss();
    }

    public EditText input() {
        return b.input;
    }

    public void loading(boolean on) {
        b.sheetAction.setEnabled(!on);
        b.sheetActionLabel.setAlpha(on ? 0f : 1f);
        b.sheetProgress.setVisibility(on ? View.VISIBLE : View.GONE);
    }

    public void error(String message) {
        TextView err = b.inputError;
        err.setText(message);
        err.setVisibility(View.VISIBLE);
        b.inputBox.setBackgroundResource(R.drawable.bg_field_error);
        Anim.shake(b.inputBox);
    }

    public void success(String title, String sub) {
        b.sheetTitle.setText(title);
        b.sheetSub.setText(sub);
        b.inputBox.setVisibility(View.GONE);
        b.inputError.setVisibility(View.GONE);
        b.sheetActionLabel.setText(R.string.done);
        b.sheetAction.setOnClickListener(v -> dismiss());
        Ui.hideKeyboard(b.input);
        Anim.pop(b.sheetIcon);
        b.sheetIcon.setImageResource(R.drawable.ph_check_circle);
    }
}
