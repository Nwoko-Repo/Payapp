package com.example.payapp.service;

import com.example.payapp.domain.Response;
import com.example.payapp.domain.ResponseCode;
import com.example.payapp.domain.Transaction;
import com.example.payapp.util.IsoParser;
import com.example.payapp.util.MessageEncrypter;
import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.IsoType;
import com.solab.iso8583.IsoValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class IsoProcessorService {
    private static final Logger log = LoggerFactory.getLogger(IsoProcessorService.class);
    private final IsoParser parser;
    private MessageEncrypter encrypter;

    @Value("${max.amount}")
    Double maxAmount;

    public IsoProcessorService(IsoParser parser, MessageEncrypter encrypter){
        this.parser = parser;
        this.encrypter = encrypter;
    }

    public byte[] process(byte[] requestBytes) {

        try {
            log.info("Received request bytes: {}", requestBytes);
            IsoMessage request = parser.parse(requestBytes);

            validateRequest(request);

            //Map ISO request to business model
            Transaction txn = TransactionMapper.fromIso(request);
            Response responseObj = validateAmount(txn);

            IsoMessage response = buildResponse(request, responseObj);

            return parser.build(response);

        } catch (Throwable e) {
            log.error("Error processing: {} - {}", requestBytes, e);

            //Return a 96 error message, else 0 byte
            IsoMessage errorResponse = parser.createResponse(0x0110);
            errorResponse.setField(39, new IsoValue<>(IsoType.ALPHA, ResponseCode.SYSTEM_ERROR.getCode(), 2)); // System error
            return parser.build(errorResponse);

        }
    }

    private void validateRequest(IsoMessage msg) {

        if (!msg.hasField(2))
            throw new RuntimeException("Missing PAN");

        if (!msg.hasField(4))
            throw new RuntimeException("Missing Amount");

        double amount = Double.parseDouble(msg.getObjectValue(4).toString());

        if (amount <= 0)
            throw new RuntimeException("Invalid Amount");
    }

    private Response validateAmount(Transaction tnx) {

        double actualAmount = tnx.getAmount();

        if (actualAmount <= maxAmount) {
            return new Response(ResponseCode.APPROVED.name(), ResponseCode.APPROVED);
        } else {
            return new Response(ResponseCode.DECLINED.name(), ResponseCode.DECLINED);
        }
    }

    private IsoMessage buildResponse(IsoMessage request, Response responseObj) {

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
        response.setField(123, request.getField(123)); // Post data code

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

        response.setField(39, new IsoValue<>(IsoType.ALPHA, responseObj.getResponseCode().getCode(), 2));

        log.info("Response for: {} - {}", request, response);
        return response;
    }


}
