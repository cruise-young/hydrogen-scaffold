package com.hydrogen.core.infrastructure.api;

import com.hydrogen.core.infrastructure.exception.CommonException;

/** 通用分页参数，只允许正数页码且单页最多返回100条。 */
public record PageQuery(long pageNo, long pageSize) {

    public static final long DEFAULT_PAGE_NO = 1L;
    public static final long DEFAULT_PAGE_SIZE = 20L;
    public static final long MAX_PAGE_SIZE = 100L;

    public static PageQuery of(Integer pageNo, Integer pageSize) {
        long normalizedPageNo = pageNo == null ? DEFAULT_PAGE_NO : pageNo.longValue();
        long normalizedPageSize = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize.longValue();
        if (normalizedPageNo < 1 || normalizedPageSize < 1 || normalizedPageSize > MAX_PAGE_SIZE) {
            throw CommonException.instance(ErrorCode.PARAM_INVALID, "分页参数不正确");
        }
        return new PageQuery(normalizedPageNo, normalizedPageSize);
    }
}
