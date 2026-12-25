package com.hydrogen.core.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EntityNamingConventionTest {

    @Test
    void databaseEntitiesUseEntitySuffixAndEntityPackage() {
        Map<Class<?>, String> entities = Map.of(
                SysUserEntity.class, "sys_user",
                SysRoleEntity.class, "sys_role",
                SysPermissionEntity.class, "sys_permission",
                SysUserRoleEntity.class, "sys_user_role",
                SysRolePermissionEntity.class, "sys_role_permission",
                SysOperationLogEntity.class, "sys_operation_log");

        entities.forEach((type, table) -> {
            assertThat(type.getSimpleName()).endsWith("Entity");
            assertThat(type.getPackageName()).endsWith(".entity");
            assertThat(type.getAnnotation(TableName.class).value()).isEqualTo(table);
        });
    }
}
