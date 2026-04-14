package com.example.payapp.service;

import com.example.payapp.domain.Transaction;
import com.solab.iso8583.IsoMessage;

import java.math.BigDecimal;

public class TransactionMapper {
    public static Transaction fromIso(IsoMessage iso) {
        Transaction tx = new Transaction();

        tx.setPan(iso.getObjectValue(2).toString());
        tx.setProcessingCode(iso.getObjectValue(3).toString());
        tx.setAmount(((BigDecimal) iso.getObjectValue(4)).longValue());
        tx.setDateTnxTime(iso.getObjectValue(7).toString());
        tx.setStan(iso.getObjectValue(11).toString());
        tx.setTnxTime(iso.getObjectValue(12).toString());
        tx.setTnxDate(iso.getObjectValue(13).toString());
        tx.setExpDate(iso.getObjectValue(14).toString());
        tx.setMerchType(iso.getObjectValue(18).toString());
        tx.setEntryMode(iso.getObjectValue(22).toString());
        tx.setPosCondition(iso.getObjectValue(25).toString());
        tx.setTxnFee(iso.getObjectValue(28).toString());
        tx.setAcquirerId(iso.getObjectValue(32).toString());
        tx.setRrn(iso.getObjectValue(37).toString());
        tx.setCardTermId(iso.getObjectValue(41).toString());
        tx.setCardIdCode(iso.getObjectValue(42).toString());
        tx.setCardName(iso.getObjectValue(43).toString());
        tx.setTrxCurrency(iso.getObjectValue(49).toString());
        tx.setPostDataCode(iso.getObjectValue(123).toString());
        return tx;
    }
}
