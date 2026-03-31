package com.fmc.erp.crm.constant;

/**
 * CRM服务错误码常量
 * <p>
 * 错误码范围：25xxxx
 * - 2501xx: 客户相关
 * - 2502xx: 联系人相关
 * - 2503xx: 拜访记录相关
 * - 2504xx: 投诉建议相关
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public final class CrmErrorCode {

    private CrmErrorCode() {
        // 私有构造方法，防止实例化
    }

    // ==================== 客户相关错误码 (2501xx) ====================
    /**
     * 客户编码已存在
     */
    public static final int CUSTOMER_CODE_EXISTS = 250101;

    /**
     * 客户不存在
     */
    public static final int CUSTOMER_NOT_FOUND = 250102;

    /**
     * 客户状态不允许此操作
     */
    public static final int CUSTOMER_STATUS_INVALID = 250103;

    /**
     * 客户信用额度不足
     */
    public static final int CUSTOMER_CREDIT_INSUFFICIENT = 250104;

    /**
     * 客户存在未结订单，无法删除
     */
    public static final int CUSTOMER_HAS_PENDING_ORDERS = 250105;

    /**
     * 销售员不存在
     */
    public static final int SALESPERSON_NOT_FOUND = 250106;

    // ==================== 联系人相关错误码 (2502xx) ====================
    /**
     * 联系人不存在
     */
    public static final int CONTACT_NOT_FOUND = 250201;

    /**
     * 联系人不属于该客户
     */
    public static final int CONTACT_CUSTOMER_MISMATCH = 250202;

    /**
     * 默认联系人不能删除
     */
    public static final int CONTACT_IS_DEFAULT = 250203;

    // ==================== 拜访记录相关错误码 (2503xx) ====================
    /**
     * 拜访记录不存在
     */
    public static final int VISIT_NOT_FOUND = 250301;

    /**
     * 拜访时间不能为未来时间
     */
    public static final int VISIT_TIME_INVALID = 250302;

    // ==================== 投诉建议相关错误码 (2504xx) ====================
    /**
     * 投诉记录不存在
     */
    public static final int COMPLAINT_NOT_FOUND = 250401;

    /**
     * 投诉状态不允许此操作
     */
    public static final int COMPLAINT_STATUS_INVALID = 250402;

    /**
     * 投诉已处理
     */
    public static final int COMPLAINT_ALREADY_HANDLED = 250403;

    /**
     * 投诉单号已存在
     */
    public static final int COMPLAINT_NO_EXISTS = 250404;

    /**
     * 投诉已分配处理人
     */
    public static final int COMPLAINT_HANDLER_ASSIGNED = 250405;

    // ==================== 错误消息 ====================
    public static final String MSG_CUSTOMER_CODE_EXISTS = "客户编码已存在";
    public static final String MSG_CUSTOMER_NOT_FOUND = "客户不存在";
    public static final String MSG_CUSTOMER_STATUS_INVALID = "客户状态不允许此操作";
    public static final String MSG_CUSTOMER_CREDIT_INSUFFICIENT = "客户信用额度不足";
    public static final String MSG_CUSTOMER_HAS_PENDING_ORDERS = "客户存在未结订单，无法删除";
    public static final String MSG_SALESPERSON_NOT_FOUND = "销售员不存在";

    public static final String MSG_CONTACT_NOT_FOUND = "联系人不存在";
    public static final String MSG_CONTACT_CUSTOMER_MISMATCH = "联系人不属于该客户";
    public static final String MSG_CONTACT_IS_DEFAULT = "默认联系人不能删除";

    public static final String MSG_VISIT_NOT_FOUND = "拜访记录不存在";
    public static final String MSG_VISIT_TIME_INVALID = "拜访时间不能为未来时间";

    public static final String MSG_COMPLAINT_NOT_FOUND = "投诉记录不存在";
    public static final String MSG_COMPLAINT_STATUS_INVALID = "投诉状态不允许此操作";
    public static final String MSG_COMPLAINT_ALREADY_HANDLED = "投诉已处理";
    public static final String MSG_COMPLAINT_NO_EXISTS = "投诉单号已存在";
    public static final String MSG_COMPLAINT_HANDLER_ASSIGNED = "投诉已分配处理人";

    // ==================== C端收货地址相关错误码 (2505xx) ====================
    /**
     * 收货地址不存在
     */
    public static final int ADDRESS_NOT_FOUND = 250501;

    /**
     * 收货地址数量超限
     */
    public static final int ADDRESS_LIMIT_EXCEEDED = 250502;

    /**
     * 默认地址不能删除
     */
    public static final int ADDRESS_IS_DEFAULT = 250503;

    /**
     * 收货地址不属于该客户
     */
    public static final int ADDRESS_NOT_BELONG_CUSTOMER = 250504;

    // ==================== C端收货地址相关错误消息 ====================
    public static final String MSG_ADDRESS_NOT_FOUND = "收货地址不存在";
    public static final String MSG_ADDRESS_NOT_BELONG_CUSTOMER = "收货地址不属于该客户";
}
