package com.fmc.erp.basics.constant;

/**
 * 基础资料服务错误码常量
 * <p>
 * 错误码范围：200xxx
 * - 2000xx: 组织相关
 * - 2001xx: 商品分类相关
 * - 2002xx: 商品相关
 * - 2003xx: SKU相关
 * - 2004xx: 供应商相关
 * - 2005xx: 仓库相关
 * - 2006xx: 车辆相关
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public final class BasicsErrorCode {

    private BasicsErrorCode() {
        // 私有构造方法，防止实例化
    }

    // ==================== 组织相关错误码 (2000xx) ====================
    /**
     * 组织编码已存在
     */
    public static final int ORG_CODE_EXISTS = 200001;

    /**
     * 组织不存在
     */
    public static final int ORG_NOT_FOUND = 200002;

    /**
     * 组织存在子节点，无法删除
     */
    public static final int ORG_HAS_CHILDREN = 200003;

    /**
     * 组织已关联用户，无法删除
     */
    public static final int ORG_HAS_USERS = 200004;

    // ==================== 商品分类相关错误码 (2001xx) ====================
    /**
     * 分类编码已存在
     */
    public static final int CATEGORY_CODE_EXISTS = 200101;

    /**
     * 商品分类不存在
     */
    public static final int CATEGORY_NOT_FOUND = 200102;

    /**
     * 分类层级不能超过3级
     */
    public static final int CATEGORY_LEVEL_EXCEEDED = 200103;

    /**
     * 分类存在子分类，无法删除
     */
    public static final int CATEGORY_HAS_CHILDREN = 200104;

    /**
     * 分类下存在商品，无法删除
     */
    public static final int CATEGORY_HAS_PRODUCTS = 200105;

    // ==================== 商品相关错误码 (2002xx) ====================
    /**
     * 商品编码已存在
     */
    public static final int PRODUCT_CODE_EXISTS = 200201;

    /**
     * 商品不存在
     */
    public static final int PRODUCT_NOT_FOUND = 200202;

    /**
     * 商品存在SKU，无法删除
     */
    public static final int PRODUCT_HAS_SKUS = 200203;

    /**
     * 商品分类无效
     */
    public static final int PRODUCT_CATEGORY_INVALID = 200204;

    // ==================== SKU相关错误码 (2003xx) ====================
    /**
     * SKU编码已存在
     */
    public static final int SKU_CODE_EXISTS = 200301;

    /**
     * SKU不存在
     */
    public static final int SKU_NOT_FOUND = 200302;

    /**
     * 条形码已存在
     */
    public static final int SKU_BARCODE_EXISTS = 200303;

    /**
     * SKU关联的商品不存在
     */
    public static final int SKU_PRODUCT_NOT_FOUND = 200304;

    /**
     * 默认SKU不允许删除
     */
    public static final int SKU_IS_DEFAULT = 200305;

    // ==================== 供应商相关错误码 (2004xx) ====================
    /**
     * 供应商编码已存在
     */
    public static final int SUPPLIER_CODE_EXISTS = 200401;

    /**
     * 供应商不存在
     */
    public static final int SUPPLIER_NOT_FOUND = 200402;

    // ==================== 仓库相关错误码 (2005xx) ====================
    /**
     * 仓库编码已存在
     */
    public static final int WAREHOUSE_CODE_EXISTS = 200501;

    /**
     * 仓库不存在
     */
    public static final int WAREHOUSE_NOT_FOUND = 200502;

    /**
     * 仓库存在库区，无法删除
     */
    public static final int WAREHOUSE_HAS_ZONES = 200503;

    /**
     * 库区编码已存在
     */
    public static final int ZONE_CODE_EXISTS = 200504;

    /**
     * 库区不存在
     */
    public static final int ZONE_NOT_FOUND = 200505;

    /**
     * 库区存在库位，无法删除
     */
    public static final int ZONE_HAS_LOCATIONS = 200506;

    /**
     * 库位编码已存在
     */
    public static final int LOCATION_CODE_EXISTS = 200507;

    /**
     * 库位不存在
     */
    public static final int LOCATION_NOT_FOUND = 200508;

    // ==================== 车辆相关错误码 (2006xx) ====================
    /**
     * 车辆编码已存在
     */
    public static final int VEHICLE_CODE_EXISTS = 200601;

    /**
     * 车辆不存在
     */
    public static final int VEHICLE_NOT_FOUND = 200602;

    /**
     * 车牌号已存在
     */
    public static final int VEHICLE_PLATE_EXISTS = 200603;

    // ==================== 错误消息 ====================
    public static final String MSG_ORG_CODE_EXISTS = "组织编码已存在";
    public static final String MSG_ORG_NOT_FOUND = "组织不存在";
    public static final String MSG_ORG_HAS_CHILDREN = "组织存在子节点，无法删除";
    public static final String MSG_ORG_HAS_USERS = "组织已关联用户，无法删除";

    public static final String MSG_CATEGORY_CODE_EXISTS = "分类编码已存在";
    public static final String MSG_CATEGORY_NOT_FOUND = "商品分类不存在";
    public static final String MSG_CATEGORY_LEVEL_EXCEEDED = "分类层级不能超过3级";
    public static final String MSG_CATEGORY_HAS_CHILDREN = "分类存在子分类，无法删除";
    public static final String MSG_CATEGORY_HAS_PRODUCTS = "分类下存在商品，无法删除";

    public static final String MSG_PRODUCT_CODE_EXISTS = "商品编码已存在";
    public static final String MSG_PRODUCT_NOT_FOUND = "商品不存在";
    public static final String MSG_PRODUCT_HAS_SKUS = "商品存在SKU，无法删除";
    public static final String MSG_PRODUCT_CATEGORY_INVALID = "商品分类无效";

    public static final String MSG_SKU_CODE_EXISTS = "SKU编码已存在";
    public static final String MSG_SKU_NOT_FOUND = "SKU不存在";
    public static final String MSG_SKU_BARCODE_EXISTS = "条形码已存在";
    public static final String MSG_SKU_PRODUCT_NOT_FOUND = "SKU关联的商品不存在";
    public static final String MSG_SKU_IS_DEFAULT = "默认SKU不允许删除";

    public static final String MSG_SUPPLIER_CODE_EXISTS = "供应商编码已存在";
    public static final String MSG_SUPPLIER_NOT_FOUND = "供应商不存在";

    public static final String MSG_WAREHOUSE_CODE_EXISTS = "仓库编码已存在";
    public static final String MSG_WAREHOUSE_NOT_FOUND = "仓库不存在";
    public static final String MSG_WAREHOUSE_HAS_ZONES = "仓库存在库区，无法删除";
    public static final String MSG_ZONE_CODE_EXISTS = "库区编码已存在";
    public static final String MSG_ZONE_NOT_FOUND = "库区不存在";
    public static final String MSG_ZONE_HAS_LOCATIONS = "库区存在库位，无法删除";
    public static final String MSG_LOCATION_CODE_EXISTS = "库位编码已存在";
    public static final String MSG_LOCATION_NOT_FOUND = "库位不存在";

    public static final String MSG_VEHICLE_CODE_EXISTS = "车辆编码已存在";
    public static final String MSG_VEHICLE_NOT_FOUND = "车辆不存在";
    public static final String MSG_VEHICLE_PLATE_EXISTS = "车牌号已存在";
}
