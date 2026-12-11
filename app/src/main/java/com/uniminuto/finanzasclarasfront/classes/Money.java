package com.uniminuto.finanzasclarasfront.classes;

import java.text.NumberFormat;
import java.util.Locale;

/** Utilidades para montos en pesos colombianos (sin decimales) */
public class Money {

    public static final long MAX_AMOUNT = 999_999_999_999L;

    private Money() { }

    /**
     * Convierte el texto a pesos. Acepta "50000", "50.000" o "$ 50.000".
     * Devuelve -1 si no es un número válido.
     */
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

    /** 4200000 -> "$ 4.200.000"  ·  -50000 -> "-$ 50.000" */
    public static String format(long amount) {
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
        return (amount < 0 ? "-$ " : "$ ") + nf.format(Math.abs(amount));
    }
}
