package com.fmc.erp.order.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.order.dto.app.AppCancelOrderDTO;
import com.fmc.erp.order.dto.app.AppCreateOrderDTO;
import com.fmc.erp.order.vo.app.AppCreateOrderResultVO;
import com.fmc.erp.order.vo.app.AppOrderCountVO;
import com.fmc.erp.order.vo.app.AppOrderDetailVO;
import com.fmc.erp.order.vo.app.AppOrderListVO;

/**
 * C端订单服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface AppOrderService {

    /**
     * 创建订单（购物车结算）
     *
     * @param customerId 客户ID
     * @param dto        创建订单请求
     * @return 创建订单结果
     */
    AppCreateOrderResultVO createOrder(Long customerId, AppCreateOrderDTO dto);

    /**
     * 分页查询订单列表
     *
     * @param customerId 客户ID
     * @param status     订单状态筛选（ALL/PENDING/CONFIRMED/DELIVERING/COMPLETED/CANCELLED）
     * @param page       页码
     * @param size       每页大小
     * @return 分页结果
     */
    PageResult<AppOrderListVO> pageOrders(Long customerId, String status, int page, int size);

    /**
     * 查询订单详情
     *
     * @param customerId 客户ID
     * @param orderId    订单ID
     * @return 订单详情
     */
    AppOrderDetailVO getOrderDetail(Long customerId, Long orderId);

    /**
     * 取消订单
     *
     * @param customerId 客户ID
     * @param orderId    订单ID
     * @param dto        取消请求
     */
    void cancelOrder(Long customerId, Long orderId, AppCancelOrderDTO dto);

    /**
     * 确认收货
     *
     * @param customerId 客户ID
     * @param orderId    订单ID
     */
    void confirmReceipt(Long customerId, Long orderId);

    /**
     * 获取各状态订单数量统计
     *
     * @param customerId 客户ID
     * @return 各状态订单数量
     */
    AppOrderCountVO countByStatus(Long customerId);
}
