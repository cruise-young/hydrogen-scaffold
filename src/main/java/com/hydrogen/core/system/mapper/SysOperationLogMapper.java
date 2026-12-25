package com.hydrogen.core.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hydrogen.core.system.entity.SysOperationLogEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

public interface SysOperationLogMapper extends BaseMapper<SysOperationLogEntity> {

    @Delete("delete from sys_operation_log where create_time < #{cutoff} limit #{batchSize}")
    int deleteExpiredBatch(@Param("cutoff") LocalDateTime cutoff, @Param("batchSize") int batchSize);
}
