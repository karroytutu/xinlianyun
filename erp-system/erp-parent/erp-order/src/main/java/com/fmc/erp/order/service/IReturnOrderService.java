package com.fmc.erp.order.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.order.dto.OrderApproveDTO;
import com.fmc.erp.order.dto.ReturnOrderCreateDTO;
import com.fmc.erp.order.dto.ReturnOrderQueryDTO;
import com.fmc.erp.order.vo.OrderStatusLogVO;
import com.fmc.erp.order.vo.ReturnOrderDetailVO;
import com.fmc.erp.order.vo.ReturnOrderVO;

import java.util.List;

/**
 * 退换货订单服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IReturnOrderService {

    /**
     * 分页查询退换货订单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<ReturnOrderVO> pageReturnOrders(ReturnOrderQueryDTO queryDTO);

    /**
     * 根据ID查询退换货订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    ReturnOrderDetailVO getReturnOrderById(Long id);

    /**
     * 创建退换货订单
     *
     * @param dto 创建DTO
     * @return 订单详情
     */
    ReturnOrderDetailVO createReturnOrder(ReturnOrderCreateDTO dto);

    /**
     * 提交退换货申请
     *
     * @param id 订单ID
     */
    void submitReturnOrder(Long id);

    /**
     * 审批退换货申请
     *
     * @param id  订单ID
     * @param dto 审批DTO
     */
    void approveReturnOrder(Long id, OrderApproveDTO dto);

    /**
     * 确认退货入库
     *
     * @param id 订单ID
     */
    void receiveReturnOrder(Long id);

    /**
     * 完成退换货
     *
     * @param id 订单ID
     */
    void completeReturnOrder(Long id);

    /**
     * 取消退换货
     *
     * @param id     订单ID
     * @param reason 取消原因
     */
    void cancelReturnOrder(Long id, String reason);

    /**
     * 查询订单状态日志
     *
     * @param id 订单ID
     * @return 状态日志列表
     */
    List<OrderStatusLogVO> getOrderStatusLogs(Long id);
}
