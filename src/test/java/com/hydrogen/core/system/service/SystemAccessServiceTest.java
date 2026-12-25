package com.hydrogen.core.system.service;

import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.exception.CommonException;
import com.hydrogen.core.infrastructure.id.IdGenerator;
import com.hydrogen.core.system.dto.CreateRoleRequest;
import com.hydrogen.core.system.entity.SysRoleEntity;
import com.hydrogen.core.system.repository.SysPermissionRepository;
import com.hydrogen.core.system.repository.SysRolePermissionRepository;
import com.hydrogen.core.system.repository.SysRoleRepository;
import com.hydrogen.core.system.repository.SysUserRepository;
import com.hydrogen.core.system.repository.SysUserRoleRepository;
import com.hydrogen.core.system.service.impl.SystemAccessServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SystemAccessServiceTest {

    private final SysUserRepository userRepository = mock(SysUserRepository.class);
    private final SysRoleRepository roleRepository = mock(SysRoleRepository.class);
    private final SysPermissionRepository permissionRepository = mock(SysPermissionRepository.class);
    private final SysUserRoleRepository userRoleRepository = mock(SysUserRoleRepository.class);
    private final SysRolePermissionRepository rolePermissionRepository = mock(SysRolePermissionRepository.class);
    private final IdGenerator idGenerator = mock(IdGenerator.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final SystemAccessService service = new SystemAccessServiceImpl(
            userRepository, roleRepository, permissionRepository, userRoleRepository,
            rolePermissionRepository, idGenerator, passwordEncoder);

    @Test
    void rejectsBuiltInRoleBeforeDeletingRelations() {
        SysRoleEntity role = new SysRoleEntity();
        role.setId("role-1");
        role.setBuiltIn(1);
        when(roleRepository.getById("role-1")).thenReturn(role);

        assertThatThrownBy(() -> service.deleteRole("role-1"))
                .isInstanceOf(CommonException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.BUILT_IN_ROLE_IMMUTABLE);

        verify(rolePermissionRepository, never()).removeByRoleId(any());
        verify(roleRepository, never()).removeById(any(String.class));
    }

    @Test
    void mapsRoleCodeDatabaseRaceToBusinessError() {
        when(roleRepository.existsByCode("editor")).thenReturn(false);
        when(idGenerator.nextId()).thenReturn("role-2");
        when(roleRepository.save(any(SysRoleEntity.class))).thenThrow(new DuplicateKeyException("duplicate"));

        assertThatThrownBy(() -> service.createRole(new CreateRoleRequest("editor", "编辑", "")))
                .isInstanceOf(CommonException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ROLE_CODE_ALREADY_EXISTS);
    }

    @Test
    void rejectsRoleStillAssignedToUsersBeforeDeletingRelations() {
        SysRoleEntity role = new SysRoleEntity();
        role.setId("role-3");
        role.setBuiltIn(0);
        when(roleRepository.getById("role-3")).thenReturn(role);
        when(userRoleRepository.existsByRoleId("role-3")).thenReturn(true);

        assertThatThrownBy(() -> service.deleteRole("role-3"))
                .isInstanceOf(CommonException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ROLE_IN_USE);

        verify(rolePermissionRepository, never()).removeByRoleId(any());
    }
}
