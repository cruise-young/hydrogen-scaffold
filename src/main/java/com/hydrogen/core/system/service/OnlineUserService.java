package com.hydrogen.core.system.service;

import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.system.dto.OnlineUserView;

/** 提供在线会话查询和强制下线能力。 */
public interface OnlineUserService {

    PageResult<OnlineUserView> list(PageQuery pageQuery, String keyword);

    void kickout(String userId);
}
