package com.hydrogen.core.infrastructure.id;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.springframework.stereotype.Component;

@Component
public class SnowflakeIdGenerator implements IdGenerator {

    @Override
    public String nextId() {
        return IdWorker.getIdStr();
    }
}

