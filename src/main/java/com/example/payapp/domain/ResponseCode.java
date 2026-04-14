package com.example.payapp.domain;

public enum ResponseCode {
    APPROVED("00"),
    DECLINED("05"),
    INVALID_TRANSACTION("12"),
    SYSTEM_ERROR("96");

    private final String code;

    ResponseCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

