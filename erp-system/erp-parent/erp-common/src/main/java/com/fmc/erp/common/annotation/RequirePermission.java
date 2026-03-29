package com.fmc.erp.common.annotation;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * <p>
 * 用于标记需要特定权限才能访问的方法。
 * 通过AOP切面或拦截器进行权限校验。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 权限标识
     * <p>
     * 格式：模块:操作，例如：order:create、user:delete、product:update
     * </p>
     *
     * @return 权限标识
     */
    String value();

    /**
     * 逻辑关系
     * <p>
     * 当指定多个权限时，判断逻辑是AND还是OR
     * </p>
     *
     * @return 逻辑关系
     */
    Logical logical() default Logical.AND;

    /**
     * 逻辑关系枚举
     */
    enum Logical {
        /**
         * 并且关系，需要同时拥有所有权限
         */
        AND,

        /**
         * 或者关系，拥有任一权限即可
         */
        OR
    }
}
