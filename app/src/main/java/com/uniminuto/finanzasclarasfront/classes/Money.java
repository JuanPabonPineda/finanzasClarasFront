package com.uniminuto.finanzasclarasfront.classes;

import java.text.NumberFormat;
import java.util.Locale;

public class Money {

    public static final long MAX_AMOUNT = 999_999_999_999L;

    private Money() { }

    public static long parse(String text) {
        if (text == null) return -1;
        String digits = text.replace("$", "").replace(".", "").replace(",", "").trim();
        if (!digits.matches("\\d{1,15}")) return -1;
        try {
            return Long.parseLong(digits);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String format(long amount) {
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
        return (amount < 0 ? "-$ " : "$ ") + nf.format(Math.abs(amount));
    }
}
