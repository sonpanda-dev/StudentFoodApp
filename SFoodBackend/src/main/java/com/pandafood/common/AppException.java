package com.pandafood.common;

public class AppException extends BusinessException {

    public AppException(ErrorCode errorCode) {
        super(errorCode);
    }

    public AppException(ErrorCode errorCode, String customMessage) {
        super(errorCode, customMessage);
    }
}
