package com.fmc.erp.wms.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.wms.dto.DeliveryCreateDTO;
import com.fmc.erp.wms.dto.DeliveryDispatchDTO;
import com.fmc.erp.wms.dto.DeliveryQueryDTO;
import com.fmc.erp.wms.dto.DeliverySignDTO;
import com.fmc.erp.wms.vo.DeliveryDetailVO;
import com.fmc.erp.wms.vo.DeliveryVO;

/**
 * 配送单服务接口
 * <p>
 * 提供配送单的创建、调度、配送、签收等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IDeliveryService {

    /**
     * 创建配送单
     *
     * @param dto 创建DTO
     * @return 配送单ID
     */
    Long createDelivery(DeliveryCreateDTO dto);

    /**
     * 分配配送员和车辆
     *
     * @param dto 调度DTO
     */
    void dispatchDelivery(DeliveryDispatchDTO dto);

    /**
     * 开始配送（待发货 → 配送中）
     *
     * @param deliveryId 配送单ID
     */
    void startDelivery(Long deliveryId);

    /**
     * 签收确认
     * <p>
     * 正常签收: DELIVERING → DELIVERED
     * 异常签收: DELIVERING → SIGN_EXCEPTION
     * </p>
     *
     * @param dto 签收DTO
     */
    void signDelivery(DeliverySignDTO dto);

    /**
     * 查询配送单详情
     *
     * @param deliveryId 配送单ID
     * @return 配送单详情
     */
    DeliveryDetailVO getDeliveryDetail(Long deliveryId);

    /**
     * 分页查询配送单列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<DeliveryVO> pageDelivery(DeliveryQueryDTO dto);
}
