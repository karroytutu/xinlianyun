package com.fmc.erp.common.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单DTO
 * <p>
 * 供服务间调用使用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 订单状态名称
     */
    private String statusName;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 订单总数量
     */
    private BigDecimal totalQuantity;

    /**
     * 预留ID
     */
    private Long reserveId;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 订单明细列表
     */
    private List<OrderItemDTO> items;

    /**
     * 订单明细DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 明细ID
         */
        private Long id;

        /**
         * SKU ID
         */
        private Long skuId;

        /**
         * SKU编码
         */
        private String skuCode;

        /**
         * SKU名称
         */
        private String skuName;

        /**
         * 数量
         */
        private BigDecimal quantity;

        /**
         * 单价
         */
        private BigDecimal unitPrice;

        /**
         * 金额
         */
        private BigDecimal amount;
    }
}
