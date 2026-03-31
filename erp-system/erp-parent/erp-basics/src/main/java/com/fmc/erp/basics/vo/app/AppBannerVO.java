package com.fmc.erp.basics.vo.app;

import lombok.Data;

import java.io.Serializable;

/**
 * C端轮播图VO
 * <p>
 * 用于小程序商城首页展示轮播图
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppBannerVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 轮播图ID
     */
    private Long id;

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
     * 排序号
     */
    private Integer sortOrder;
}
