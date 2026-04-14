package com.example.payapp.service;

import com.example.payapp.util.IsoParser;
import com.example.payapp.util.MessageEncrypter;
import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.IsoType;
import com.solab.iso8583.IsoValue;
import org.springframework.stereotype.Service;

@Service
public class IsoProcessorService {
    private final IsoParser parser;
    private MessageEncrypter encrypter;

    public IsoProcessorService(IsoParser parser, MessageEncrypter encrypter){
        this.parser = parser;
        this.encrypter = encrypter;
    }

    public byte[] process(byte[] requestBytes) {

        try {
            System.out.println("Received request bytes: " + requestBytes.length);
            IsoMessage request = parser.parse(requestBytes);

            validate(request);

            IsoMessage response = buildResponse(request);

            return parser.build(response);

        } catch (Throwable e) {
            System.out.println("Something went wrong.");
            e.printStackTrace();

            //Return a 96 error message, else 0 byte
            try {
                IsoMessage errorResponse = parser.createResponse(0x0110);
                errorResponse.setField(39, new IsoValue<>(IsoType.ALPHA, "96", 2)); // System error
                return parser.build(errorResponse);
            } catch (Exception ex) {
                ex.printStackTrace();
                return new byte[0];
            }
        }
    }

    private void validate(IsoMessage msg) {

        if (msg.getObjectValue(2) == null)
            throw new RuntimeException("Missing PAN");

        if (msg.getObjectValue(4) == null)
            throw new RuntimeException("Missing Amount");

        double amount = Double.parseDouble(msg.getObjectValue(4).toString());

        if (amount <= 0)
            throw new RuntimeException("Invalid Amount");
    }

    private IsoMessage buildResponse(IsoMessage request) {

        IsoMessage response = parser.createResponse(0x0110);

        response.setField(2, request.getField(2));   // PAN
        response.setField(3, request.getField(3));   // Processing Code
        response.setField(4, request.getField(4));   // Amount
        response.setField(11, request.getField(11)); // STAN
        response.setField(12, request.getField(12)); // Trans Time
        response.setField(13, request.getField(13)); // Trans Date
        response.setField(14, request.getField(14)); // Exp Date
        response.setField(18, request.getField(18)); // Merch type
        response.setField(22, request.getField(22)); // Entry mode
        response.setField(25, request.getField(25)); // POS condition
        response.setField(28, request.getField(28)); // Trans fee amount
        response.setField(32, request.getField(32)); // Acquirer Institution ID
        response.setField(37, request.getField(37)); // RRN
        response.setField(41, request.getField(41)); // Card terminal ID
        response.setField(42, request.getField(42)); // Card ID Code
        response.setField(43, request.getField(43)); // Card name/location
        response.setField(49, request.getField(49)); // Tran currency code
        response.setField(123, request.getField(123)); // Tran currency code

//        byte[] encryptedData = (byte[]) request.getField(128).getValue();
//        request.removeFields(128);
//        byte[] responseBytes = parser.build(request);
//
//        byte[] mac = this.encrypter.calculateMac(responseBytes);
//
//        if (!Arrays.equals(encryptedData, mac)) {
//            throw new SecurityException("Invalid data");
//        }

//        response.setField(128, new IsoValue<>(IsoType.BINARY, mac, mac.length)); // Tran currency code

        double actualAmount = Double.parseDouble(request.getObjectValue(4).toString());

        System.out.println(actualAmount);
        //Allow if less than or equal to 100, else decline
        if (actualAmount <= 100.00) {
            response.setField(39, new IsoValue<>(IsoType.ALPHA, "00", 2));
        } else {
            response.setField(39, new IsoValue<>(IsoType.ALPHA, "05", 2));
        }

        return response;
    }


}
