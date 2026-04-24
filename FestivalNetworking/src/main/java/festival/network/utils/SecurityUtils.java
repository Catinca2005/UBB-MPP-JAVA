package festival.network.utils;

import java.util.Base64;

/**
 * Utility class for basic security operations.
 * Handles the encoding and decoding of sensitive credentials during raw TCP network transmission
 * to prevent plain-text exposure.
 */
public class SecurityUtils {

    /**
     * Encodes a plain-text string into a Base64 format.
     */
    public static String encode(String text) {
        if (text == null) return null;
        return Base64.getEncoder().encodeToString(text.getBytes());
    }

    /**
     * Decodes a Base64 encoded string back to plain-text.
     */
    public static String decode(String encodedText) {
        if (encodedText == null) return null;
        byte[] decodedBytes = Base64.getDecoder().decode(encodedText);
        return new String(decodedBytes);
    }
}