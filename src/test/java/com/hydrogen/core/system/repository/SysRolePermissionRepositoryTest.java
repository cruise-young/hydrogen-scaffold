package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hydrogen.core.system.entity.SysRolePermissionEntity;
import com.hydrogen.core.system.mapper.SysRolePermissionMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysRolePermissionRepositoryTest {

    @Test
    @SuppressWarnings("unchecked")
    void returnsPermissionIdsForRole() {
        SysRolePermissionEntity first = relation("permission-001");
        SysRolePermissionEntity second = relation("permission-002");
        SysRolePermissionMapper mapper = mock(SysRolePermissionMapper.class);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(first, second));
        SysRolePermissionRepository repository = new SysRolePermissionRepository();
        ReflectionTestUtils.setField(repository, "baseMapper", mapper);

        List<String> result = repository.findPermissionIdsByRoleId("role-001");

        assertThat(result).containsExactly("permission-001", "permission-002");
    }

    private SysRolePermissionEntity relation(String permissionId) {
        SysRolePermissionEntity relation = new SysRolePermissionEntity();
        relation.setPermissionId(permissionId);
        return relation;
    }
}
