package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 轮播图实体
 * <p>
 * 对应数据库表：mst_banner
 * 用于管理小程序商城首页轮播图配置
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_banner")
public class BannerEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 标题
     */
    private String title;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 链接类型：product-商品 / promotion-促销活动 / url-外部链接 / none-无链接
     */
    private String linkType;

    /**
     * 链接值（商品ID / 活动ID / 外部URL）
     */
    private String linkValue;

    /**
     * 排序号，越小越靠前
     */
    private Integer sortOrder;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
