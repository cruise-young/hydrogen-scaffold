package com.hydrogen.core.infrastructure.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@AllArgsConstructor
public class R<T> {

    public static final String SUCCESS_CODE = "0000";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 业务响应码，0000表示成功。 */
    private String code;
    /** 响应提示信息。 */
    private String message;
    /** 响应业务数据。 */
    private T data;
    /** 响应生成时间，格式：yyyy-MM-dd HH:mm:ss。 */
    private String timestamp;

    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS_CODE, "操作成功", data, now());
    }

    public static R<Void> ok() {
        return new R<>(SUCCESS_CODE, "操作成功", null, now());
    }

    public static <T> R<T> ok(String message, T data) {
        return new R<>(SUCCESS_CODE, message, data, now());
    }

    public static R<Void> fail(String code, String message) {
        return new R<>(code, message, null, now());
    }

    public static <T> R<T> fail(String code, String message, T data) {
        return new R<>(code, message, data, now());
    }

    private static String now() {
        return LocalDateTime.now().format(TIMESTAMP_FORMATTER);
    }
}
