package com.fmc.erp.order.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.order.dto.SalesOrderCreateDTO;
import com.fmc.erp.order.dto.SalesOrderQueryDTO;
import com.fmc.erp.order.dto.SalesOrderUpdateDTO;
import com.fmc.erp.order.vo.OrderStatusLogVO;
import com.fmc.erp.order.vo.SalesOrderDetailVO;
import com.fmc.erp.order.vo.SalesOrderVO;

import java.util.List;

/**
 * 销售订单服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ISalesOrderService {

    /**
     * 分页查询销售订单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<SalesOrderVO> pageSalesOrders(SalesOrderQueryDTO queryDTO);

    /**
     * 根据ID查询销售订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    SalesOrderDetailVO getSalesOrderById(Long id);

    /**
     * 创建销售订单
     *
     * @param dto 创建DTO
     * @return 订单详情
     */
    SalesOrderDetailVO createSalesOrder(SalesOrderCreateDTO dto);

    /**
     * 更新销售订单
     *
     * @param id  订单ID
     * @param dto 更新DTO
     * @return 订单详情
     */
    SalesOrderDetailVO updateSalesOrder(Long id, SalesOrderUpdateDTO dto);

    /**
     * 删除销售订单
     *
     * @param id 订单ID
     */
    void deleteSalesOrder(Long id);

    /**
     * 提交销售订单
     *
     * @param id 订单ID
     */
    void submitSalesOrder(Long id);

    /**
     * 确认销售订单
     *
     * @param id 订单ID
     */
    void confirmSalesOrder(Long id);

    /**
     * 取消销售订单
     *
     * @param id     订单ID
     * @param reason 取消原因
     */
    void cancelSalesOrder(Long id, String reason);

    /**
     * 完成销售订单
     *
     * @param id 订单ID
     */
    void completeSalesOrder(Long id);

    /**
     * 审批通过销售订单
     *
     * @param id     订单ID
     * @param remark 审批备注
     */
    void approveSalesOrder(Long id, String remark);

    /**
     * 审批驳回销售订单
     *
     * @param id     订单ID
     * @param remark 驳回原因
     */
    void rejectSalesOrder(Long id, String remark);

    /**
     * 查询订单状态日志
     *
     * @param id 订单ID
     * @return 状态日志列表
     */
    List<OrderStatusLogVO> getOrderStatusLogs(Long id);
}
