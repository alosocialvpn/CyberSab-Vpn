package com.cybersabvpn.sabdevz.utils;

import android.util.Log;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypt and decrypt messages using AES 256 bit encryption.
 * Output is encoded as Chinese characters for obfuscation.
 * Uses 12-bit packing to make the result shorter.
 */
public final class c_00 {

    private static final String TAG = "AESHelper";
    private static final String AES_MODE = "AES/CBC/PKCS7Padding";
    private static final String CHARSET = "UTF-8";
    private static final String HASH_ALGORITHM = "SHA-256";

    private static final byte[] ivBytes = {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};

    public static boolean DEBUG_LOG_ENABLED = false;

    private static SecretKeySpec generateKey(final String password) throws NoSuchAlgorithmException, UnsupportedEncodingException {
        final MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        byte[] bytes = password.getBytes(CHARSET);
        digest.update(bytes, 0, bytes.length);
        byte[] key = digest.digest();
        return new SecretKeySpec(key, "AES");
    }

    /**
     * Encrypts and encodes message into Chinese characters.
     */
    public static String encrypt(final String password, String message) throws GeneralSecurityException {
        try {
            final SecretKeySpec key = generateKey(password);
            byte[] cipherText = encrypt(key, ivBytes, message.getBytes(CHARSET));

            // Convert bytes to Chinese characters
            return bytesToChinese(cipherText);
        } catch (UnsupportedEncodingException e) {
            if (DEBUG_LOG_ENABLED)
                Log.e(TAG, "UnsupportedEncodingException ", e);
            throw new GeneralSecurityException(e);
        }
    }

    public static byte[] encrypt(final SecretKeySpec key, final byte[] iv, final byte[] message) throws GeneralSecurityException {
        final Cipher cipher = Cipher.getInstance(AES_MODE);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        return cipher.doFinal(message);
    }

    /**
     * Decrypts a Chinese character encoded string.
     */
    public static String decrypt(final String password, String chineseCipherText) throws GeneralSecurityException {
        try {
            final SecretKeySpec key = generateKey(password);

            // Convert Chinese characters back to bytes
            byte[] decodedCipherText = chineseToBytes(chineseCipherText);
            byte[] decryptedBytes = decrypt(key, ivBytes, decodedCipherText);

            return new String(decryptedBytes, CHARSET);
        } catch (UnsupportedEncodingException e) {
            if (DEBUG_LOG_ENABLED)
                Log.e(TAG, "UnsupportedEncodingException ", e);
            throw new GeneralSecurityException(e);
        }
    }

    public static byte[] decrypt(final SecretKeySpec key, final byte[] iv, final byte[] decodedCipherText) throws GeneralSecurityException {
        final Cipher cipher = Cipher.getInstance(AES_MODE);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
        return cipher.doFinal(decodedCipherText);
    }

    /**
     * Maps each byte array to a Chinese character string (12 bits per character).
     * Makes the output string shorter than 1-byte-per-char.
     */
    /**
     * Maps bytes to Chinese characters (12 bits per character).
     * This makes the output string 33% shorter.
     */
    private static String bytesToChinese(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        int bitBuffer = 0;
        int bitCount = 0;
        for (byte b : bytes) {
            bitBuffer = (bitBuffer << 8) | (b & 0xFF);
            bitCount += 8;
            while (bitCount >= 12) {
                sb.append((char) (0x4E00 + ((bitBuffer >> (bitCount - 12)) & 0xFFF)));
                bitCount -= 12;
            }
        }
        if (bitCount > 0) {
            sb.append((char) (0x4E00 + ((bitBuffer << (12 - bitCount)) & 0xFFF)));
        }
        return sb.toString();
    }

    /**
     * Maps Chinese characters back to original bytes.
     */
    private static byte[] chineseToBytes(String chinese) {
        if (chinese == null || chinese.isEmpty()) return new byte[0];

        // Calculate byte length (AES is always multiple of 16)
        int totalBytes = (chinese.length() * 12) / 8;
        totalBytes = (totalBytes / 16) * 16;
        if (totalBytes == 0 && chinese.length() > 0) totalBytes = 16;

        byte[] bytes = new byte[totalBytes];
        int bitBuffer = 0;
        int bitCount = 0;
        int byteIdx = 0;
        for (int i = 0; i < chinese.length(); i++) {
            int val = chinese.charAt(i) - 0x4E00;
            bitBuffer = (bitBuffer << 12) | (val & 0xFFF);
            bitCount += 12;
            while (bitCount >= 8 && byteIdx < totalBytes) {
                bytes[byteIdx++] = (byte) ((bitBuffer >> (bitCount - 8)) & 0xFF);
                bitCount -= 8;
            }
        }
        return bytes;
    }

    private c_00() {}
}
