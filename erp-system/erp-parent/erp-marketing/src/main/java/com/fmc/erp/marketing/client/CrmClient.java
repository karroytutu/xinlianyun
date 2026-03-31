package com.fmc.erp.marketing.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.List;

/**
 * CRM客户服务 Feign Client
 * <p>
 * 用于营销服务调用CRM服务获取客户信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "crm-svc", contextId = "marketingCrmClient")
public interface CrmClient {

    /**
     * 根据ID查询客户信息
     *
     * @param id 客户ID
     * @return 客户信息
     */
    @GetMapping("/crm/internal/v1/customers/{id}")
    Result<CustomerDTO> getCustomerById(@PathVariable("id") Long id);

    /**
     * 批量查询客户信息
     *
     * @param ids 客户ID列表
     * @return 客户信息列表
     */
    @PostMapping("/crm/internal/v1/customers/batch")
    Result<List<CustomerDTO>> getCustomersByIds(@RequestBody List<Long> ids);

    /**
     * 查询客户的会员折扣
     *
     * @param customerId 客户ID
     * @return 会员折扣（如0.95表示95折）
     */
    @GetMapping("/crm/internal/v1/customers/{customerId}/member-discount")
    Result<BigDecimal> getMemberDiscount(@PathVariable("customerId") Long customerId);

    /**
     * 查询客户等级
     *
     * @param customerId 客户ID
     * @return 客户等级信息
     */
    @GetMapping("/crm/internal/v1/customers/{customerId}/level")
    Result<CustomerLevelDTO> getCustomerLevel(@PathVariable("customerId") Long customerId);

    /**
     * 客户信息DTO
     */
    class CustomerDTO {
        private Long id;
        private String customerCode;
        private String customerName;
        private Long levelId;
        private String levelName;
        private Long areaId;
        private String status;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCustomerCode() {
            return customerCode;
        }

        public void setCustomerCode(String customerCode) {
            this.customerCode = customerCode;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public Long getLevelId() {
            return levelId;
        }

        public void setLevelId(Long levelId) {
            this.levelId = levelId;
        }

        public String getLevelName() {
            return levelName;
        }

        public void setLevelName(String levelName) {
            this.levelName = levelName;
        }

        public Long getAreaId() {
            return areaId;
        }

        public void setAreaId(Long areaId) {
            this.areaId = areaId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * 客户等级DTO
     */
    class CustomerLevelDTO {
        private Long id;
        private String levelCode;
        private String levelName;
        private BigDecimal discountRate;
        private Integer sort;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getLevelCode() {
            return levelCode;
        }

        public void setLevelCode(String levelCode) {
            this.levelCode = levelCode;
        }

        public String getLevelName() {
            return levelName;
        }

        public void setLevelName(String levelName) {
            this.levelName = levelName;
        }

        public BigDecimal getDiscountRate() {
            return discountRate;
        }

        public void setDiscountRate(BigDecimal discountRate) {
            this.discountRate = discountRate;
        }

        public Integer getSort() {
            return sort;
        }

        public void setSort(Integer sort) {
            this.sort = sort;
        }
    }
}
