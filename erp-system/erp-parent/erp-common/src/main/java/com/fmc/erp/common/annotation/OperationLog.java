package com.fmc.erp.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * <p>
 * 用于标记需要记录操作日志的方法。
 * 通过AOP切面拦截并记录操作信息。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 模块名称
     * <p>
     * 例如：订单管理、用户管理、商品管理等
     * </p>
     *
     * @return 模块名称
     */
    String module() default "";

    /**
     * 操作描述
     * <p>
     * 例如：创建订单、修改用户、删除商品等
     * </p>
     *
     * @return 操作描述
     */
    String operation() default "";

    /**
     * 是否记录请求参数
     *
     * @return true-记录，false-不记录
     */
    boolean logParams() default true;

    /**
     * 是否记录响应结果
     *
     * @return true-记录，false-不记录
     */
    boolean logResult() default false;
}
