package com.hydrogen.core;

import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.exception.CommonException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CommonExceptionTest {

    @Test
    void commonFactoryUsesDefaultErrorMessage() {
        CommonException exception = CommonException.instance(ErrorCode.NOT_FOUND);

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);
        assertThat(exception.getMessage()).isEqualTo(ErrorCode.NOT_FOUND.message());
    }

    @Test
    void specificErrorCodeProvidesBusinessMessage() {
        CommonException exception = CommonException.instance(ErrorCode.ACCOUNT_ALREADY_EXISTS);

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        assertThat(exception.getErrorCode().code()).isEqualTo("10009");
        assertThat(exception.getMessage()).isEqualTo("账号已存在");
    }

    @Test
    void genericFactorySupportsBusinessErrorCode() {
        CommonException exception = CommonException.instance(ErrorCode.FORBIDDEN);

        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.FORBIDDEN);
        assertThat(exception.getMessage()).isEqualTo(ErrorCode.FORBIDDEN.message());
    }
}
