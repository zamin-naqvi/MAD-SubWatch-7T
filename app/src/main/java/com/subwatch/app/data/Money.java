package com.subwatch.app.data;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Money {

    public static final String[] CODES = {"PKR", "USD", "EUR", "GBP", "INR", "AED", "SAR"};
    public static final String[] NAMES = {
            "Pakistani Rupee", "US Dollar", "Euro", "British Pound", "Indian Rupee", "UAE Dirham", "Saudi Riyal"
    };

    public static String symbol(String code) {
        if (code == null) return "Rs ";
        switch (code) {
            case "USD":
                return "$";
            case "EUR":
                return "\u20AC";
            case "GBP":
                return "\u00A3";
            case "INR":
                return "\u20B9";
            case "AED":
                return "AED ";
            case "SAR":
                return "SAR ";
            default:
                return "Rs ";
        }
    }

    private static DecimalFormat fmt(String pattern) {
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.US));
    }

    public static String format(double amount, String code) {
        boolean whole = Math.abs(amount - Math.rint(amount)) < 0.005;
        return symbol(code) + fmt(whole ? "#,##0" : "#,##0.00").format(amount);
    }

    public static String formatFull(double amount, String code) {
        return symbol(code) + fmt("#,##0.00").format(amount);
    }

    public static String compact(double amount, String code) {
        if (amount >= 1_000_000) return symbol(code) + fmt("0.#").format(amount / 1_000_000) + "M";
        if (amount >= 10_000) return symbol(code) + fmt("0.#").format(amount / 1000) + "k";
        return format(amount, code);
    }

    public static String number(double amount) {
        boolean whole = Math.abs(amount - Math.rint(amount)) < 0.005;
        return fmt(whole ? "#,##0" : "#,##0.00").format(amount);
    }
}
