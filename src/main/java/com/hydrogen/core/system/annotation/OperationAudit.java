package com.hydrogen.core.system.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationAudit {

    String module();

    String action();

    /** 被操作资源类型，例如 USER、ROLE。 */
    String resourceType() default "";

    /** 从方法参数读取资源 ID 的 SpEL，例如 #userId。 */
    String resourceId() default "";
}
