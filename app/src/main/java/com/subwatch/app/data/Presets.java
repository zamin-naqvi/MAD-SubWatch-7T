package com.subwatch.app.data;

import com.subwatch.app.R;

import java.util.Arrays;
import java.util.List;

public class Presets {

    public static class Service {
        public final String key;
        public final String name;
        public final int cardColor;
        public final int logoBg;
        public final int logoFg;
        public final int icon;
        public final String letter;
        public final String category;
        public final String plan;
        public final double price;

        Service(String key, String name, int cardColor, int logoBg, int logoFg, int icon, String letter,
                String category, String plan, double price) {
            this.key = key;
            this.name = name;
            this.cardColor = cardColor;
            this.logoBg = logoBg;
            this.logoFg = logoFg;
            this.icon = icon;
            this.letter = letter;
            this.category = category;
            this.plan = plan;
            this.price = price;
        }
    }

    public static final List<Service> ALL = Arrays.asList(
            new Service("netflix", "Netflix", 0xFFE50914, 0xFF000000, 0xFFE50914, R.drawable.si_netflix, "", Category.ENTERTAINMENT, "Standard", 1100),
            new Service("spotify", "Spotify", 0xFF1DB954, 0xFF191414, 0xFF1ED760, R.drawable.si_spotify, "", Category.MUSIC, "Individual", 349),
            new Service("youtube", "YouTube Premium", 0xFFFF0033, 0xFFFFFFFF, 0xFFFF0033, R.drawable.si_youtube, "", Category.ENTERTAINMENT, "Individual", 479),
            new Service("prime", "Amazon Prime", 0xFF00A8E1, 0xFF00A8E1, 0xFFFFFFFF, R.drawable.si_prime, "", Category.SHOPPING, "Personal", 899),
            new Service("disney", "Disney+", 0xFF10227A, 0xFF0E1E5B, 0xFFFFFFFF, 0, "D+", Category.ENTERTAINMENT, "Premium", 1200),
            new Service("chatgpt", "ChatGPT Plus", 0xFF10A37F, 0xFF000000, 0xFFFFFFFF, R.drawable.si_chatgpt, "", Category.PRODUCTIVITY, "Plus", 5600),
            new Service("claude", "Claude Pro", 0xFFD97757, 0xFFD97757, 0xFFFFFFFF, R.drawable.si_claude, "", Category.PRODUCTIVITY, "Pro", 5600),
            new Service("figma", "Figma", 0xFF1E1E1E, 0xFF000000, 0xFFFFFFFF, R.drawable.si_figma, "", Category.PRODUCTIVITY, "Professional", 4200),
            new Service("notion", "Notion", 0xFF2B2B2B, 0xFFFFFFFF, 0xFF000000, R.drawable.si_notion, "", Category.PRODUCTIVITY, "Plus", 2800),
            new Service("adobe", "Adobe Creative Cloud", 0xFFEB1000, 0xFFDA1F26, 0xFFFFFFFF, R.drawable.si_adobe, "", Category.PRODUCTIVITY, "All Apps", 8900),
            new Service("apple", "Apple Music", 0xFFFA2D48, 0xFFFA243C, 0xFFFFFFFF, R.drawable.si_apple, "", Category.MUSIC, "Individual", 299),
            new Service("google", "Google One", 0xFF4285F4, 0xFFFFFFFF, 0xFF4285F4, R.drawable.si_google, "", Category.CLOUD, "100 GB", 250),
            new Service("icloud", "iCloud+", 0xFF3693F3, 0xFF3693F3, 0xFFFFFFFF, R.drawable.si_icloud, "", Category.CLOUD, "50 GB", 150),
            new Service("microsoft", "Microsoft 365", 0xFFD83B01, 0xFFD83B01, 0xFFFFFFFF, R.drawable.si_microsoft, "", Category.PRODUCTIVITY, "Personal", 1700),
            new Service("dropbox", "Dropbox", 0xFF0061FF, 0xFF0061FF, 0xFFFFFFFF, R.drawable.si_dropbox, "", Category.CLOUD, "Plus", 3300),
            new Service("discord", "Discord Nitro", 0xFF5865F2, 0xFF5865F2, 0xFFFFFFFF, R.drawable.si_discord, "", Category.GAMING, "Nitro", 2800),
            new Service("xbox", "Xbox Game Pass", 0xFF107C10, 0xFF107C10, 0xFFFFFFFF, R.drawable.si_xbox, "", Category.GAMING, "Ultimate", 4200),
            new Service("playstation", "PlayStation Plus", 0xFF003791, 0xFF003791, 0xFFFFFFFF, R.drawable.si_playstation, "", Category.GAMING, "Essential", 2500),
            new Service("linkedin", "LinkedIn Premium", 0xFF0A66C2, 0xFF0A66C2, 0xFFFFFFFF, R.drawable.si_linkedin, "", Category.PRODUCTIVITY, "Career", 8300),
            new Service("github", "GitHub Copilot", 0xFF24292F, 0xFF24292F, 0xFFFFFFFF, R.drawable.si_github, "", Category.PRODUCTIVITY, "Pro", 2800),
            new Service("twitch", "Twitch Turbo", 0xFF9146FF, 0xFF9146FF, 0xFFFFFFFF, R.drawable.si_twitch, "", Category.ENTERTAINMENT, "Turbo", 3000),
            new Service("duolingo", "Duolingo Super", 0xFF58CC02, 0xFF58CC02, 0xFFFFFFFF, R.drawable.si_duolingo, "", Category.EDUCATION, "Super", 1200),
            new Service("coursera", "Coursera Plus", 0xFF0056D2, 0xFF0056D2, 0xFFFFFFFF, R.drawable.si_coursera, "", Category.EDUCATION, "Monthly", 16500),
            new Service("gym", "Gym membership", 0xFFFF7A45, 0xFFFF7A45, 0xFFFFFFFF, R.drawable.ph_barbell, "", Category.FITNESS, "Standard", 5000)
    );

    public static Service match(String name) {
        if (name == null) return null;
        String n = name.trim().toLowerCase();
        if (n.length() < 3) return null;
        for (Service s : ALL) {
            String full = s.name.toLowerCase();
            String first = full.split(" ")[0];
            if (n.equals(full) || n.equals(first) || n.startsWith(full) || n.startsWith(first + " ") || full.startsWith(n)) return s;
        }
        return null;
    }
    public static Service find(String key) {
        if (key == null || key.isEmpty()) return null;
        for (Service s : ALL) {
            if (s.key.equals(key)) return s;
        }
        return null;
    }

    public static final int[] SWATCHES = {
            0xFF121316, 0xFF8E7CF8, 0xFF6FA8FF, 0xFF34C9A6, 0xFF1DB954, 0xFFFFC94D,
            0xFFFF9F5A, 0xFFFF6584, 0xFFE50914, 0xFF0A66C2, 0xFF9146FF, 0xFF6C7A93
    };
}
