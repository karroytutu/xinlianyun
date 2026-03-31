package com.fmc.erp.marketing.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单服务 Feign Client
 * <p>
 * 用于营销服务调用订单服务获取订单信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "order-svc", contextId = "marketingOrderClient")
public interface OrderClient {

    /**
     * 根据订单编号查询订单
     *
     * @param orderNo 订单编号
     * @return 订单信息
     */
    @GetMapping("/order/internal/v1/sales-orders/by-no/{orderNo}")
    Result<OrderInfoDTO> getOrderByNo(@PathVariable("orderNo") String orderNo);

    /**
     * 更新订单优惠金额
     *
     * @param orderNo        订单编号
     * @param discountAmount 优惠金额
     * @return 操作结果
     */
    @PutMapping("/order/internal/v1/sales-orders/{orderNo}/discount")
    Result<Boolean> updateOrderDiscount(
            @PathVariable("orderNo") String orderNo,
            @RequestParam("discountAmount") BigDecimal discountAmount);

    /**
     * 订单信息DTO
     */
    class OrderInfoDTO {
        private String orderNo;
        private Long customerId;
        private Long warehouseId;
        private BigDecimal totalAmount;
        private String status;
        private List<OrderItemDTO> items;

        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public Long getCustomerId() {
            return customerId;
        }

        public void setCustomerId(Long customerId) {
            this.customerId = customerId;
        }

        public Long getWarehouseId() {
            return warehouseId;
        }

        public void setWarehouseId(Long warehouseId) {
            this.warehouseId = warehouseId;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public List<OrderItemDTO> getItems() {
            return items;
        }

        public void setItems(List<OrderItemDTO> items) {
            this.items = items;
        }
    }

    /**
     * 订单商品项DTO
     */
    class OrderItemDTO {
        private Long productId;
        private String productCode;
        private String productName;
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal amount;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getProductCode() {
            return productCode;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}
