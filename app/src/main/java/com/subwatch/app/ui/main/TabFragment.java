package com.subwatch.app.ui.main;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import com.subwatch.app.R;
import com.subwatch.app.data.Subscription;
import com.subwatch.app.data.SubscriptionRepository;
import com.subwatch.app.data.UserProfile;
import com.subwatch.app.ui.detail.DetailActivity;
import com.subwatch.app.ui.edit.EditActivity;
import com.subwatch.app.util.Ui;

import java.util.List;

import eightbitlab.com.blurview.BlurTarget;
import eightbitlab.com.blurview.BlurView;

public abstract class TabFragment extends Fragment {

    protected boolean animateNext = true;

    public abstract void onShown();

    protected SubscriptionRepository repo() {
        return SubscriptionRepository.get();
    }

    protected List<Subscription> subs() {
        return repo().current();
    }

    protected UserProfile profile() {
        return repo().currentProfile();
    }

    protected String currency() {
        return profile().currency;
    }

    protected void chrome(View root, BlurTarget target, NestedScrollView scroll, View content,
                          View topEdge, BlurView topEdgeBlur, View topBar, BlurView... glass) {
        Ui.blur(topEdgeBlur, target, 18f, ContextCompat.getColor(requireContext(), R.color.glass_bar));
        for (BlurView g : glass) Ui.glass(g, target);
        Ui.onInsets(root, bars -> {
            int top = bars.top;
            Ui.setTopMargin(topBar, top + Ui.dp(requireContext(), 8));
            Ui.setHeight(topEdge, top + Ui.dp(requireContext(), 96));
            content.setPadding(content.getPaddingLeft(), top + Ui.dp(requireContext(), 80),
                    content.getPaddingRight(), bars.bottom + Ui.dp(requireContext(), 112));
        });
        if (scroll != null) {
            scroll.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, x, y, ox, oy) -> {
                float t = Math.min(1f, y / (float) Ui.dp(requireContext(), 40));
                topEdge.setAlpha(0.35f + 0.65f * t);
                MainActivity a = (MainActivity) getActivity();
                if (a != null) a.onChildScroll(y - oy);
            });
            topEdge.setAlpha(0.35f);
        }
    }

    protected void openDetail(Subscription s, @Nullable View shared) {
        Intent i = new Intent(requireContext(), DetailActivity.class);
        i.putExtra(DetailActivity.EXTRA_ID, s.getId());
        i.putExtra(DetailActivity.EXTRA_NAME, s.getName());
        if (shared != null) {
            shared.animate().cancel();
            shared.setScaleX(1f);
            shared.setScaleY(1f);
            String name = "hero_" + s.id;
            shared.setTransitionName(name);
            i.putExtra(DetailActivity.EXTRA_TRANSITION, name);
            ActivityOptionsCompat o = ActivityOptionsCompat.makeSceneTransitionAnimation(requireActivity(), shared, name);
            startActivity(i, o.toBundle());
        } else {
            startActivity(i);
        }
    }

    protected void openEditor(@Nullable Subscription s, @Nullable View shared) {
        openEditor(s, shared, ContextCompat.getColor(requireContext(), R.color.ink));
    }

    protected void openEditor(@Nullable Subscription s, @Nullable View shared, int startColor) {
        Intent i = new Intent(requireContext(), EditActivity.class);
        if (s != null) i.putExtra(EditActivity.EXTRA_ID, s.id);
        if (shared != null) {
            shared.animate().cancel();
            shared.setScaleX(1f);
            shared.setScaleY(1f);
            shared.setTransitionName("editor");
            i.putExtra(EditActivity.EXTRA_TRANSITION, "editor");
            i.putExtra(EditActivity.EXTRA_START_COLOR, startColor);
            ActivityOptionsCompat o = ActivityOptionsCompat.makeSceneTransitionAnimation(requireActivity(), shared, "editor");
            startActivity(i, o.toBundle());
        } else {
            startActivity(i);
        }
    }

    protected MainActivity main() {
        return (MainActivity) requireActivity();
    }

    protected static void clearChildren(ViewGroup g) {
        g.removeAllViews();
    }
}
