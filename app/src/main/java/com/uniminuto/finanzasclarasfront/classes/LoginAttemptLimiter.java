package com.uniminuto.finanzasclarasfront.classes;

import android.content.Context;
import android.content.SharedPreferences;

public class LoginAttemptLimiter {

    private static final String PREFS = "login_limiter";
    private static final String KEY_FAILS = "failed_attempts";
    private static final String KEY_LOCK_UNTIL = "lock_until";

    public static final int MAX_ATTEMPTS = 3; // Máximos intentos
    public static final long LOCK_MS = 30_000;   // 30 segundos

    private final SharedPreferences prefs;

    public LoginAttemptLimiter(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** true si el ingreso está bloqueado en este momento */
    public boolean isLocked() {
        return getRemainingMs() > 0;
    }

    /** Milisegundos que faltan para desbloquear (0 si no está bloqueado) */
    public long getRemainingMs() {
        long lockUntil = prefs.getLong(KEY_LOCK_UNTIL, 0);
        return Math.max(0, lockUntil - System.currentTimeMillis());
    }

    /** Intentos que le quedan al usuario antes del bloqueo */
    public int getRemainingAttempts() {
        return MAX_ATTEMPTS - prefs.getInt(KEY_FAILS, 0);
    }

    /** Registra un intento fallido. Devuelve true si con este fallo se bloquea. */
    public boolean registerFailure() {
        int fails = prefs.getInt(KEY_FAILS, 0) + 1;
        if (fails >= MAX_ATTEMPTS) {
            prefs.edit()
                    .putInt(KEY_FAILS, 0)
                    .putLong(KEY_LOCK_UNTIL, System.currentTimeMillis() + LOCK_MS)
                    .apply();
            return true;
        }
        prefs.edit().putInt(KEY_FAILS, fails).apply();
        return false;
    }

    /** Reinicio reintentos cuando ingreso es exitoso */
    public void reset() {
        prefs.edit().putInt(KEY_FAILS, 0).putLong(KEY_LOCK_UNTIL, 0).apply();
    }
}