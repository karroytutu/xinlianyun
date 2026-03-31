package com.fmc.erp.common.enums;

import lombok.Getter;

/**
 * 全局响应码枚举
 * <p>
 * 6位数字错误码结构：
 * - 前2位：系统码（10-网关，20-基础资料，30-订单，40-仓储，50-财务，60-营销，90-系统）
 * - 中间2位：业务域（01-商品，02-客户，03-供应商，04-组织等）
 * - 后2位：序号
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public enum ResultCodeEnum {

    // ==================== 全局通用错误码 ====================
    /**
     * 请求成功
     */
    SUCCESS(100000, "请求成功"),

    /**
     * 系统繁忙，请稍后重试
     */
    SYSTEM_ERROR(100001, "系统繁忙，请稍后重试"),

    /**
     * 参数校验失败
     */
    PARAM_ERROR(100002, "参数校验失败"),

    /**
     * 认证失败
     */
    AUTH_FAILED(100003, "认证失败"),

    /**
     * 权限不足
     */
    FORBIDDEN(100004, "权限不足"),

    /**
     * 资源不存在
     */
    NOT_FOUND(100005, "资源不存在"),

    /**
     * 资源已存在
     */
    ALREADY_EXISTS(100006, "资源已存在"),

    /**
     * 请求过于频繁
     */
    TOO_MANY_REQUESTS(100007, "请求过于频繁"),

    // ==================== 基础资料服务错误码 (20xxxx) ====================
    /**
     * 商品编码已存在
     */
    PRODUCT_CODE_EXISTS(200101, "商品编码已存在"),

    /**
     * 商品分类不存在
     */
    PRODUCT_CATEGORY_NOT_FOUND(200102, "商品分类不存在"),

    /**
     * 供应商编码已存在
     */
    SUPPLIER_CODE_EXISTS(200201, "供应商编码已存在"),

    /**
     * 仓库编码已存在
     */
    WAREHOUSE_CODE_EXISTS(200301, "仓库编码已存在"),

    // ==================== 订单服务错误码 (30xxxx) ====================
    /**
     * 订单不存在
     */
    ORDER_NOT_FOUND(300101, "订单不存在"),

    /**
     * 订单状态不允许操作
     */
    ORDER_STATUS_NOT_ALLOWED(300102, "订单状态不允许操作"),

    /**
     * 订单已取消
     */
    ORDER_ALREADY_CANCELLED(300103, "订单已取消"),

    /**
     * 订单已完成
     */
    ORDER_ALREADY_COMPLETED(300104, "订单已完成"),

    // ==================== 仓储服务错误码 (40xxxx) ====================
    /**
     * 库存不足
     */
    INVENTORY_NOT_ENOUGH(400101, "库存不足"),

    /**
     * 仓库不存在
     */
    WAREHOUSE_NOT_FOUND(400102, "仓库不存在"),

    /**
     * 库位不存在
     */
    LOCATION_NOT_FOUND(400103, "库位不存在"),

    // ==================== 财务服务错误码 (50xxxx) ====================
    /**
     * 客户信用额度不足
     */
    CREDIT_NOT_ENOUGH(500101, "客户信用额度不足"),

    /**
     * 收款单不存在
     */
    RECEIPT_NOT_FOUND(500201, "收款单不存在"),

    /**
     * 付款单不存在
     */
    PAYMENT_NOT_FOUND(500301, "付款单不存在"),

    // ==================== 营销服务错误码 (60xxxx) ====================
    /**
     * 优惠券已过期
     */
    COUPON_EXPIRED(600101, "优惠券已过期"),

    /**
     * 优惠券已使用
     */
    COUPON_ALREADY_USED(600102, "优惠券已使用"),

    /**
     * 活动未开始
     */
    ACTIVITY_NOT_STARTED(600201, "活动未开始"),

    /**
     * 活动已结束
     */
    ACTIVITY_ALREADY_ENDED(600202, "活动已结束"),

    // ==================== C端通用错误码 (11xxxx) ====================
    /**
     * 微信登录失败
     */
    WX_LOGIN_FAILED(110001, "微信登录失败"),

    /**
     * C端Token无效或已过期
     */
    APP_TOKEN_INVALID(110002, "Token无效或已过期"),

    /**
     * C端Token刷新失败
     */
    APP_TOKEN_REFRESH_FAILED(110003, "Token刷新失败"),

    /**
     * 用户未授权手机号
     */
    USER_PHONE_NOT_AUTHORIZED(110004, "用户未授权手机号"),

    /**
     * 客户账号已停用
     */
    CUSTOMER_ACCOUNT_DISABLED(110005, "客户账号已停用"),

    /**
     * C端客户不存在
     */
    CUSTOMER_NOT_FOUND(113001, "客户信息不存在"),

    // ==================== 系统服务错误码 (90xxxx) ====================
    /**
     * 登录令牌无效
     */
    TOKEN_INVALID(900101, "登录令牌无效"),

    /**
     * 登录令牌已过期
     */
    TOKEN_EXPIRED(900102, "登录令牌已过期"),

    /**
     * 用户名或密码错误
     */
    USERNAME_OR_PASSWORD_ERROR(900103, "用户名或密码错误"),

    /**
     * 用户已被禁用
     */
    USER_DISABLED(900104, "用户已被禁用"),

    /**
     * 用户不存在
     */
    USER_NOT_FOUND(900105, "用户不存在"),

    /**
     * 用户名已存在
     */
    USERNAME_EXISTS(900106, "用户名已存在"),

    /**
     * 角色编码已存在
     */
    ROLE_CODE_EXISTS(900107, "角色编码已存在"),

    /**
     * 角色不存在
     */
    ROLE_NOT_FOUND(900108, "角色不存在"),

    /**
     * 权限编码已存在
     */
    PERMISSION_CODE_EXISTS(900109, "权限编码已存在"),

    /**
     * 菜单编码已存在
     */
    MENU_CODE_EXISTS(900110, "菜单编码已存在"),

    /**
     * 原密码错误
     */
    OLD_PASSWORD_ERROR(900111, "原密码错误"),

    /**
     * 新密码不能与原密码相同
     */
    NEW_PASSWORD_SAME(900112, "新密码不能与原密码相同");

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误消息
     */
    private final String message;

    ResultCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 获取错误码
     *
     * @return 错误码
     */
    public int getCode() {
        return code;
    }

    /**
     * 获取错误消息
     *
     * @return 错误消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 根据错误码获取枚举
     *
     * @param code 错误码
     * @return 枚举对象，未找到返回null
     */
    public static ResultCodeEnum getByCode(int code) {
        for (ResultCodeEnum value : values()) {
            if (value.getCode() == code) {
                return value;
            }
        }
        return null;
    }
}
