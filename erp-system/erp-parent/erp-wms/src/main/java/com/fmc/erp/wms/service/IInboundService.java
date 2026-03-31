package com.fmc.erp.wms.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.wms.dto.InboundCreateDTO;
import com.fmc.erp.wms.dto.InboundQueryDTO;
import com.fmc.erp.wms.dto.InboundReceiveDTO;
import com.fmc.erp.wms.vo.InboundDetailVO;
import com.fmc.erp.wms.vo.InboundVO;

/**
 * 入库服务接口
 * <p>
 * 提供入库单的管理功能，包括：
 * - 创建入库单
 * - 提交入库单
 * - 收货操作
 * - 完成入库
 * - 取消入库
 * - 入库单查询
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IInboundService {

    /**
     * 创建入库单（含明细）
     *
     * @param dto 创建DTO
     * @return 入库单ID
     */
    Long createInbound(InboundCreateDTO dto);

    /**
     * 提交入库单（草稿 → 待收货）
     *
     * @param inboundId 入库单ID
     */
    void submitInbound(Long inboundId);

    /**
     * 收货操作（部分/全部收货）
     *
     * @param dto 收货DTO
     */
    void receiveInbound(InboundReceiveDTO dto);

    /**
     * 完成入库（待收货/收货中 → 已完成）
     * <p>
     * 前提：所有明细收货完毕
     * </p>
     *
     * @param inboundId 入库单ID
     */
    void completeInbound(Long inboundId);

    /**
     * 取消入库（草稿/待收货 → 已取消）
     *
     * @param inboundId 入库单ID
     */
    void cancelInbound(Long inboundId);

    /**
     * 查询入库单详情
     *
     * @param inboundId 入库单ID
     * @return 入库单详情
     */
    InboundDetailVO getInboundDetail(Long inboundId);

    /**
     * 分页查询入库单列表
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<InboundVO> pageInbound(InboundQueryDTO dto);
}
