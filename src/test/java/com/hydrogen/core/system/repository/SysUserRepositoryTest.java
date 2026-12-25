package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysUserRepositoryTest {

    @Test
    @SuppressWarnings("unchecked")
    void findsUserByUsernameThroughRepositoryQuery() {
        SysUserMapper mapper = mock(SysUserMapper.class);
        SysUserEntity expected = new SysUserEntity();
        expected.setUsername("admin");
        when(mapper.selectOne(any(Wrapper.class), anyBoolean())).thenReturn(expected);
        SysUserRepository repository = repositoryWith(mapper);

        SysUserEntity result = repository.findByUsername("admin");

        assertThat(result).isSameAs(expected);
        verify(mapper).selectOne(any(Wrapper.class), anyBoolean());
    }

    @Test
    void exposesAuthorizationQueriesWithoutLeakingMapperToServices() {
        SysUserMapper mapper = mock(SysUserMapper.class);
        when(mapper.selectRoleCodes("user-001")).thenReturn(List.of("admin"));
        when(mapper.selectPermissionCodes("user-001")).thenReturn(List.of("system:user:list"));
        SysUserRepository repository = repositoryWith(mapper);

        assertThat(repository.findRoleCodes("user-001")).containsExactly("admin");
        assertThat(repository.findPermissionCodes("user-001")).containsExactly("system:user:list");
        verify(mapper).selectRoleCodes("user-001");
        verify(mapper).selectPermissionCodes("user-001");
    }

    private SysUserRepository repositoryWith(SysUserMapper mapper) {
        SysUserRepository repository = new SysUserRepository();
        ReflectionTestUtils.setField(repository, "baseMapper", mapper);
        return repository;
    }
}
