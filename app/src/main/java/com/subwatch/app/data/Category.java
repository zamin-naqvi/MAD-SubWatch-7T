package com.subwatch.app.data;

import com.subwatch.app.R;

import java.util.Arrays;
import java.util.List;

public class Category {

    public static final String ENTERTAINMENT = "entertainment";
    public static final String MUSIC = "music";
    public static final String PRODUCTIVITY = "productivity";
    public static final String CLOUD = "cloud";
    public static final String GAMING = "gaming";
    public static final String EDUCATION = "education";
    public static final String FITNESS = "fitness";
    public static final String NEWS = "news";
    public static final String SHOPPING = "shopping";
    public static final String UTILITIES = "utilities";
    public static final String OTHER = "other";

    public final String key;
    public final String label;
    public final int icon;
    public final int color;
    public final int tint;

    public Category(String key, String label, int icon, int color, int tint) {
        this.key = key;
        this.label = label;
        this.icon = icon;
        this.color = color;
        this.tint = tint;
    }

    public static final List<Category> ALL = Arrays.asList(
            new Category(ENTERTAINMENT, "Entertainment", R.drawable.ph_film_slate, 0xFFFFC94D, 0xFFFFF4D6),
            new Category(MUSIC, "Music", R.drawable.ph_music_notes, 0xFF34C9A6, 0xFFE1F7F1),
            new Category(PRODUCTIVITY, "Productivity", R.drawable.ph_briefcase, 0xFF8E7CF8, 0xFFEEEAFF),
            new Category(CLOUD, "Cloud", R.drawable.ph_cloud, 0xFF6FA8FF, 0xFFE6EFFF),
            new Category(GAMING, "Gaming", R.drawable.ph_game_controller, 0xFFFF6584, 0xFFFFE6EB),
            new Category(EDUCATION, "Education", R.drawable.ph_graduation_cap, 0xFFFF9F5A, 0xFFFFEEDF),
            new Category(FITNESS, "Fitness", R.drawable.ph_barbell, 0xFF2FB5D6, 0xFFE0F5FA),
            new Category(NEWS, "News", R.drawable.ph_newspaper, 0xFF9A9DAC, 0xFFEFF0F4),
            new Category(SHOPPING, "Shopping", R.drawable.ph_shopping_bag, 0xFFE58BD8, 0xFFFBE8F8),
            new Category(UTILITIES, "Utilities", R.drawable.ph_wrench, 0xFF6C7A93, 0xFFE9ECF2),
            new Category(OTHER, "Other", R.drawable.ph_squares_four, 0xFFB7BAC7, 0xFFF0F1F5)
    );

    public static Category of(String key) {
        for (Category c : ALL) {
            if (c.key.equals(key)) return c;
        }
        return ALL.get(ALL.size() - 1);
    }
}
