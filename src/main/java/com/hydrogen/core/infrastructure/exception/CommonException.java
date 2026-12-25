package com.hydrogen.core.infrastructure.exception;

import com.hydrogen.core.infrastructure.api.IError;
import lombok.Getter;

@Getter
public class CommonException extends RuntimeException {

    private final IError errorCode;

    public CommonException(IError errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
    }

    public CommonException(IError errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public static CommonException instance(IError errorCode) {
        return new CommonException(errorCode);
    }

    public static CommonException instance(IError errorCode, String message) {
        return new CommonException(errorCode, message);
    }

}
