package com.example.payapp.domain;

public class Transaction {
    private String pan;
    private String processingCode;
    private long amount;
    private String tnxDateTime;
    private String stan;
    private String tnxTime;
    private String tnxDate;
    private String expDate;
    private String merchType;
    private String entryMode;
    private String posCondition;
    private String txnFee;
    private String acquirerId;
    private String rrn;
    private String cardTermId;
    private String cardIdCode;
    private String cardName;
    private String trxCurrency;
    private String postDataCode;
    private String responseCode;

    public String getPan() {
        return pan;
    }

    public String getTnxTime() {
        return tnxTime;
    }

    public void setTnxTime(String tnxTime) {
        this.tnxTime = tnxTime;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getProcessingCode() {
        return processingCode;
    }

    public void setProcessingCode(String processingCode) {
        this.processingCode = processingCode;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public String getStan() {
        return stan;
    }

    public void setStan(String stan) {
        this.stan = stan;
    }

    public String getTnxDateTime() {
        return tnxDateTime;
    }

    public void setDateTnxTime(String tnxTime) {
        this.tnxDateTime = tnxTime;
    }

    public String getTnxDate() {
        return tnxDate;
    }

    public void setTnxDate(String tnxDate) {
        this.tnxDate = tnxDate;
    }

    public String getExpDate() {
        return expDate;
    }

    public void setExpDate(String expDate) {
        this.expDate = expDate;
    }

    public String getMerchType() {
        return merchType;
    }

    public void setMerchType(String merchType) {
        this.merchType = merchType;
    }

    public String getEntryMode() {
        return entryMode;
    }

    public void setEntryMode(String entryMode) {
        this.entryMode = entryMode;
    }

    public String getPosCondition() {
        return posCondition;
    }

    public void setPosCondition(String posCondition) {
        this.posCondition = posCondition;
    }

    public String getTxnFee() {
        return txnFee;
    }

    public void setTxnFee(String txnFee) {
        this.txnFee = txnFee;
    }

    public String getAcquirerId() {
        return acquirerId;
    }

    public void setAcquirerId(String acquirerId) {
        this.acquirerId = acquirerId;
    }

    public String getRrn() {
        return rrn;
    }

    public void setRrn(String rrn) {
        this.rrn = rrn;
    }

    public String getCardTermId() {
        return cardTermId;
    }

    public void setCardTermId(String cardTermId) {
        this.cardTermId = cardTermId;
    }

    public String getCardIdCode() {
        return cardIdCode;
    }

    public void setCardIdCode(String cardIdCode) {
        this.cardIdCode = cardIdCode;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public String getTrxCurrency() {
        return trxCurrency;
    }

    public void setTrxCurrency(String trxCurrency) {
        this.trxCurrency = trxCurrency;
    }

    public String getPostDataCode() {
        return postDataCode;
    }

    public void setPostDataCode(String postDataCode) {
        this.postDataCode = postDataCode;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "pan='" + pan + '\'' +
                ", processingCode='" + processingCode + '\'' +
                ", amount=" + amount +
                ", stan='" + stan + '\'' +
                ", tnxTime='" + tnxDateTime + '\'' +
                ", tnxDate='" + tnxDate + '\'' +
                ", expDate='" + expDate + '\'' +
                ", merchType='" + merchType + '\'' +
                ", entryMode='" + entryMode + '\'' +
                ", posCondition='" + posCondition + '\'' +
                ", txnFee='" + txnFee + '\'' +
                ", acquirerId='" + acquirerId + '\'' +
                ", rrn='" + rrn + '\'' +
                ", cardTermId='" + cardTermId + '\'' +
                ", cardIdCode='" + cardIdCode + '\'' +
                ", cardName='" + cardName + '\'' +
                ", trxCurrency='" + trxCurrency + '\'' +
                ", postDataCode='" + postDataCode + '\'' +
                ", responseCode='" + responseCode + '\'' +
                '}';
    }
}
