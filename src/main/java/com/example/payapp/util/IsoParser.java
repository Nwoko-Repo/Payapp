package com.example.payapp.util;

import com.solab.iso8583.IsoMessage;
import com.solab.iso8583.MessageFactory;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class IsoParser {
    private MessageFactory<IsoMessage> factory;

    @PostConstruct
    public void init() throws Exception {
        factory = new MessageFactory<>();
        factory.setConfigPath("j8583.xml");
        factory.setUseBinaryBitmap(false);

    }

    public IsoMessage parse(byte[] data) throws Exception {
        return factory.parseMessage(data, 0);
    }

    public byte[] build(IsoMessage msg) {
        return msg.writeData();
    }

    public IsoMessage createResponse(int mti) {
        return factory.newMessage(mti);
    }
}
