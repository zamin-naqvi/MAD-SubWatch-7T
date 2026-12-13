package com.subwatch.app.ui.auth;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.util.Pair;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.subwatch.app.R;
import com.subwatch.app.databinding.ActivityOnboardingBinding;
import com.subwatch.app.util.Anim;
import com.subwatch.app.util.Ui;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding b;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean userTouched;
    private PagerAdapter adapter;
    private final View[] dots = new View[3];

    private final Runnable auto = new Runnable() {
        @Override
        public void run() {
            if (userTouched || b == null) return;
            int next = (b.pager.getCurrentItem() + 1) % 3;
            b.pager.setCurrentItem(next, true);
            handler.postDelayed(this, 4200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Ui.edgeToEdge(this, false);
        Ui.onInsets(b.root, bars -> {
            Ui.setTopMargin(b.topRow, bars.top + Ui.dp(this, 6));
            b.sheetContent.setPadding(b.sheetContent.getPaddingLeft(), b.sheetContent.getPaddingTop(),
                    b.sheetContent.getPaddingRight(), bars.bottom + Ui.dp(this, 16));
        });

        buildDots();
        adapter = new PagerAdapter();
        b.pager.setAdapter(adapter);
        b.pager.setOffscreenPageLimit(2);
        b.pager.setPageTransformer((page, pos) -> {
            View phone = page.findViewById(R.id.phone);
            if (phone == null) return;
            float abs = Math.abs(pos);
            phone.setTranslationX(-pos * page.getWidth() * 0.35f);
            phone.setScaleX(1f - abs * 0.12f);
            phone.setScaleY(1f - abs * 0.12f);
            phone.setRotation(pos * -6f);
            phone.setAlpha(1f - abs * 0.6f);
        });
        b.pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                setDots(position, true);
                setTexts(position, true);
                adapter.animate(position);
                b.skip.animate().alpha(position == 2 ? 0f : 1f).setDuration(200).start();
                b.skip.setClickable(position != 2);
            }
        });
        View inner = b.pager.getChildAt(0);
        if (inner != null) {
            inner.setOnTouchListener((v, e) -> {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) userTouched = true;
                return false;
            });
        }

        setTexts(0, false);
        setDots(0, false);

        SpannableString have = new SpannableString(getString(R.string.have_account));
        int split = have.toString().indexOf('?') + 1;
        have.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.ink_2)), 0, split, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        have.setSpan(new android.text.style.UnderlineSpan(), split + 1, have.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        have.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.ink)), split, have.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.haveAccount.setText(have);

        b.skip.setOnClickListener(v -> {
            userTouched = true;
            b.pager.setCurrentItem(2, true);
        });
        b.createAccount.setOnClickListener(v -> open(SignupActivity.class));
        b.haveAccount.setOnClickListener(v -> open(LoginActivity.class));
        Anim.pressAll(b.createAccount, b.haveAccount);

        b.sheet.setTranslationY(Ui.dp(this, 320));
        b.sheet.animate().translationY(0).setDuration(800).setStartDelay(150).setInterpolator(Anim.EMPHASIZED).start();
        b.pager.setAlpha(0f);
        b.pager.animate().alpha(1f).setDuration(700).setStartDelay(100).start();
        b.pager.post(() -> adapter.animate(0));
        handler.postDelayed(auto, 4500);
    }

    private void open(Class<?> cls) {
        userTouched = true;
        new com.subwatch.app.data.Prefs(this).setOnboardingSeen(true);
        Intent i = new Intent(this, cls);
        ActivityOptionsCompat opts = ActivityOptionsCompat.makeSceneTransitionAnimation(this,
                Pair.create(b.sheetBg, "auth_sheet"));
        startActivity(i, opts.toBundle());
    }

    private void buildDots() {
        for (int i = 0; i < 3; i++) {
            View d = new View(this);
            d.setBackgroundResource(R.drawable.bg_dot);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 7), Ui.dp(this, 7));
            lp.setMarginEnd(Ui.dp(this, 6));
            b.dots.addView(d, lp);
            dots[i] = d;
        }
    }

    private void setDots(int sel, boolean animate) {
        for (int i = 0; i < 3; i++) {
            View d = dots[i];
            int target = Ui.dp(this, i == sel ? 26 : 7);
            float alpha = i == sel ? 1f : 0.35f;
            if (!animate) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) d.getLayoutParams();
                lp.width = target;
                d.setLayoutParams(lp);
                d.setAlpha(alpha);
                continue;
            }
            ValueAnimator a = ValueAnimator.ofInt(d.getWidth(), target);
            a.setDuration(380);
            a.setInterpolator(Anim.EMPHASIZED);
            a.addUpdateListener(an -> {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) d.getLayoutParams();
                lp.width = (int) an.getAnimatedValue();
                d.setLayoutParams(lp);
            });
            a.start();
            d.animate().alpha(alpha).setDuration(300).start();
        }
    }

    private void setTexts(int pos, boolean animate) {
        String[] titles = getResources().getStringArray(R.array.onb_titles);
        String[] subs = getResources().getStringArray(R.array.onb_subtitles);
        if (!animate) {
            b.title.setText(titles[pos]);
            b.subtitle.setText(subs[pos]);
            return;
        }
        swap(b.title, titles[pos], 0);
        swap(b.subtitle, subs[pos], 60);
    }

    private void swap(TextView tv, String text, long delay) {
        tv.animate().alpha(0f).translationY(-Ui.dp(this, 10)).setDuration(160).setStartDelay(delay)
                .withEndAction(() -> {
                    tv.setText(text);
                    tv.setTranslationY(Ui.dp(this, 14));
                    tv.animate().alpha(1f).translationY(0).setDuration(420).setStartDelay(0)
                            .setInterpolator(Anim.EMPHASIZED).start();
                }).start();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private class PagerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private final RecyclerView.ViewHolder[] holders = new RecyclerView.ViewHolder[3];

        @Override
        public int getItemViewType(int position) {
            return position;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            int layout = viewType == 0 ? R.layout.page_onboard_1 : viewType == 1 ? R.layout.page_onboard_2 : R.layout.page_onboard_3;
            View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
            return new RecyclerView.ViewHolder(v) {
            };
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int position) {
            holders[position] = h;
        }

        @Override
        public int getItemCount() {
            return 3;
        }

        void animate(int position) {
            RecyclerView.ViewHolder h = holders[position];
            if (h == null) return;
            View root = h.itemView;
            View phone = root.findViewById(R.id.phone);
            phone.setTranslationY(Ui.dp(root.getContext(), 70));
            phone.animate().translationY(0).setDuration(800).setInterpolator(Anim.EMPHASIZED).start();
            if (position == 0) {
                View notif = root.findViewById(R.id.notif);
                notif.setTranslationY(-Ui.dp(root.getContext(), 70));
                notif.setAlpha(0f);
                notif.setScaleX(0.85f);
                notif.setScaleY(0.85f);
                notif.animate().translationY(0).alpha(1f).scaleX(1f).scaleY(1f).setDuration(750).setStartDelay(350)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(1.4f)).start();
            } else {
                View card = root.findViewById(R.id.floatCard);
                float dir = position == 1 ? -1f : 1f;
                card.setTranslationX(dir * Ui.dp(root.getContext(), 140));
                card.setAlpha(0f);
                card.setRotation(dir * 8f);
                card.animate().translationX(0).alpha(1f).rotation(0).setDuration(800).setStartDelay(380)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(1.3f))
                        .withEndAction(() -> Anim.float_(card, 5, 1800, 0)).start();
            }
        }
    }
}