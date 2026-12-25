package com.hydrogen.core.infrastructure.api;

import com.hydrogen.core.infrastructure.exception.CommonException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageQueryTest {

    @Test
    void usesStableDefaults() {
        assertThat(PageQuery.of(null, null)).isEqualTo(new PageQuery(1, 20));
    }

    @Test
    void rejectsInvalidPageArguments() {
        assertThatThrownBy(() -> PageQuery.of(0, 20))
                .isInstanceOf(CommonException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.PARAM_INVALID);
        assertThatThrownBy(() -> PageQuery.of(1, 101))
                .isInstanceOf(CommonException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.PARAM_INVALID);
    }
}
