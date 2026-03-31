package com.fmc.erp.order.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.order.dto.PurchaseOrderCreateDTO;
import com.fmc.erp.order.dto.PurchaseOrderQueryDTO;
import com.fmc.erp.order.dto.PurchaseOrderUpdateDTO;
import com.fmc.erp.order.vo.OrderStatusLogVO;
import com.fmc.erp.order.vo.PurchaseOrderDetailVO;
import com.fmc.erp.order.vo.PurchaseOrderVO;

import java.util.List;

/**
 * 采购订单服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IPurchaseOrderService {

    /**
     * 分页查询采购订单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<PurchaseOrderVO> pagePurchaseOrders(PurchaseOrderQueryDTO queryDTO);

    /**
     * 根据ID查询采购订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    PurchaseOrderDetailVO getPurchaseOrderById(Long id);

    /**
     * 创建采购订单
     *
     * @param dto 创建DTO
     * @return 订单详情
     */
    PurchaseOrderDetailVO createPurchaseOrder(PurchaseOrderCreateDTO dto);

    /**
     * 更新采购订单
     *
     * @param id  订单ID
     * @param dto 更新DTO
     * @return 订单详情
     */
    PurchaseOrderDetailVO updatePurchaseOrder(Long id, PurchaseOrderUpdateDTO dto);

    /**
     * 删除采购订单
     *
     * @param id 订单ID
     */
    void deletePurchaseOrder(Long id);

    /**
     * 提交采购订单
     *
     * @param id 订单ID
     */
    void submitPurchaseOrder(Long id);

    /**
     * 确认采购订单
     *
     * @param id 订单ID
     */
    void confirmPurchaseOrder(Long id);

    /**
     * 取消采购订单
     *
     * @param id     订单ID
     * @param reason 取消原因
     */
    void cancelPurchaseOrder(Long id, String reason);

    /**
     * 完成采购订单
     *
     * @param id 订单ID
     */
    void completePurchaseOrder(Long id);

    /**
     * 审批通过采购订单
     *
     * @param id     订单ID
     * @param remark 审批备注
     */
    void approvePurchaseOrder(Long id, String remark);

    /**
     * 审批驳回采购订单
     *
     * @param id     订单ID
     * @param remark 驳回原因
     */
    void rejectPurchaseOrder(Long id, String remark);

    /**
     * 查询订单状态日志
     *
     * @param id 订单ID
     * @return 状态日志列表
     */
    List<OrderStatusLogVO> getOrderStatusLogs(Long id);
}
