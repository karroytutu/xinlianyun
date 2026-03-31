package com.fmc.erp.system.constant;

/**
 * 系统服务错误码常量
 * <p>
 * 错误码范围：9002xx-9005xx
 * - 9002xx: 角色相关
 * - 9003xx: 权限相关
 * - 9004xx: 菜单相关
 * - 9005xx: 日志相关
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public final class SystemErrorCode {

    private SystemErrorCode() {
        // 私有构造方法，防止实例化
    }

    // ==================== 角色相关错误码 (9002xx) ====================
    /**
     * 角色编码已存在
     */
    public static final int ROLE_CODE_EXISTS = 900201;

    /**
     * 角色不存在
     */
    public static final int ROLE_NOT_FOUND = 900202;

    /**
     * 角色已关联用户，无法删除
     */
    public static final int ROLE_HAS_USERS = 900203;

    // ==================== 权限相关错误码 (9003xx) ====================
    /**
     * 权限编码已存在
     */
    public static final int PERMISSION_CODE_EXISTS = 900301;

    /**
     * 权限不存在
     */
    public static final int PERMISSION_NOT_FOUND = 900302;

    /**
     * 权限存在子权限，无法删除
     */
    public static final int PERMISSION_HAS_CHILDREN = 900303;

    /**
     * 用户无此权限
     */
    public static final int PERMISSION_DENIED = 900304;

    // ==================== 菜单相关错误码 (9004xx) ====================
    /**
     * 菜单编码已存在
     */
    public static final int MENU_CODE_EXISTS = 900401;

    /**
     * 菜单不存在
     */
    public static final int MENU_NOT_FOUND = 900402;

    /**
     * 菜单存在子菜单，无法删除
     */
    public static final int MENU_HAS_CHILDREN = 900403;

    // ==================== 日志相关错误码 (9005xx) ====================
    /**
     * 日志不存在
     */
    public static final int LOG_NOT_FOUND = 900501;

    // ==================== 错误消息 ====================
    public static final String MSG_ROLE_CODE_EXISTS = "角色编码已存在";
    public static final String MSG_ROLE_NOT_FOUND = "角色不存在";
    public static final String MSG_ROLE_HAS_USERS = "角色已关联用户，无法删除";
    public static final String MSG_PERMISSION_CODE_EXISTS = "权限编码已存在";
    public static final String MSG_PERMISSION_NOT_FOUND = "权限不存在";
    public static final String MSG_PERMISSION_HAS_CHILDREN = "权限存在子权限，无法删除";
    public static final String MSG_PERMISSION_DENIED = "用户无此权限";
    public static final String MSG_MENU_CODE_EXISTS = "菜单编码已存在";
    public static final String MSG_MENU_NOT_FOUND = "菜单不存在";
    public static final String MSG_MENU_HAS_CHILDREN = "菜单存在子菜单，无法删除";
    public static final String MSG_LOG_NOT_FOUND = "日志不存在";
}
