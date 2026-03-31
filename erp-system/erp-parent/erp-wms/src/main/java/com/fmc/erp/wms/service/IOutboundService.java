package com.fmc.erp.wms.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.wms.dto.OutboundCreateDTO;
import com.fmc.erp.wms.dto.OutboundPickDTO;
import com.fmc.erp.wms.dto.OutboundQueryDTO;
import com.fmc.erp.wms.vo.OutboundDetailVO;
import com.fmc.erp.wms.vo.OutboundVO;

/**
 * 出库单服务接口
 * <p>
 * 提供出库单的创建、拣货、核对、发货、取消等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IOutboundService {

    /**
     * 创建出库单（含明细）
     *
     * @param dto 创建DTO
     * @return 出库单ID
     */
    Long createOutbound(OutboundCreateDTO dto);

    /**
     * 提交出库单（草稿 → 待拣货）
     *
     * @param outboundId 出库单ID
     */
    void submitOutbound(Long outboundId);

    /**
     * 拣货操作
     * <p>
     * 更新明细的拣货数量，若全部拣货完成则状态变为待核对
     * </p>
     *
     * @param dto 拣货DTO
     */
    void pickOutbound(OutboundPickDTO dto);

    /**
     * 核对确认（待核对 → 已发货）
     *
     * @param outboundId 出库单ID
     */
    void confirmOutbound(Long outboundId);

    /**
     * 发货（已发货，扣减库存）
     * <p>
     * 遍历明细调用 InventoryService.decreaseInventory 扣减库存，
     * 如有 reserveId，调用 deductReserve
     * </p>
     *
     * @param outboundId 出库单ID
     */
    void shipOutbound(Long outboundId);

    /**
     * 取消出库单
     * <p>
     * 仅草稿、待拣货状态可取消
     * </p>
     *
     * @param outboundId 出库单ID
     */
    void cancelOutbound(Long outboundId);

    /**
     * 查询出库单详情
     *
     * @param outboundId 出库单ID
     * @return 出库单详情
     */
    OutboundDetailVO getOutboundDetail(Long outboundId);

    /**
     * 分页查询出库单列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<OutboundVO> pageOutbound(OutboundQueryDTO dto);

    /**
     * 更新出库单状态为配送中
     *
     * @param outboundId 出库单ID
     */
    void updateToDelivering(Long outboundId);

    /**
     * 更新出库单状态为已送达
     *
     * @param outboundId 出库单ID
     */
    void updateToDelivered(Long outboundId);
}
