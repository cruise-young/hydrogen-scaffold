package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.SharedString;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hydrogen.core.system.entity.SysOperationLogEntity;
import com.hydrogen.core.system.mapper.SysOperationLogMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysOperationLogRepositoryTest {

    @Test
    @SuppressWarnings("unchecked")
    void queriesThroughMybatisPlusServiceAndNormalizesMinimumLimit() {
        SysOperationLogMapper mapper = mock(SysOperationLogMapper.class);
        SysOperationLogEntity expected = new SysOperationLogEntity();
        expected.setId("log-001");
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(expected));
        SysOperationLogRepository repository = new SysOperationLogRepository();
        ReflectionTestUtils.setField(repository, "baseMapper", mapper);

        List<SysOperationLogEntity> result = repository.findRecent("LOGIN", "admin", "登录", 0);

        assertThat(result).containsExactly(expected);
        ArgumentCaptor<Wrapper<SysOperationLogEntity>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(wrapperCaptor.capture());
        AbstractWrapper<?, ?, ?> wrapper = (AbstractWrapper<?, ?, ?>) wrapperCaptor.getValue();
        SharedString lastSql = (SharedString) ReflectionTestUtils.getField(wrapper, "lastSql");
        assertThat(lastSql).isNotNull();
        assertThat(lastSql.getStringValue()).contains("limit 1");
    }
}
