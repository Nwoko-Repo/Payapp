package com.example.payapp;

import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.IsoType;
import com.solab.iso8583.IsoValue;
import com.solab.iso8583.MessageFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.Arrays;

public class TestClient {

    public static void main(String[] args){

        try{
            //Load IsoMessage file
            MessageFactory<IsoMessage> mf = new MessageFactory<>();
            mf.setConfigPath("j8583.xml");

            // Form ISO message request
            IsoMessage iso = mf.newMessage(0x0100);

            iso.setField(2, new IsoValue<>(IsoType.LLVAR, "5399831234567890"));
            iso.setField(3, new IsoValue<>(IsoType.NUMERIC, "000000", 6));
            iso.setField(4, new IsoValue<>(IsoType.AMOUNT, "000000000050"));
            iso.setField(7, new IsoValue<>(IsoType.DATE12, "260412081900"));
            iso.setField(11, new IsoValue<>(IsoType.NUMERIC, "123456", 6));
            iso.setField(12, new IsoValue<>(IsoType.TIME, "090000", 6));
            iso.setField(13, new IsoValue<>(IsoType.DATE4, "0412", 4));
            iso.setField(14, new IsoValue<>(IsoType.DATE_EXP, "1129", 4));
            iso.setField(18, new IsoValue<>(IsoType.NUMERIC, "1234", 4));
            iso.setField(22, new IsoValue<>(IsoType.NUMERIC, "123", 3));
            iso.setField(25, new IsoValue<>(IsoType.NUMERIC, "12", 2));
            iso.setField(28, new IsoValue<>(IsoType.ALPHA, "D00000100", 9));
            iso.setField(32, new IsoValue<>(IsoType.LLVAR, "72525712"));
            iso.setField(37, new IsoValue<>(IsoType.ALPHA, "123456789012", 12));
            iso.setField(41, new IsoValue<>(IsoType.ALPHA, "2HIG1234", 8));
            iso.setField(42, new IsoValue<>(IsoType.ALPHA, "2HIG123428532", 15));
            iso.setField(43, new IsoValue<>(IsoType.ALPHA, "44B FEMI OKUNN STREET LAGOS NG", 40));
            iso.setField(49, new IsoValue<>(IsoType.NUMERIC, "123", 3));
            iso.setField(123, new IsoValue<>(IsoType.LLVAR, "INFO123", 7));

//            byte[] message = iso.writeData();
//            byte[] macEnc = calculateMac(message, hexStringToByteArray("23167457124234352316745712423435"));
//            iso.setField(128, new IsoValue<>(IsoType.BINARY, macEnc, macEnc.length));
//            System.out.println(macEnc.length);

            System.out.println(">>>.................");

            // Form TCP connection via port 5000
            Socket socket = new Socket("localhost", 4001);
            socket.setSoTimeout(40000);

            OutputStream out = socket.getOutputStream();
            InputStream in = socket.getInputStream();

            byte[] isoData = iso.writeData();

            ByteBuffer buffer = ByteBuffer.allocate(2 + isoData.length);
            buffer.putShort((short) isoData.length);
            buffer.put(isoData);

            out.write(buffer.array());
            out.flush();

            System.out.println("====.................");

            byte[] respBuffer = new byte[2048];
            int read = in.read(respBuffer);

            ByteBuffer bb = ByteBuffer.wrap(respBuffer, 0, read);

            //Header length
            int length = bb.getShort();

            System.out.println("Length: " + length + ", Read: " + read);

            //Make sure complete response data is received
            if (read < length + 2) {
                throw new RuntimeException("Incomplete response");
            }

            byte[] isoResponse = new byte[length];
            bb.get(isoResponse);

            IsoMessage response = mf.parseMessage(isoResponse, 0);

            String responseCode = response.getObjectValue(39).toString();
            System.out.println("Response Code: " + responseCode);

            socket.close();
        }catch (Throwable th){
            th.printStackTrace();
        }

    }

    private static byte[] calculateMac(byte[] data, byte[] key) throws Exception {

        byte[] padded = padToBlockSize(data, 8);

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
