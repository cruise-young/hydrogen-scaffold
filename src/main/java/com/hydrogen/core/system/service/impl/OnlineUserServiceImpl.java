package com.hydrogen.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.infrastructure.monitoring.SystemMetrics;
import com.hydrogen.core.system.dto.OnlineUserView;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.repository.SysUserRepository;
import com.hydrogen.core.system.service.OnlineUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 从 Sa-Token 会话索引汇总在线用户，并提供强制下线操作。 */
@Service
@RequiredArgsConstructor
public class OnlineUserServiceImpl implements OnlineUserService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysUserRepository userRepository;
    private final SystemMetrics systemMetrics;

    @Override
    public PageResult<OnlineUserView> list(PageQuery pageQuery, String keyword) {
        Map<String, Long> sessionCounts = new LinkedHashMap<>();
        for (String tokenValue : StpUtil.searchTokenValue("", 0, -1, false)) {
            Object loginId = StpUtil.getLoginIdByToken(tokenValue);
            if (loginId != null) {
                sessionCounts.merge(loginId.toString(), 1L, Long::sum);
            }
        }

        if (sessionCounts.isEmpty()) {
            return PageResult.of(List.of(), 0, pageQuery.pageNo(), pageQuery.pageSize());
        }

        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase();
        List<OnlineUserView> onlineUsers = userRepository.listByIds(sessionCounts.keySet()).stream()
                .filter(user -> normalizedKeyword.isEmpty()
                        || user.getUsername().toLowerCase().contains(normalizedKeyword)
                        || user.getRealName().toLowerCase().contains(normalizedKeyword))
                .sorted(Comparator.comparing(SysUserEntity::getUsername))
                .map(user -> toView(user, sessionCounts.getOrDefault(user.getId(), 0L)))
                .toList();

        int fromIndex = (int) Math.min((pageQuery.pageNo() - 1) * pageQuery.pageSize(), onlineUsers.size());
        int toIndex = (int) Math.min(fromIndex + pageQuery.pageSize(), onlineUsers.size());
        return PageResult.of(onlineUsers.subList(fromIndex, toIndex), onlineUsers.size(),
                pageQuery.pageNo(), pageQuery.pageSize());
    }

    @Override
    public void kickout(String userId) {
        StpUtil.kickout(userId);
        systemMetrics.recordForcedLogout();
    }

    private OnlineUserView toView(SysUserEntity user, long sessionCount) {
        return new OnlineUserView(
                user.getId(), user.getUsername(), user.getRealName(), sessionCount,
                user.getLastLoginTime() == null ? null : user.getLastLoginTime().format(DATE_TIME_FORMATTER));
    }
}
