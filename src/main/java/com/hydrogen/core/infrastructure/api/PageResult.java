package com.hydrogen.core.infrastructure.api;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import java.util.function.Function;

/** 通用分页响应。 */
public record PageResult<T>(
        /** 当前页记录。 */
        List<T> records,
        /** 符合条件的总记录数。 */
        long total,
        /** 当前页码。 */
        long pageNo,
        /** 每页记录数。 */
        long pageSize,
        /** 总页数。 */
        long totalPages) {

    public static <S, T> PageResult<T> from(IPage<S> page, Function<S, T> converter) {
        List<T> records = page.getRecords().stream().map(converter).toList();
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize(), page.getPages());
    }

    public static <T> PageResult<T> of(List<T> records, long total, long pageNo, long pageSize) {
        long totalPages = total == 0 ? 0 : (total + pageSize - 1) / pageSize;
        return new PageResult<>(List.copyOf(records), total, pageNo, pageSize, totalPages);
    }
}
