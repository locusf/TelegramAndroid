package org.telegram.messenger.forkgram;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

public final class QuietChatOwner {
    private QuietChatOwner() {
    }

    public static boolean allows(long userId, boolean testBackend, String expectedHash) {
        if (userId <= 0 || testBackend || expectedHash == null || expectedHash.length() != 64) {
            return false;
        }
        try {
            byte[] id = Long.toString(userId).getBytes(StandardCharsets.US_ASCII);
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(id);
            return expectedHash.equals(String.format(Locale.ROOT, "%064x", new BigInteger(1, digest)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
