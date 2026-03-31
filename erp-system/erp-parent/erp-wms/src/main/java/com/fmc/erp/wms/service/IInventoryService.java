package com.fmc.erp.wms.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.wms.dto.InventoryAdjustDTO;
import com.fmc.erp.wms.dto.InventoryQueryDTO;
import com.fmc.erp.wms.dto.InventoryReserveDTO;
import com.fmc.erp.wms.vo.InventoryLogVO;
import com.fmc.erp.wms.vo.InventoryVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 库存服务接口
 * <p>
 * 提供库存管理的核心功能，包括：
 * - 库存增加（入库）
 * - 库存扣减（出库）
 * - 库存预留（订单确认）
 * - 库存释放（订单取消）
 * - 库存冻结/解冻（盘点）
 * - 库存调整
 * - 库存查询
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IInventoryService {

    // ==================== 库存操作 ====================

    /**
     * 库存增加（入库时调用）
     *
     * @param warehouseId    仓库ID
     * @param warehouseName  仓库名称
     * @param skuId          SKU ID
     * @param skuCode        SKU编码
     * @param skuName        SKU名称
     * @param batchNo        批次号
     * @param qty            入库数量
     * @param costPrice      成本价
     * @param productionDate 生产日期
     * @param expiryDate     有效期
     * @param sourceType     来源类型
     * @param sourceId       来源单据ID
     * @param sourceNo       来源单据编号
     */
    void increaseInventory(Long warehouseId, String warehouseName, Long skuId, String skuCode, String skuName,
                           String batchNo, BigDecimal qty, BigDecimal costPrice, LocalDate productionDate,
                           LocalDate expiryDate, String sourceType, Long sourceId, String sourceNo);

    /**
     * 库存扣减（出库时调用）
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号
     * @param qty         扣减数量
     * @param sourceType  来源类型
     * @param sourceId    来源单据ID
     * @param sourceNo    来源单据编号
     */
    void decreaseInventory(Long warehouseId, Long skuId, String batchNo, BigDecimal qty,
                           String sourceType, Long sourceId, String sourceNo);

    /**
     * 库存预留（订单确认时调用）
     *
     * @param dto 预留请求DTO
     * @return 预留ID
     */
    Long reserveInventory(InventoryReserveDTO dto);

    /**
     * 释放预留（订单取消时调用）
     *
     * @param orderId 订单ID
     * @param reason  释放原因
     */
    void releaseReserve(Long orderId, String reason);

    /**
     * 扣减预留（出库发货时，将预留转为实际扣减）
     *
     * @param reserveId 预留ID
     */
    void deductReserve(Long reserveId);

    /**
     * 冻结库存（盘点时调用）
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号
     * @param qty         冻结数量
     * @param sourceType  来源类型
     * @param sourceId    来源单据ID
     * @param sourceNo    来源单据编号
     */
    void freezeInventory(Long warehouseId, Long skuId, String batchNo, BigDecimal qty,
                         String sourceType, Long sourceId, String sourceNo);

    /**
     * 解冻库存
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号
     * @param qty         解冻数量
     * @param sourceType  来源类型
     * @param sourceId    来源单据ID
     * @param sourceNo    来源单据编号
     */
    void unfreezeInventory(Long warehouseId, Long skuId, String batchNo, BigDecimal qty,
                           String sourceType, Long sourceId, String sourceNo);

    /**
     * 库存调整（手动调整/盘点调整）
     *
     * @param dto 调整请求DTO
     */
    void adjustInventory(InventoryAdjustDTO dto);

    // ==================== 库存查询 ====================

    /**
     * 分页查询库存
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<InventoryVO> pageInventory(InventoryQueryDTO dto);

    /**
     * 查询库存预警列表
     *
     * @param warehouseId 仓库ID（可选）
     * @return 预警库存列表
     */
    List<InventoryVO> listAlertInventory(Long warehouseId);

    /**
     * 按仓库+SKU+批次查询库存
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号
     * @return 库存信息
     */
    InventoryVO getInventory(Long warehouseId, Long skuId, String batchNo);

    /**
     * 查询库存变动日志
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param page        页码
     * @param size        每页大小
     * @return 分页结果
     */
    PageResult<InventoryLogVO> pageInventoryLog(Long warehouseId, Long skuId, Integer page, Integer size);

    /**
     * 检查库存是否充足
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号（可选，为空时检查该SKU所有批次）
     * @param requiredQty 需求数量
     * @return true-充足，false-不足
     */
    boolean checkInventorySufficient(Long warehouseId, Long skuId, String batchNo, BigDecimal requiredQty);
}
