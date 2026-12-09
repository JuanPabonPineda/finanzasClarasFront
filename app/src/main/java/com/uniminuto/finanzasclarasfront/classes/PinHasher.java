package com.uniminuto.finanzasclarasfront.classes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PinHasher {

    private PinHasher() { }

    /**
     * Devuelve el hash SHA-256 del PIN en hexadecimal
     * @param pin
     * @return
     */
    public static String hash(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest(pin.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : result) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /**
     * Compara el PIN con el hash guardado
     * @param pin
     * @param expectedHash
     * @return
     */
    public static boolean matches(String pin, String expectedHash) {
        return hash(pin).equals(expectedHash);
    }
}