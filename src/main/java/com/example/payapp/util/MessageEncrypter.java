package com.example.payapp.util;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Arrays;

@Component
public class MessageEncrypter {
    private final Environment env;

    public MessageEncrypter(Environment env) {
        this.env = env;
    }

    public   byte[] calculateMac(byte[] data) {

        try {
            byte[] padded = padToBlockSize(data, 8);

            byte[] key = hexStringToByteArray(env.getProperty("message.encryption.key"));

            Cipher enc = Cipher.getInstance("DES/ECB/NoPadding");
            Cipher dec = Cipher.getInstance("DES/ECB/NoPadding");

            byte[] key1 = Arrays.copyOfRange(key, 0, 8);
            byte[] key2 = Arrays.copyOfRange(key, 8, 16);
            byte[] key3 = key.length >= 24 ? Arrays.copyOfRange(key, 16, 24) : key1;

            SecretKeySpec k1 = new SecretKeySpec(key1, "DES");
            SecretKeySpec k2 = new SecretKeySpec(key2, "DES");
            SecretKeySpec k3 = new SecretKeySpec(key3, "DES");

            byte[] block = new byte[8];

            for (int i = 0; i < padded.length; i += 8) {
                for (int j = 0; j < 8; j++) {
                    block[j] ^= padded[i + j];
                }

                enc.init(Cipher.ENCRYPT_MODE, k1);
                block = enc.doFinal(block);
            }

            dec.init(Cipher.DECRYPT_MODE, k2);
            block = dec.doFinal(block);

            enc.init(Cipher.ENCRYPT_MODE, k3);
            block = enc.doFinal(block);

            return Arrays.copyOf(block, 8);
        }catch (Throwable th){
            th.printStackTrace();
        }
        return new byte[0];
    }

    private static byte[] padToBlockSize(byte[] data, int blockSize) {
        int remainder = data.length % blockSize;

        if (remainder == 0) {
            return data;
        }

        int paddedLength = data.length + (blockSize - remainder);
        byte[] padded = new byte[paddedLength];

        System.arraycopy(data, 0, padded, 0, data.length);

        return padded;
    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];

        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
}
