package com.hydrogen.core.infrastructure.api;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode implements IError {

    PARAM_INVALID("10001", "请求参数不正确"),
    UNAUTHORIZED("10002", "登录状态已失效，请重新登录"),
    FORBIDDEN("10003", "没有访问该资源的权限"),
    NOT_FOUND("10004", "请求的数据不存在"),
    CONFLICT("10005", "当前数据状态不允许此操作"),
    INTERNAL_ERROR("10006", "系统繁忙，请稍后重试"),

    LOGIN_FAILED("10007", "账号或密码错误，或账号已停用"),
    LOGIN_LOCKED("10008", "登录失败次数过多，请稍后重试"),
    ACCOUNT_ALREADY_EXISTS("10009", "账号已存在"),
    PERMISSION_NOT_FOUND("10010", "权限不存在"),
    USER_NOT_FOUND("10011", "用户不存在"),
    ROLE_NOT_FOUND("10012", "角色不存在"),
    ROLE_CODE_ALREADY_EXISTS("10013", "角色编码已存在"),
    BUILT_IN_ROLE_IMMUTABLE("10014", "系统内置角色不允许执行此操作"),
    ROLE_IN_USE("10015", "角色仍有关联用户，不能删除"),
    OLD_PASSWORD_INCORRECT("10016", "原密码不正确");

    private final String code;
    private final String message;

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}
